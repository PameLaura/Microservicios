$ErrorActionPreference = 'Stop'
$client = [System.Net.Sockets.TcpClient]::new()
try { $client.Connect('127.0.0.1',8087); throw 'El puerto 8087 ya está ocupado.' }
catch [System.Net.Sockets.SocketException] {}
finally { $client.Dispose() }
$jar = Join-Path $PSScriptRoot 'ms-catalogo/target-vistas/ms-catalogo-0.0.1-SNAPSHOT.jar'
if (!(Test-Path $jar)) { throw 'Compila ms-catalogo primero.' }
$secure = Read-Host 'Contraseña PostgreSQL' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$env:DB_USER = 'postgres'
$env:PORT = '8087'
try {
    & java -jar $jar
} finally {
    Remove-Item Env:DB_PASSWORD,Env:PORT -ErrorAction SilentlyContinue
}
