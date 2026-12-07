# Restauración de respaldo de MySQL en Windows (RNF07).
# Uso: .\scripts\restaurar.ps1 -Archivo respaldos\libreria_2026-12-03_2200.sql.zip
param(
    [Parameter(Mandatory = $true)]
    [string]$Archivo,
    [string]$BaseDatos = "libreria_db"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $Archivo)) {
    throw "No se encontró el archivo de respaldo: $Archivo"
}

# Restaurar borra y crea objetos: requiere un usuario administrador, no el de la aplicación
$usuario = if ($env:DB_ADMIN_USER) { $env:DB_ADMIN_USER } else { "root" }
$clave = $env:DB_ADMIN_PASSWORD
if ($clave) { $env:MYSQL_PWD = $clave }

$tempDir = $null
try {
    $sqlPath = $Archivo
    if ($Archivo.ToLower().EndsWith(".zip")) {
        $tempDir = Join-Path $env:TEMP ("restore_" + [guid]::NewGuid().ToString("N"))
        Expand-Archive -Path $Archivo -DestinationPath $tempDir -Force
        $sqlFile = Get-ChildItem -Path $tempDir -Filter "*.sql" | Select-Object -First 1
        if (-not $sqlFile) {
            throw "El archivo ZIP no contiene ningún script .sql"
        }
        $sqlPath = $sqlFile.FullName
    }

    # "source" hace que mysql lea el archivo directamente, sin recodificarlo en PowerShell
    $rutaSql = (Resolve-Path $sqlPath).Path -replace '\\', '/'
    $pedirClave = if ($clave) { @() } else { @("-p") }
    & mysql -u $usuario @pedirClave --default-character-set=utf8mb4 $BaseDatos -e "source $rutaSql"
    if ($LASTEXITCODE -ne 0) {
        throw "mysql falló con código $LASTEXITCODE"
    }
    Write-Output "Restauración completada desde $Archivo en $BaseDatos"
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    if ($tempDir -and (Test-Path $tempDir)) {
        Remove-Item -Path $tempDir -Recurse -Force
    }
}
