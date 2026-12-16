$ErrorActionPreference = 'Stop'
function Read-Secret([string]$prompt) {
    $s = Read-Host $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
try {
    $pg = $null
    $mysql = 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe'
    $connected = $false
    for ($attempt=1; $attempt -le 3; $attempt++) {
        $my = Read-Secret "Contraseña MySQL root (intento $attempt de 3)"
        $env:MYSQL_PWD = $my
        $null = & $mysql -h localhost -P 3306 -u root -N -B -e 'SELECT 1' 2>&1
        if ($LASTEXITCODE -eq 0) { $connected = $true; break }
        Write-Host 'MySQL rechazó la contraseña. Inténtalo otra vez.'
    }
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    if (!$connected) { throw 'No se validó la contraseña MySQL. No se reinició ningún servicio.' }
    $services = [ordered]@{'ms-inventario'=8082;'ms-ventas'=8084;'ms-gateway'=8080}
    foreach ($name in $services.Keys) {
        $dir = Join-Path $PSScriptRoot $name
        $jar = Join-Path $dir "target-reservas/$name-0.0.1-SNAPSHOT.jar"
        if (!(Test-Path $jar)) { throw "No existe $jar" }
        $listener = Get-NetTCPConnection -LocalPort $services[$name] -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($listener) {
            $proc = Get-CimInstance Win32_Process -Filter "ProcessId=$($listener.OwningProcess)"
            if ($proc.CommandLine -like "*$name*target-reservas*") { Write-Host "$name ya usa reservas"; continue }
            if ($proc.Name -ne 'java.exe' -or $proc.CommandLine -notlike "*$name*") { throw "Proceso inesperado en $($services[$name])" }
            if ($name -eq 'ms-inventario' -and !$pg) { $pg = Read-Secret 'Contraseña PostgreSQL' }
            Stop-Process -Id $proc.ProcessId
            Start-Sleep 2
        }
        if ($name -eq 'ms-inventario' -and !$pg) { $pg = Read-Secret 'Contraseña PostgreSQL' }
        $env:DB_USER = if ($name -eq 'ms-ventas') { 'root' } else { 'postgres' }
        $env:DB_PASSWORD = if ($name -eq 'ms-ventas') { $my } else { $pg }
        Start-Process java -ArgumentList @('-jar', ('"'+$jar+'"')) -WorkingDirectory $dir -WindowStyle Hidden `
            -RedirectStandardOutput "$dir/inicio-reservas.log" -RedirectStandardError "$dir/inicio-reservas-error.log"
        $ready = $false
        for ($i=0; $i -lt 60; $i++) {
            Start-Sleep 2
            if (Get-NetTCPConnection -LocalPort $services[$name] -State Listen -ErrorAction SilentlyContinue) { $ready = $true; break }
        }
        if (!$ready) { throw "$name no inició. Revisa inicio-reservas.log" }
        Write-Host "$name iniciado"
    }
    Write-Host 'Reservas activas. Espera el registro en Eureka.'
} catch { Write-Host $_.Exception.Message -ForegroundColor Red }
finally {
    Remove-Item Env:DB_USER,Env:DB_PASSWORD -ErrorAction SilentlyContinue
    $pg = $null; $my = $null
}
Read-Host 'Pulsa Enter para cerrar'
