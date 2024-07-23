ALTER TABLE users ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW();
ALTER TABLE users ADD COLUMN updated_at TIMESTAMP;

ALTER TABLE restaurants ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW();
ALTER TABLE restaurants ADD COLUMN updated_at TIMESTAMP;

ALTER TABLE orders ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW();
ALTER TABLE orders ADD COLUMN updated_at TIMESTAMP;

ALTER TABLE menu_items ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW();
ALTER TABLE menu_items ADD COLUMN updated_at TIMESTAMP;

-- reviews.created_at was nullable in V1 and lacked a default; tightening to match other tables
ALTER TABLE reviews ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE reviews ALTER COLUMN created_at SET DEFAULT NOW();
ALTER TABLE reviews ADD COLUMN updated_at TIMESTAMP;

-- optimistic locking for concurrent balance updates
ALTER TABLE users ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE users ADD CONSTRAINT chk_balance_non_negative CHECK (balance >= 0);
ALTER TABLE reviews ADD CONSTRAINT chk_rating CHECK (rating >= 1 AND rating <= 5);

-- align column lengths with entity constraints (were all VARCHAR(255) from auto-ddl)
ALTER TABLE users ALTER COLUMN email TYPE VARCHAR(100);
ALTER TABLE users ALTER COLUMN password TYPE VARCHAR(60);
ALTER TABLE users ALTER COLUMN first_name TYPE VARCHAR(50);
ALTER TABLE users ALTER COLUMN last_name TYPE VARCHAR(50);
ALTER TABLE users ALTER COLUMN phone TYPE VARCHAR(20);
ALTER TABLE users ALTER COLUMN role TYPE VARCHAR(20);
ALTER TABLE restaurants ALTER COLUMN name TYPE VARCHAR(100);
ALTER TABLE restaurants ALTER COLUMN description TYPE VARCHAR(500);
ALTER TABLE restaurants ALTER COLUMN phone_number TYPE VARCHAR(20);
ALTER TABLE restaurants ALTER COLUMN cuisine_type TYPE VARCHAR(20);
ALTER TABLE menu_items ALTER COLUMN name TYPE VARCHAR(100);
ALTER TABLE menu_items ALTER COLUMN description TYPE VARCHAR(500);
ALTER TABLE orders ALTER COLUMN status TYPE VARCHAR(20);
ALTER TABLE orders ALTER COLUMN delivery_address TYPE VARCHAR(500);
ALTER TABLE orders ALTER COLUMN order_time SET NOT NULL;