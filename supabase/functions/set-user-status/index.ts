import { createClient } from "npm:@supabase/supabase-js@2";

type ManagedStatus = "ACTIVE" | "SUSPENDED";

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

function isUuid(value: unknown): value is string {
  return typeof value === "string" &&
    /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i
      .test(value);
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

  let payload: unknown;
  try {
    payload = await request.json();
  } catch {
    return jsonResponse(400, { error: "Request body must be valid JSON" });
  }

  if (!isRecord(payload) || !isUuid(payload.userId)) {
    return jsonResponse(400, { error: "A valid userId is required" });
  }

  const requestedStatus = payload.status;
  if (requestedStatus !== "ACTIVE" && requestedStatus !== "SUSPENDED") {
    return jsonResponse(400, {
      error: "status must be ACTIVE or SUSPENDED",
    });
  }
  const nextStatus: ManagedStatus = requestedStatus;

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !anonKey || !serviceRoleKey) {
    console.error("Required Supabase Edge Function environment is missing");
    return jsonResponse(500, { error: "Status management is unavailable" });
  }

  const callerClient = createClient(supabaseUrl, anonKey, {
    global: { headers: { Authorization: authorization } },
    auth: {
      autoRefreshToken: false,
      persistSession: false,
    },
  });

  const { data: authData, error: authError } = await callerClient.auth
    .getUser();
  if (authError || !authData.user) {
    return jsonResponse(401, { error: "The session is invalid or expired" });
  }

  const { data: callerProfile, error: callerProfileError } =
    await callerClient
      .from("users")
      .select("role, status")
      .eq("id", authData.user.id)
      .maybeSingle();

  if (callerProfileError) {
    console.error("Could not verify status manager:", callerProfileError.message);
    return jsonResponse(500, { error: "Could not verify administrator access" });
  }

  if (
    !callerProfile ||
    callerProfile.role !== "ADMIN" ||
    callerProfile.status !== "ACTIVE"
  ) {
    return jsonResponse(403, { error: "An active ADMIN account is required" });
  }

  const targetUserId = payload.userId;
  if (nextStatus === "SUSPENDED" && targetUserId === authData.user.id) {
    return jsonResponse(409, { error: "You cannot suspend your own account" });
  }

  const adminClient = createClient(supabaseUrl, serviceRoleKey, {
    auth: {
      autoRefreshToken: false,
      persistSession: false,
    },
  });

  const { data: targetProfile, error: targetProfileError } = await adminClient
    .from("users")
    .select("id")
    .eq("id", targetUserId)
    .maybeSingle();

  if (targetProfileError) {
    console.error("Could not load target profile:", targetProfileError.message);
    return jsonResponse(500, { error: "Could not load the target account" });
  }
  if (!targetProfile) {
    return jsonResponse(404, { error: "The target account was not found" });
  }

  if (nextStatus === "SUSPENDED") {
    const { error: profileUpdateError } = await adminClient
      .from("users")
      .update({ status: "SUSPENDED" })
      .eq("id", targetUserId);

    if (profileUpdateError) {
      console.error("Could not suspend profile:", profileUpdateError.message);
      return jsonResponse(500, { error: "Could not suspend the account" });
    }

    const { error: authUpdateError } = await adminClient.auth.admin
      .updateUserById(targetUserId, { ban_duration: "876000h" });

    if (authUpdateError) {
      console.error("Profile suspended but Auth ban failed:", authUpdateError.message);
      return jsonResponse(502, {
        error: "Database access is blocked, but sign-in blocking failed; retry suspension",
      });
    }
  } else {
    const { error: authUpdateError } = await adminClient.auth.admin
      .updateUserById(targetUserId, { ban_duration: "none" });

    if (authUpdateError) {
      console.error("Could not unblock Auth account:", authUpdateError.message);
      return jsonResponse(502, { error: "Could not reactivate sign-in" });
    }

    const { error: profileUpdateError } = await adminClient
      .from("users")
      .update({ status: "ACTIVE" })
      .eq("id", targetUserId);

    if (profileUpdateError) {
      console.error("Auth unblocked but profile activation failed:", profileUpdateError.message);

      const { error: rebanError } = await adminClient.auth.admin
        .updateUserById(targetUserId, { ban_duration: "876000h" });
      if (rebanError) {
        console.error("Could not restore Auth ban:", rebanError.message);
      }

      return jsonResponse(500, {
        error: "Profile activation failed; sign-in was re-blocked where possible",
      });
    }
  }

  return jsonResponse(200, {
    userId: targetUserId,
    status: nextStatus,
  });
});
