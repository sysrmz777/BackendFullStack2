-- Base de datos: db_carrito (service-carrito - puerto 9007)
CREATE DATABASE IF NOT EXISTS `db_carrito` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `db_carrito`;

CREATE TABLE IF NOT EXISTS `carrito_items` (
  `id_item` BIGINT NOT NULL AUTO_INCREMENT,
  `id_usuario` BIGINT NOT NULL,
  `id_producto` BIGINT NOT NULL,
  `nombre_producto` VARCHAR(150) NOT NULL,
  `precio` DOUBLE NOT NULL,
  `stock` INT NOT NULL,
  `cantidad` INT NOT NULL,
  `fecha_actualizacion` DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (`id_item`),
  UNIQUE KEY `uk_carrito_usuario_producto` (`id_usuario`, `id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
