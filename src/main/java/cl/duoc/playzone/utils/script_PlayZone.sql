CREATE DATABASE playzone;

USE playzone;

CREATE TABLE clientes (
    rut VARCHAR(15) PRIMARY KEY,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(15) NOT NULL
);

CREATE TABLE consolas (
    codigo VARCHAR(10) PRIMARY KEY,
    tipo_consola ENUM('SOBREMESA', 'PORTATIL') NOT NULL,
    marca ENUM('SONY', 'MICROSOFT', 'NINTENDO') NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    anio_lanzamiento INT NOT NULL,
    precio_base INT NOT NULL,
    fecha_ingreso DATE NOT NULL,
    estado ENUM('DISPONIBLE', 'RESERVADA', 'ENTREGADA') NOT NULL DEFAULT 'DISPONIBLE',
    rut_cliente VARCHAR(15) NOT NULL,
    almacenamiento_gb INT NULL,
    controles_incluidos INT NULL,
    tamano_pantalla DECIMAL(3,1) NULL,
    tipo_pantalla ENUM('LCD', 'OLED') NULL,
    certificado_revision BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_consolas_cliente
        FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

INSERT INTO clientes (rut, nombre_completo, telefono) VALUES
('18456789-K', 'Camila Rojas Soto', '987654321'),
('19234567-2', 'Matias Fuentes Diaz', '976543210');

INSERT INTO consolas (
    codigo, tipo_consola, marca, modelo, anio_lanzamiento,
    precio_base, fecha_ingreso, estado, rut_cliente,
    almacenamiento_gb, controles_incluidos, tamano_pantalla, tipo_pantalla, certificado_revision
) VALUES
('PSF-001', 'SOBREMESA', 'SONY', 'PlayStation 5 Slim', 2023, 520000, '2026-11-10', 'DISPONIBLE', '18456789-K',
 1000, 2, NULL, NULL, TRUE),

('NSW-002', 'PORTATIL', 'NINTENDO', 'Switch OLED', 2021, 340000, '2026-11-15', 'RESERVADA', '18456789-K',
 NULL, NULL, 7.0, 'OLED', FALSE),

('XBS-003', 'SOBREMESA', 'MICROSOFT', 'Xbox Series X', 2020, 490000, '2026-12-01', 'DISPONIBLE', '18456789-K',
 1000, 1, NULL, NULL, FALSE),

('NSW-004', 'PORTATIL', 'NINTENDO', 'Switch Lite', 2019, 190000, '2026-12-05', 'ENTREGADA', '19234567-2',
 NULL, NULL, 5.5, 'LCD', TRUE);