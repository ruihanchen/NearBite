-- V1 used NUMERIC(38,2) from hibernate auto-ddl default, entity says precision=10
ALTER TABLE orders ALTER COLUMN total_amount TYPE NUMERIC(10, 2);