# Plan de Monitoreo y Métricas — Pluma y Papel

## 1. Endpoints de Spring Boot Actuator
Configurados en `src/main/resources/application.properties` (`management.endpoints.web.exposure.include=health,metrics`) y protegidos en `SecurityConfig.java`:

| Endpoint | Acceso | Propósito |
|---|---|---|
| `GET /actuator/health` | Público (`permitAll`) | Verificar si la aplicación y la base de datos están operativas (`UP`/`DOWN`). |
| `GET /actuator/metrics` | Solo `ADMIN` | Consultar métricas JVM, HTTP y métricas personalizadas de negocio. |
| `GET /actuator/metrics/{nombre}` | Solo `ADMIN` | Detalle de una métrica específica. |

## 2. Métricas de negocio (`MetricasNegocio.java`)
- **`libreria.productos.stock_bajo`**: Cantidad de productos activos cuyo stock es menor o igual al stock mínimo.
- **`libreria.respaldo.antiguedad_horas`**: Antigüedad en horas del respaldo más reciente en `./respaldos` (`-1` si no existe ningún archivo de respaldo).

## 3. Logs de aplicación y auditoría
- Archivo principal: `logs/app.log` (configurado en `application.properties` y `logback-spring.xml`).
- Rotación automática al alcanzar `20KB` (`logs/app.yyyy-MM-dd.i.log.gz`, retención de 30 días, límite total `100MB`).
- Eventos registrados: inicios de sesión exitosos/fallidos (`AuditoriaAccesoListener`), movimientos de inventario, ventas y órdenes de compra (sin registrar contraseñas ni datos sensibles).

## 4. Verificación automática de salud (Windows)
- Script: `scripts/verificar_salud.ps1` consulta `/actuator/health` cada 5 minutos (mediante `scripts/programar_tareas.ps1`) y registra el resultado en `logs/salud.log`.
