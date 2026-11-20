-- Idempotente: ADD COLUMN IF NOT EXISTS + DEFAULT, luego NOT NULL.
-- Solo altera tablas ya existentes (esquema creado por Hibernate en local/demo).
DO $$
BEGIN
	IF EXISTS (
		SELECT 1 FROM information_schema.tables
		WHERE table_schema = current_schema() AND table_name = 'space_members'
	) THEN
		ALTER TABLE space_members
			ADD COLUMN IF NOT EXISTS status VARCHAR(20);

		ALTER TABLE space_members
			ALTER COLUMN status SET DEFAULT 'ACTIVE';

		UPDATE space_members
			SET status = 'ACTIVE'
			WHERE status IS NULL OR btrim(status) = '';

		ALTER TABLE space_members
			ALTER COLUMN status SET NOT NULL;
	END IF;

	IF EXISTS (
		SELECT 1 FROM information_schema.tables
		WHERE table_schema = current_schema() AND table_name = 'subscriptions'
	) THEN
		ALTER TABLE subscriptions
			ADD COLUMN IF NOT EXISTS space_id BIGINT;
		ALTER TABLE subscriptions
			ADD COLUMN IF NOT EXISTS payer_id BIGINT;

		IF NOT EXISTS (
			SELECT 1 FROM information_schema.table_constraints
			WHERE constraint_schema = current_schema()
				AND constraint_name = 'fk_subscriptions_payer'
		) THEN
			ALTER TABLE subscriptions
				ADD CONSTRAINT fk_subscriptions_payer
				FOREIGN KEY (payer_id) REFERENCES users (id);
		END IF;

		IF NOT EXISTS (
			SELECT 1 FROM information_schema.table_constraints
			WHERE constraint_schema = current_schema()
				AND constraint_name = 'fk_subscriptions_space'
		) THEN
			ALTER TABLE subscriptions
				ADD CONSTRAINT fk_subscriptions_space
				FOREIGN KEY (space_id) REFERENCES spaces (id);
		END IF;
	END IF;
END $$;
