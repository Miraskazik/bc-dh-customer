CREATE TABLE customers (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(255) NOT NULL,
    phone      VARCHAR(32)  NOT NULL,
    notes      TEXT,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ
);

-- vyhledávání dle jména/telefonu (case-insensitive contains)
CREATE INDEX idx_customers_name  ON customers (lower(name));
CREATE INDEX idx_customers_phone ON customers (lower(phone));
-- běžné dotazy filtrují soft-deleted (deleted_at IS NULL)
CREATE INDEX idx_customers_active ON customers (deleted_at);
