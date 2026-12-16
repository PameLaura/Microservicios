param([switch]$Demo)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
if ($Demo) { $pair = 'admin:admin-demo-2026' } else {
    $cred = Get-Credential -UserName 'admin' -Message 'Acceso administrador del Gateway'
    $pair = $cred.GetNetworkCredential().UserName + ':' + $cred.GetNetworkCredential().Password
}
$headers = @{Authorization='Basic '+[Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($pair))}
$pair = $null
function Api($method, $path, $body) {
    $argsApi = @{Uri="$base$path"; Method=$method; Headers=$headers; UseBasicParsing=$true}
    if ($null -ne $body) {
        $argsApi.ContentType='application/json'
        $argsApi.Body=[Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 8 -Compress))
    }
    $r=Invoke-WebRequest @argsApi
    if ($r.Content) { $r.Content | ConvertFrom-Json }
}
$catalogo = [ordered]@{
    'Sillas'=@('Tiffany dorada','Chiavari blanca','Versalles velvet')
    'Mesas'=@('Redonda Luxury','Imperial','Dulces cristal')
    'Candelabros'=@('Imperial cristal','Candelabro alto','Portavelas dorado')
    'Iluminación'=@('Cortina LED','Guirnalda cálida','Lámpara vintage')
    'Arcos'=@('Arco floral','Arco geométrico','Arco romántico')
    'Pedestales'=@('Pedestal mármol','Columna dorada','Base hexagonal')
    'Flores artificiales'=@('Rosa champagne','Orquídea blanca','Bouquet de peonías')
    'Mantelería'=@('Mantel satinado','Camino de mesa','Funda elegante')
}
$categorias=@(Api GET '/categorias' $null)
$productos=@(Api GET '/productos' $null)
$n=0
foreach ($cat in $catalogo.Keys) {
    $categoria=$categorias | Where-Object nombre -eq $cat | Select-Object -First 1
    if (!$categoria) { $categoria=Api POST '/categorias' @{nombre=$cat} }
    foreach ($nombre in $catalogo[$cat]) {
        $n++; $sku='FESTA-DEMO-{0:D3}' -f $n
        if ($productos | Where-Object sku -eq $sku) { continue }
        $costo=25+($n*4); $precio=$costo+35
        $p=Api POST '/productos' @{nombre=$nombre; categoriaId=$categoria.id; sku=$sku;
            descripcion="Decoración para eventos · $cat"; costoCompra=$costo; precio=$precio; publicado=$true}
        Write-Host "Creado $sku (ID $($p.id))"
    }
}
if ($Demo) {
    $productos=@(Api GET '/productos' $null | Where-Object { $_.sku -like 'FESTA-DEMO-*' })
    $compras=@(Api GET '/compras' $null)
    if (!($compras | Where-Object documento -eq 'FESTA-DEMO-INICIAL')) {
        $proveedores=@(Api GET '/proveedores' $null)
        $proveedor=$proveedores | Where-Object documento -eq 'FESTADEMO' | Select-Object -First 1
        if (!$proveedor) { $proveedor=Api POST '/proveedores' @{nombre='Proveedor demostración FESTA';documento='FESTADEMO';telefono='999999999'} }
        $items=@($productos | ForEach-Object { @{productoId=$_.id;cantidad=20;costoUnitario=$_.costoCompra} })
        $compra=Api POST '/compras' @{proveedorId=$proveedor.id;documento='FESTA-DEMO-INICIAL';items=$items}
        Write-Host "Compra de demostración $($compra.id): $($compra.estado)"
    }
}
Write-Host 'Catálogo FESTA preparado.'
