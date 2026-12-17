param([switch]$Ventana)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

function Leer-Clave([string]$mensaje) {
    $f = New-Object System.Windows.Forms.Form
    $f.Text = 'FESTA IMPORT'
    $f.Size = New-Object System.Drawing.Size(420,170)
    $f.StartPosition = 'CenterScreen'
    $f.TopMost = $true
    $l = New-Object System.Windows.Forms.Label
    $l.Text = $mensaje
    $l.Location = New-Object System.Drawing.Point(20,15)
    $l.AutoSize = $true
    $t = New-Object System.Windows.Forms.TextBox
    $t.Location = New-Object System.Drawing.Point(20,42)
    $t.Size = New-Object System.Drawing.Size(360,25)
    $t.UseSystemPasswordChar = $true
    $b = New-Object System.Windows.Forms.Button
    $b.Text = 'Continuar'
    $b.Location = New-Object System.Drawing.Point(275,80)
    $b.DialogResult = [System.Windows.Forms.DialogResult]::OK
    $f.Controls.AddRange(@($l,$t,$b))
    $f.AcceptButton = $b
    try {
        if ($f.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) { throw 'Inicio cancelado.' }
        return $t.Text
    } finally { $t.Clear(); $f.Dispose() }
}
function Puerto-Activo([int]$p) {
    $c = New-Object Net.Sockets.TcpClient
    try {
        $a = $c.BeginConnect('127.0.0.1',$p,$null,$null)
        if (!$a.AsyncWaitHandle.WaitOne(500)) { return $false }
        $c.EndConnect($a)
        return $true
    } catch { return $false } finally { $c.Dispose() }
}
try {
    $servicios = @(
        @{N='ms-config-server'; P=7070; F='target-guides'; U=''},
        @{N='ms-eureka-server'; P=8761; F='target'; U=''},
        @{N='ms-catalogo'; P=8081; F='target-fotos'; U='postgres'},
        @{N='ms-catalogo'; P=8087; F='target-fotos'; U='postgres'},
        @{N='ms-proveedores'; P=8086; F='target-guides'; U='postgres'},
        @{N='ms-inventario'; P=8082; F='target-inventario-crud'; U='postgres'},
        @{N='ms-caja'; P=8085; F='target-guides'; U='postgres'},
        @{N='ms-compras'; P=8083; F='target-vistas'; U='root'},
        @{N='ms-ventas'; P=8084; F='target-invitado'; U='root'},
        @{N='ms-gateway'; P=8080; F='target-invitado'; U=''}
    )
    foreach ($s in $servicios) {
        $s.Jar = Join-Path $PSScriptRoot "$($s.N)/$($s.F)/$($s.N)-0.0.1-SNAPSHOT.jar"
        if (!(Test-Path -LiteralPath $s.Jar)) { throw "Falta compilar $($s.N): $($s.Jar)" }
    }
    $pg = Leer-Clave 'Contraseña de PostgreSQL'
    $my = Leer-Clave 'Contraseña de MySQL (root)'
    if (!$pg -or !$my) { throw 'Se necesitan ambas contraseñas.' }
    foreach ($s in $servicios) {
        if (Puerto-Activo $s.P) { continue }
        $env:PORT = [string]$s.P
        if ($s.U) {
            $env:DB_USER = $s.U
            $env:DB_PASSWORD = if ($s.U -eq 'root') { $my } else { $pg }
        } else { Remove-Item Env:DB_USER,Env:DB_PASSWORD -ErrorAction SilentlyContinue }
        $dir = Join-Path $PSScriptRoot $s.N
        $proc = Start-Process java -ArgumentList @('-Deureka.instance.hostname=localhost','-Deureka.instance.prefer-ip-address=false','-jar',('"' + $s.Jar + '"')) -WorkingDirectory $dir -WindowStyle Hidden -RedirectStandardOutput "$dir/inicio-festa-$($s.P).log" -RedirectStandardError "$dir/inicio-festa-$($s.P)-error.log" -PassThru
        $limite = (Get-Date).AddMinutes(5)
        while (!(Puerto-Activo $s.P)) {
            if ($proc.HasExited -or (Get-Date) -gt $limite) { throw "No inició $($s.N). Revisa inicio-festa-$($s.P).log en $dir" }
            Start-Sleep 2
        }
    }
    if (!(Puerto-Activo 4200)) {
        $front = Join-Path (Split-Path $PSScriptRoot -Parent) 'frontend-importadora'
        Remove-Item Env:PORT -ErrorAction SilentlyContinue
        Start-Process cmd.exe -ArgumentList '/c npm.cmd start -- --host localhost --port 4200' -WorkingDirectory $front -WindowStyle Hidden -RedirectStandardOutput "$front/inicio-festa.log" -RedirectStandardError "$front/inicio-festa-error.log"
    }
    $resultado = 'Servicios iniciados. Abre http://localhost:4200 y recarga con Ctrl+F5.'
} catch { $resultado = $_.Exception.Message }
finally {
    $pg = $null; $my = $null
    Remove-Item Env:DB_USER,Env:DB_PASSWORD,Env:PORT -ErrorAction SilentlyContinue
}
if ($Ventana) { [System.Windows.Forms.MessageBox]::Show($resultado,'FESTA IMPORT') | Out-Null }
else { Write-Host $resultado }
