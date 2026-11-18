# TawsilFood Android apps

The Client and Delivery apps share Supabase email/password authentication and
profile access checks through the `:core:auth` module. Both apps use the same
brand theme (Material 3, Inter font). The Inter variable font is bundled in
`res/font/` under the SIL Open Font License 1.1.

## Local Supabase configuration

Add these properties to `apps/android/local.properties`:

```properties
supabase.url=https://your-project.supabase.co
supabase.anonKey=your-public-anon-key
# Optional override. Defaults to the Client app deep link
# tawsilfood://auth/confirm, which must be allowlisted in the Supabase Auth
# URL configuration (Redirect URLs).
# supabase.authRedirectUrl=tawsilfood://auth/confirm
```

`local.properties` is ignored by Git. Use only the public anon key; never put a
`service_role` key in an Android app. The apps read the signed-in user's
`public.users` profile and allow access only when its role matches the app and
its status is `ACTIVE`. Delivery accounts in `PENDING` or `SUSPENDED` status
receive an explicit access message.

## Build

From this directory, run `./gradlew :app:assembleDebug :app-delivery:assembleDebug`.
