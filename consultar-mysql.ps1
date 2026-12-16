$ErrorActionPreference = 'Stop'
$out = Join-Path $PSScriptRoot 'diagnostico-mysql.txt'
try {
    $rows = Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'" | ForEach-Object {
        $cmd = $_.CommandLine
        $flags = [regex]::Matches([string]$cmd, '(?i)--defaults-file=(?:"[^"]+"|.*?\.ini)') | ForEach-Object Value
        "PID $($_.ProcessId) | Padre $($_.ParentProcessId) | $($_.ExecutablePath) | $($flags -join ' ')"
    }
    $rows | Set-Content -LiteralPath $out -Encoding UTF8
} catch {
    "Error: $($_.Exception.Message)" | Set-Content -LiteralPath $out -Encoding UTF8
}
