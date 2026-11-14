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

export type OwnerAuthFields = Pick<
  RestaurantOwnerPayload,
  "email" | "password" | "firstName" | "lastName"
>;

export type OwnerProfileFields = Pick<
  RestaurantOwnerPayload,
  "email" | "firstName" | "lastName" | "phone"
>;

export type OwnerRestaurantFields = Pick<
  RestaurantOwnerPayload,
  | "restaurantName"
  | "restaurantDescription"
  | "restaurantAddress"
  | "latitude"
  | "longitude"
  | "commissionPercent"
  | "deliveryFee"
>;

type CallerResult =
  | { kind: "unauthenticated" }
  | { kind: "error" }
  | {
    kind: "authenticated";
    userId: string;
    role: string | null;
    status: string | null;
  };

type AuthCreationResult =
  | { kind: "created"; userId: string }
  | { kind: "duplicate" }
  | { kind: "error" };

export type OwnerCreationServices = {
  authorize: (authorization: string) => Promise<CallerResult>;
  createAuthUser: (fields: OwnerAuthFields) => Promise<AuthCreationResult>;
  createProfile: (
    userId: string,
    fields: OwnerProfileFields,
  ) => Promise<boolean>;
  createRestaurant: (
    userId: string,
    fields: OwnerRestaurantFields,
  ) => Promise<string | null>;
  rollback: (userId: string) => Promise<boolean>;
};

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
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
  const password = typeof value.password === "string" ? value.password : null;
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

async function rollbackOrFail(
  services: OwnerCreationServices,
  userId: string,
): Promise<boolean> {
  try {
    return await services.rollback(userId);
  } catch {
    return false;
  }
}

export function createRestaurantOwnerHandler(
  services: OwnerCreationServices | null,
): (request: Request) => Promise<Response> {
  return async (request: Request): Promise<Response> => {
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
    if (!services) {
      return jsonResponse(500, { error: "Account creation is unavailable" });
    }

    const caller = await services.authorize(authorization);
    if (caller.kind === "unauthenticated") {
      return jsonResponse(401, { error: "The session is invalid or expired" });
    }
    if (caller.kind === "error") {
      return jsonResponse(500, { error: "Could not verify administrator access" });
    }
    if (caller.role !== "ADMIN" || caller.status !== "ACTIVE") {
      return jsonResponse(403, { error: "An active ADMIN account is required" });
    }

    const authResult = await services.createAuthUser({
      email: payload.email,
      password: payload.password,
      firstName: payload.firstName,
      lastName: payload.lastName,
    });
    if (authResult.kind === "duplicate") {
      return jsonResponse(409, { error: "This email address is already in use" });
    }
    if (authResult.kind === "error") {
      return jsonResponse(400, { error: "Could not create the account" });
    }

    const ownerId = authResult.userId;
    const profileCreated = await services.createProfile(ownerId, {
      email: payload.email,
      firstName: payload.firstName,
      lastName: payload.lastName,
      phone: payload.phone,
    });
    if (!profileCreated) {
      const rolledBack = await rollbackOrFail(services, ownerId);
      if (!rolledBack) {
        return jsonResponse(500, {
          error: "Account creation was incomplete; contact an administrator",
        });
      }
      return jsonResponse(500, { error: "Could not save the account profile" });
    }

    const restaurantId = await services.createRestaurant(ownerId, {
      restaurantName: payload.restaurantName,
      restaurantDescription: payload.restaurantDescription,
      restaurantAddress: payload.restaurantAddress,
      latitude: payload.latitude,
      longitude: payload.longitude,
      commissionPercent: payload.commissionPercent,
      deliveryFee: payload.deliveryFee,
    });
    if (!restaurantId) {
      const rolledBack = await rollbackOrFail(services, ownerId);
      if (!rolledBack) {
        return jsonResponse(500, {
          error: "Account creation was incomplete; contact an administrator",
        });
      }
      return jsonResponse(500, { error: "Could not create the restaurant" });
    }

    return jsonResponse(201, {
      ownerId,
      restaurantId,
    });
  };
}
