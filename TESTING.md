# Testing
Mobile: `cd mobile && npm test` (Jest + RNTL), `npm run typecheck`.
Backend: `cd backend && ./mvnw test` runs `MatchingEngineTest`, `PlanStatusTest`; `./mvnw verify` additionally needs Docker for `PlanConcurrencyIT` (12 concurrent joins into a 3-seat plan must yield exactly 3 participants). Backend tests were written but **not executed** in the authoring environment. Maestro E2E flows: not written.
