-- Esquema completo para DB vacía (CREATE IF NOT EXISTS).
-- Compatible con installs que ya tienen tablas vía Hibernate + V1.

CREATE TABLE IF NOT EXISTS users (
	id BIGSERIAL PRIMARY KEY,
	email VARCHAR(120) NOT NULL UNIQUE,
	password_hash VARCHAR(255) NOT NULL,
	display_name VARCHAR(80) NOT NULL,
	created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
	id BIGSERIAL PRIMARY KEY,
	name VARCHAR(60) NOT NULL UNIQUE,
	color VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS preferences (
	id BIGSERIAL PRIMARY KEY,
	user_id BIGINT NOT NULL UNIQUE REFERENCES users (id),
	currency VARCHAR(3) NOT NULL,
	alert_days_before INT NOT NULL,
	monthly_budget NUMERIC(12, 2) NOT NULL,
	savings_goal NUMERIC(12, 2) NOT NULL,
	ai_consent BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS spaces (
	id BIGSERIAL PRIMARY KEY,
	name VARCHAR(80) NOT NULL,
	kind VARCHAR(40) NOT NULL,
	owner_id BIGINT NOT NULL REFERENCES users (id),
	created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS space_members (
	id BIGSERIAL PRIMARY KEY,
	space_id BIGINT NOT NULL REFERENCES spaces (id),
	user_id BIGINT NOT NULL REFERENCES users (id),
	role VARCHAR(20) NOT NULL,
	status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
	share_percent NUMERIC(5, 2) NOT NULL,
	UNIQUE (space_id, user_id)
);

CREATE TABLE IF NOT EXISTS payment_methods (
	id BIGSERIAL PRIMARY KEY,
	user_id BIGINT NOT NULL REFERENCES users (id),
	label VARCHAR(80) NOT NULL,
	brand VARCHAR(40) NOT NULL,
	last_four VARCHAR(4)
);

CREATE TABLE IF NOT EXISTS subscriptions (
	id BIGSERIAL PRIMARY KEY,
	user_id BIGINT NOT NULL REFERENCES users (id),
	space_id BIGINT REFERENCES spaces (id),
	payer_id BIGINT REFERENCES users (id),
	name VARCHAR(120) NOT NULL,
	price NUMERIC(12, 2) NOT NULL,
	billing_period VARCHAR(20) NOT NULL,
	next_billing_date DATE NOT NULL,
	category_id BIGINT REFERENCES categories (id),
	payment_method_id BIGINT REFERENCES payment_methods (id),
	status VARCHAR(30) NOT NULL,
	notes VARCHAR(500),
	pinned BOOLEAN NOT NULL DEFAULT FALSE,
	created_at TIMESTAMPTZ NOT NULL,
	updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS price_history (
	id BIGSERIAL PRIMARY KEY,
	subscription_id BIGINT NOT NULL REFERENCES subscriptions (id),
	price NUMERIC(12, 2) NOT NULL,
	recorded_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS charges (
	id BIGSERIAL PRIMARY KEY,
	subscription_id BIGINT NOT NULL REFERENCES subscriptions (id),
	charge_date DATE NOT NULL,
	amount NUMERIC(12, 2) NOT NULL,
	status VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS activity_events (
	id BIGSERIAL PRIMARY KEY,
	user_id BIGINT NOT NULL REFERENCES users (id),
	type VARCHAR(40) NOT NULL,
	message VARCHAR(500) NOT NULL,
	created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS ai_interactions (
	id BIGSERIAL PRIMARY KEY,
	user_id BIGINT NOT NULL REFERENCES users (id),
	kind VARCHAR(40) NOT NULL,
	prompt VARCHAR(2000) NOT NULL,
	response VARCHAR(4000) NOT NULL,
	created_at TIMESTAMPTZ NOT NULL
);

-- Preferencias antiguas sin columna de consentimiento IA
ALTER TABLE preferences ADD COLUMN IF NOT EXISTS ai_consent BOOLEAN;
UPDATE preferences SET ai_consent = FALSE WHERE ai_consent IS NULL;
ALTER TABLE preferences ALTER COLUMN ai_consent SET DEFAULT FALSE;
ALTER TABLE preferences ALTER COLUMN ai_consent SET NOT NULL;
