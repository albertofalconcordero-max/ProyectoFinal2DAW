# 0003. Beta: usuarios en MySQL, contraseñas con PBKDF2 y catálogo de 20 skins

- **Fecha:** 2026-11-16
- **Estado:** aceptada

## Contexto
Queríamos una primera beta para ver cómo queda la web: registro y login con usuarios guardados en una base de datos, una página principal con el login (que desaparece al iniciar sesión) y tres apartados con precios: rifles, cuchillos y todas juntas ordenables por precio. Sin cargar aún las ~21.000 skins, solo 10 por apartado.

Quedaban abiertas varias dudas: qué base de datos usar, cómo guardar contraseñas, Gson o Jackson y cómo descomprimir Brotli.

## Decisión
- **Base de datos: MySQL**, llamada `Proyecto_CSMARKET`, creada con `sql/Proyecto_CSMARKET.sql`. De momento una sola tabla, `usuarios`. Acceso con JDBC (`mysql-connector-j`) y siempre con `PreparedStatement`.
- **Contraseñas con PBKDF2-HMAC-SHA256** (600.000 iteraciones, sal aleatoria de 16 bytes), que viene con Java. Se guarda `pbkdf2_sha256$iteraciones$sal$hash`. Nunca la contraseña en claro.
- **Sesión con `HttpSession`** de Tomcat. Al hacer login se crea una sesión nueva (contra la fijación de sesión). El logout es por POST.
- **API JSON bajo `/api`**: `api/registro`, `api/login`, `api/logout`, `api/sesion` y `api/skins?categoria=…&orden=…`. Las páginas son HTML estático y el JavaScript llama a la API con `fetch`.
- **Gson** para el JSON. Se usa `JsonReader` en streaming para leer los JSON grandes (CSGO-API y Skinport) objeto a objeto sin cargarlos enteros en memoria.
- **Brotli con `org.brotli:dec`** (`BrotliInputStream`), la librería oficial de Google, solo para descomprimir.
- **Catálogo de la beta: 10 rifles y 10 cuchillos elegidos a mano** en `ServicioCatalogo` (listas `RIFLES` y `CUCHILLOS`). "Todas" son los 20 juntos. El orden por precio lo hace el servidor.
- **Precios en caché 5 minutos** en memoria: Skinport refresca sus datos cada 5 minutos y permite 8 peticiones cada 5 minutos.
- Las tres librerías (`gson`, `dec`, `mysql-connector-j`) van en `web/WEB-INF/lib` y están añadidas al classpath en `nbproject/project.properties`.

## Alternativas consideradas
- **BCrypt (jBCrypt):** muy usado, pero es otra librería más. PBKDF2 viene con Java y es igual de válido si se usan bastantes iteraciones.
- **Jackson:** más potente, pero son tres JAR y Gson es más sencillo para lo que necesitamos.
- **JSP en vez de HTML + API JSON:** encaja con servlets, pero la arquitectura (0002) ya separa backend JSON y frontend HTML/CSS/JS, y así la misma API servirá para lo que venga después.
- **PostgreSQL / H2:** válidos, pero MySQL es lo que se usa en clase.
- **Elegir las 10 skins automáticamente** (por ejemplo, las más vendidas): queda para cuando haya buscador; para la beta interesa que salgan skins conocidas.

## Consecuencias
- Para arrancar hace falta MySQL en marcha, haber ejecutado el script SQL y rellenar `db.url`, `db.usuario` y `db.password` en `config.properties`.
- La primera petición de skins tarda unos segundos: descarga el catálogo de CSGO-API (~30 MB) y lo guarda en memoria hasta que se reinicie Tomcat.
- Si Skinport falla, las skins salen igual pero con "Precio no disponible".
- Pendiente: guardar precios en la base de datos con la tarea programada (pico máximo e histórico), buscador con todas las skins y proteger con `LoginFiltro` lo que necesite sesión.
