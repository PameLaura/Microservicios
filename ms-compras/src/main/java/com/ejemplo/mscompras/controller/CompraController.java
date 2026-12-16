package com.ejemplo.mscompras.controller;

import com.ejemplo.mscompras.entity.*;
import com.ejemplo.mscompras.repository.CompraRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.ejemplo.mscompras.config.ClienteServicios;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/compras")
public class CompraController {
    public record Item(Long productoId, Integer cantidad, BigDecimal costoUnitario) {}
    public record Solicitud(Long proveedorId, List<Item> items, String documento) {}
    public record Producto(Long id, String nombre, String descripcion, BigDecimal precio, BigDecimal costoCompra) {}
    public record Ajuste(Long productoId, Integer cantidad, String tipo) {}
    public record Caja(String tipo, BigDecimal monto, String referencia) {}
    private final CompraRepository repository;
    private final ClienteServicios http;
    public CompraController(CompraRepository repository, ClienteServicios http) {
        this.repository = repository; this.http = http;
    }
    @GetMapping public List<Compra> listar() { return repository.findAll(); }
    @GetMapping("/{id}") public Compra buscar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private void ajustar(Item item, String tipo) {
        http.post("ms-inventario", "/inventario/ajustes", new Ajuste(item.productoId(), item.cantidad(), tipo));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Compra registrar(@RequestBody Solicitud solicitud) {
        if (solicitud.items() == null || solicitud.items().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requieren productos");
        if (solicitud.proveedorId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Proveedor requerido");
        if (solicitud.documento() != null && solicitud.documento().length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Documento demasiado largo");
        http.get("ms-proveedores", "/proveedores/" + solicitud.proveedorId(), Void.class);
        var detalles = new ArrayList<DetalleCompra>();
        var ids = new HashSet<Long>();
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : solicitud.items()) {
            if (item == null || item.productoId() == null || item.cantidad() == null || item.cantidad() <= 0 || !ids.add(item.productoId()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto o cantidad inválidos o repetidos");
            Producto p = http.get("ms-catalogo", "/productos/" + item.productoId(), Producto.class);
            if (p == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
            BigDecimal costo = item.costoUnitario() != null ? item.costoUnitario()
                : p.costoCompra() != null ? p.costoCompra() : p.precio();
            if (costo == null || costo.signum() <= 0 || costo.scale() > 2 ||
                costo.compareTo(new BigDecimal("9999999999.99")) > 0)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Costo unitario inválido");
            detalles.add(new DetalleCompra(item.productoId(), item.cantidad(), costo));
            total = total.add(costo.multiply(BigDecimal.valueOf(item.cantidad())));
        }
        Compra operacion = new Compra();
        operacion.setProveedorId(solicitud.proveedorId());
        operacion.setDocumento(solicitud.documento());
        operacion.setFecha(LocalDateTime.now()); operacion.setTotal(total);
        operacion.setDetalles(detalles); operacion.setEstado("PENDIENTE");
        operacion = repository.save(operacion);
        var aplicados = new ArrayList<Item>();
        boolean cajaIniciada = false;
        boolean operacionIncierta = false;
        try {
            for (Item item : solicitud.items()) {
                operacionIncierta = true;
                ajustar(item, "ENTRADA");
                aplicados.add(item);
                operacionIncierta = false;
            }
            cajaIniciada = true;
            http.post("ms-caja", "/caja", new Caja("EGRESO", total, "compras:" + operacion.getId()));
            operacion.setEstado("COMPLETADA");
            return repository.save(operacion);
        } catch (RuntimeException error) {
            // Si Caja pudo recibir la petición, se requiere revisión manual antes de revertir.
            boolean revisar = cajaIniciada || operacionIncierta;
            if (!cajaIniciada && !operacionIncierta) {
                Collections.reverse(aplicados);
                for (Item item : aplicados) {
                    try { ajustar(item, "SALIDA"); }
                    catch (RuntimeException fallo) { revisar = true; }
                }
            }
            operacion.setEstado(revisar ? "REQUIERE_REVISION" : "FALLIDA");
            repository.save(operacion);
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Operación " + operacion.getId() + ": " + operacion.getEstado(), error);
        }
    }
}
