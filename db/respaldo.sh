#!/usr/bin/env bash
# Copia diaria (RNF07). Programar con cron:  0 22 * * *  /ruta/db/respaldo.sh
# Usa DB_BACKUP_USER y DB_BACKUP_PASSWORD del entorno; guarda en ./respaldos con fecha.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p respaldos
MYSQL_PWD="${DB_BACKUP_PASSWORD:-}" mysqldump -u "${DB_BACKUP_USER:-libreria_respaldo}" --single-transaction --routines --triggers --no-tablespaces --default-character-set=utf8mb4 libreria_db \
  | gzip > "respaldos/libreria_$(date +%F).sql.gz"
find respaldos -name 'libreria_*.sql.gz' -mtime +30 -delete
