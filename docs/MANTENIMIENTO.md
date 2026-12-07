# Procedimientos de Mantenimiento — Pluma y Papel

## 0. Variables de entorno
| Uso | Variables |
|---|---|
| Respaldo | `DB_BACKUP_USER` (por defecto `libreria_respaldo`), `DB_BACKUP_PASSWORD` |
| Restauración | `DB_ADMIN_USER` (por defecto `root`), `DB_ADMIN_PASSWORD` (si falta, se pide) |

Las tareas programadas no ven las variables definidas con `$env:`. Guárdelas de forma persistente con la cuenta que ejecutará la tarea:
```powershell
[Environment]::SetEnvironmentVariable("DB_BACKUP_PASSWORD", "<CLAVE_RESPALDO>", "User")
```
En Linux, defina `DB_BACKUP_PASSWORD` en el entorno de la línea de cron (por ejemplo, desde un archivo con permisos 600).

## 1. Respaldo de base de datos
### Windows
- Ejecutar manualmente:
  ```powershell
  .\scripts\respaldo.ps1
  ```
- Genera un archivo comprimido `respaldos\libreria_yyyy-MM-dd_HHmm.sql.zip` usando el usuario de solo lectura `libreria_respaldo` (`db/usuario_respaldo.sql`) y elimina respaldos con más de 30 días.

### Linux
- Ejecutar `./db/respaldo.sh` (genera `respaldos/libreria_YYYY-MM-DD.sql.gz` y conserva los últimos 30 días).

## 2. Programación de tareas (Windows)
Ejecutar como administrador una sola vez:
```powershell
.\scripts\programar_tareas.ps1
```
Registra en el Programador de Tareas:
- `Libreria_RespaldoDiario`: ejecuta `scripts/respaldo.ps1` todos los días a las `22:00`.
- `Libreria_VerificarSalud`: ejecuta `scripts/verificar_salud.ps1` cada `5` minutos.

## 3. Restauración de respaldo
### Windows
```powershell
.\scripts\restaurar.ps1 -Archivo respaldos\libreria_2026-12-03_2200.sql.zip
```
### Linux
```bash
./db/restaurar.sh respaldos/libreria_2026-12-03.sql.gz
```

## 4. Actualización de la aplicación
1. Generar un respaldo previo de `libreria_db`.
2. Detener el proceso Java en ejecución.
3. Compilar la nueva versión (`mvn clean package`).
4. Copiar `ROOT.war` en Tomcat, iniciarlo y verificar `GET /actuator/health` y `logs/app.log`.
