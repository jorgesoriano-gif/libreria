param(
    [string]$RutaProyecto = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
)

$ErrorActionPreference = "Stop"

# --- CONFIGURACIÓN ---
$usuario = if ($env:DB_BACKUP_USER) { $env:DB_BACKUP_USER } else { "libreria_app" }
$password = if ($env:DB_BACKUP_PASSWORD) { $env:DB_BACKUP_PASSWORD } else { "UTP2026" }
$baseDatos = "libreria_db"
$puerto = "3306"

# Busca mysqldump.exe automáticamente en Program Files
$mysqldumpObj = Get-ChildItem -Path "C:\Program Files\MySQL" -Filter "mysqldump.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1

if (-not $mysqldumpObj) {
    throw "No se encontró mysqldump.exe en 'C:\Program Files\MySQL'. Verifica dónde está instalado MySQL."
}
$mysqldump = $mysqldumpObj.FullName

# Carpeta de destino
$carpetaRespaldos = Join-Path $RutaProyecto "respaldos"
if (-not (Test-Path $carpetaRespaldos)) {
    New-Item -ItemType Directory -Path $carpetaRespaldos | Out-Null
}

# Archivo de salida
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$archivoSalida = Join-Path $carpetaRespaldos "${baseDatos}_${timestamp}.sql"

# --- EJECUCIÓN ---
$env:MYSQL_PWD = $password
try {
    & $mysqldump --host=localhost --port=$puerto --user=$usuario --no-tablespaces --single-transaction --routines --triggers $baseDatos --result-file="$archivoSalida"
    if ($LASTEXITCODE -ne 0) {
        Remove-Item $archivoSalida -ErrorAction SilentlyContinue
        throw "mysqldump falló con código $LASTEXITCODE"
    }
    Write-Output "Respaldo creado exitosamente en: $archivoSalida"
}
finally {
    Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
}
