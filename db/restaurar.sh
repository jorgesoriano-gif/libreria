#!/usr/bin/env bash
# Restauración de respaldo en Linux (RNF07).
# Uso: ./db/restaurar.sh respaldos/libreria_2026-12-03.sql.gz
set -euo pipefail

if [ $# -lt 1 ]; then
    echo "Uso: $0 <archivo_respaldo.sql.gz|archivo_respaldo.sql>"
    exit 1
fi

if [ -z "$DB_PASSWORD" ]; then
    read -rsp "Clave de MySQL para $DB_USER: " DB_PASSWORD; echo
fi

ARCHIVO="$1"
if [ ! -f "$ARCHIVO" ]; then
    echo "Error: no existe el archivo '$ARCHIVO'."
    exit 1
fi

# Restaurar borra y crea objetos: requiere un usuario administrador
DB_USER="${DB_ADMIN_USER:-root}"
DB_PASSWORD="${DB_ADMIN_PASSWORD:-}"
DB_NAME="${DB_NAME:-libreria_db}"

if [[ "$ARCHIVO" == *.gz ]]; then
    gunzip -c "$ARCHIVO" | MYSQL_PWD="$DB_PASSWORD" mysql -u "$DB_USER" --default-character-set=utf8mb4 "$DB_NAME"
else
    MYSQL_PWD="$DB_PASSWORD" mysql -u "$DB_USER" --default-character-set=utf8mb4 "$DB_NAME" < "$ARCHIVO"
fi

echo "Restauración completada desde '$ARCHIVO' en '$DB_NAME'."
