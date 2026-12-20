# Implementation status (source of truth)
Last updated: 2026-12-20

## Verified in the build environment
| Check | Result |
|---|---|
| Mobile `npx tsc --noEmit` (strict) | passes, 0 errors |
| Mobile `npx jest` | 2 suites, 12 tests pass (plan schema validation, WCAG contrast of both palettes, Button behaviour) |
| Backend pure logic (MatchingEngine, PlanStatus) | compiled with javac 21 and exercised by a throwaway script: identical profiles = 100, empty = 50, disjoint = 0, state transitions as designed |

A real finding from testing: white on Electric Violet #8B5CF6 is 4.23:1 (fails AA), so primary buttons use Deep Royal Purple #6D28D9 (`buttonFill`).

## NOT verified (could not be run here)
- Backend Maven build, Spring context startup, Flyway migration against PostGIS, JUnit tests, Testcontainers test (`PlanConcurrencyIT`): Maven Central was unreachable and there is no Docker. The Spring code is written but has never been compiled or run. Expect small fixes on first build.
- Docker Compose stack, Keycloak realm, CI workflow, Expo on emulator/device, iOS/Android builds, screenshots.

## Implemented (code present)
Schema (all entities listed in the spec); plans: create draft, publish, cancel, join request (auto-seat if no approval), approve/decline, leave, nearby (PostGIS, block-aware); matching engine + tests; security config; error model; dev-adapter prod guard; brand assets; mobile shell, theme, auth (PKCE), Explore, Plan form.

## Not implemented yet
Profiles/onboarding API and screens (steps 3-8), location geocoding/ZIP lookup, interests API, verification provider + signed webhooks, events/Ticketmaster adapter, Travel Mode, saved experiences API, match recommendation endpoint and Match UI, connections, WebSocket messaging, notifications/push, blocking/reporting/moderation endpoints and admin UI, account deletion, rate limiting (Redis), file uploads/S3, refresh-token handling on mobile, dark/light screenshots, Maestro E2E, `mvnw`, seed data, 17 of 25 docs (WORKFLOW, WIREFRAMING, DESIGN, UI/UX_WORKFLOW, ANDROID, IOS, API, DEPLOYMENT, CONTRIBUTING, PORTFOLIO, PRD, …).
Mobile Match, Chat and Profile tabs are honest placeholders (Profile has working logout). Welcome uses a gradient, not photography.

## Next steps
1. `mvn -N wrapper:wrapper`, run `./mvnw verify` with Docker, fix compile/migration issues.
2. Keycloak realm export in `infrastructure/`, then profile + onboarding API/screens.
3. Block/report endpoints, then messaging, then events/Travel Mode.
