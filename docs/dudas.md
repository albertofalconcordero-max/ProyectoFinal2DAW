# Dudas abiertas

Preguntas sobre cómo implementar cada cosa. Cuando una se resuelve, se apunta la respuesta y, si es importante, se crea una decisión en `decisiones/`.

## Abiertas

### ¿Cómo obtener el pico máximo histórico de cada skin?
Skinport da el precio actual y un resumen de ventas recientes, no el máximo de toda la historia. Opción que se baraja: guardar el precio en cada consulta de la tarea programada y calcular el máximo sobre nuestra base de datos. Así el pico cuenta solo desde que empezamos a guardar. ¿Hay alguna fuente con histórico más largo?

### ¿Cómo obtener el float y el estado de cada skin?
El float no aparece en el catálogo ni en Skinport. Hay que investigar cómo se lee a partir del enlace de inspección de cada objeto y qué servicio o API lo permite.

### ¿Cómo conectar la web con la cuenta de juego?
Qué método de inicio de sesión usar para leer el inventario del usuario y qué permisos hacen falta.

## Resueltas

| Duda | Respuesta | Fecha |
|---|---|---|
| ¿Servlets o Spring Boot? | Servlets. Ver decisión 0002 | 2026-10-06 |
| ¿Qué base de datos usar? | MySQL, base `Proyecto_CSMARKET`. De momento solo la tabla `usuarios`. Ver decisión 0003 | 2026-11-16 |
| ¿Gson o Jackson para el JSON? | Gson. Ver decisión 0003 | 2026-11-16 |
| ¿Cómo descomprimir Brotli en Java? | Librería `org.brotli:dec` (`BrotliInputStream`). Ver decisión 0003 | 2026-11-16 |
| ¿Cada cuánto consultar Skinport? | Como mucho cada 5 minutos (refresca cada 5 min y permite 8 peticiones cada 5 min). En la beta, caché en memoria de 5 min | 2026-11-16 |
