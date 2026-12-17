package com.ejemplo.msventas.controller;

import com.ejemplo.msventas.entity.*;
import com.ejemplo.msventas.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.ejemplo.msventas.config.ClienteServicios;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/ventas")
public class VentaController {
    public record Item(Long productoId, Integer cantidad, String reservaToken) {}
    public record Solicitud(String cliente, List<Item> items, String medioPago, String entrega,
                              String direccion, String telefono, String cupon,
                              String nombreContacto, String correo, String departamento,
                              String provincia, String distrito, String referenciaEntrega, String nota) {
        public Solicitud conCliente(String usuario) {
            return new Solicitud(usuario, items, medioPago, entrega, direccion, telefono, cupon,
                nombreContacto, correo, departamento, provincia, distrito, referenciaEntrega, nota);
        }
    }
    public record Producto(Long id, String nombre, String descripcion, BigDecimal precio) {}
    public record Ajuste(Long productoId, Integer cantidad, String tipo) {}
    public record Caja(String tipo, BigDecimal monto, String referencia) {}
    private final VentaRepository repository;
    private final ClienteServicios http;
    public VentaController(VentaRepository repository, ClienteServicios http) {
        this.repository = repository; this.http = http;
    }
    @GetMapping public List<Venta> listar() { return repository.findAll(); }
    @GetMapping("/mis-pedidos")
    public List<Venta> misPedidos(@RequestHeader(value="X-Festa-Usuario", defaultValue="") String usuario) {
        if (usuario.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return repository.findByClienteAndEntregaIsNotNull(usuario);
    }
    @GetMapping("/pedidos") public List<Venta> pedidos() { return repository.findByEntregaIsNotNull(); }
    public record Despacho(String estadoPedido, String transportista, String guia) {}
    @PutMapping("/pedidos/{id}")
    public Venta despachar(@PathVariable Long id, @RequestBody Despacho despacho) {
        Venta v = buscar(id);
        if (v.getEntrega() == null || !"COMPLETADA".equals(v.getEstado()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pedido no disponible");
        var estados = List.of("REGISTRADO", "PAGO_CONFIRMADO", "EN_PREPARACION", "EMPAQUETADO", "ENVIADO", "ENTREGADO");
        int anterior = estados.indexOf(v.getEstadoPedido()), siguiente = estados.indexOf(despacho.estadoPedido());
        if (siguiente < 0 || siguiente < anterior || siguiente > anterior + 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Avanza un estado a la vez");
        if (despacho.transportista() != null && despacho.transportista().length() > 150 ||
            despacho.guia() != null && despacho.guia().length() > 150)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        v.setEstadoPedido(despacho.estadoPedido()); v.setTransportista(despacho.transportista());
        v.setGuia(despacho.guia()); return repository.save(v);
    }
    @GetMapping("/{id}") public Venta buscar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private void ajustar(Item item, String tipo) {
        http.post("ms-inventario", "/inventario/ajustes", new Ajuste(item.productoId(), item.cantidad(), tipo));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Venta registrar(@RequestBody Solicitud solicitud) {
        return procesar(solicitud, false);
    }
    @PostMapping("/carrito") @ResponseStatus(HttpStatus.CREATED)
    public Venta carrito(@RequestBody Solicitud solicitud,
            @RequestHeader(value="X-Festa-Usuario", defaultValue="") String usuario) {
        if (usuario.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (solicitud.items() == null || solicitud.items().stream().anyMatch(
                i -> i == null || i.reservaToken() == null || i.reservaToken().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requiere una reserva por producto");
        return procesar(solicitud.conCliente(usuario), true);
    }

    @PostMapping("/invitado") @ResponseStatus(HttpStatus.CREATED)
    public Venta invitado(@RequestBody Solicitud solicitud) {
        if (solicitud.cliente() == null || solicitud.cliente().isBlank() || solicitud.cliente().length() > 120
                || solicitud.telefono() == null || !solicitud.telefono().matches("[0-9+ ()-]{7,30}")
                || solicitud.items() == null || solicitud.items().stream().anyMatch(
                    i -> i == null || i.reservaToken() == null || i.reservaToken().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa los datos y las reservas");
        return procesar(solicitud, true);
    }
    private Venta procesar(Solicitud solicitud, boolean reservado) {
        if (solicitud.items() == null || solicitud.items().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requieren productos");
        if (solicitud.cliente() == null || solicitud.cliente().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente requerido");
        if (reservado) {
            String correo = solicitud.correo();
            if (correo != null && (!correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || correo.length() > 254))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo inválido");
            for (String campo : new String[]{solicitud.nombreContacto(), solicitud.departamento(),
                    solicitud.provincia(), solicitud.distrito(), solicitud.referenciaEntrega()})
                if (campo != null && campo.length() > 200)
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de entrega demasiado largos");
            if (solicitud.nota() != null && solicitud.nota().length() > 500)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nota demasiado larga");
        }
        if (solicitud.medioPago() != null && !List.of("EFECTIVO","YAPE","PLIN","TRANSFERENCIA","TARJETA_DEMO").contains(solicitud.medioPago()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Medio de pago inválido");
        var detalles = new ArrayList<DetalleVenta>();
        var ids = new HashSet<Long>();
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : solicitud.items()) {
            if (item == null || item.productoId() == null || item.cantidad() == null || item.cantidad() <= 0 || !ids.add(item.productoId()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto o cantidad inválidos o repetidos");
            Producto p = http.get("ms-catalogo", "/productos/" + item.productoId(), Producto.class);
            if (p == null || p.precio() == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
            // La salida de inventario verifica y descuenta el stock de forma atómica.
            detalles.add(new DetalleVenta(item.productoId(), item.cantidad(), p.precio()));
            total = total.add(p.precio().multiply(BigDecimal.valueOf(item.cantidad())));
        }
        BigDecimal descuento = BigDecimal.ZERO, envio = BigDecimal.ZERO;
        if (reservado) {
            var config = http.configuracionTienda();
            if (!Boolean.TRUE.equals(config.get("tiendaActiva")))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Tienda temporalmente deshabilitada");
            String entrega = solicitud.entrega() == null ? "RECOJO" : solicitud.entrega();
            if (!List.of("RECOJO","ENVIO").contains(entrega))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entrega inválida");
            if ("ENVIO".equals(entrega)) {
                if (!Boolean.TRUE.equals(config.get("enviosActivos")))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Envíos deshabilitados");
                if (solicitud.direccion() == null || solicitud.direccion().isBlank())
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dirección requerida");
                envio = new BigDecimal("15.00");
            }
            if (solicitud.cupon() != null && !solicitud.cupon().isBlank()) {
                if (!"FESTA10".equalsIgnoreCase(solicitud.cupon().trim()))
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cupón inválido");
                descuento = total.multiply(new BigDecimal("0.10")).setScale(2, java.math.RoundingMode.HALF_UP);
            }
            total = total.subtract(descuento).add(envio);
        }
        Venta operacion = new Venta();
        operacion.setCliente(solicitud.cliente());
        operacion.setMedioPago(solicitud.medioPago());
        operacion.setFecha(LocalDateTime.now()); operacion.setTotal(total);
        operacion.setDetalles(detalles); operacion.setEstado("PENDIENTE");
        if (reservado) {
            operacion.setEntrega(solicitud.entrega() == null ? "RECOJO" : solicitud.entrega());
            operacion.setDireccion(solicitud.direccion()); operacion.setTelefono(solicitud.telefono());
            operacion.setNombreContacto(solicitud.nombreContacto());
            operacion.setCorreo(solicitud.correo());
            operacion.setDepartamento(solicitud.departamento()); operacion.setProvincia(solicitud.provincia());
            operacion.setDistrito(solicitud.distrito()); operacion.setReferenciaEntrega(solicitud.referenciaEntrega());
            operacion.setNota(solicitud.nota());
            operacion.setCupon(solicitud.cupon()); operacion.setDescuento(descuento);
            operacion.setCostoEnvio(envio); operacion.setEstadoPedido("REGISTRADO");
        }
        operacion = repository.save(operacion);
        var aplicados = new ArrayList<Item>();
        boolean cajaIniciada = false;
        boolean operacionIncierta = false;
        try {
            for (Item item : solicitud.items()) {
                operacionIncierta = true;
                if (reservado) http.confirmarReserva(item.reservaToken(), java.util.Map.of("productoId", item.productoId(), "cantidad", item.cantidad()));
                else ajustar(item, "SALIDA");
                aplicados.add(item);
                operacionIncierta = false;
            }
            cajaIniciada = true;
            http.post("ms-caja", "/caja", new Caja("INGRESO", total, "ventas:" + operacion.getId()));
            operacion.setEstado("COMPLETADA");
            return repository.save(operacion);
        } catch (RuntimeException error) {
            // Si Caja pudo recibir la petición, se requiere revisión manual antes de revertir.
            boolean revisar = cajaIniciada || operacionIncierta;
            if (!cajaIniciada && !operacionIncierta) {
                Collections.reverse(aplicados);
                for (Item item : aplicados) {
                    try { ajustar(item, "ENTRADA"); }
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
