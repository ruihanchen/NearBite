-- optimistic lock for concurrent status updates (matches User entity pattern)
ALTER TABLE orders ADD COLUMN version BIGINT NOT NULL DEFAULT 0;