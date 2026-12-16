$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
$basic = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes('admin:admin-demo-2026'))
$headers = @{Authorization="Basic $basic"; Origin='http://localhost:4200'}
function Send-Api($method, $path, $body) {
    $params = @{ Uri="$base$path"; Method=$method; Headers=$headers; UseBasicParsing=$true; TimeoutSec=30 }
    if ($null -ne $body) {
        $params.ContentType = 'application/json'
        $params.Body = [Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 8 -Compress))
    }
    $response = Invoke-WebRequest @params
    Write-Host "$method $path => $($response.StatusCode)"
    if ($response.Content) { $response.Content | ConvertFrom-Json }
}
try {
    $session = Send-Api GET '/sesion' $null
    $stamp = Get-Date -Format 'yyyyMMddHHmmss'
    $product = Send-Api POST '/productos' @{nombre="PRUEBA $stamp"; descripcion='Prueba del flujo'; precio=10}
    $provider = Send-Api POST '/proveedores' @{nombre="Proveedor PRUEBA $stamp"; documento=$stamp; telefono='999999999'}
    $purchase = Send-Api POST '/compras' @{proveedorId=$provider.id; items=@(@{productoId=$product.id; cantidad=5})}
    Write-Host "Compra $($purchase.id) estado $($purchase.estado)"
    $sale = Send-Api POST '/ventas' @{cliente='Cliente PRUEBA'; items=@(@{productoId=$product.id; cantidad=2})}
    Write-Host "Venta $($sale.id) estado $($sale.estado)"
    $products = Send-Api GET '/productos' $null
    $purchases = Send-Api GET '/compras' $null
    $sales = Send-Api GET '/ventas' $null
    $stock = Send-Api GET '/inventario' $null
    $cash = Send-Api GET '/caja' $null
    Write-Host "Producto encontrado: $([bool]($products | Where-Object id -eq $product.id))"
    Write-Host "Compra encontrada: $([bool]($purchases | Where-Object id -eq $purchase.id))"
    Write-Host "Venta encontrada: $([bool]($sales | Where-Object id -eq $sale.id))"
    Write-Host ('Inventario: ' + (($stock | Where-Object productoId -eq $product.id) | ConvertTo-Json -Compress))
    Write-Host ('Caja: ' + (($cash | Where-Object { $_.referencia -in @("compras:$($purchase.id)","ventas:$($sale.id)") }) | ConvertTo-Json -Compress))
} catch {
    Write-Host "ERROR: $($_.Exception.Message)"
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
    exit 1
}
