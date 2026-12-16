# WeBoss role validation backend

This Supabase project slice provides server-side role lookup for authenticated users. It does not add a web panel or change the native app's YouTube sign-in flow.

## Setup

1. Create or select the WeBoss Supabase project and link this directory with the Supabase CLI.
2. Apply the migration with `npx supabase db push`.
3. Deploy `admin-role-check` with `npx supabase functions deploy admin-role-check`.
4. Configure the native client with the project's URL and publishable key.
5. Configure an approved Supabase Auth provider before adding an app login flow. Google OAuth credentials and redirect URLs belong in the provider configuration, not in the app source.

New and existing Auth users receive the `user` role. Promote an account to administrator only from the Supabase SQL editor using a trusted operator account, for example:

```sql
update public.user_roles
set role = 'admin', updated_at = now()
where user_id = '<verified-auth-user-uuid>';
```

The app cannot insert or update role rows. `admin-role-check` validates the supplied access token, then reads only that user's role through the caller-scoped client and RLS policy. Its `isAdmin` result is for UI state and diagnostics. Future privileged database operations still need their own RLS policy or server-side role check at the point of the operation.

The shared Kotlin module now has `WeBossAdminRoleClient` for calling this endpoint with a Supabase access token. Provide `WEBOSS_SUPABASE_URL` and `WEBOSS_SUPABASE_PUBLISHABLE_KEY` as Gradle properties, environment variables, or entries in `local.properties`. The publishable key is intended for client use; never put a Supabase secret/service-role key in the app. A caller must first obtain the access token from a Supabase Auth session. The app's existing YouTube login does not provide that session.

## Request

Call `GET /functions/v1/admin-role-check` with the user's Supabase access token in `Authorization: Bearer <access-token>` and the project's publishable key in `apikey`. A valid user receives `{ "isAdmin": true }` or `{ "isAdmin": false }`. Missing or invalid authentication receives `401`.

## Tests

The pgTAP suite checks default role assignment, row visibility for regular users and administrators, and rejection of self-promotion. Deno tests check the Edge Function response contract for administrator, regular, missing-user, and database-error cases. Kotlin tests check the endpoint URL, token and publishable-key headers, regular-user response, rejected sessions, and unconfigured state. Run the backend checks with `npx supabase db start`, `npx supabase test db`, and `npx deno test supabase/functions/admin-role-check`. GitHub Actions runs the backend tests when these Supabase files change. The repository's existing Kotlin CI covers shared-module changes.

An isolated local Supabase stack also verified the full HTTP path. A new Auth account returned `isAdmin: false`, the same account returned `isAdmin: true` after its role was promoted directly in the disposable database, and a request without a bearer token returned `401`. The temporary stack was destroyed after the check.

## Not yet verified

The migration and pgTAP suite have passed against local Postgres. The Edge Function passes `deno check`, `deno lint`, `deno fmt --check`, four unit tests, and the isolated local HTTP checks above. The Kotlin client has not yet passed its Gradle test because the desktop compile is blocked by missing generated Listen Together protobuf classes in the existing project source. The shared local Supabase container currently runs only Postgres. No hosted Supabase project is configured in this workspace, so remote migration, deployment, OAuth-provider setup, and authenticated staging requests remain unverified. The repository connection is read-only, so this branch has not been pushed. Do not treat the feature as deployed until the function is deployed and authorized/unauthorized requests have been checked in staging.
