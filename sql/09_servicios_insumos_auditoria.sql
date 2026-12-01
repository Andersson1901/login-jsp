-- Autor: Rodriguez Alvarado Andersson Eduardo
SET NAMES utf8mb4;
SET time_zone = '-05:00';
USE modaexpress;
-- Etapa 12: separación de Servicios e Insumos desde Productos y campos obligatorios de auditoría en las tablas principales.
-- Ejecutar una sola vez, después de 08_reporte_semanal.sql.

CREATE TABLE servicios (
 id_servicio INT AUTO_INCREMENT PRIMARY KEY,
 codigo VARCHAR(30) NOT NULL UNIQUE,
 nombre VARCHAR(150) NOT NULL,
 descripcion VARCHAR(500) NOT NULL,
 categoria VARCHAR(80) NOT NULL,
 unidad_medida VARCHAR(20) NOT NULL DEFAULT 'SERVICIO',
 precio DECIMAL(12,2) NOT NULL,
 duracion_estimada VARCHAR(50) NOT NULL DEFAULT '',
 estado ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
 fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 fecha_modificacion DATETIME NULL DEFAULT NULL,
 usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 usuario_modificacion VARCHAR(50) NULL DEFAULT NULL,
 CHECK(precio >= 0),
 INDEX ix_servicios_nombre(nombre),
 INDEX ix_servicios_categoria(categoria)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE insumos (
 id_insumo INT AUTO_INCREMENT PRIMARY KEY,
 codigo VARCHAR(30) NOT NULL UNIQUE,
 nombre VARCHAR(150) NOT NULL,
 descripcion VARCHAR(500) NOT NULL,
 categoria VARCHAR(80) NOT NULL,
 unidad_medida VARCHAR(20) NOT NULL,
 precio_compra DECIMAL(12,2) NOT NULL,
 stock DECIMAL(12,3) NOT NULL DEFAULT 0,
 stock_minimo DECIMAL(12,3) NOT NULL DEFAULT 0,
 estado ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
 fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 fecha_modificacion DATETIME NULL DEFAULT NULL,
 usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 usuario_modificacion VARCHAR(50) NULL DEFAULT NULL,
 CHECK(precio_compra >= 0 AND stock >= 0 AND stock_minimo >= 0),
 INDEX ix_insumos_nombre(nombre),
 INDEX ix_insumos_categoria(categoria)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT INTO servicios(codigo,nombre,descripcion,categoria,unidad_medida,precio,duracion_estimada,estado,usuario_creacion)
SELECT codigo,nombre,descripcion,categoria,unidad_medida,precio_venta,'',estado,'MIGRACION'
FROM productos WHERE tipo='SERVICIO';

INSERT INTO insumos(codigo,nombre,descripcion,categoria,unidad_medida,precio_compra,stock,stock_minimo,estado,usuario_creacion)
SELECT codigo,nombre,descripcion,categoria,unidad_medida,precio_compra,stock,stock_minimo,estado,'MIGRACION'
FROM productos WHERE tipo='INSUMO';

ALTER TABLE solped_detalle
 MODIFY id_producto INT NULL,
 ADD id_servicio INT NULL AFTER id_producto,
 ADD CONSTRAINT fk_solped_detalle_servicio FOREIGN KEY(id_servicio) REFERENCES servicios(id_servicio),
 ADD CONSTRAINT uq_solped_servicio UNIQUE(id_solped, id_servicio),
 ADD CONSTRAINT ck_solped_detalle_item CHECK((id_producto IS NOT NULL AND id_servicio IS NULL) OR (id_producto IS NULL AND id_servicio IS NOT NULL));

ALTER TABLE venta_detalle
 MODIFY id_producto INT NULL,
 ADD id_servicio INT NULL AFTER id_producto,
 ADD CONSTRAINT fk_venta_detalle_servicio FOREIGN KEY(id_servicio) REFERENCES servicios(id_servicio),
 ADD CONSTRAINT uq_venta_servicio UNIQUE(id_venta, id_servicio),
 ADD CONSTRAINT ck_venta_detalle_item CHECK((id_producto IS NOT NULL AND id_servicio IS NULL) OR (id_producto IS NULL AND id_servicio IS NOT NULL));

UPDATE solped_detalle d
 JOIN productos p ON p.id_producto=d.id_producto
 JOIN servicios s ON s.codigo=p.codigo
 SET d.id_servicio=s.id_servicio, d.id_producto=NULL
 WHERE p.tipo='SERVICIO';

UPDATE venta_detalle d
 JOIN productos p ON p.id_producto=d.id_producto
 JOIN servicios s ON s.codigo=p.codigo
 SET d.id_servicio=s.id_servicio, d.id_producto=NULL
 WHERE p.tipo='SERVICIO';

DELETE FROM productos WHERE tipo IN ('SERVICIO','INSUMO');

ALTER TABLE productos
 DROP CONSTRAINT IF EXISTS CONSTRAINT_2,
 MODIFY tipo ENUM('MERCADERIA','PRODUCTO') NOT NULL;

-- Campos obligatorios de auditoría en todas las tablas principales
ALTER TABLE usuarios
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL AFTER fecha_creacion,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA' AFTER fecha_modificacion,
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL AFTER usuario_creacion;

ALTER TABLE clientes
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

ALTER TABLE proveedores
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

ALTER TABLE productos
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

ALTER TABLE solped
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

UPDATE solped s
 JOIN usuarios u ON u.id_usuario=s.id_usuario
 SET s.fecha_creacion=s.fecha, s.usuario_creacion=u.usuario;

ALTER TABLE venta
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

UPDATE venta v
 JOIN usuarios u ON u.id_usuario=v.id_usuario
 SET v.fecha_creacion=v.fecha, v.usuario_creacion=u.usuario;

ALTER TABLE comprobante
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

UPDATE comprobante SET fecha_creacion=fecha_emision;

ALTER TABLE guia_remision
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

ALTER TABLE notificacion
 ADD fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD fecha_modificacion DATETIME NULL DEFAULT NULL,
 ADD usuario_creacion VARCHAR(50) NOT NULL DEFAULT 'SISTEMA',
 ADD usuario_modificacion VARCHAR(50) NULL DEFAULT NULL;

UPDATE notificacion SET fecha_creacion=fecha;
