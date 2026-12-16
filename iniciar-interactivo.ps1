$ErrorActionPreference = 'Stop'
function Read-LocalPassword([string]$prompt) {
    $secure = Read-Host $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
$env:PG_PASSWORD = Read-LocalPassword 'Contraseña de PostgreSQL'
$env:MYSQL_PASSWORD = Read-LocalPassword 'Contraseña de MySQL'
try { & (Join-Path $PSScriptRoot 'iniciar-todo.cmd') }
finally { Remove-Item Env:PG_PASSWORD,Env:MYSQL_PASSWORD -ErrorAction SilentlyContinue }
