CREATE DATABASE IF NOT EXISTS lablibre CHARACTER SET utf8mb4;
USE lablibre;

CREATE TABLE IF NOT EXISTS prestamo (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    tipo                  VARCHAR(10)  NOT NULL,
    codigo_material       VARCHAR(20)  NOT NULL,
    nombre_material       VARCHAR(100) NOT NULL,
    documento_usuario     VARCHAR(20)  NOT NULL,
    fecha_prestamo        DATE         NOT NULL,
    fecha_limite          DATE         NOT NULL,
    fecha_devolucion      DATE         NULL,
    valor_comercial       DOUBLE       NULL,
    componentes           INT          NULL,
    componentes_faltantes INT          NULL,
    politica              VARCHAR(30)  NULL,
    seguro                DOUBLE       NOT NULL DEFAULT 0,
    multa_base            DOUBLE       NOT NULL DEFAULT 0,
    multa_final           DOUBLE       NULL,
    CONSTRAINT chk_tipo CHECK (tipo IN ('LIBRO', 'PORTATIL', 'KIT')),
    INDEX idx_material_devolucion (codigo_material, fecha_devolucion)
);

USE lablibre;

INSERT INTO prestamo (
    tipo, codigo_material, nombre_material, documento_usuario,
    fecha_prestamo, fecha_limite, fecha_devolucion,
    valor_comercial, componentes, componentes_faltantes,
    politica, seguro, multa_base, multa_final
) VALUES
-- 5 LIBROS (máx. 15 días, sin seguro, $1.000/día retraso)
('LIBRO', 'LIB-01', 'Clean Code', '1012345678',
 '2026-11-01', '2026-11-15', '2026-11-19',
 NULL, NULL, NULL,
 'Normal', 0, 4000, 4000),

('LIBRO', 'LIB-02', 'Estructuras de Datos en Java', '1023456789',
 '2026-11-05', '2026-11-15', '2026-11-14',
 NULL, NULL, NULL,
 'Normal', 0, 0, 0),

('LIBRO', 'LIB-03', 'Fundamentos de Redes', '1034567890',
 '2026-11-02', '2026-11-17', '2026-11-20',
 NULL, NULL, NULL,
 'Docente', 0, 3000, 1500),

('LIBRO', 'LIB-04', 'Sistemas Operativos Modernos', '1045678901',
 '2026-11-10', '2026-11-25', NULL,
 NULL, NULL, NULL,
 'Normal', 0, 0, NULL),

('LIBRO', 'LIB-05', 'Arquitectura de Computadores', '1056789012',
 '2026-11-01', '2026-11-16', '2026-11-16',
 NULL, NULL, NULL,
 'Semana de exámenes', 0, 0, 0),

-- 5 PORTÁTILES (máx. 3 días, valor > 0, seguro 2%, $10.000/día retraso) 
('PORTATIL', 'POR-07', 'Dell Latitude 5430', '1012345678',
 '2026-11-10', '2026-11-13', '2026-11-16',
 3200000, NULL, NULL,
 'Docente', 64000, 30000, 15000),

('PORTATIL', 'POR-08', 'HP ProBook 450', '1023456789',
 '2026-11-04', '2026-11-07', '2026-11-07',
 2500000, NULL, NULL,
 'Normal', 50000, 0, 0),

('PORTATIL', 'POR-09', 'Lenovo ThinkPad T14', '1034567890',
 '2026-11-20', '2026-11-23', NULL,
 2800000, NULL, NULL,
 'Normal', 56000, 0, NULL),

('PORTATIL', 'POR-10', 'Asus ExpertBook B1', '1045678901',
 '2026-11-01', '2026-11-04', '2026-11-16',
 4000000, NULL, NULL,
 'Semana de exámenes', 80000, 120000, 100000),

('PORTATIL', 'POR-11', 'Acer TravelMate P4', '1056789012',
 '2026-11-24', '2026-11-27', NULL,
 3000000, NULL, NULL,
 'Docente', 60000, 0, NULL),

-- 5 KITS (máx. 7 días, comp. 1..50, seguro $2.000, $3.000/día + $5.000/faltante)
('KIT', 'KIT-03', 'Kit Arduino Avanzado', '1012345678',
 '2026-11-02', '2026-11-09', '2026-11-20',
 NULL, 20, 3,
 'Semana de exámenes', 2000, 48000, 96000),

('KIT', 'KIT-04', 'Kit Electrónica Básica', '1023456789',
 '2026-11-06', '2026-11-13', '2026-11-12',
 NULL, 12, 0,
 'Normal', 2000, 0, 0),

('KIT', 'KIT-05', 'Kit Sensores IoT', '1034567890',
 '2026-11-15', '2026-11-22', NULL,
 NULL, 15, 0,
 'Normal', 2000, 0, NULL),

('KIT', 'KIT-06', 'Kit Robótica y Servos', '1045678901',
 '2026-11-08', '2026-11-15', '2026-11-17',
 NULL, 25, 1,
 'Docente', 2000, 11000, 5500),

('KIT', 'KIT-07', 'Kit Osciloscopio y Sondas', '1056789012',
 '2026-11-23', '2026-11-30', NULL,
 NULL, 8, 0,
 'Semana de exámenes', 2000, 0, NULL);