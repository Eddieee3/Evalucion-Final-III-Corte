-- =====================================================================
-- Práctica integradora: Gestión de órdenes de servicio técnico
-- Base de datos: bdservicio_tecnico   Schema: servicios
--
-- Ejecución con psql:
--   psql -U postgres -f sql/bdservicio_tecnico.sql
-- (En pgAdmin: crear la BD manualmente y ejecutar desde la sección 2.)
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Base de datos
-- ---------------------------------------------------------------------
DROP DATABASE IF EXISTS bdservicio_tecnico;
CREATE DATABASE bdservicio_tecnico ENCODING 'UTF8';
\connect bdservicio_tecnico

-- ---------------------------------------------------------------------
-- 2. Schema y tablas
-- ---------------------------------------------------------------------
CREATE SCHEMA IF NOT EXISTS servicios;

CREATE TABLE servicios.clientes (
    id_cliente INTEGER GENERATED ALWAYS AS IDENTITY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20)  NOT NULL,
    correo     VARCHAR(120) NOT NULL,
    CONSTRAINT pk_clientes        PRIMARY KEY (id_cliente),
    CONSTRAINT uq_clientes_correo UNIQUE (correo)
);

CREATE TABLE servicios.ordenes_servicio (
    id_orden      INTEGER GENERATED ALWAYS AS IDENTITY,
    id_cliente    INTEGER       NOT NULL,
    fecha_orden   DATE          NOT NULL DEFAULT CURRENT_DATE,
    tipo_servicio VARCHAR(100)  NOT NULL,
    costo         NUMERIC(10,2) NOT NULL,
    estado        VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_ordenes_servicio PRIMARY KEY (id_orden),
    CONSTRAINT fk_ordenes_cliente  FOREIGN KEY (id_cliente)
        REFERENCES servicios.clientes (id_cliente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_ordenes_costo  CHECK (costo >= 0),
    CONSTRAINT ck_ordenes_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))
);

CREATE INDEX ix_ordenes_id_cliente ON servicios.ordenes_servicio (id_cliente);

-- ---------------------------------------------------------------------
-- 3. Datos de prueba (6 clientes, 16 órdenes)
-- ---------------------------------------------------------------------
INSERT INTO servicios.clientes (nombre, telefono, correo) VALUES
    ('María José López',     '8812-4567', 'maria.lopez@correo.com'),     -- 1: 5 órdenes
    ('Carlos Andrés Ruiz',   '8723-1190', 'carlos.ruiz@correo.com'),     -- 2: 4 órdenes
    ('Ana Lucía Martínez',   '8456-7788', 'ana.martinez@correo.com'),    -- 3: 3 órdenes
    ('Jorge Luis Pérez',     '8390-2211', 'jorge.perez@correo.com'),     -- 4: 2 órdenes
    ('Sofía Valeria Gómez',  '8645-9032', 'sofia.gomez@correo.com'),     -- 5: 2 órdenes
    ('Roberto Carlos Díaz',  '8577-6643', 'roberto.diaz@correo.com');    -- 6: SIN órdenes

INSERT INTO servicios.ordenes_servicio (id_cliente, fecha_orden, tipo_servicio, costo, estado) VALUES
    (1, '2026-09-02', 'Diagnóstico de laptop',                  15.00, 'Finalizada'),
    (1, '2026-09-10', 'Cambio de pantalla de laptop',          120.00, 'Finalizada'),
    (1, '2026-10-05', 'Mantenimiento preventivo de PC',         35.00, 'Finalizada'),
    (1, '2026-11-12', 'Instalación de sistema operativo',       40.00, 'En proceso'),
    (1, '2026-11-28', 'Recuperación de datos',                  85.50, 'Pendiente'),
    (2, '2026-09-15', 'Reparación de fuente de poder',          55.00, 'Finalizada'),
    (2, '2026-10-01', 'Ampliación de memoria RAM',              48.75, 'Finalizada'),
    (2, '2026-11-03', 'Limpieza interna y cambio de pasta',     25.00, 'En proceso'),
    (2, '2026-11-25', 'Diagnóstico de impresora',               12.00, 'Pendiente'),
    (3, '2026-09-20', 'Reemplazo de disco duro por SSD',        95.00, 'Finalizada'),
    (3, '2026-10-18', 'Eliminación de virus y malware',         30.00, 'Finalizada'),
    (3, '2026-11-20', 'Configuración de red doméstica',         45.00, 'En proceso'),
    (4, '2026-10-08', 'Reparación de teclado de laptop',        38.90, 'Finalizada'),
    (4, '2026-11-30', 'Mantenimiento de servidor',             150.00, 'Pendiente'),
    (5, '2026-10-22', 'Diagnóstico de tarjeta madre',           20.00, 'Finalizada'),
    (5, '2026-12-01', 'Cambio de batería de laptop',            65.00, 'Pendiente');

-- ---------------------------------------------------------------------
-- 4. Verificación de integridad y restricciones
--    Cada bloque intenta una operación inválida y confirma que la
--    restricción la rechaza. Si alguna NO falla, se lanza un error.
-- ---------------------------------------------------------------------
DO $$
BEGIN
    BEGIN
        INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
        VALUES (999, 'Prueba FK', 10, 'Pendiente');
        RAISE EXCEPTION 'FALLO: se aceptó una orden con cliente inexistente';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK  FK: orden con cliente inexistente rechazada';
    END;

    BEGIN
        INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
        VALUES (1, 'Prueba costo', -5, 'Pendiente');
        RAISE EXCEPTION 'FALLO: se aceptó un costo negativo';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'OK  CHECK costo >= 0';
    END;

    BEGIN
        INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
        VALUES (1, 'Prueba estado', 10, 'Cancelada');
        RAISE EXCEPTION 'FALLO: se aceptó un estado inválido';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'OK  CHECK estado';
    END;

    BEGIN
        INSERT INTO servicios.clientes (nombre, telefono, correo)
        VALUES ('Duplicado', '0000-0000', 'maria.lopez@correo.com');
        RAISE EXCEPTION 'FALLO: se aceptó un correo duplicado';
    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE 'OK  UNIQUE correo';
    END;

    BEGIN
        DELETE FROM servicios.clientes WHERE id_cliente = 1;
        RAISE EXCEPTION 'FALLO: se eliminó un cliente con órdenes';
    EXCEPTION WHEN restrict_violation OR foreign_key_violation THEN
        RAISE NOTICE 'OK  FK: no se puede eliminar un cliente con órdenes';
    END;
END $$;

-- La orden sin fecha debe tomar CURRENT_DATE. La inserción de prueba se
-- revierte dentro de un sub-bloque, así el script funciona igual en psql y
-- en el Query Tool de pgAdmin (que ejecuta todo en una sola transacción).
DO $$
DECLARE
    v_fecha DATE;
BEGIN
    BEGIN
        INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
        VALUES (6, 'Prueba DEFAULT fecha', 0, 'Pendiente')
        RETURNING fecha_orden INTO v_fecha;
        RAISE EXCEPTION 'revertir prueba';
    EXCEPTION WHEN raise_exception THEN
        NULL;  -- se deshace solo la orden de prueba
    END;
    IF v_fecha = CURRENT_DATE THEN
        RAISE NOTICE 'OK  DEFAULT fecha_orden = CURRENT_DATE';
    ELSE
        RAISE EXCEPTION 'FALLO: fecha_orden no tomó CURRENT_DATE';
    END IF;
END $$;

-- Resumen de los datos cargados
SELECT c.id_cliente, c.nombre,
       COUNT(o.id_orden)            AS cantidad_ordenes,
       COALESCE(SUM(o.costo), 0)    AS total_costos
FROM servicios.clientes c
LEFT JOIN servicios.ordenes_servicio o ON o.id_cliente = c.id_cliente
GROUP BY c.id_cliente, c.nombre
ORDER BY c.id_cliente;
