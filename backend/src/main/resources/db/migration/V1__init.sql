CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  external_subject TEXT NOT NULL UNIQUE,
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  role TEXT NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','MODERATOR','ADMIN')),
  status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','SUSPENDED','DELETED')),
  date_of_birth DATE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT adult CHECK (date_of_birth IS NULL OR date_of_birth <= (CURRENT_DATE - INTERVAL '18 years'))
);
CREATE TABLE profiles (
  user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  display_name TEXT NOT NULL, pronouns TEXT, bio TEXT, languages TEXT[] NOT NULL DEFAULT '{}',
  photo_key TEXT, city TEXT, country_code CHAR(2),
  home_lat DOUBLE PRECISION, home_lng DOUBLE PRECISION,
  discovery_geo geography(Point,4326) GENERATED ALWAYS AS (
    CASE WHEN home_lat IS NULL OR home_lng IS NULL THEN NULL
    ELSE ST_SetSRID(ST_MakePoint(home_lng, home_lat),4326)::geography END) STORED,
  discovery_radius_km INT NOT NULL DEFAULT 25 CHECK (discovery_radius_km BETWEEN 1 AND 500),
  show_age BOOLEAN NOT NULL DEFAULT FALSE,
  discoverable BOOLEAN NOT NULL DEFAULT TRUE,
  onboarding_step INT NOT NULL DEFAULT 0,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE user_preferences (
  user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  budget_min INT, budget_max INT, currency CHAR(3) DEFAULT 'USD',
  group_size_min INT, group_size_max INT,
  push_enabled BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE activity_categories (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), slug TEXT NOT NULL UNIQUE, label TEXT NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE interests (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), category_id UUID REFERENCES activity_categories(id), slug TEXT NOT NULL UNIQUE, label TEXT NOT NULL
);
CREATE TABLE user_interests (
  user_id UUID REFERENCES users(id) ON DELETE CASCADE, interest_id UUID REFERENCES interests(id), PRIMARY KEY (user_id, interest_id)
);
CREATE TABLE availability_windows (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  day_of_week SMALLINT NOT NULL CHECK (day_of_week BETWEEN 1 AND 7), start_time TIME NOT NULL, end_time TIME NOT NULL,
  CHECK (end_time > start_time)
);
CREATE TABLE verification_records (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  kind TEXT NOT NULL CHECK (kind IN ('EMAIL','PHONE','IDENTITY')),
  status TEXT NOT NULL CHECK (status IN ('PENDING','VERIFIED','FAILED','EXPIRED')),
  provider TEXT, provider_ref TEXT, verified_at TIMESTAMPTZ,
  UNIQUE (user_id, kind)
);
CREATE TABLE webhook_events (
  provider TEXT NOT NULL, event_id TEXT NOT NULL, received_at TIMESTAMPTZ NOT NULL DEFAULT now(), PRIMARY KEY (provider, event_id)
);

CREATE TABLE events (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), provider TEXT NOT NULL, provider_event_id TEXT NOT NULL,
  name TEXT NOT NULL, description TEXT, image_url TEXT, venue TEXT, city TEXT, country_code CHAR(2),
  lat DOUBLE PRECISION, lng DOUBLE PRECISION,
  geo geography(Point,4326) GENERATED ALWAYS AS (
    CASE WHEN lat IS NULL OR lng IS NULL THEN NULL ELSE ST_SetSRID(ST_MakePoint(lng,lat),4326)::geography END) STORED,
  starts_at TIMESTAMPTZ NOT NULL, time_zone TEXT, price_min NUMERIC(10,2), price_max NUMERIC(10,2), currency CHAR(3),
  official_url TEXT, is_demo BOOLEAN NOT NULL DEFAULT FALSE, synced_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (provider, provider_event_id)
);
CREATE INDEX events_geo_idx ON events USING GIST (geo);
CREATE INDEX events_starts_idx ON events (starts_at);

CREATE TABLE plans (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organizer_id UUID NOT NULL REFERENCES users(id),
  event_id UUID REFERENCES events(id),
  title TEXT NOT NULL CHECK (char_length(title) BETWEEN 3 AND 120),
  description TEXT, category_slug TEXT NOT NULL, destination TEXT NOT NULL,
  approx_lat DOUBLE PRECISION NOT NULL, approx_lng DOUBLE PRECISION NOT NULL,
  geo geography(Point,4326) GENERATED ALWAYS AS (ST_SetSRID(ST_MakePoint(approx_lng, approx_lat),4326)::geography) STORED,
  starts_at TIMESTAMPTZ NOT NULL, ends_at TIMESTAMPTZ, time_zone TEXT NOT NULL,
  budget_min INT, budget_max INT, currency CHAR(3) NOT NULL DEFAULT 'USD',
  max_group_size INT NOT NULL CHECK (max_group_size BETWEEN 2 AND 50),
  status TEXT NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','FULL','IN_PROGRESS','COMPLETED','CANCELLED','EXPIRED')),
  visibility TEXT NOT NULL DEFAULT 'PUBLIC' CHECK (visibility IN ('PUBLIC','VERIFIED_ONLY','PRIVATE')),
  requires_approval BOOLEAN NOT NULL DEFAULT TRUE,
  cover_key TEXT, version BIGINT NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (ends_at IS NULL OR ends_at > starts_at),
  CHECK (budget_max IS NULL OR budget_min IS NULL OR budget_max >= budget_min)
);
CREATE INDEX plans_geo_idx ON plans USING GIST (geo);
CREATE INDEX plans_status_start_idx ON plans (status, starts_at);
CREATE TABLE plan_participants (
  plan_id UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE, user_id UUID NOT NULL REFERENCES users(id),
  role TEXT NOT NULL DEFAULT 'MEMBER' CHECK (role IN ('ORGANIZER','MEMBER')), joined_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (plan_id, user_id)
);
CREATE TABLE join_requests (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), plan_id UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES users(id), message TEXT,
  status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','DECLINED','WITHDRAWN')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), decided_at TIMESTAMPTZ,
  UNIQUE (plan_id, user_id)
);
CREATE TABLE saved_experiences (
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, plan_id UUID REFERENCES plans(id) ON DELETE CASCADE,
  event_id UUID REFERENCES events(id) ON DELETE CASCADE, saved_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK ((plan_id IS NULL) <> (event_id IS NULL))
);
CREATE UNIQUE INDEX saved_plan_uq ON saved_experiences (user_id, plan_id) WHERE plan_id IS NOT NULL;
CREATE UNIQUE INDEX saved_event_uq ON saved_experiences (user_id, event_id) WHERE event_id IS NOT NULL;

CREATE TABLE match_recommendations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  candidate_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, plan_id UUID REFERENCES plans(id) ON DELETE CASCADE,
  score SMALLINT NOT NULL CHECK (score BETWEEN 0 AND 100), reasons JSONB NOT NULL DEFAULT '[]',
  dismissed BOOLEAN NOT NULL DEFAULT FALSE, computed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE connection_requests (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), from_user UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  to_user UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, plan_id UUID REFERENCES plans(id) ON DELETE SET NULL,
  status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','ACCEPTED','DECLINED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), CHECK (from_user <> to_user)
);
CREATE UNIQUE INDEX conn_req_pending_uq ON connection_requests (LEAST(from_user,to_user), GREATEST(from_user,to_user)) WHERE status='PENDING';
CREATE TABLE connections (
  user_a UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, user_b UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), PRIMARY KEY (user_a, user_b), CHECK (user_a < user_b)
);

CREATE TABLE conversations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), kind TEXT NOT NULL CHECK (kind IN ('DIRECT','PLAN')),
  plan_id UUID REFERENCES plans(id) ON DELETE CASCADE, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE conversation_members (
  conversation_id UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE, user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  last_read_at TIMESTAMPTZ, PRIMARY KEY (conversation_id, user_id)
);
CREATE TABLE messages (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), conversation_id UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
  sender_id UUID NOT NULL REFERENCES users(id), client_message_id UUID NOT NULL, body TEXT NOT NULL CHECK (char_length(body) <= 4000),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE (conversation_id, sender_id, client_message_id)
);
CREATE INDEX messages_conv_idx ON messages (conversation_id, created_at DESC);
CREATE TABLE notifications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  kind TEXT NOT NULL, payload JSONB NOT NULL DEFAULT '{}', read_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX notifications_user_idx ON notifications (user_id, created_at DESC);
CREATE TABLE device_tokens (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token TEXT NOT NULL UNIQUE, platform TEXT NOT NULL CHECK (platform IN ('ios','android')), created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE blocks (
  blocker_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, blocked_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), PRIMARY KEY (blocker_id, blocked_id), CHECK (blocker_id <> blocked_id)
);
CREATE TABLE reports (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), reporter_id UUID NOT NULL REFERENCES users(id),
  target_type TEXT NOT NULL CHECK (target_type IN ('USER','PLAN','MESSAGE')), target_id UUID NOT NULL,
  reason TEXT NOT NULL, details TEXT, status TEXT NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','REVIEWING','ACTIONED','DISMISSED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE moderation_actions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), report_id UUID REFERENCES reports(id), moderator_id UUID NOT NULL REFERENCES users(id),
  action TEXT NOT NULL CHECK (action IN ('DISMISS','WARN','REMOVE_PLAN','SUSPEND_USER','RESTRICT_USER')), note TEXT, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY, actor_id UUID, action TEXT NOT NULL, target_type TEXT, target_id TEXT, metadata JSONB, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO activity_categories (slug,label) VALUES
 ('travel','Travel'),('road-trips','Road trips'),('adventure','Adventure'),('hiking','Hiking'),('camping','Camping'),
 ('food','Food and dining'),('music','Music'),('concerts','Concerts'),('sports','Sports'),('fitness','Fitness'),
 ('photography','Photography'),('gaming','Gaming'),('technology','Technology'),('networking','Networking'),('education','Education'),
 ('art-culture','Art and culture'),('volunteering','Volunteering'),('nightlife','Nightlife'),('hangouts','Casual hangouts'),
 ('wellness','Wellness'),('museums','Museums'),('festivals','Festivals'),('shopping','Shopping'),('local-exploration','Local exploration'),
 ('outdoors','Outdoor activities'),('entertainment','Entertainment'),('community','Community activities');
