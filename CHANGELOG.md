# Changelog

Cambios importantes del proyecto, del más reciente al más antiguo.

## 2026-11-16
### Añadido
- Beta de la web: página principal (`index.html`) con login y registro, y catálogo (`catalogo.html`) con los apartados Rifles, Cuchillos y Todas, ordenables por precio.
- Base de datos MySQL `Proyecto_CSMARKET` con la tabla `usuarios` (`sql/Proyecto_CSMARKET.sql`).
- Registro, login y logout con sesión de Tomcat; contraseñas guardadas con hash PBKDF2 (`util/Contrasenas.java`).
- API JSON: `api/registro`, `api/login`, `api/logout`, `api/sesion` y `api/skins`.
- Catálogo de 10 rifles y 10 cuchillos con imagen y datos de CSGO-API y precio de Skinport (caché de 5 minutos).
- Librerías en `web/WEB-INF/lib`: Gson, Brotli (`org.brotli:dec`) y `mysql-connector-j`.
- Decisión 0003: beta con MySQL, PBKDF2, Gson y Brotli.

### Cambiado
- `SkinServlet` pasa de `/SkinServlet` a `/api/skins` y devuelve JSON.

## 2026-10-06
### Añadido
- Estructura inicial de documentación: README, arquitectura, decisiones, ideas, dudas y este changelog.
- Decisión 0001: fuentes de datos (CSGO-API y Skinport, unidas por `market_hash_name`).
- Decisión 0002: backend con servlets sobre Tomcat, JDBC y frontend en HTML, CSS y JS.
- Estructura de paquetes propuesta en `docs/arquitectura.md`.
