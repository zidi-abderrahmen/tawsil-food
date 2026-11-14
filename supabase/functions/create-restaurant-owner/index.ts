import { createClient } from "npm:@supabase/supabase-js@2";
import {
  createRestaurantOwnerHandler,
  type OwnerAuthFields,
  type OwnerCreationServices,
  type OwnerProfileFields,
  type OwnerRestaurantFields,
} from "./handler.ts";

function createServices(): OwnerCreationServices | null {
  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !anonKey || !serviceRoleKey) {
    console.error("Required restaurant owner function environment is missing");
    return null;
  }

  const adminClient = createClient(supabaseUrl, serviceRoleKey, {
    auth: { autoRefreshToken: false, persistSession: false },
  });

  return {
    authorize: async (authorization: string) => {
      const callerClient = createClient(supabaseUrl, anonKey, {
        global: { headers: { Authorization: authorization } },
        auth: { autoRefreshToken: false, persistSession: false },
      });
      const { data: authData, error: authError } = await callerClient.auth
        .getUser();
      if (authError || !authData.user) {
        return { kind: "unauthenticated" };
      }

      const { data: callerProfile, error: profileError } = await callerClient
        .from("users")
        .select("role, status")
        .eq("id", authData.user.id)
        .maybeSingle();

      if (profileError) {
        console.error("Could not verify restaurant owner manager");
        return { kind: "error" };
      }

      return {
        kind: "authenticated",
        userId: authData.user.id,
        role: callerProfile?.role ?? null,
        status: callerProfile?.status ?? null,
      };
    },
    createAuthUser: async (fields: OwnerAuthFields) => {
      const { data, error } = await adminClient.auth.admin.createUser({
        email: fields.email,
        password: fields.password,
        email_confirm: true,
        user_metadata: {
          first_name: fields.firstName,
          last_name: fields.lastName,
        },
      });

      if (error?.code === "email_exists") {
        return { kind: "duplicate" };
      }
      if (error || !data.user) {
        console.error("Could not create restaurant owner Auth user");
        return { kind: "error" };
      }

      return { kind: "created", userId: data.user.id };
    },
    createProfile: async (
      userId: string,
      fields: OwnerProfileFields,
    ): Promise<boolean> => {
      try {
        const { error } = await adminClient.from("users").insert({
          id: userId,
          nom: fields.lastName,
          prenom: fields.firstName,
          email: fields.email,
          telephone: fields.phone,
          role: "RESTAURANT_OWNER",
          status: "ACTIVE",
        });
        if (error) {
          console.error("Could not create restaurant owner profile");
          return false;
        }
        return true;
      } catch {
        console.error("Could not create restaurant owner profile");
        return false;
      }
    },
    createRestaurant: async (
      userId: string,
      fields: OwnerRestaurantFields,
    ): Promise<string | null> => {
      try {
        const { data, error } = await adminClient
          .from("restaurants")
          .insert({
            nom: fields.restaurantName,
            description: fields.restaurantDescription,
            adresse: fields.restaurantAddress,
            owner_id: userId,
            latitude: fields.latitude,
            longitude: fields.longitude,
            commission_rate:
              fields.commissionPercent === null
                ? null
                : Number((fields.commissionPercent / 100).toFixed(3)),
            delivery_fee: fields.deliveryFee,
            is_active: true,
          })
          .select("id")
          .single();

        if (error || !data) {
          console.error("Could not create restaurant for owner");
          return null;
        }
        return data.id;
      } catch {
        console.error("Could not create restaurant for owner");
        return null;
      }
    },
    rollback: async (userId: string): Promise<boolean> => {
      try {
        const { error: restaurantError } = await adminClient
          .from("restaurants")
          .delete()
          .eq("owner_id", userId);
        if (restaurantError) {
          console.error("Could not roll back restaurant owner restaurant");
          return false;
        }

        const { error: authError } = await adminClient.auth.admin
          .deleteUser(userId);
        if (authError) {
          console.error("Could not roll back restaurant owner Auth user");
          return false;
        }
        return true;
      } catch {
        console.error("Could not roll back restaurant owner account");
        return false;
      }
    },
  };
}

Deno.serve(createRestaurantOwnerHandler(createServices()));
