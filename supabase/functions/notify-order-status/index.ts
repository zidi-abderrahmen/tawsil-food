import { createClient } from "npm:@supabase/supabase-js@2";
import {
  createOrderNotificationHandler,
  type NotificationPlanEntry,
  type NotificationServices,
  type RecipientToken,
  type SendResult,
} from "./handler.ts";

const FCM_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";
const GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";

type AccessToken = { value: string; expiresAt: number };

let cachedAccessToken: AccessToken | null = null;

function base64UrlEncode(bytes: Uint8Array): string {
  let binary = "";
  for (const byte of bytes) binary += String.fromCharCode(byte);
  return btoa(binary)
    .replace(/\+/g, "-")
    .replace(/\//g, "_")
    .replace(/=+$/, "");
}

function base64UrlEncodeJson(value: unknown): string {
  return base64UrlEncode(new TextEncoder().encode(JSON.stringify(value)));
}

/** Accepts both a real newline and the `\n` escapes used in `.env` files. */
function normalizePrivateKey(value: string): string {
  return value.replace(/\\n/g, "\n").trim();
}

function pemToArrayBuffer(pem: string): ArrayBuffer {
  const body = pem
    .replace("-----BEGIN PRIVATE KEY-----", "")
    .replace("-----END PRIVATE KEY-----", "")
    .replace(/\s+/g, "");
  const binary = atob(body);
  const bytes = new Uint8Array(binary.length);
  for (let index = 0; index < binary.length; index += 1) {
    bytes[index] = binary.charCodeAt(index);
  }
  return bytes.buffer;
}

async function createSignedJwt(
  clientEmail: string,
  privateKey: string,
): Promise<string> {
  const issuedAt = Math.floor(Date.now() / 1000);
  const header = base64UrlEncodeJson({ alg: "RS256", typ: "JWT" });
  const claims = base64UrlEncodeJson({
    iss: clientEmail,
    scope: FCM_SCOPE,
    aud: GOOGLE_TOKEN_URL,
    iat: issuedAt,
    exp: issuedAt + 3600,
  });
  const unsigned = `${header}.${claims}`;

  const key = await crypto.subtle.importKey(
    "pkcs8",
    pemToArrayBuffer(normalizePrivateKey(privateKey)),
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const signature = await crypto.subtle.sign(
    "RSASSA-PKCS1-v1_5",
    key,
    new TextEncoder().encode(unsigned),
  );

  return `${unsigned}.${base64UrlEncode(new Uint8Array(signature))}`;
}

async function getAccessToken(
  clientEmail: string,
  privateKey: string,
): Promise<string> {
  const now = Date.now();
  if (cachedAccessToken && cachedAccessToken.expiresAt > now + 60_000) {
    return cachedAccessToken.value;
  }

  const assertion = await createSignedJwt(clientEmail, privateKey);
  const response = await fetch(GOOGLE_TOKEN_URL, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion,
    }),
  });

  const body = await response.json().catch(() => ({})) as {
    access_token?: string;
    expires_in?: number;
    error?: string;
    error_description?: string;
  };

  if (!response.ok || !body.access_token) {
    console.error(
      "Google OAuth token exchange failed:",
      response.status,
      body.error ?? "",
      body.error_description ?? "",
    );
    throw new Error("Could not obtain a Google access token");
  }

  const lifetime = Number(body.expires_in ?? 3600);
  cachedAccessToken = {
    value: body.access_token,
    expiresAt: now + (Number.isFinite(lifetime) ? lifetime : 3600) * 1000,
  };
  return cachedAccessToken.value;
}

function isUnregistered(status: number, body: unknown): boolean {
  if (status === 404) return true;
  const serialized = JSON.stringify(body ?? {});
  return serialized.includes("UNREGISTERED") || serialized.includes("NOT_FOUND");
}

function createServices(): NotificationServices | null {
  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  const projectId = Deno.env.get("FIREBASE_PROJECT_ID");
  const clientEmail = Deno.env.get("FIREBASE_CLIENT_EMAIL");
  const privateKey = Deno.env.get("FIREBASE_PRIVATE_KEY");

  if (
    !supabaseUrl ||
    !serviceRoleKey ||
    !projectId ||
    !clientEmail ||
    !privateKey
  ) {
    console.error("Required notification function environment is missing");
    return null;
  }

  const adminClient = createClient(supabaseUrl, serviceRoleKey, {
    auth: { autoRefreshToken: false, persistSession: false },
  });

  const sendMessage = async (
    token: string,
    message: { title: string; body: string; data: Record<string, string> },
  ): Promise<SendResult> => {
    try {
      const accessToken = await getAccessToken(clientEmail, privateKey);
      const response = await fetch(
        `https://fcm.googleapis.com/v1/projects/${projectId}/messages:send`,
        {
          method: "POST",
          headers: {
            Authorization: `Bearer ${accessToken}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            message: {
              token,
              notification: {
                title: message.title,
                body: message.body,
              },
              data: message.data,
              android: {
                priority: "high",
                notification: {
                  channel_id: "order_updates",
                  tag: message.data.order_id,
                  sound: "default",
                },
              },
            },
          }),
        },
      );

      if (response.ok) return "sent";

      const body = await response.json().catch(() => ({}));
      if (isUnregistered(response.status, body)) {
        return "unregistered";
      }

      const error = (body as { error?: { status?: string; message?: string } })
        .error;
      console.error(
        "FCM send failed:",
        response.status,
        error?.status ?? "",
        error?.message ?? "",
      );
      return "failed";
    } catch (error) {
      console.error("FCM send threw:", error instanceof Error ? error.message : error);
      return "failed";
    }
  };

  return {
    loadRestaurantName: async (restaurantId: string) => {
      const { data, error } = await adminClient
        .from("restaurants")
        .select("nom")
        .eq("id", restaurantId)
        .maybeSingle();
      if (error) {
        console.error("Could not load restaurant name:", error.message);
        return null;
      }
      return (data?.nom as string | undefined) ?? null;
    },

    loadRecipientTokens: async (
      entry: NotificationPlanEntry,
    ): Promise<RecipientToken[]> => {
      if (entry.audience === "client") {
        if (!entry.userId) return [];
        const { data, error } = await adminClient
          .from("users")
          .select("id, fcm_token")
          .eq("id", entry.userId)
          .maybeSingle();
        if (error) {
          console.error("Could not load client token:", error.message);
          return [];
        }
        const token = (data?.fcm_token as string | null | undefined) ?? null;
        return token ? [{ userId: data!.id as string, token }] : [];
      }

      // Active delivery partners only: PENDING and SUSPENDED accounts are not
      // allowed to accept orders, so they must not be woken up.
      const { data, error } = await adminClient
        .from("users")
        .select("id, fcm_token")
        .eq("role", "DELIVERY")
        .eq("status", "ACTIVE")
        .not("fcm_token", "is", null);
      if (error) {
        console.error("Could not load delivery tokens:", error.message);
        return [];
      }
      return (data ?? [])
        .filter((row) => typeof row.fcm_token === "string" && row.fcm_token)
        .map((row) => ({
          userId: row.id as string,
          token: row.fcm_token as string,
        }));
    },

    send: sendMessage,

    clearToken: async (userId: string, token: string) => {
      // Only clear the token that actually failed, so a newer registration is
      // never erased by an old delivery failure.
      const { error } = await adminClient
        .from("users")
        .update({ fcm_token: null })
        .eq("id", userId)
        .eq("fcm_token", token);
      if (error) {
        console.error("Could not clear unregistered token:", error.message);
      }
    },
  };
}

Deno.serve(
  createOrderNotificationHandler({
    secret: Deno.env.get("FCM_WEBHOOK_SECRET") ?? null,
    services: createServices(),
  }),
);
