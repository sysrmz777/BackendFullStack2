-- Base de datos: db_ventas (service-ventas - puerto 9006)
CREATE DATABASE IF NOT EXISTS `db_ventas` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `db_ventas`;

CREATE TABLE IF NOT EXISTS `ventas` (
  `id_venta` BIGINT NOT NULL AUTO_INCREMENT,
  `numero_boleta` VARCHAR(40) DEFAULT NULL,
  `id_usuario` BIGINT DEFAULT NULL,
  `cliente_nombre` VARCHAR(120) DEFAULT NULL,
  `cliente_correo` VARCHAR(120) DEFAULT NULL,
  `direccion` VARCHAR(200) DEFAULT NULL,
  `comuna` VARCHAR(80) DEFAULT NULL,
  `fecha_venta` DATETIME(6) DEFAULT NULL,
  `total_venta` INT NOT NULL DEFAULT 0,
  `metodo_pago` VARCHAR(255) DEFAULT NULL,
  `estado` VARCHAR(30) DEFAULT 'Pagado',
  PRIMARY KEY (`id_venta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `detalle_venta` (
  `id_detalle` BIGINT NOT NULL AUTO_INCREMENT,
  `id_venta` BIGINT DEFAULT NULL,
  `id_producto` BIGINT DEFAULT NULL,
  `nombre_producto` VARCHAR(150) DEFAULT NULL,
  `cantidad` INT NOT NULL DEFAULT 1,
  `precio_unitario` INT NOT NULL DEFAULT 0,
  `sub_total` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_detalle`),
  KEY `fk_detalle_venta` (`id_venta`),
  CONSTRAINT `fk_detalle_venta` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
-- Nota: Las 3 boletas de ejemplo se precargan automáticamente al iniciar service-ventas si la tabla está vacía.
