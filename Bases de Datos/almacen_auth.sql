-- Base de datos: almacen_auth (service-autenticacion - puerto 9000)
CREATE DATABASE IF NOT EXISTS `almacen_auth` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `almacen_auth`;

CREATE TABLE IF NOT EXISTS `roles` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre_rol` VARCHAR(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_roles_nombre` (`nombre_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `usuarios` (
  `id_usuario` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre_usuario` VARCHAR(255) NOT NULL,
  `nombre_completo` VARCHAR(255) DEFAULT NULL,
  `run` VARCHAR(20) DEFAULT NULL,
  `contrasena` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL,
  `telefono` VARCHAR(30) DEFAULT NULL,
  `region_id` VARCHAR(20) DEFAULT NULL,
  `comuna_id` VARCHAR(20) DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uk_usuarios_email` (`email`),
  UNIQUE KEY `uk_usuarios_username` (`nombre_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `usuario_roles` (
  `id_usuario` BIGINT NOT NULL,
  `id_rol` BIGINT NOT NULL,
  PRIMARY KEY (`id_usuario`, `id_rol`),
  KEY `fk_ur_rol` (`id_rol`),
  CONSTRAINT `fk_ur_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `fk_ur_rol` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT IGNORE INTO `roles` (`nombre_rol`) VALUES
('ADMINISTRADOR'), ('VENDEDOR'), ('CLIENTE'), ('TRABAJADOR'), ('PROVEEDOR');
-- Nota: Las cuentas de prueba con contraseña BCrypt se precargan automáticamente al iniciar service-autenticacion.
