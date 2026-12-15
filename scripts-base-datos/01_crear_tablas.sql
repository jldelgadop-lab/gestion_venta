-- Script de creación de tablas para PostgreSQL
-- Sistema de gestión de ventas

-- Secuencias (correlativos)
CREATE SEQUENCE IF NOT EXISTS seq_cliente              START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS seq_articulo             START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS seq_orden_cabecera       START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS seq_orden_detalle        START WITH 1 INCREMENT BY 1;

-- TABLA: CLIENTE
CREATE TABLE cliente (
    id_cliente      NUMERIC      NOT NULL DEFAULT nextval('seq_cliente'),
    nombre_cliente  VARCHAR(100) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente)
);

-- TABLA: ARTICULO
CREATE TABLE articulo (
    id_articulo  NUMERIC       NOT NULL DEFAULT nextval('seq_articulo'),
    descripcion  VARCHAR(100)  NOT NULL,
    precio       NUMERIC(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_articulo PRIMARY KEY (id_articulo)
);

-- TABLA: ORDEN_CABECERA
CREATE TABLE orden_cabecera (
    id_orden_venta      NUMERIC       NOT NULL DEFAULT nextval('seq_orden_cabecera'),
    fecha_creacion      DATE          NOT NULL DEFAULT CURRENT_DATE,
    fecha_cancelacion   DATE,
    estado              INTEGER       NOT NULL DEFAULT 1,
    id_cliente          NUMERIC       NOT NULL,
    nombre_del_cliente  VARCHAR(100)  NOT NULL,
    sub_total           NUMERIC(12,2) NOT NULL DEFAULT 0,
    iva                 NUMERIC(12,2) NOT NULL DEFAULT 0,
    total               NUMERIC(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_orden_cabecera PRIMARY KEY (id_orden_venta),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
);

-- TABLA: ORDEN_DETALLE
CREATE TABLE orden_detalle (
    id_orden_venta_detalle  NUMERIC       NOT NULL DEFAULT nextval('seq_orden_detalle'),
    id_orden_venta          NUMERIC       NOT NULL,
    id_articulo             NUMERIC       NOT NULL,
    cantidad                NUMERIC(12,2) NOT NULL,
    precio                  NUMERIC(12,2) NOT NULL,
    total_articulo          NUMERIC(12,2) NOT NULL,
    CONSTRAINT pk_orden_detalle PRIMARY KEY (id_orden_venta_detalle),
    CONSTRAINT fk_detalle_orden FOREIGN KEY (id_orden_venta) REFERENCES orden_cabecera (id_orden_venta),
    CONSTRAINT fk_detalle_articulo FOREIGN KEY (id_articulo) REFERENCES articulo (id_articulo)
);

-- Índices en llaves foráneas
CREATE INDEX idx_orden_cliente  ON orden_cabecera (id_cliente);
CREATE INDEX idx_detalle_orden  ON orden_detalle (id_orden_venta);
CREATE INDEX idx_detalle_articulo ON orden_detalle (id_articulo);
