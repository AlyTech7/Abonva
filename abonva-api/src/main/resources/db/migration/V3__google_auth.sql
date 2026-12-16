-- Google Sign-In: password opcional + proveedor de autenticación
ALTER TABLE users ADD COLUMN IF NOT EXISTS auth_provider VARCHAR(32) NOT NULL DEFAULT 'PASSWORD';

ALTER TABLE users ALTER COLUMN password_hash DROP NOT NULL;
