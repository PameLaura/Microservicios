$ErrorActionPreference = 'Stop'
$service = 'admin'
$identity = [Security.Principal.WindowsIdentity]::GetCurrent()
$principal = [Security.Principal.WindowsPrincipal]::new($identity)
if (!$principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)) { throw 'Se requieren permisos de administrador.' }
$svc = Get-CimInstance Win32_Service -Filter "Name='$service'"
if (!$svc -or $svc.PathName -notmatch 'MySQL Server 8\.4.*mysqld\.exe' -or $svc.StartName -notmatch 'NetworkService') {
    throw 'La configuración del servicio cambió. Se canceló el restablecimiento.'
}
$original = $svc.PathName
$first = Read-Host 'Nueva contraseña de root' -AsSecureString
$second = Read-Host 'Repite la contraseña' -AsSecureString
function Reveal-SecureString($secure) {
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
$password = Reveal-SecureString $first
if ($password.Length -lt 8 -or $password -cne (Reveal-SecureString $second)) { throw 'Las claves no coinciden o tienen menos de 8 caracteres.' }
$file = Join-Path 'C:\ProgramData\MySQL\MySQL Server 8.4' ("reset-" + [guid]::NewGuid().ToString() + '.sql')
$changed = $false
function Set-ServicePath([string]$value) {
    $current = Get-CimInstance Win32_Service -Filter "Name='$service'"
    $result = Invoke-CimMethod -InputObject $current -MethodName Change -Arguments @{ PathName = $value }
    if ($result.ReturnValue -ne 0) { throw "No se pudo cambiar la ruta: $($result.ReturnValue)" }
}
try {
    $null = New-Item -ItemType File -Path $file
    $acl = [Security.AccessControl.FileSecurity]::new()
    $acl.SetAccessRuleProtection($true, $false)
    foreach ($sidText in 'S-1-5-18','S-1-5-32-544','S-1-5-20') {
        $sid = [Security.Principal.SecurityIdentifier]::new($sidText)
        $acl.AddAccessRule([Security.AccessControl.FileSystemAccessRule]::new($sid, 'FullControl', 'Allow'))
    }
    Set-Acl -LiteralPath $file -AclObject $acl
    $escaped = $password.Replace('\\','\\\\').Replace("'","''")
    [IO.File]::WriteAllText($file, "ALTER USER 'root'@'localhost' IDENTIFIED BY '$escaped';`n", [Text.UTF8Encoding]::new($false))
    $password = $null; $escaped = $null
    Stop-Service -Name $service
    if ($original -notmatch ' admin\s*$') { throw 'La ruta del servicio no tiene el formato esperado.' }
    $temporary = $original -replace ' admin\s*$', (' --init-file="' + $file + '" admin')
    Set-ServicePath $temporary
    $changed = $true
    Start-Service -Name $service
    Write-Host 'MySQL inició con el archivo temporal. Restaurando la configuración.'
    Start-Sleep 3
} finally {
    if ($changed) {
        Stop-Service -Name $service -ErrorAction SilentlyContinue
        Set-ServicePath $original
    }
    Remove-Item -LiteralPath $file -ErrorAction SilentlyContinue
    Start-Service -Name $service
    Write-Host 'Configuración original restaurada. Comprueba la nueva clave con mysql -u root -p.'
    Read-Host 'Pulsa Enter para cerrar'
}
