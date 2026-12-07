-- Usuario de MySQL de solo lectura para respaldos automáticos (RNF07).
-- Ejecutar como administrador de MySQL DESPUÉS de db/libreria_db.sql.
-- Cambie <CLAVE_RESPALDO> y publíquela solo en la variable de entorno DB_BACKUP_PASSWORD.

CREATE USER IF NOT EXISTS 'libreria_respaldo'@'localhost' IDENTIFIED BY '<CLAVE_RESPALDO>';
GRANT SELECT, LOCK TABLES, SHOW VIEW, TRIGGER ON libreria_db.* TO 'libreria_respaldo'@'localhost';
-- Necesario para incluir procedimientos almacenados en el respaldo (MySQL 8.0.20+):
GRANT SHOW_ROUTINE ON *.* TO 'libreria_respaldo'@'localhost';
FLUSH PRIVILEGES;
