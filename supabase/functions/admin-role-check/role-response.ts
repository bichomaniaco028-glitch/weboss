type RoleLookup = (
  userId: string,
) => Promise<{ role: string | null; failed: boolean }>;

export async function createAdminRoleResponse(
  userId: string | undefined,
  lookupRole: RoleLookup,
): Promise<Response> {
  if (!userId) {
    return Response.json({ error: "unauthorized" }, { status: 401 });
  }

  const result = await lookupRole(userId);
  if (result.failed) {
    return Response.json({ error: "role_lookup_failed" }, { status: 500 });
  }

  return Response.json({ isAdmin: result.role === "admin" });
}
