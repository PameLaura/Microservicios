$ErrorActionPreference = 'Stop'
$secure = Read-Host 'Contraseña MySQL' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$env:DB_USER = 'root'
try {
    $targets = @{}
    foreach ($name in 'ms-compras','ms-ventas') {
        $pattern = [regex]::Escape("$name-0.0.1-SNAPSHOT.jar")
        $matches = @(Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object {
            $_.CommandLine -match $pattern -and $_.CommandLine -notmatch 'target-fixed'
        })
        if ($matches.Count -ne 1) { throw "Se esperaba un proceso para $name; encontrados $($matches.Count)." }
        $jar = Join-Path $PSScriptRoot "$name/target-fixed/$name-0.0.1-SNAPSHOT.jar"
        if (!(Test-Path $jar)) { throw "Falta $jar" }
        $targets[$name] = @{ Id = $matches[0].ProcessId; Jar = $jar }
    }
    foreach ($name in 'ms-compras','ms-ventas') {
        Stop-Process -Id $targets[$name].Id
        $jar = $targets[$name].Jar
        Start-Process java -ArgumentList @('-jar', ('"' + $jar + '"')) -WindowStyle Hidden `
            -RedirectStandardOutput "$PSScriptRoot/$name/reinicio.log" `
            -RedirectStandardError "$PSScriptRoot/$name/reinicio-error.log"
        Write-Host "$name iniciado con la corrección."
    }
} catch { Write-Host $_.Exception.Message -ForegroundColor Red }
finally { Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue }
Read-Host 'Pulsa Enter para cerrar'
