# Programa en el Programador de Tareas de Windows:
# 1) Respaldo de la base de datos cada 5 minutos
# 2) Verificación de salud cada 5 minutos
param(
    [string]$RutaProyecto = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
)

$ErrorActionPreference = "Stop"

$scriptRespaldo = Join-Path $RutaProyecto "scripts\respaldo.ps1"
$scriptSalud = Join-Path $RutaProyecto "scripts\verificar_salud.ps1"

$accionRespaldo = New-ScheduledTaskAction -Execute "powershell.exe" `
    -Argument "-NoProfile -ExecutionPolicy Bypass -File `"$scriptRespaldo`"" `
    -WorkingDirectory $RutaProyecto
$triggerRespaldo = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Minutes 5)
Register-ScheduledTask -TaskName "Libreria_RespaldoDiario" -Action $accionRespaldo -Trigger $triggerRespaldo `
    -Description "Respaldo de libreria_db cada 5 minutos" -Force | Out-Null

$accionSalud = New-ScheduledTaskAction -Execute "powershell.exe" `
    -Argument "-NoProfile -ExecutionPolicy Bypass -File `"$scriptSalud`"" `
    -WorkingDirectory $RutaProyecto
$triggerSalud = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Minutes 5)
Register-ScheduledTask -TaskName "Libreria_VerificarSalud" -Action $accionSalud -Trigger $triggerSalud `
    -Description "Verificación periódica de /actuator/health" -Force | Out-Null

Write-Output "Tareas programadas registradas: Libreria_RespaldoDiario y Libreria_VerificarSalud."
