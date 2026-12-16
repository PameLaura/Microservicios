param([int]$ProductoId = 15)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
$auth = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes('admin:admin-demo-2026'))
$headers = @{Authorization="Basic $auth"}
function Api($metodo, $ruta, $objeto) {
    $parametros = @{Uri="$base$ruta"; Method=$metodo; Headers=$headers; TimeoutSec=90}
    if ($null -ne $objeto) {
        $parametros.ContentType = 'application/json'
        $parametros.Body = [Text.Encoding]::UTF8.GetBytes(($objeto | ConvertTo-Json -Depth 8 -Compress))
    }
    Invoke-RestMethod @parametros
}
$producto = Api GET "/productos/$ProductoId" $null
if (!$producto.sku -or $producto.sku -notlike 'FESTA-*') { throw 'Selecciona un producto de demostración FESTA.' }
$antes = Api GET "/inventario/$ProductoId" $null
if ($antes.cantidad -lt 1) { throw 'No hay stock para la simulación.' }
$reserva = Api POST '/inventario/reservas' @{productoId=$ProductoId; cantidad=1}
try {
    $venta = Api POST '/ventas/carrito' @{
        cliente='Simulación FESTA'; medioPago='EFECTIVO'; entrega='RECOJO'
        items=@(@{productoId=$ProductoId; cantidad=1; reservaToken=$reserva.token})
    }
} catch {
    Write-Host 'La venta requiere revisión. Consulta ventas e inventario antes de repetirla.'
    throw
}
$despues = Api GET "/inventario/$ProductoId" $null
Write-Host "$($producto.nombre) | venta $($venta.id) $($venta.estado) | stock $($antes.cantidad) -> $($despues.cantidad)"
if ($venta.estado -ne 'COMPLETADA' -or $despues.cantidad -ne ($antes.cantidad - 1)) {
    throw 'El resultado requiere revisión.'
}
