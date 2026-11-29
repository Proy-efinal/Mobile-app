-- =====================================================
-- Base de datos: Librería (versión completa desde cero)
-- Tablas: usuario, clientes, inventario, historial, detalle_factura
-- =====================================================
CREATE DATABASE libreria
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE libreria;

-- -----------------------------------------------------
-- USUARIO: quienes entran a la app mediante login
-- -----------------------------------------------------
CREATE TABLE usuario (
  id_usuario     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  nombre         VARCHAR(100) NOT NULL,
  username       VARCHAR(50)  NOT NULL UNIQUE,
  email          VARCHAR(150) NOT NULL UNIQUE,
  password_hash  VARCHAR(255) NOT NULL,            -- guardar siempre con hash, nunca en texto plano
  rol            ENUM('ADMIN','VENDEDOR','ALMACEN') NOT NULL DEFAULT 'VENDEDOR',
  activo         TINYINT(1)   NOT NULL DEFAULT 1,
  ultimo_login   DATETIME NULL,
  created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- CLIENTES: personas que compran
-- -----------------------------------------------------
CREATE TABLE clientes (
  id_cliente     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  nombre         VARCHAR(150) NOT NULL,
  documento      VARCHAR(20)  NULL UNIQUE,          -- RNC / cédula
  telefono       VARCHAR(20)  NULL,
  email          VARCHAR(150) NULL,
  direccion      VARCHAR(255) NULL,
  created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- INVENTARIO: artículos a la venta (libros y otros)
-- isbn, autor y demás datos editoriales son opcionales
-- para poder registrar artículos que no son libros.
-- -----------------------------------------------------
CREATE TABLE inventario (
  id_inventario    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  codigo           VARCHAR(20)  NULL UNIQUE,          -- código interno del artículo
  titulo           VARCHAR(255) NOT NULL,             -- título o nombre del artículo
  subtitulo        VARCHAR(255) NULL,
  autor            VARCHAR(255) NULL,
  isbn             VARCHAR(17)  NULL UNIQUE,
  editorial        VARCHAR(150) NULL,
  fecha_edicion    YEAR NULL,
  lugar_edicion    VARCHAR(100) NULL,
  coleccion        VARCHAR(100) NULL,
  encuadernacion   VARCHAR(50)  NULL,
  medidas_cm       DECIMAL(5,1) NULL,
  num_paginas      SMALLINT UNSIGNED NULL,
  idioma           VARCHAR(50)  NULL,
  precio           DECIMAL(10,2) NOT NULL DEFAULT 0.00,   -- precio unitario sin ITBIS
  tasa_itbis       DECIMAL(4,2)  NOT NULL DEFAULT 18.00,  -- porcentaje de ITBIS
  stock            INT UNSIGNED  NOT NULL DEFAULT 0,
  created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_titulo (titulo),
  INDEX idx_autor (autor)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- HISTORIAL: facturas y procesos que ocurren en la app
-- Los campos de factura solo se llenan cuando tipo = 'FACTURA'
-- -----------------------------------------------------
CREATE TABLE historial (
  id_historial       BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  tipo               ENUM('FACTURA','LOGIN','LOGOUT','CREAR','EDITAR','ELIMINAR','OTRO') NOT NULL,
  id_usuario         INT UNSIGNED NOT NULL,           -- quién realizó la acción
  id_cliente         INT UNSIGNED NULL,
  id_inventario      INT UNSIGNED NULL,
  descripcion        VARCHAR(255) NULL,
  fecha              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  -- Datos de factura
  numero_factura     VARCHAR(30)  NULL UNIQUE,
  tipo_comprobante   ENUM('B01','B02') NULL,          -- B01 = Crédito Fiscal, B02 = Consumo
  ncf                VARCHAR(11)  NULL UNIQUE,
  subtotal           DECIMAL(12,2) NULL,
  descuento_pct      DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
  descuento_monto    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  itbis_total        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  total              DECIMAL(12,2) NULL,
  forma_pago         ENUM('EFECTIVO','TARJETA','TRANSFERENCIA','CHEQUE','CREDITO') NULL,
  monto_pagado       DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  balance_pendiente  DECIMAL(12,2) NOT NULL DEFAULT 0.00,

  CONSTRAINT fk_hist_usuario
    FOREIGN KEY (id_usuario)    REFERENCES usuario(id_usuario)       ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_hist_cliente
    FOREIGN KEY (id_cliente)    REFERENCES clientes(id_cliente)      ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT fk_hist_inventario
    FOREIGN KEY (id_inventario) REFERENCES inventario(id_inventario) ON UPDATE CASCADE ON DELETE SET NULL,

  INDEX idx_tipo_fecha (tipo, fecha),
  INDEX idx_usuario (id_usuario),
  INDEX idx_cliente (id_cliente)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- DETALLE_FACTURA: artículos de cada factura
-- Guarda copia del código, nombre y precio al momento de la venta
-- para que los cambios en inventario no alteren facturas viejas.
-- -----------------------------------------------------
CREATE TABLE detalle_factura (
  id_detalle       BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_historial     BIGINT UNSIGNED NOT NULL,          -- la factura
  id_inventario    INT UNSIGNED NULL,
  codigo           VARCHAR(20)  NULL,
  nombre_articulo  VARCHAR(255) NOT NULL,
  unidades         INT UNSIGNED NOT NULL DEFAULT 1,
  precio_unitario  DECIMAL(10,2) NOT NULL,            -- sin ITBIS
  itbis            DECIMAL(10,2) NOT NULL DEFAULT 0.00,

  CONSTRAINT fk_det_historial
    FOREIGN KEY (id_historial)  REFERENCES historial(id_historial)   ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_det_inventario
    FOREIGN KEY (id_inventario) REFERENCES inventario(id_inventario) ON UPDATE CASCADE ON DELETE SET NULL,

  INDEX idx_det_historial (id_historial)
) ENGINE=InnoDB;
