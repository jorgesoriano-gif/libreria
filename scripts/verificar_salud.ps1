# Verificación de salud de la aplicación y registro en logs/salud.log
param(
    [string]$Url = "http://localhost:8080/actuator/health",
    [string]$LogArchivo = "logs\salud.log"
)

$logDir = Split-Path -Path $LogArchivo -Parent
if ($logDir -and -not (Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir | Out-Null
}

$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
try {
    $resp = Invoke-RestMethod -Uri $Url -Method Get -TimeoutSec 5
    $estado = if ($resp.status) { $resp.status } else { "DESCONOCIDO" }
    "$timestamp [OK] $Url -> status=$estado" | Add-Content -Path $LogArchivo -Encoding UTF8
    exit 0
} catch {
    "$timestamp [ERROR] $Url -> $($_.Exception.Message)" | Add-Content -Path $LogArchivo -Encoding UTF8
    exit 1
}
