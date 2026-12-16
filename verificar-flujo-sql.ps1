$ErrorActionPreference = 'Stop'
$salida = Join-Path $PSScriptRoot 'resultado-flujo-sql.txt'
$psql = 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe'
function Leer-Clave($mensaje) {
    $s=Read-Host $mensaje -AsSecureString
    $p=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($p) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($p) }
}
try {
    $lineas=@("Verificación SQL $(Get-Date -Format s)")
    $env:PGPASSWORD=Leer-Clave 'Contraseña PostgreSQL'
    foreach($q in @(
        @('db_catalogo','SELECT id,nombre,precio FROM producto WHERE id=41'),
        @('db_inventario','SELECT producto_id,cantidad FROM stock WHERE producto_id=41'),
        @('db_caja',"SELECT tipo,monto,referencia FROM movimientocaja WHERE referencia IN ('compras:13','ventas:12')"),
        @('db_proveedores','SELECT id,nombre FROM proveedor ORDER BY id DESC LIMIT 3')
    )) {
        $db,$sql=$q
        $v=& $psql -h localhost -U postgres -d $db -w -t -A -c $sql 2>&1
        if ($LASTEXITCODE -ne 0) { throw "Error en $db : $v" }
        $lineas+="PostgreSQL $db : $($v -join ' / ')"
    }
    Remove-Item Env:PGPASSWORD
    $env:MYSQL_PWD=Leer-Clave 'Contraseña MySQL root'
    foreach($q in @(
        @('db_compras','SELECT id,estado,total FROM compra WHERE id=13'),
        @('db_ventas','SELECT id,estado,total FROM venta WHERE id=12')
    )) {
        $db,$sql=$q
        $v=& $mysql -h localhost -u root -D $db -N -B -e $sql 2>&1
        if ($LASTEXITCODE -ne 0) { throw "Error en $db : $v" }
        $lineas+="MySQL $db : $($v -join ' / ')"
    }
    $lineas | Set-Content -LiteralPath $salida -Encoding UTF8
    $lineas | ForEach-Object { Write-Host $_ }
} catch { Write-Host $_.Exception.Message; $_.Exception.Message | Add-Content -LiteralPath $salida }
finally { Remove-Item Env:PGPASSWORD,Env:MYSQL_PWD -ErrorAction SilentlyContinue }
Read-Host 'Pulsa Enter para cerrar'
