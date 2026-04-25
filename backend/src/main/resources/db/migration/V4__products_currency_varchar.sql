-- Hibernate maps `@Column(length = 3) String currency` to VARCHAR(3); align the
-- existing CHAR(3) column so schema-validate passes on Postgres.
ALTER TABLE products ALTER COLUMN currency TYPE VARCHAR(3);
