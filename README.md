# sangam.
**Where people and experiences meet.** Real plans. Real people. Real life. *Less scrolling. More living.*

Sangam is an experience-first social app: the activity comes first, the connection second. It is **not** a dating app.

> **Status: early foundation, not the finished MVP.** See [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) for exactly what works, what was verified, and what is still missing.

## What exists today
- Spring Boot 3.3 / Java 21 backend: full Flyway schema (PostGIS), plans with server-side lifecycle + race-safe capacity, nearby search, explainable matching engine, OIDC resource-server security, prod guard against dev adapters.
- Expo / React Native / TypeScript (strict) app: design tokens (dark-first + light), reusable Button/Chip/EmptyState/Logo, PKCE sign-in, auth-gated tabs, Explore (live nearby plans), Plan creation form (zod + react-hook-form).
- Original brand: SVG mark, wordmarks, app/adaptive icons, splash (`mobile/assets/brand`).
- Docker Compose: PostGIS, Redis, MinIO, Keycloak (dev only). GitHub Actions CI.

## Run locally
```bash
cp .env.example .env          # fill the passwords
docker compose up -d
cd backend
mvn -N wrapper:wrapper        # generates mvnw (not included yet)
./mvnw spring-boot:run
# separate terminal
cd mobile && npm ci && npx expo start
```
Keycloak needs a realm `sangam` with a public client `sangam-mobile` (PKCE, redirect `sangam://auth`) — see ENVIRONMENTS.md. Android emulator reaches the host at `10.0.2.2`; set `EXPO_PUBLIC_API_URL` for physical devices.
