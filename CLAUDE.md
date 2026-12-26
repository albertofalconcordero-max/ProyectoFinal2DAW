# CS_MARKET

Proyecto de fin de grado de 2º de DAW: web para consultar precios de skins de CS2.
Es una beta con registro, login y un catálogo de 20 skins con precio de Skinport.
Pico máximo, tendencia e "Inspeccionar" aún no están hechos.

## Tecnologías
- Java 26 (`nbproject/project.properties`), servlets `javax.servlet` (no `jakarta`), Tomcat 9 y JDBC.
- MySQL 8, base `Proyecto_CSMARKET`.
- HTML, CSS y JavaScript sin framework.
- Proyecto Ant de NetBeans, sin Maven ni npm. Los JAR van en `web/WEB-INF/lib` y en `javac.classpath`.

## Ejecutar
Pasos en [README.md](README.md#instalación). Hacen falta MySQL en marcha y `src/java/config.properties`.
También hace falta JDK 26, porque `javac.source` y `javac.target` están en 26.
En NetBeans: *Clean and Build* y *Run*.
URL: http://localhost:8080/ProyectoGradoFinal2_Daw/
Comprobado el 2026-12-26 con NetBeans 31, JDK 26, Tomcat 9.0.125 y MySQL 8.4.

## Probar
No hay tests automáticos. Prueba manual:
1. Registro, cierre de sesión y login, con usuario y con email.
2. Rifles, Cuchillos y Todas, ordenando por precio. La primera carga tarda unos segundos.

## Estructura
- `src/java/`: `controlador` → `servicio` → `dao`, más `modelo`, `filtro`, `listener` y `util`.
- `web/`: páginas, `css/`, `js/` y `WEB-INF/web.xml`.
- `sql/`: script de la base de datos.
- [docs/arquitectura.md](docs/arquitectura.md): diseño y endpoints. Su árbol incluye clases que aún no existen.
- `SkinDao` y `ArranqueListener` están vacíos.
- `LoginFiltro` es la plantilla de NetBeans: no protege nada.

## Antes de publicar
- Sustituir la plantilla de `LoginFiltro` entera: muestra la traza de errores al visitante y tiene `debug = true`.
- Limitar los intentos de login: ahora no hay límite.
- Servir la web por HTTPS y marcar la cookie de sesión como `secure` en `web.xml`.
- Conectar a MySQL con `csmarket_app` y una contraseña fuerte, no con `root`. El usuario está comentado al final de [el script SQL](sql/Proyecto_CSMARKET.sql).

## Normas
- Código, comentarios, documentación y commits en español.
- Los servlets se registran en `web.xml`, no con anotaciones, y responden con `Ayudas.enviarJson`.
- La lógica y la validación van en `servicio`; el SQL, solo en `dao`, con `PreparedStatement` y try-with-resources.
- Las APIs externas se llaman solo desde `servicio`. Skinport: respetar la caché de 5 minutos.
- En JavaScript: rutas relativas (`api/login`) y `textContent`, no `innerHTML`.
- Nunca subir `config.properties` ni guardar contraseñas en claro.
- Antes de cambiar algo de diseño, leer [docs/decisiones/](docs/decisiones/). Las decisiones importantes llevan ficha nueva ([plantilla](docs/decisiones/0000-plantilla.md)).
- Cambios importantes en [CHANGELOG.md](CHANGELOG.md), dudas en [docs/dudas.md](docs/dudas.md) e ideas en [docs/ideas.md](docs/ideas.md).
- Si un cambio deja falsa alguna frase de este archivo, actualízala en ese mismo cambio.
