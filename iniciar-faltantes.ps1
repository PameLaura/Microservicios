$ErrorActionPreference = 'Stop'
function Test-LocalPort([int]$port) {
    $c = [Net.Sockets.TcpClient]::new()
    try { $c.Connect('127.0.0.1',$port); return $true }
    catch [Net.Sockets.SocketException] { return $false }
    finally { $c.Dispose() }
}
function Read-Secret([string]$prompt) {
    $s = Read-Host $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
$pg = Read-Secret 'Contraseña PostgreSQL'
$my = Read-Secret 'Contraseña MySQL'
$services = [ordered]@{'ms-config-server'=7070;'ms-eureka-server'=8761;'ms-catalogo'=8081;
    'ms-proveedores'=8086;'ms-inventario'=8082;'ms-caja'=8085;'ms-compras'=8083;'ms-ventas'=8084;'ms-gateway'=8080}
try {
    foreach ($name in $services.Keys) {
        $port = $services[$name]
        if (Test-LocalPort $port) { Write-Host "$name ya está activo en $port"; continue }
        $folder = if ($name -in 'ms-catalogo','ms-ventas','ms-gateway','ms-inventario') { 'target-tienda' } elseif ($name -eq 'ms-eureka-server') { 'target' } elseif ($name -eq 'ms-compras') { 'target-vistas' } else { 'target-guides' }
        $jar = Join-Path $PSScriptRoot "$name/$folder/$name-0.0.1-SNAPSHOT.jar"
        if (!(Test-Path $jar)) { throw "No se encontró $jar" }
        $env:DB_USER = if ($name -in 'ms-compras','ms-ventas') { 'root' } else { 'postgres' }
        $env:DB_PASSWORD = if ($name -in 'ms-compras','ms-ventas') { $my } else { $pg }
        Start-Process java -ArgumentList @('-jar',('"' + $jar + '"')) -WorkingDirectory (Join-Path $PSScriptRoot $name) `
            -WindowStyle Hidden -RedirectStandardOutput "$PSScriptRoot/$name/inicio-local.log" `
            -RedirectStandardError "$PSScriptRoot/$name/inicio-local-error.log"
        for ($i=0; $i -lt 45 -and !(Test-LocalPort $port); $i++) { Start-Sleep 2 }
        if (!(Test-LocalPort $port)) { throw "$name no inició. Revisa su inicio-local.log" }
        Write-Host "$name iniciado en $port"
    }
    Write-Host 'Servicios listos. Espera el registro en Eureka y recarga Angular.'
} catch { Write-Host $_.Exception.Message -ForegroundColor Red }
finally {
    $pg = $null; $my = $null
    Remove-Item Env:DB_PASSWORD,Env:DB_USER -ErrorAction SilentlyContinue
}
Read-Host 'Pulsa Enter para cerrar esta ventana'
