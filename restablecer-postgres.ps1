$ErrorActionPreference = 'Stop'
$identity = [Security.Principal.WindowsIdentity]::GetCurrent()
$principal = [Security.Principal.WindowsPrincipal]::new($identity)
if (!$principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)) {
    throw 'Ejecuta este script como administrador.'
}
$data = 'C:\Program Files\PostgreSQL\17\data'
$hba = Join-Path $data 'pg_hba.conf'
$backup = Join-Path $data ("pg_hba.reset-" + [guid]::NewGuid().ToString() + ".bak")
$psql = 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
$service = 'postgresql-x64-17'
if (!(Test-Path $hba) -or !(Test-Path $psql)) { throw 'No se encontró PostgreSQL 17.' }
$original = [IO.File]::ReadAllBytes($hba)
[IO.File]::WriteAllBytes($backup, $original)
try {
    $prefix = [Text.Encoding]::ASCII.GetBytes("host postgres postgres 127.0.0.1/32 trust`r`n")
    [IO.File]::WriteAllBytes($hba, [byte[]]($prefix + $original))
    Restart-Service -Name $service -ErrorAction Stop
    Write-Host 'Escribe la nueva contraseña dos veces. No se mostrará en pantalla.'
    & $psql -h 127.0.0.1 -p 5432 -U postgres -d postgres -c '\password postgres'
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo cambiar la contraseña.' }
    Write-Host 'Contraseña actualizada.'
} finally {
    [IO.File]::WriteAllBytes($hba, $original)
    Restart-Service -Name $service -ErrorAction Stop
    Remove-Item -LiteralPath $backup
    Write-Host 'Autenticación original restaurada.'
    Read-Host 'Pulsa Enter para cerrar'
}
