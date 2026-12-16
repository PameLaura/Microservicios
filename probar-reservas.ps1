$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Net.Http
$base = 'http://localhost:8080'
function Auth($user, $password) {
    'Basic ' + [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("$user`:$password"))
}
$admin = Auth 'admin' 'admin-demo-2026'
$cliente = Auth 'cliente' 'cliente-demo-2026'
function Api($method, $path, $body, $auth) {
    $p = @{ Uri="$base$path"; Method=$method; Headers=@{Authorization=$auth}; UseBasicParsing=$true; TimeoutSec=30 }
    if ($null -ne $body) { $p.ContentType='application/json'; $p.Body=($body | ConvertTo-Json -Depth 8 -Compress) }
    $r = Invoke-WebRequest @p
    if ($r.Content) { $r.Content | ConvertFrom-Json }
}
$stamp = Get-Date -Format 'yyyyMMddHHmmss'
$producto = Api POST '/productos' @{nombre="PRUEBA RESERVA $stamp";descripcion='Prueba de concurrencia';precio=10} $admin
$proveedor = Api POST '/proveedores' @{nombre="PRUEBA RESERVA $stamp";documento=$stamp;telefono='999999999'} $admin
$compra = Api POST '/compras' @{proveedorId=$proveedor.id;items=@(@{productoId=$producto.id;cantidad=1})} $admin
Write-Host "Producto $($producto.id), compra $($compra.id), stock inicial 1"
$http = [System.Net.Http.HttpClient]::new()
function Request-Reserva($auth) {
    $req = [System.Net.Http.HttpRequestMessage]::new([System.Net.Http.HttpMethod]::Post, "$base/inventario/reservas")
    $req.Headers.TryAddWithoutValidation('Authorization', $auth) | Out-Null
    $json = @{productoId=$producto.id;cantidad=1} | ConvertTo-Json -Compress
    $req.Content = [System.Net.Http.StringContent]::new($json, [Text.Encoding]::UTF8, 'application/json')
    $http.SendAsync($req)
}
try {
    $tasks = [System.Threading.Tasks.Task[]]@((Request-Reserva $admin), (Request-Reserva $cliente))
    [System.Threading.Tasks.Task]::WhenAll($tasks).GetAwaiter().GetResult() | Out-Null
    $responses = @($tasks | ForEach-Object { $_.Result })
    Write-Host "Reservas simultáneas HTTP: $([int]$responses[0].StatusCode), $([int]$responses[1].StatusCode)"
    $won = @($responses | Where-Object {[int]$_.StatusCode -eq 201})
    $lost = @($responses | Where-Object {[int]$_.StatusCode -eq 409})
    if ($won.Count -ne 1 -or $lost.Count -ne 1) { throw 'Resultado de concurrencia inesperado' }
    $reserva = $won[0].Content.ReadAsStringAsync().Result | ConvertFrom-Json
    Api DELETE "/inventario/reservas/$($reserva.token)" $null $cliente
    $stock = Api GET "/inventario/$($producto.id)" $null $admin
    Write-Host "Stock tras cancelar: $($stock.cantidad)"
    $r = Api POST '/inventario/reservas' @{productoId=$producto.id;cantidad=1} $cliente
    $venta = Api POST '/ventas/carrito' @{cliente='PRUEBA RESERVA';items=@(@{productoId=$producto.id;cantidad=1;reservaToken=$r.token})} $cliente
    $stock = Api GET "/inventario/$($producto.id)" $null $admin
    Write-Host "Venta $($venta.id): $($venta.estado), stock final $($stock.cantidad)"
    if ($stock.cantidad -ne 0 -or $venta.estado -ne 'COMPLETADA') { throw 'Resultado de venta inesperado' }
} finally { $http.Dispose() }
