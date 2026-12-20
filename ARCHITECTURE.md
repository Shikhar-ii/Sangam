# Architecture
Modular monolith (`com.sangam.*`): one Spring Boot deployable, packages per domain. Currently present: `plans`, `matching`, `users`, `common`, `config`. Other modules from the spec are not yet created.

```mermaid
flowchart LR
  M[Expo app] -- OIDC code+PKCE --> K[Keycloak / managed OIDC]
  M -- Bearer JWT /api/v1 --> API[Spring Boot]
  API --> PG[(PostgreSQL + PostGIS)]
  API -.planned.-> R[(Redis)]
  API -.planned.-> S3[(MinIO / S3)]
```
Decisions: JWTs validated as a resource server (no custom crypto); local users keyed by OIDC `sub`; plan capacity enforced by row lock (`SELECT ... FOR UPDATE`) plus unique constraints; public plan views round coordinates to ~1 km; non-owners get 404 (not 403) on owner-only plan actions; blocks hide plans in discovery and prevent join requests.
