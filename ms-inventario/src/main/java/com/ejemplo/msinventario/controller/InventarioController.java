package com.ejemplo.msinventario.controller;

import com.ejemplo.msinventario.entity.Stock;
import com.ejemplo.msinventario.repository.StockRepository;
import com.ejemplo.msinventario.repository.MovimientoStockRepository;
import com.ejemplo.msinventario.entity.MovimientoStock;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import com.ejemplo.msinventario.config.ClienteServicios;

@RestController @RequestMapping("/inventario")
public class InventarioController {
    private final StockRepository repository;
    private final MovimientoStockRepository movimientos;
    private final ClienteServicios http;
    public InventarioController(StockRepository repository, MovimientoStockRepository movimientos, ClienteServicios http) {
        this.repository = repository; this.movimientos = movimientos; this.http = http;
    }
    public record Ajuste(Long productoId, Integer cantidad, String tipo) {}
    @GetMapping public List<Stock> listar() { return repository.findAll(); }
    public record Disponibilidad(Long productoId, Integer cantidad) {}
    @GetMapping("/disponibilidad") public List<Disponibilidad> disponibilidad() {
        return repository.findAll().stream().map(s -> new Disponibilidad(s.getProductoId(), s.getCantidad())).toList();
    }
    @GetMapping("/movimientos") public List<MovimientoStock> movimientos() { return movimientos.findAll(); }
    @GetMapping("/{productoId}") public Stock buscar(@PathVariable Long productoId) {
        return repository.findAll().stream().filter(s -> s.getProductoId().equals(productoId)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping("/ajustes") @Transactional public Stock ajustar(@RequestBody Ajuste a) {
        if (a.productoId() == null || a.cantidad() == null || a.cantidad() <= 0 ||
            !("ENTRADA".equals(a.tipo()) || "SALIDA".equals(a.tipo())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ajuste inválido");
        http.get("ms-catalogo", "/productos/" + a.productoId(), Void.class);
        Stock stock = repository.bloquear(a.productoId()).orElseGet(() -> {
            Stock nuevo = new Stock(); nuevo.setProductoId(a.productoId()); nuevo.setCantidad(0); return nuevo;
        });
        long cantidad = (long)stock.getCantidad() + ("ENTRADA".equals(a.tipo()) ? a.cantidad() : -a.cantidad());
        if (cantidad < 0 || cantidad > Integer.MAX_VALUE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente o inválido");
        stock.setCantidad((int)cantidad);
        Stock guardado = repository.save(stock);
        movimientos.save(new MovimientoStock(a.productoId(), a.cantidad(), a.tipo()));
        return guardado;
    }
}
