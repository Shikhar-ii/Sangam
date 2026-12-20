# Database
Flyway migration `V1__init.sql`. UUID keys, TIMESTAMPTZ (UTC), FK constraints, CHECK constraints (18+ DOB, plan status/visibility, budgets, group size), generated `geography` columns with GiST indexes on `plans`, `events`, `profiles`.
Integrity guards: `plan_participants` PK (plan,user), `join_requests` UNIQUE (plan,user), `connections` CHECK (user_a < user_b), pending connection-request uniqueness per user pair, message idempotency UNIQUE (conversation,sender,client_message_id), webhook replay table `webhook_events`.
Categories are rows in `activity_categories`, so new ones need no schema change. ER diagram: not yet written.
