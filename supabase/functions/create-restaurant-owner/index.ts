import { createClient } from "npm:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

type RestaurantOwnerPayload = {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  phone: string | null;
  restaurantName: string;
  restaurantDescription: string | null;
  restaurantAddress: string;
  latitude: number;
  longitude: number;
  commissionPercent: number | null;
  deliveryFee: number | null;
};

function jsonResponse(
  status: number,
  body: Record<string, string>,
): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      ...corsHeaders,
      "Content-Type": "application/json",
    },
  });
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function readText(
  value: unknown,
  maxLength: number,
  required = true,
): string | null {
  if (value === undefined || value === null) return required ? null : "";
  if (typeof value !== "string") return null;
  const text = value.trim();
  if ((required && text.length === 0) || text.length > maxLength) return null;
  return text;
}

function readOptionalNumber(value: unknown): number | null | undefined {
  if (value === undefined || value === null || value === "") return null;
  if (typeof value !== "number" || !Number.isFinite(value)) return undefined;
  return value;
}

function isAtMostDecimalPlaces(value: number, multiplier: number): boolean {
  const scaled = value * multiplier;
  return Math.abs(scaled - Math.round(scaled)) < 0.000001;
}

function parsePayload(value: unknown): RestaurantOwnerPayload | null {
  if (!isRecord(value)) return null;

  const firstName = readText(value.firstName, 100);
  const lastName = readText(value.lastName, 100);
  const email = readText(value.email, 254);
  const password =
    typeof value.password === "string" ? value.password : null;
  const phone = readText(value.phone, 30, false);
  const restaurantName = readText(value.restaurantName, 120);
  const restaurantDescription = readText(
    value.restaurantDescription,
    1000,
    false,
  );
  const restaurantAddress = readText(value.restaurantAddress, 300);
  const latitude = readOptionalNumber(value.latitude);
  const longitude = readOptionalNumber(value.longitude);
  const commissionPercent = readOptionalNumber(value.commissionPercent);
  const deliveryFee = readOptionalNumber(value.deliveryFee);

  if (
    !firstName ||
    !lastName ||
    !email ||
    !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ||
    !password ||
    password.length < 8 ||
    password.length > 128 ||
    password.trim().length === 0 ||
    phone === null ||
    !restaurantName ||
    restaurantDescription === null ||
    !restaurantAddress ||
    latitude === null ||
    latitude === undefined ||
    latitude < -90 ||
    latitude > 90 ||
    longitude === null ||
    longitude === undefined ||
    longitude < -180 ||
    longitude > 180 ||
    commissionPercent === undefined ||
    (commissionPercent !== null &&
      (commissionPercent < 0 ||
        commissionPercent > 100 ||
        !isAtMostDecimalPlaces(commissionPercent, 10))) ||
    deliveryFee === undefined ||
    (deliveryFee !== null &&
      (deliveryFee < 0 ||
        deliveryFee > 9999999.999 ||
        !isAtMostDecimalPlaces(deliveryFee, 1000)))
  ) {
    return null;
  }

  return {
    firstName,
    lastName,
    email: email.toLowerCase(),
    password,
    phone: phone || null,
    restaurantName,
    restaurantDescription: restaurantDescription || null,
    restaurantAddress,
    latitude,
    longitude,
    commissionPercent,
    deliveryFee,
  };
}

async function removeAuthUser(
  adminClient: ReturnType<typeof createClient>,
  userId: string,
): Promise<boolean> {
  const { error: restaurantError } = await adminClient
    .from("restaurants")
    .delete()
    .eq("owner_id", userId);
  if (restaurantError) {
    console.error("Could not roll back restaurant owner restaurant");
    return false;
  }

  const { error } = await adminClient.auth.admin.deleteUser(userId);
  if (error) {
    console.error("Could not roll back restaurant owner Auth user");
    return false;
  }
  return true;
}

Deno.serve(async (request: Request): Promise<Response> => {
  if (request.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }
  if (request.method !== "POST") {
    return jsonResponse(405, { error: "Method not allowed" });
  }

  const authorization = request.headers.get("Authorization");
  if (!authorization) {
    return jsonResponse(401, { error: "Authentication is required" });
  }

  let requestBody: unknown;
  try {
    requestBody = await request.json();
  } catch {
    return jsonResponse(400, { error: "Request body must be valid JSON" });
  }

  const payload = parsePayload(requestBody);
  if (!payload) {
    return jsonResponse(400, {
      error: "Complete the owner and restaurant fields with valid values",
    });
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !anonKey || !serviceRoleKey) {
    console.error("Required restaurant owner function environment is missing");
    return jsonResponse(500, { error: "Account creation is unavailable" });
  }

  const callerClient = createClient(supabaseUrl, anonKey, {
    global: { headers: { Authorization: authorization } },
    auth: { autoRefreshToken: false, persistSession: false },
  });
  const { data: authData, error: authError } = await callerClient.auth.getUser();
  if (authError || !authData.user) {
    return jsonResponse(401, { error: "The session is invalid or expired" });
  }

  const { data: callerProfile, error: profileError } = await callerClient
    .from("users")
    .select("role, status")
    .eq("id", authData.user.id)
    .maybeSingle();

  if (profileError) {
    console.error("Could not verify restaurant owner manager");
    return jsonResponse(500, { error: "Could not verify administrator access" });
  }
  if (
    !callerProfile ||
    callerProfile.role !== "ADMIN" ||
    callerProfile.status !== "ACTIVE"
  ) {
    return jsonResponse(403, { error: "An active ADMIN account is required" });
  }

  const adminClient = createClient(supabaseUrl, serviceRoleKey, {
    auth: { autoRefreshToken: false, persistSession: false },
  });
  const { data: createdAuth, error: createAuthError } =
    await adminClient.auth.admin.createUser({
      email: payload.email,
      password: payload.password,
      email_confirm: true,
      user_metadata: {
        first_name: payload.firstName,
        last_name: payload.lastName,
      },
    });

  if (createAuthError || !createdAuth.user) {
    if (createAuthError?.code === "email_exists") {
      return jsonResponse(409, { error: "This email address is already in use" });
    }
    console.error("Could not create restaurant owner Auth user");
    return jsonResponse(400, { error: "Could not create the account" });
  }

  const ownerId = createdAuth.user.id;
  const { error: profileInsertError } = await adminClient.from("users").insert({
    id: ownerId,
    nom: payload.lastName,
    prenom: payload.firstName,
    email: payload.email,
    telephone: payload.phone,
    role: "RESTAURANT_OWNER",
    status: "ACTIVE",
  });

  if (profileInsertError) {
    const rolledBack = await removeAuthUser(adminClient, ownerId);
    if (!rolledBack) {
      return jsonResponse(500, {
        error: "Account creation was incomplete; contact an administrator",
      });
    }
    console.error("Could not create restaurant owner profile");
    return jsonResponse(500, { error: "Could not save the account profile" });
  }

  const { data: restaurant, error: restaurantInsertError } = await adminClient
    .from("restaurants")
    .insert({
      nom: payload.restaurantName,
      description: payload.restaurantDescription,
      adresse: payload.restaurantAddress,
      owner_id: ownerId,
      latitude: payload.latitude,
      longitude: payload.longitude,
      commission_rate:
        payload.commissionPercent === null
          ? null
          : Number((payload.commissionPercent / 100).toFixed(3)),
      delivery_fee: payload.deliveryFee,
      is_active: true,
    })
    .select("id")
    .single();

  if (restaurantInsertError || !restaurant) {
    const rolledBack = await removeAuthUser(adminClient, ownerId);
    if (!rolledBack) {
      return jsonResponse(500, {
        error: "Account creation was incomplete; contact an administrator",
      });
    }
    console.error("Could not create restaurant for owner");
    return jsonResponse(500, { error: "Could not create the restaurant" });
  }

  return jsonResponse(201, {
    ownerId,
    restaurantId: restaurant.id,
  });
});
