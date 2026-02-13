-- Borramos si existe para empezar limpio
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    id_cliente SERIAL PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    saldo_actual NUMERIC(15,2) NOT NULL
);

-- REINICIAMOS LA SECUENCIA PARA EMPEZAR EN 1001
ALTER SEQUENCE cliente_id_cliente_seq RESTART WITH 1001;

-- Insertamos datos de prueba con IDs altos automáticamente
INSERT INTO cliente (razon_social, saldo_actual) VALUES ('Bodega Don Pepe S.A.', 500.00);
INSERT INTO cliente (razon_social, saldo_actual) VALUES ('Libreria Rossi', 120.50);