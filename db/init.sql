-- Drop table if it exists to ensure a clean slate
DROP TABLE IF EXISTS products;

-- Create the products table
CREATE TABLE products (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0),
    version BIGINT NOT NULL DEFAULT 0
);

-- Seed initial data
INSERT INTO products (id, name, stock, version) VALUES (1, 'High-Performance Laptop', 20, 0);