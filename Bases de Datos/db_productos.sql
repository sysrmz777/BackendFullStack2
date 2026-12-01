-- Base de datos: db_productos (service-productos - puerto 9003)
CREATE DATABASE IF NOT EXISTS `db_productos` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `db_productos`;

CREATE TABLE IF NOT EXISTS `categoria` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(255) NOT NULL,
  `descripcion` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `producto` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `codigo` VARCHAR(50) DEFAULT NULL,
  `nombre` VARCHAR(255) NOT NULL,
  `detalle` VARCHAR(500) DEFAULT NULL,
  `marca` VARCHAR(100) DEFAULT NULL,
  `precio` DOUBLE DEFAULT NULL,
  `precio_anterior` DOUBLE DEFAULT NULL,
  `stock_actual` INT DEFAULT 0,
  `stock_critico` INT DEFAULT 5,
  `imagen` VARCHAR(255) DEFAULT NULL,
  `fecha_vencimiento` DATE DEFAULT NULL,
  `categoria_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_producto_categoria` (`categoria_id`),
  CONSTRAINT `fk_producto_categoria` FOREIGN KEY (`categoria_id`) REFERENCES `categoria` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
-- Nota: Las categorías y los 9 productos iniciales se precargan automáticamente al iniciar service-productos.
