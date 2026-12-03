-- Extras para que la app de Facturación use la base de datos libreria.
-- Se ejecuta UNA vez, después de AppMovilLibreria.sql. No cambia ni borra nada de lo existente.
USE libreria;

-- La app guarda una nota por cliente.
ALTER TABLE clientes ADD COLUMN nota VARCHAR(255) NULL;

-- Eliminar un artículo en la app lo marca (así no se pierde su historial).
ALTER TABLE inventario ADD COLUMN eliminado TINYINT(1) NOT NULL DEFAULT 0;

-- La app maneja 5 tipos de comprobante (antes solo B01 y B02) y guarda, en cada factura,
-- la tasa de ITBIS y una copia de los datos del cliente de ese día.
ALTER TABLE historial
  MODIFY tipo_comprobante ENUM('B01','B02','B03','B04','B15') NULL,
  ADD COLUMN tasa_itbis        DECIMAL(5,2) NOT NULL DEFAULT 18.00,
  ADD COLUMN cliente_nombre    VARCHAR(150) NULL,
  ADD COLUMN cliente_telefono  VARCHAR(20)  NULL,
  ADD COLUMN cliente_documento VARCHAR(20)  NULL,
  ADD COLUMN cliente_nota      VARCHAR(255) NULL;

-- Una factura puede tener varios pagos (historial solo guarda uno).
CREATE TABLE pago_factura (
  id_pago       BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_historial  BIGINT UNSIGNED NOT NULL,
  metodo        VARCHAR(30)   NOT NULL,
  monto         DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_pago_historial
    FOREIGN KEY (id_historial) REFERENCES historial(id_historial) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- Datos de la empresa (nombre, dirección, RNC, ITBIS) y otros ajustes de la app.
CREATE TABLE configuracion (
  clave VARCHAR(50)  PRIMARY KEY,
  valor VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- historial exige un usuario: esta cuenta representa a la app de escritorio (no puede iniciar sesión).
INSERT INTO usuario (nombre, username, email, password_hash, rol, activo)
SELECT 'Sistema Facturación', 'sistema', 'sistema@libreria.local', 'SIN-LOGIN', 'VENDEDOR', 0
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'sistema');
