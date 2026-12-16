import { createAdminRoleResponse } from "./role-response.ts";

Deno.test("returns administrator status for an administrator account", async () => {
  let lookedUpUser = "";
  const response = await createAdminRoleResponse(
    "user-1",
    (userId) =>
      Promise.resolve().then(() => {
        lookedUpUser = userId;
        return { role: "admin", failed: false };
      }),
  );

  const body = await response.json();
  if (
    response.status !== 200 || body.isAdmin !== true ||
    lookedUpUser !== "user-1"
  ) {
    throw new Error("Expected admin status for the authenticated user");
  }
});

Deno.test("returns false for a regular account", async () => {
  const response = await createAdminRoleResponse(
    "user-2",
    () =>
      Promise.resolve({
        role: "user",
        failed: false,
      }),
  );

  const body = await response.json();
  if (response.status !== 200 || body.isAdmin !== false) {
    throw new Error("Expected a regular account to have no admin privileges");
  }
});

Deno.test("denies requests without a verified user identity", async () => {
  let queried = false;
  const response = await createAdminRoleResponse(
    undefined,
    () =>
      Promise.resolve().then(() => {
        queried = true;
        return { role: "admin", failed: false };
      }),
  );

  if (response.status !== 401 || queried) {
    throw new Error(
      "Expected missing identity to be rejected before role lookup",
    );
  }
});

Deno.test("returns an error when the role cannot be read", async () => {
  const response = await createAdminRoleResponse(
    "user-3",
    () =>
      Promise.resolve({
        role: null,
        failed: true,
      }),
  );

  if (response.status !== 500) {
    throw new Error(
      "Expected role lookup failures to return an internal error",
    );
  }
});
