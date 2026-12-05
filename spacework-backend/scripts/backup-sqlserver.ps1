
$ErrorActionPreference = "Stop"

$servidor = "ALEXIS\SQLEXPRESS"
$baseDatos = "SpaceWork"
$fecha = Get-Date -Format "yyyy-MM-dd_HHmmss"

$carpeta = "C:\Program Files\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQL\Backup"
$archivo = Join-Path $carpeta "SpaceWork_$fecha.bak"

Write-Host "Iniciando respaldo de SpaceWork..." -ForegroundColor Cyan

sqlcmd -S $servidor -E -C -b -Q "BACKUP DATABASE [$baseDatos] TO DISK = N'$archivo' WITH COPY_ONLY, CHECKSUM, STATS = 10;"

if ($LASTEXITCODE -ne 0) {
    throw "Error al generar el respaldo."
}

Write-Host "Verificando integridad del respaldo..." -ForegroundColor Cyan

sqlcmd -S $servidor -E -C -b -Q "RESTORE VERIFYONLY FROM DISK = N'$archivo' WITH CHECKSUM;"

if ($LASTEXITCODE -ne 0) {
    throw "Error al verificar el respaldo."
}

Write-Host "BACKUP GENERADO Y VERIFICADO" -ForegroundColor Green
Write-Host "Archivo: $archivo"
