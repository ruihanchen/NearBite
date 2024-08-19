-- prevent duplicate orders from network retries or double-submits
ALTER TABLE orders ADD COLUMN idempotency_key VARCHAR(36);
ALTER TABLE orders ADD CONSTRAINT uq_orders_idempotency_key UNIQUE(idempotency_key);