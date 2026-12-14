-- ============================================================
-- Base de datos DecaSport (ERP) para MySQL 8
-- Pasada del diagrama de PostgreSQL del grupo.
--
-- Tipos PostgreSQL -> MySQL:
--   serial                      -> INT AUTO_INCREMENT PRIMARY KEY
--   character varying(n)        -> VARCHAR(n)
--   numeric(p,s)                -> DECIMAL(p,s)
--   boolean                     -> BOOLEAN
--   timestamp without time zone -> DATETIME
--   integer                     -> INT
--
-- Ejecutar en MySQL Workbench: pegar todo y pulsar el rayo.
-- No borra nada: si la base de datos o una tabla ya existe, la deja.
-- ============================================================

CREATE DATABASE IF NOT EXISTS decasport_erp
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;

USE decasport_erp;

-- ------------------------------------------------------------
-- Tablas sin claves ajenas (se crean primero)
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS usuarios (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(100),
  email         VARCHAR(150) UNIQUE,
  password_hash VARCHAR(255),
  departamento  VARCHAR(20),
  activo        BOOLEAN
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS productos (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  codigo        VARCHAR(20) UNIQUE,
  nombre        VARCHAR(150),
  tipo_producto VARCHAR(20),
  precio_venta  DECIMAL(10,2),
  precio_compra DECIMAL(10,2),
  stock_actual  DECIMAL(12,2),
  stock_minimo  DECIMAL(10,2)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS proveedores (
  id       INT AUTO_INCREMENT PRIMARY KEY,
  nombre   VARCHAR(150),
  nif      VARCHAR(20) UNIQUE,
  email    VARCHAR(150),
  telefono VARCHAR(30),
  pais     VARCHAR(50)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- Tablas que apuntan a usuarios y productos
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS clientes (
  id                   INT AUTO_INCREMENT PRIMARY KEY,
  nombre               VARCHAR(150),
  nif                  VARCHAR(20) UNIQUE,
  email                VARCHAR(150),
  telefono             VARCHAR(20),
  ciudad               VARCHAR(100),
  pais                 VARCHAR(50),
  usuario_comercial_id INT,
  FOREIGN KEY (usuario_comercial_id) REFERENCES usuarios(id)
) ENGINE = InnoDB;

-- Qué componentes (otros productos) hacen falta para fabricar un producto
CREATE TABLE IF NOT EXISTS componentes_producto (
  id                 INT AUTO_INCREMENT PRIMARY KEY,
  producto_id        INT,
  componente_id      INT,
  cantidad_necesaria DECIMAL(10,2),
  FOREIGN KEY (producto_id)   REFERENCES productos(id),
  FOREIGN KEY (componente_id) REFERENCES productos(id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS movimientos_stock (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  producto_id     INT,
  tipo_movimiento VARCHAR(20),
  cantidad        DECIMAL(12,2),
  referencia      VARCHAR(50),
  usuario_id      INT,
  fecha           DATETIME,
  FOREIGN KEY (producto_id) REFERENCES productos(id),
  FOREIGN KEY (usuario_id)  REFERENCES usuarios(id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS ordenes_fabricacion (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  producto_id  INT,
  cantidad     DECIMAL(10,2),
  usuario_id   INT,
  estado       VARCHAR(20),
  fecha_inicio DATETIME,
  fecha_fin    DATETIME,
  FOREIGN KEY (producto_id) REFERENCES productos(id),
  FOREIGN KEY (usuario_id)  REFERENCES usuarios(id)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- Tablas que apuntan a clientes y proveedores
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS oportunidades (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id     INT,
  usuario_id     INT,
  titulo         VARCHAR(150),
  fase           VARCHAR(20),
  valor_estimado DECIMAL(12,2),
  fecha_creacion DATETIME,
  FOREIGN KEY (cliente_id) REFERENCES clientes(id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE = InnoDB;

-- Pedidos, albaranes, facturas... (lo dice la columna tipo)
-- documento_origen_id: el documento del que sale (ej. la factura de un pedido)
CREATE TABLE IF NOT EXISTS documentos (
  id                  INT AUTO_INCREMENT PRIMARY KEY,
  tipo                VARCHAR(20),
  documento_origen_id INT,
  cliente_id          INT,
  proveedor_id        INT,
  usuario_id          INT,
  fecha               DATETIME,
  estado              VARCHAR(20),
  total               DECIMAL(12,2),
  FOREIGN KEY (documento_origen_id) REFERENCES documentos(id),
  FOREIGN KEY (cliente_id)          REFERENCES clientes(id),
  FOREIGN KEY (proveedor_id)        REFERENCES proveedores(id),
  FOREIGN KEY (usuario_id)          REFERENCES usuarios(id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS lineas_documento (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  documento_id    INT,
  producto_id     INT,
  cantidad        DECIMAL(10,2),
  precio_unitario DECIMAL(10,2),
  subtotal        DECIMAL(12,2),
  FOREIGN KEY (documento_id) REFERENCES documentos(id),
  FOREIGN KEY (producto_id)  REFERENCES productos(id)
) ENGINE = InnoDB;
