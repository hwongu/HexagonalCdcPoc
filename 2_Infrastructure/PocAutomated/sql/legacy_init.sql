DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    id SERIAL PRIMARY KEY,
    business_name VARCHAR(150) NOT NULL,
    email VARCHAR(100),
    total_balance NUMERIC(15,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insertamos datos históricos (IDs 1 y 2)
INSERT INTO customers (id, business_name, email, total_balance) 
VALUES (1, 'Tech Solutions Ltd.', 'contact@techsolutions.com', 50000.00);

INSERT INTO customers (id, business_name, email, total_balance) 
VALUES (2, 'Old System Data Corp', 'old@legacy.com', 1500.00);

-- Ajustamos la secuencia para que el Legacy no choque consigo mismo si alguien inserta algo ahí
SELECT setval('customers_id_seq', (SELECT MAX(id) FROM customers));