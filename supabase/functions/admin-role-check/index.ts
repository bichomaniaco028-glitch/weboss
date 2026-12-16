import { withSupabase } from "npm:@supabase/server@1";
import { createAdminRoleResponse } from "./role-response.ts";

export default {
  fetch: withSupabase({ auth: "user" }, (request, context) => {
    if (request.method !== "GET") {
      return Promise.resolve(
        Response.json({ error: "method_not_allowed" }, { status: 405 }),
      );
    }

    return createAdminRoleResponse(context.userClaims?.id, async (userId) => {
      const { data, error } = await context.supabase
        .from("user_roles")
        .select("role")
        .eq("user_id", userId)
        .maybeSingle();
      return { role: data?.role ?? null, failed: error !== null };
    });
  }),
};
