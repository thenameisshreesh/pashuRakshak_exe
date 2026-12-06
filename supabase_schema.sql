-- Optional: Hibernate ddl-auto=update creates these automatically.
CREATE TABLE IF NOT EXISTS goshalas (
  id BIGSERIAL PRIMARY KEY,
  code VARCHAR(16) UNIQUE NOT NULL,
  name VARCHAR(200) NOT NULL,
  image_url VARCHAR(600),
  declared_cow_count INT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS cows (
  id BIGSERIAL PRIMARY KEY,
  goshala_id BIGINT NOT NULL REFERENCES goshalas(id),
  tag_id VARCHAR(64) UNIQUE NOT NULL,
  name VARCHAR(120) NOT NULL,
  breed VARCHAR(80),
  age_years INT,
  gender VARCHAR(16),
  cow_condition VARCHAR(32),
  notes VARCHAR(500),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS verification_sessions (
  id BIGSERIAL PRIMARY KEY,
  goshala_id BIGINT NOT NULL REFERENCES goshalas(id),
  total_scans INT NOT NULL DEFAULT 0,
  valid_count INT NOT NULL DEFAULT 0,
  invalid_count INT NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS verification_logs (
  id BIGSERIAL PRIMARY KEY,
  session_id BIGINT NOT NULL REFERENCES verification_sessions(id),
  tag_id VARCHAR(64) NOT NULL,
  status VARCHAR(16) NOT NULL,
  owner_goshala_code VARCHAR(16),
  scanned_at TIMESTAMPTZ NOT NULL
);
