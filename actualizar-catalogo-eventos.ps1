$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8081'
$basic = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes('admin:admin-demo-2026'))
$headers = @{Authorization="Basic $basic"}
$productos = Invoke-RestMethod "$base/productos" -TimeoutSec 30
$respaldo = Join-Path $PSScriptRoot ("catalogo-antes-eventos-" + (Get-Date -Format 'yyyyMMdd-HHmmss') + ".json")
$productos | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath $respaldo -Encoding UTF8
$fotos = @(12210177,12379606,12210177,17001754,13045656,34542767,34278806,13692244,5038747,37975403,19986477,18573153,34808249,24023468,27783738,4717554,6394545,2962140,3782745,6431875,29713848,14703711,29040991,30539610)
$nombres = @('Silla Tiffany dorada','Silla Chiavari blanca','Silla Versalles velvet','Mesa redonda Luxury','Mesa imperial','Mesa de dulces cristal','Candelabro imperial cristal','Candelabro alto','Portavelas dorado','Cortina LED','Guirnalda cálida','Lámpara vintage','Arco floral','Arco geométrico','Arco romántico','Pedestal mármol','Columna dorada','Base hexagonal','Rosa champagne artificial','Orquídea blanca artificial','Bouquet de peonías artificiales','Mantel satinado','Camino de mesa','Funda de silla elegante')
foreach ($p in $productos) {
    $cambio = $false
    if ($p.sku -match '^FESTA-DEMO-(\d{3})$') {
        $indice = [int]$Matches[1] - 1
        if ($indice -ge 0 -and $indice -lt $fotos.Count) {
            if (!$p.fotoUrl) {
                $idFoto = $fotos[$indice]
                $p | Add-Member -NotePropertyName fotoUrl -NotePropertyValue "https://images.pexels.com/photos/$idFoto/pexels-photo-$idFoto.jpeg" -Force
                $cambio = $true
            }
            if ($p.nombre -ne $nombres[$indice]) { $p.nombre = $nombres[$indice]; $cambio = $true }
        }
    } elseif ($p.nombre -match '^(teclado|mouse|prueba)(\s|$)' -and $p.publicado -ne $false) {
        $p | Add-Member -NotePropertyName publicado -NotePropertyValue $false -Force
        $cambio = $true
    }
    if ($cambio) {
        $body = [Text.Encoding]::UTF8.GetBytes(($p | ConvertTo-Json -Depth 12 -Compress))
        Invoke-RestMethod "$base/productos/$($p.id)" -Method Put -Headers $headers -ContentType 'application/json' -Body $body -TimeoutSec 30 | Out-Null
        Write-Host "Actualizado $($p.id) $($p.nombre)"
    }
}
Write-Host "Respaldo $respaldo"

$categorias = Invoke-RestMethod "$base/categorias" -TimeoutSec 30
$globos = $categorias | Where-Object nombre -eq 'Globos' | Select-Object -First 1
if (!$globos) {
    $globos = Invoke-RestMethod "$base/categorias" -Method Post -Headers $headers -ContentType 'application/json' -Body '{"nombre":"Globos"}'
}
$nuevos = @(
    @{sku='FESTA-GLO-001'; nombre='Arreglo de globos dorados y champagne'; precio=45},
    @{sku='FESTA-GLO-002'; nombre='Bouquet de globos rosa'; precio=38},
    @{sku='FESTA-GLO-003'; nombre='Ramo de globos azules'; precio=38}
)
$actuales = Invoke-RestMethod "$base/productos" -TimeoutSec 30
foreach ($n in $nuevos) {
    $p = $actuales | Where-Object sku -eq $n.sku | Select-Object -First 1
    if (!$p) {
        $n.categoriaId = $globos.id
        $n.publicado = $true
        $n.descripcion = 'Decoración para matrimonios, quinceaños y recepciones. Producto de demostración.'
        $cuerpo = [Text.Encoding]::UTF8.GetBytes(($n | ConvertTo-Json -Compress))
        $p = Invoke-RestMethod "$base/productos" -Method Post -Headers $headers -ContentType 'application/json' -Body $cuerpo
        Write-Host "Creado $($p.nombre)"
    }
    $stock = Invoke-RestMethod 'http://localhost:8082/inventario/disponibilidad'
    if (!($stock | Where-Object productoId -eq $p.id)) {
        $ajuste = @{productoId=$p.id; cantidad=20; tipo='ENTRADA'} | ConvertTo-Json -Compress
        Invoke-RestMethod 'http://localhost:8082/inventario/ajustes' -Method Post -Headers $headers -ContentType 'application/json' -Body $ajuste | Out-Null
    }
}
