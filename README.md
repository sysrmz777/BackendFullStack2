# Backend Microservicios - Almacén Cecilia

**Asignatura:** Desarrollo Full Stack II (DSY1104) - Evaluación Parcial N° 3  
**Tecnologías:** Spring Boot 3.2, Java 21, Spring Security, JWT + Cookie HttpOnly, MySQL, Swagger (OpenAPI 3)

---

## Microservicios Incluidos (5 Servicios / 4 Bases de Datos MySQL)

| Microservicio | Puerto | Base de Datos MySQL | Rutas Versionadas en Gateway |
| --- | --- | --- | --- |
| **api-gateway** | `9090` | — | Punto único de entrada + Swagger unificado (`/swagger-ui.html`) |
| **service-autenticacion** | `9000` | `almacen_auth` | `/api/v1/auth/**`, `/api/v1/usuarios/**`, `/api/v1/roles/**` |
| **service-productos** | `9003` | `db_productos` | `/api/v1/productos/**`, `/api/v1/categorias/**` |
| **service-carrito** | `9007` | `db_carrito` | `/api/v1/carrito/**` |
| **service-ventas** | `9006` | `db_ventas` | `/api/v1/ventas/**` |

---

## Cómo Ejecutar (XAMPP + Visual Studio Code)

1. Inicia **MySQL** desde **XAMPP Control Panel** (puerto `3306`, usuario `root`, sin contraseña). Las 4 bases de datos (`almacen_auth`, `db_productos`, `db_carrito`, `db_ventas`) se crean y precargan automáticamente al levantar los servicios (`createDatabaseIfNotExist=true`).  
   *(Si prefieres importar los SQL manualmente en phpMyAdmin, los 4 scripts actualizados y compatibles con `BIGINT` están en `Bases de Datos/`).*
2. Abre esta carpeta (`Backend-Microservicios`) en **Visual Studio Code**.
3. En **Spring Boot Dashboard**, inicia los 5 servicios en orden:
   1. `service-autenticacion` (`9000`)
   2. `api-gateway` (`9090`)
   3. `service-productos` (`9003`)
   4. `service-carrito` (`9007`)
   5. `service-ventas` (`9006`)
4. Abre Swagger UI en: `http://localhost:9090/swagger-ui.html`
