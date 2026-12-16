param([switch]$Ventana)
$ErrorActionPreference = 'Stop'
if ($Ventana) { Add-Type -AssemblyName System.Windows.Forms; Add-Type -AssemblyName System.Drawing }
function Leer-Clave([string]$mensaje) {
    if ($Ventana) {
        $form = New-Object System.Windows.Forms.Form
        $form.Text = 'FESTA IMPORT · Activar servicios'
        $form.Size = New-Object System.Drawing.Size(420,170)
        $form.StartPosition = 'CenterScreen'
        $form.TopMost = $true
        $etiqueta = New-Object System.Windows.Forms.Label
        $etiqueta.Text = $mensaje
        $etiqueta.Location = New-Object System.Drawing.Point(20,15)
        $etiqueta.AutoSize = $true
        $entrada = New-Object System.Windows.Forms.TextBox
        $entrada.Location = New-Object System.Drawing.Point(20,42)
        $entrada.Size = New-Object System.Drawing.Size(360,25)
        $entrada.UseSystemPasswordChar = $true
        $aceptar = New-Object System.Windows.Forms.Button
        $aceptar.Text = 'Continuar'
        $aceptar.Location = New-Object System.Drawing.Point(275,80)
        $aceptar.DialogResult = [System.Windows.Forms.DialogResult]::OK
        $form.Controls.AddRange(@($etiqueta,$entrada,$aceptar))
        $form.AcceptButton = $aceptar
        if ($form.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) { throw 'Activación cancelada.' }
        $valor = $entrada.Text
        $entrada.Clear(); $form.Dispose()
        return $valor
    }
    $segura = Read-Host $mensaje -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
function Puerto-Activo([int]$puerto) {
    $c = [Net.Sockets.TcpClient]::new()
    try { $c.Connect('127.0.0.1', $puerto); return $true }
    catch [Net.Sockets.SocketException] { return $false }
    finally { $c.Dispose() }
}
try {
    $plan = @(
        @{Nombre='ms-catalogo'; Puerto=8081; BD='postgres'},
        @{Nombre='ms-catalogo'; Puerto=8087; BD='postgres'},
        @{Nombre='ms-inventario'; Puerto=8082; BD='postgres'},
        @{Nombre='ms-ventas'; Puerto=8084; BD='root'},
        @{Nombre='ms-gateway'; Puerto=8080; BD=''}
    )
    foreach ($s in $plan) {
        $s.Jar = Join-Path $PSScriptRoot "$($s.Nombre)/target-tienda/$($s.Nombre)-0.0.1-SNAPSHOT.jar"
        if (!(Test-Path -LiteralPath $s.Jar)) { throw "Falta $($s.Jar)" }
        $s.IdAnterior = $null
        $conexion = Get-NetTCPConnection -LocalPort $s.Puerto -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conexion) {
            $proceso = Get-CimInstance Win32_Process -Filter "ProcessId=$($conexion.OwningProcess)"
            if ($proceso.Name -ne 'java.exe' -or $proceso.CommandLine -notlike "*$($s.Nombre)*.jar*") {
                throw "El puerto $($s.Puerto) pertenece a otro proceso. No se modificó."
            }
            $s.IdAnterior = $proceso.ProcessId
        }
    }
    $pg = Leer-Clave 'Contraseña PostgreSQL'
    $my = Leer-Clave 'Contraseña MySQL root'
    if ([string]::IsNullOrWhiteSpace($pg) -or [string]::IsNullOrWhiteSpace($my)) { throw 'Se requieren ambas claves.' }
    $psql = 'C:/Program Files/PostgreSQL/17/bin/psql.exe'
    $mysql = 'C:/Program Files/MySQL/MySQL Server 8.4/bin/mysql.exe'
    if (!(Test-Path $psql) -or !(Test-Path $mysql)) { throw 'No se encontraron los clientes de PostgreSQL 17 y MySQL 8.4.' }
    $env:PGPASSWORD = $pg
    & $psql -h 127.0.0.1 -U postgres -d db_catalogo -w -c 'SELECT 1' *> $null
    if ($LASTEXITCODE -ne 0) { throw 'PostgreSQL rechazó la conexión. No se reinició nada.' }
    $env:MYSQL_PWD = $my
    & $mysql -h 127.0.0.1 -u root -D db_ventas -e 'SELECT 1' *> $null
    if ($LASTEXITCODE -ne 0) { throw 'MySQL rechazó la conexión. No se reinició nada.' }
    Remove-Item Env:PGPASSWORD,Env:MYSQL_PWD -ErrorAction SilentlyContinue
    foreach ($s in $plan) {
        Write-Host "Actualizando $($s.Nombre) en $($s.Puerto)..."
        if ($s.IdAnterior) { Stop-Process -Id $s.IdAnterior; Start-Sleep 2 }
        $env:PORT = [string]$s.Puerto
        if ($s.BD) {
            $env:DB_USER = $s.BD
            $env:DB_PASSWORD = if ($s.BD -eq 'root') { $my } else { $pg }
        } else { Remove-Item Env:DB_USER,Env:DB_PASSWORD -ErrorAction SilentlyContinue }
        $salida = Join-Path $PSScriptRoot "$($s.Nombre)/tienda-$($s.Puerto).log"
        $errores = Join-Path $PSScriptRoot "$($s.Nombre)/tienda-$($s.Puerto)-error.log"
        Start-Process java -ArgumentList @('-jar', ('"' + $s.Jar + '"')) -WorkingDirectory (Join-Path $PSScriptRoot $s.Nombre) -WindowStyle Hidden -RedirectStandardOutput $salida -RedirectStandardError $errores
        for ($i=0; $i -lt 60 -and !(Puerto-Activo $s.Puerto); $i++) { Start-Sleep 2 }
        if (!(Puerto-Activo $s.Puerto)) { throw "No inició $($s.Nombre). Revisa $salida" }
    }
    $resultado = 'Servicios actualizados. Abre http://localhost:4200 y pulsa Ctrl+F5.'
    Write-Host $resultado -ForegroundColor Green
} catch { $resultado = $_.Exception.Message; Write-Host $resultado -ForegroundColor Red }
finally {
    $pg = $null; $my = $null
    Remove-Item Env:DB_PASSWORD,Env:DB_USER,Env:PORT,Env:PGPASSWORD,Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
if ($Ventana) {
    [System.Windows.Forms.MessageBox]::Show($resultado, 'FESTA IMPORT') | Out-Null
} else { Read-Host 'Pulsa Enter para cerrar' }
