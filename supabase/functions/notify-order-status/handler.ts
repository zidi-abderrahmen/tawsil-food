/**
 * Pure order-notification logic, kept free of Deno and Supabase imports so it
 * can be tested with `node --test`.
 *
 * The webhook migration sends committed order changes; this module decides who
 * must be notified, with which French message, and which data payload the
 * Android applications receive.
 */

export type OrderNotificationPayload = {
  type: "INSERT" | "UPDATE";
  record: {
    id: string;
    status: string;
    client_id: string;
    delivery_id: string | null;
    restaurant_id: string;
    rejection_reason: string | null;
    total_price: number;
  };
  old_record: { status: string } | null;
};

export type NotificationAudience = "client" | "delivery";

export type NotificationPlanEntry = {
  audience: NotificationAudience;
  userId: string | null;
  title: string;
  body: string;
  data: {
    type: "order_status" | "available_order";
    order_id: string;
    status: string;
  };
};

export type RecipientToken = {
  userId: string;
  token: string;
};

export type SendResult = "sent" | "unregistered" | "failed";

export type NotificationServices = {
  /** Resolves the restaurant display name, or null when it is not visible. */
  loadRestaurantName: (restaurantId: string) => Promise<string | null>;
  /** Returns the stored tokens of the recipients for one plan entry. */
  loadRecipientTokens: (
    entry: NotificationPlanEntry,
  ) => Promise<RecipientToken[]>;
  /** Sends one FCM message; never throws. */
  send: (
    token: string,
    message: {
      title: string;
      body: string;
      data: Record<string, string>;
    },
  ) => Promise<SendResult>;
  /** Clears a token that FCM reported as unregistered. */
  clearToken: (userId: string, token: string) => Promise<void>;
};

export type NotificationHandlerConfig = {
  /** Shared secret expected in the `x-webhook-secret` header. */
  secret: string | null;
  services: NotificationServices | null;
};

export type NotificationSummary = {
  sent: number;
  failed: number;
  skipped: number;
};

function jsonResponse(status: number, body: unknown): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function readString(value: unknown, maxLength: number): string | null {
  if (typeof value !== "string") return null;
  const text = value.trim();
  if (text.length === 0 || text.length > maxLength) return null;
  return text;
}

function readNullableString(
  value: unknown,
  maxLength: number,
): string | null | undefined {
  if (value === undefined || value === null) return null;
  if (typeof value !== "string") return undefined;
  const text = value.trim();
  if (text.length > maxLength) return undefined;
  return text.length === 0 ? null : text;
}

/** Parses the trigger payload; returns null when it cannot be trusted. */
export function parseOrderNotificationPayload(
  value: unknown,
): OrderNotificationPayload | null {
  if (!isRecord(value)) return null;

  const type = value.type;
  if (type !== "INSERT" && type !== "UPDATE") return null;

  const record = value.record;
  if (!isRecord(record)) return null;

  const id = readString(record.id, 64);
  const status = readString(record.status, 40);
  const clientId = readString(record.client_id, 64);
  const restaurantId = readString(record.restaurant_id, 64);
  const deliveryId = readNullableString(record.delivery_id, 64);
  const rejectionReason = readNullableString(record.rejection_reason, 500);
  const totalPrice = record.total_price;

  if (
    !id ||
    !status ||
    !clientId ||
    !restaurantId ||
    deliveryId === undefined ||
    rejectionReason === undefined ||
    typeof totalPrice !== "number" ||
    !Number.isFinite(totalPrice) ||
    totalPrice < 0
  ) {
    return null;
  }

  let oldStatus: string | null = null;
  if (type === "UPDATE") {
    if (!isRecord(value.old_record)) return null;
    oldStatus = readString(value.old_record.status, 40);
    if (!oldStatus) return null;
  }

  return {
    type,
    record: {
      id,
      status,
      client_id: clientId,
      delivery_id: deliveryId,
      restaurant_id: restaurantId,
      rejection_reason: rejectionReason,
      total_price: totalPrice,
    },
    old_record: oldStatus ? { status: oldStatus } : null,
  };
}

function formatTotal(value: number): string {
  return `${value.toFixed(3).replace(".", ",")} DT`;
}

/**
 * Maps one committed order change to the recipients and French messages.
 *
 * `restaurant_accept_order` writes `ACCEPTED` then `AVAILABLE_FOR_DELIVERY` in
 * the same transaction: the client gets the acceptance notice and active
 * delivery partners get the availability notice, as intended.
 */
export function buildNotificationPlan(
  payload: OrderNotificationPayload,
  restaurantName: string | null,
): NotificationPlanEntry[] {
  const restaurant = restaurantName?.trim() || "Le restaurant";
  const orderId = payload.record.id;
  const status = payload.record.status;
  const baseData = {
    type: "order_status" as const,
    order_id: orderId,
    status,
  };

  const forClient = (title: string, body: string): NotificationPlanEntry => ({
    audience: "client",
    userId: payload.record.client_id,
    title,
    body,
    data: baseData,
  });

  if (payload.type === "INSERT") {
    if (status !== "CREATED") return [];
    return [
      forClient(
        "Commande créée",
        `Votre commande chez ${restaurant} a bien été enregistrée.`,
      ),
    ];
  }

  switch (status) {
    case "ACCEPTED":
      return [
        forClient(
          "Commande acceptée",
          `${restaurant} a accepté votre commande.`,
        ),
      ];
    case "REJECTED": {
      const reason = payload.record.rejection_reason?.trim();
      return [
        forClient(
          "Commande refusée",
          reason
            ? `${restaurant} a refusé votre commande : ${reason}`
            : `${restaurant} a refusé votre commande.`,
        ),
      ];
    }
    case "AVAILABLE_FOR_DELIVERY":
      return [
        {
          audience: "delivery",
          userId: null,
          title: "Nouvelle livraison disponible",
          body: `${restaurant} — ${formatTotal(payload.record.total_price)}. ` +
            "Ouvrez l’application pour accepter.",
          data: {
            type: "available_order",
            order_id: orderId,
            status,
          },
        },
      ];
    case "ASSIGNED":
      return [
        forClient(
          "Livreur assigné",
          "Un livreur a pris en charge votre commande.",
        ),
      ];
    case "PICKED_UP":
      return [
        forClient("Commande récupérée", "Votre commande est en route."),
      ];
    case "DELIVERED":
      return [
        forClient("Commande livrée", "Votre commande a été livrée. Bon appétit !"),
      ];
    default:
      // CANCELLED and any unexpected transition notify nobody.
      return [];
  }
}

/** Constant-time comparison so the shared secret is not compared byte by byte. */
export function secretMatches(
  provided: string | null,
  expected: string | null,
): boolean {
  if (!provided || !expected) return false;
  if (provided.length !== expected.length) return false;
  let difference = 0;
  for (let index = 0; index < provided.length; index += 1) {
    difference |= provided.charCodeAt(index) ^ expected.charCodeAt(index);
  }
  return difference === 0;
}

export function createOrderNotificationHandler(
  config: NotificationHandlerConfig,
): (request: Request) => Promise<Response> {
  return async (request: Request): Promise<Response> => {
    if (request.method !== "POST") {
      return jsonResponse(405, { error: "Method not allowed" });
    }

    if (!secretMatches(request.headers.get("x-webhook-secret"), config.secret)) {
      return jsonResponse(401, { error: "Invalid webhook secret" });
    }

    let body: unknown;
    try {
      body = await request.json();
    } catch {
      return jsonResponse(400, { error: "Request body must be valid JSON" });
    }

    const payload = parseOrderNotificationPayload(body);
    if (!payload) {
      return jsonResponse(400, { error: "Invalid order notification payload" });
    }

    if (!config.services) {
      return jsonResponse(500, { error: "Notifications are not configured" });
    }

    const restaurantName = await config.services
      .loadRestaurantName(payload.record.restaurant_id)
      .catch(() => null);
    const plan = buildNotificationPlan(payload, restaurantName);

    const summary: NotificationSummary = { sent: 0, failed: 0, skipped: 0 };
    if (plan.length === 0) {
      return jsonResponse(200, summary);
    }

    for (const entry of plan) {
      const recipients = await config.services
        .loadRecipientTokens(entry)
        .catch(() => [] as RecipientToken[]);

      if (recipients.length === 0) {
        summary.skipped += 1;
        continue;
      }

      for (const recipient of recipients) {
        const result = await config.services.send(recipient.token, {
          title: entry.title,
          body: entry.body,
          data: { ...entry.data },
        });

        if (result === "sent") {
          summary.sent += 1;
        } else if (result === "unregistered") {
          summary.failed += 1;
          await config.services
            .clearToken(recipient.userId, recipient.token)
            .catch(() => undefined);
        } else {
          summary.failed += 1;
        }
      }
    }

    return jsonResponse(200, summary);
  };
}
