$ErrorActionPreference = 'Stop'
$output = Join-Path $PSScriptRoot 'verificacion-bases.txt'
$psql = 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe'
function Read-Secret([string]$prompt) {
    $secret = Read-Host $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
try {
    $results = @("Verificación de bases locales $(Get-Date -Format s)")
    $env:PGPASSWORD = Read-Secret 'Contraseña PostgreSQL'
    foreach ($pair in @('db_catalogo:producto','db_catalogo:categoria','db_proveedores:proveedor','db_inventario:stock','db_caja:movimientocaja')) {
        $db,$table = $pair.Split(':')
        $value = & $psql -h localhost -p 5432 -U postgres -d $db -w -t -A -c "SELECT count(*), coalesce(max(id),0) FROM $table" 2>&1
        if ($LASTEXITCODE -ne 0) { throw "Error PostgreSQL $db / $table : $value" }
        $results += "PostgreSQL $db.$table registros|max_id = $value"
    }
    $value = & $psql -h localhost -p 5432 -U postgres -d db_catalogo -w -t -A -c "SELECT id, nombre, precio FROM producto WHERE nombre LIKE 'PRUEBA%' ORDER BY id DESC LIMIT 5" 2>&1
    if ($LASTEXITCODE -ne 0) { throw "Error consultando productos: $value" }
    $results += "Productos de prueba: $($value -join ' / ')"
    $results | Set-Content -LiteralPath $output -Encoding UTF8
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
    $connected = $false
    for ($attempt = 1; $attempt -le 3; $attempt++) {
        $env:MYSQL_PWD = Read-Secret "Contraseña MySQL root (intento $attempt de 3)"
        $null = & $mysql -h localhost -P 3306 -u root -N -B -e 'SELECT 1' 2>&1
        if ($LASTEXITCODE -eq 0) { $connected = $true; break }
        Write-Host 'MySQL rechazó la clave. Puedes volver a intentarlo.'
    }
    if (!$connected) { throw 'MySQL rechazó las credenciales en los tres intentos.' }
    foreach ($pair in @('db_compras:compra','db_ventas:venta')) {
        $db,$table = $pair.Split(':')
        $value = & $mysql -h localhost -P 3306 -u root -D $db -N -B -e "SELECT count(*), coalesce(max(id),0) FROM $table" 2>&1
        if ($LASTEXITCODE -ne 0) { throw "Error MySQL $db / $table : $value" }
        $results += "MySQL $db.$table registros|max_id = $value"
    }
    $results | Set-Content -LiteralPath $output -Encoding UTF8
    $results | ForEach-Object { Write-Host $_ }
} catch {
    "Verificación incompleta: $($_.Exception.Message)" | Add-Content -LiteralPath $output -Encoding UTF8
    Write-Host $_.Exception.Message
} finally {
    Remove-Item Env:PGPASSWORD,Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
Read-Host 'Pulsa Enter para cerrar'
