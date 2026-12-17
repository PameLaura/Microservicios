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
    private final com.ejemplo.msinventario.repository.ReservaRepository reservas;
    public InventarioController(StockRepository repository, MovimientoStockRepository movimientos, ClienteServicios http,
            com.ejemplo.msinventario.repository.ReservaRepository reservas) {
        this.repository = repository; this.movimientos = movimientos; this.http = http; this.reservas = reservas;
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
    @DeleteMapping("/{productoId}") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void eliminar(@PathVariable Long productoId) {
        Stock fila = repository.bloquear(productoId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (fila.getCantidad() != 0 || reservas.existsByProductoIdAndEstado(productoId, "ACTIVA"))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede eliminar stock en cero y sin reservas activas");
        repository.delete(fila);
    }
    public record CantidadObjetivo(Integer cantidad) {}
    @PutMapping("/{productoId}") @Transactional
    public Stock establecer(@PathVariable Long productoId, @RequestBody CantidadObjetivo objetivo) {
        if (objetivo.cantidad() == null || objetivo.cantidad() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cantidad inválida");
        http.get("ms-catalogo", "/productos/" + productoId, Void.class);
        Stock fila = repository.bloquear(productoId).orElseGet(() -> {
            Stock nuevo = new Stock(); nuevo.setProductoId(productoId); nuevo.setCantidad(0); return nuevo;
        });
        int diferencia = objetivo.cantidad() - fila.getCantidad();
        fila.setCantidad(objetivo.cantidad());
        Stock guardado = repository.save(fila);
        if (diferencia != 0) movimientos.save(new MovimientoStock(productoId, Math.abs(diferencia),
            diferencia > 0 ? "ENTRADA" : "SALIDA"));
        return guardado;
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
