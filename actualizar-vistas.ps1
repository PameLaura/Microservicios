$ErrorActionPreference = 'Stop'
function Read-Secret([string]$prompt) {
    $s = Read-Host $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
try {
    $pg = Read-Secret 'Contraseña PostgreSQL'
    $my = Read-Secret 'Contraseña MySQL root'
    $env:PGPASSWORD = $pg
    $null = & 'C:\Program Files\PostgreSQL\17\bin\psql.exe' -h localhost -U postgres -d db_catalogo -w -t -A -c 'SELECT 1' 2>&1
    if ($LASTEXITCODE -ne 0) { throw 'PostgreSQL rechazó la clave. No se reinició ningún servicio.' }
    $env:MYSQL_PWD = $my
    $null = & 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe' -h localhost -u root -D db_ventas -N -B -e 'SELECT 1' 2>&1
    if ($LASTEXITCODE -ne 0) { throw 'MySQL rechazó la clave. No se reinició ningún servicio.' }
    Remove-Item Env:PGPASSWORD,Env:MYSQL_PWD -ErrorAction SilentlyContinue
    $services = [ordered]@{
        'ms-catalogo'=@(8081,'target-vistas'); 'ms-inventario'=@(8082,'target-reservas');
        'ms-compras'=@(8083,'target-vistas'); 'ms-ventas'=@(8084,'target-vistas');
        'ms-gateway'=@(8080,'target-reservas')
    }
    foreach ($name in $services.Keys) {
        $port,$folder = $services[$name]
        $dir = Join-Path $PSScriptRoot $name
        $jar = Join-Path $dir "$folder/$name-0.0.1-SNAPSHOT.jar"
        if (!(Test-Path $jar)) { throw "Falta $jar" }
        $listener = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($listener) {
            $proc = Get-CimInstance Win32_Process -Filter "ProcessId=$($listener.OwningProcess)"
            if ($proc.Name -ne 'java.exe' -or $proc.CommandLine -notlike "*$name*") { throw "Proceso inesperado en $port" }
            if ($proc.CommandLine -like "*$name*$folder*") { Write-Host "$name ya está actualizado"; continue }
            Stop-Process -Id $proc.ProcessId
            Start-Sleep 2
        }
        $env:DB_USER = if ($name -in 'ms-compras','ms-ventas') { 'root' } else { 'postgres' }
        $env:DB_PASSWORD = if ($name -in 'ms-compras','ms-ventas') { $my } else { $pg }
        Start-Process java -ArgumentList @('-jar', ('"'+$jar+'"')) -WorkingDirectory $dir -WindowStyle Hidden `
            -RedirectStandardOutput "$dir/inicio-vistas.log" -RedirectStandardError "$dir/inicio-vistas-error.log"
        $ready = $false
        for ($i=0; $i -lt 75; $i++) {
            Start-Sleep 2
            if (Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue) { $ready = $true; break }
        }
        if (!$ready) { throw "$name no inició. Revisa inicio-vistas.log" }
        Write-Host "$name iniciado en $port"
    }
    Write-Host 'Vistas y servicios actualizados. Espera el registro en Eureka.'
} catch { Write-Host $_.Exception.Message -ForegroundColor Red }
finally {
    Remove-Item Env:DB_USER,Env:DB_PASSWORD,Env:PGPASSWORD,Env:MYSQL_PWD -ErrorAction SilentlyContinue
    $pg = $null; $my = $null
}
Read-Host 'Pulsa Enter para cerrar'
