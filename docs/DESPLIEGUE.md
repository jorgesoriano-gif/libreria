# Guía de Despliegue — Pluma y Papel

## 1. Requisitos previos
- **Java:** JDK 25 (o compatible).
- **Base de datos:** MySQL 8.0.16+ (o perfil `h2` en memoria para pruebas sin MySQL).
- **Herramienta de construcción:** Gradle Wrapper (`./gradlew` / `.\gradlew.bat`) o Apache Maven (`pom.xml`).

## 2. Preparación de la base de datos (MySQL)
1. Ejecutar el script de esquema e índices:
   ```bash
   mysql -u root -p < db/libreria_db.sql
   ```
2. Crear el usuario de aplicación con mínimo privilegio (`db/usuario_app.sql`) y el usuario de respaldo de solo lectura (`db/usuario_respaldo.sql`).
3. Definir las credenciales por variables de entorno (obligatorio: `DB_PASSWORD` no tiene valor por defecto):
   - **PowerShell:**
     ```powershell
     $env:DB_USER = "libreria_app"
     $env:DB_PASSWORD = "<CLAVE_SEGURA>"
     ```
   - **Linux/macOS:**
     ```bash
     export DB_USER=libreria_app
     export DB_PASSWORD=<CLAVE_SEGURA>
     ```

## 3. Compilación y empaquetado (WAR)
- **Con Maven:** `mvn clean package` genera `target/ROOT.war`.
- **Con Gradle:** `.\gradlew.bat clean bootWar` genera `build/libs/ROOT.war`.

Cambios hechos para generar el WAR:
| Archivo | Cambio |
|---|---|
| `pom.xml` | `<packaging>war</packaging>`, Tomcat con alcance `provided`, nombre final `ROOT` |
| `build.gradle` | Plugin `war`, Tomcat en `providedRuntime`, nombre `ROOT.war` |
| `LibreriaApplication.java` | Extiende `SpringBootServletInitializer` |

## 4. Producción en Apache Tomcat 11 (con JDK 25)
1. Crear `bin\setenv.bat` en Tomcat (no subirlo a Git):
   ```bat
   set "DB_USER=libreria_app"
   set "DB_PASSWORD=<CLAVE_SEGURA>"
   set "RESPALDOS_DIR=C:\ruta\al\proyecto\respaldos"
   ```
2. Detener Tomcat, retirar la carpeta `webapps\ROOT` y copiar `ROOT.war` en `webapps`.
3. Iniciar con `bin\startup.bat` y comprobar `http://localhost:8080/actuator/health`.

### Valores que se revisan en producción (`application.properties`)
| Propiedad | Valor en producción |
|---|---|
| `spring.datasource.url` | Servidor y base reales |
| `spring.jpa.hibernate.ddl-auto` | `validate`, después de probarlo con la base creada por el script |
| `logging.file.name` | Ruta fija y con permiso de escritura |

En un Tomcat externo, el puerto y la expiración del servidor se configuran en Tomcat; las rutas relativas (`logs/`) dependen de la carpeta desde la que se inicia.
