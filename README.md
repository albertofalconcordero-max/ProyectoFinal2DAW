# CS_MARKET

Proyecto de Fin de Grado de 2º de DAW.

CS_MARKET es una aplicación web para consultar el mercado de skins de Counter-Strike 2:

- **Precio en tiempo real** de cada skin, obtenido de APIs públicas de mercado.
- **Pico máximo de precio** que ha alcanzado cada skin en venta.
- **Tendencia**: si el precio sube o baja.
- **Botón "Inspeccionar"**: conectando con la cuenta de juego, mostrar las skins con su float y su estado (desgaste).

## Documentación

| Archivo | Contenido |
|---|---|
| [docs/arquitectura.md](docs/arquitectura.md) | Piezas del sistema, fuentes de datos y cómo se unen |
| [docs/decisiones/](docs/decisiones/) | Una ficha por cada decisión importante, con el porqué |
| [docs/ideas.md](docs/ideas.md) | Ideas nuevas para implementar |
| [docs/dudas.md](docs/dudas.md) | Preguntas abiertas sobre cómo implementar cada cosa |
| [CHANGELOG.md](CHANGELOG.md) | Cambios importantes, fechados |

## Tecnologías

- Backend: Java con servlets (Java EE 8, `javax.servlet`, sobre Tomcat 9) y JDBC. Ver [decisión 0002](docs/decisiones/0002-backend-servlets.md).
- Frontend: HTML, CSS y JavaScript.
- Base de datos: MySQL (`Proyecto_CSMARKET`). Ver [decisión 0003](docs/decisiones/0003-beta-login-y-catalogo.md).
- Librerías (en `web/WEB-INF/lib`): Gson, `org.brotli:dec` y `mysql-connector-j`.

## Instalación

1. Tener MySQL 8 en marcha y ejecutar una vez `sql/Proyecto_CSMARKET.sql` (crea la base `Proyecto_CSMARKET` y la tabla `usuarios`).
2. Copiar `src/java/config.example.properties` como `src/java/config.properties` (si no existe) y rellenar:
   ```properties
   db.url=jdbc:mysql://localhost:3306/Proyecto_CSMARKET?serverTimezone=Europe/Madrid&allowPublicKeyRetrieval=true&useSSL=false
   db.usuario=root
   db.password=tu_contraseña
   ```
3. Abrir el proyecto en NetBeans con Tomcat 9 configurado como servidor.

## Ejecución

En NetBeans: *Clean and Build* y después *Run*. La web queda en `http://localhost:8080/ProyectoGradoFinal2_Daw/`.

La primera vez que se abre el catálogo tarda unos segundos porque descarga el catálogo de CSGO-API.
