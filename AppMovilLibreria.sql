-- =====================================================
-- Base de datos: Librería
-- Tablas: usuario, clientes, inventario, historial
-- =====================================================

CREATE DATABASE IF NOT EXISTS libreria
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
  password_hash  VARCHAR(255) NOT NULL,          -- nunca guardar contraseñas en texto plano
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
  nombre         VARCHAR(100) NOT NULL,
  apellido       VARCHAR(100) NULL,
  documento      VARCHAR(20)  NULL UNIQUE,        -- cédula / RNC / pasaporte
  telefono       VARCHAR(20)  NULL,
  email          VARCHAR(150) NULL,
  direccion      VARCHAR(255) NULL,
  created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- INVENTARIO: libros (según los atributos de la imagen)
-- -----------------------------------------------------
CREATE TABLE inventario (
  id_inventario    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  titulo           VARCHAR(255) NOT NULL,                 -- La Corona autoritaria
  subtitulo        VARCHAR(255) NULL,                     -- Alfonso XIII en la dictadura de Primo de Rivera (1923-1930)
  autor            VARCHAR(255) NOT NULL,                 -- María Muñoz, Guillermo
  isbn             VARCHAR(17)  NOT NULL UNIQUE,          -- 9788419892782
  editorial        VARCHAR(150) NULL,                     -- Marcial Pons, Ediciones de Historia
  fecha_edicion    YEAR NULL,                             -- 2026
  lugar_edicion    VARCHAR(100) NULL,                     -- Madrid. España
  coleccion        VARCHAR(100) NULL,                     -- Estudios
  encuadernacion   VARCHAR(50)  NULL,                     -- Rústica
  medidas_cm       DECIMAL(5,1) NULL,                     -- 22 cm
  num_paginas      SMALLINT UNSIGNED NULL,                -- 456
  idioma           VARCHAR(50)  NULL,                     -- Español
  -- Campos propios del negocio (no aparecen en la imagen)
  precio           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  stock            INT UNSIGNED  NOT NULL DEFAULT 0,
  created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_titulo (titulo),
  INDEX idx_autor (autor)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- HISTORIAL: facturas y procesos que ocurren en la app
-- -----------------------------------------------------
CREATE TABLE historial (
  id_historial    BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  tipo            ENUM('FACTURA','LOGIN','LOGOUT','CREAR','EDITAR','ELIMINAR','OTRO') NOT NULL,
  id_usuario      INT UNSIGNED NOT NULL,                  -- quién realizó la acción
  id_cliente      INT UNSIGNED NULL,                      -- solo si aplica (facturas)
  id_inventario   INT UNSIGNED NULL,                      -- solo si afecta a un libro
  numero_factura  VARCHAR(30) NULL UNIQUE,                -- solo para tipo FACTURA
  total           DECIMAL(12,2) NULL,                     -- solo para tipo FACTURA
  descripcion     VARCHAR(255) NULL,
  detalle         JSON NULL,                              -- ej. líneas de la factura: [{"id_inventario":1,"cantidad":2,"precio":850.00}]
  fecha           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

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
