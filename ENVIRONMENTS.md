# Environments
Local: `docker compose up -d`, backend on :8080, Keycloak on :8081 (dev only), MinIO console :9001.
Keycloak setup (manual for now): create realm `sangam`; public client `sangam-mobile`, standard flow + PKCE S256, redirect URI `sangam://auth`; create a test user.
Env vars: see `.env.example`. Mobile uses `EXPO_PUBLIC_API_URL` / `EXPO_PUBLIC_OIDC_ISSUER` (public values only). Android emulator host = `10.0.2.2`; iOS simulator = `localhost`; physical device = your LAN IP.
Prod: profile `prod` disables Swagger and the app refuses to start if `SANGAM_MOCK_AUTH` or `SANGAM_MOCK_VERIFICATION` is true (the flags exist; no mock adapters are implemented yet). Staging/prod deployment: not documented.
