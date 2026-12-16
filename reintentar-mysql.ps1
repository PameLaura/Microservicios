$ErrorActionPreference = 'Stop'
$log = Join-Path $PSScriptRoot 'resultado-restablecer-mysql.txt'
try {
    & (Join-Path $PSScriptRoot 'restablecer-mysql.ps1')
    'El script terminó. Verifica la conexión con mysql -u root -p.' | Set-Content $log
} catch {
    $message = 'Error: ' + $_.Exception.Message
    $message | Set-Content $log
    Write-Host $message -ForegroundColor Red
}
Read-Host 'Pulsa Enter para cerrar'
