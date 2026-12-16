package com.ejemplo.mscatalogo.controller;

import com.ejemplo.mscatalogo.entity.*;
import com.ejemplo.mscatalogo.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/productos/tienda")
public class TiendaController {
    private final OpinionRepository opiniones;
    private final ConfiguracionTiendaRepository configuraciones;
    private final ProductoRepository productos;
    public TiendaController(OpinionRepository opiniones, ConfiguracionTiendaRepository configuraciones,
                            ProductoRepository productos) {
        this.opiniones = opiniones; this.configuraciones = configuraciones; this.productos = productos;
    }
    @GetMapping("/configuracion")
    public ConfiguracionTienda configuracion() {
        return configuraciones.findById(1L).orElseGet(ConfiguracionTienda::new);
    }
    @PutMapping("/configuracion/admin")
    public ConfiguracionTienda guardarConfiguracion(@RequestBody ConfiguracionTienda c) {
        if (c.getNombre() == null || c.getNombre().isBlank() || !"PEN".equals(c.getMoneda())
            || !color(c.getColorPrincipal()) || !color(c.getColorAcento())
            || c.getTiendaActiva() == null || c.getValoracionesActivas() == null || c.getEnviosActivos() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Configuración inválida");
        c.setId(1L); return configuraciones.save(c);
    }
    private boolean color(String c) { return c != null && c.matches("#[0-9a-fA-F]{6}"); }
    @GetMapping("/opiniones")
    public List<Opinion> listar(@RequestParam Long productoId) {
        return opiniones.findByProductoIdAndVisibleTrue(productoId);
    }
    @GetMapping("/opiniones/admin")
    public List<Opinion> listarTodas() { return opiniones.findAll(); }
    public record NuevaOpinion(Long productoId, Integer estrellas, String comentario) {}
    @PostMapping("/opiniones") @ResponseStatus(HttpStatus.CREATED)
    public Opinion crear(@RequestHeader(value="X-Festa-Usuario", defaultValue="") String usuario,
                         @RequestBody NuevaOpinion solicitud) {
        if (usuario.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (!Boolean.TRUE.equals(configuracion().getValoracionesActivas()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Valoraciones deshabilitadas");
        if (solicitud.productoId() == null || !productos.existsById(solicitud.productoId())
            || solicitud.estrellas() == null || solicitud.estrellas() < 1 || solicitud.estrellas() > 5
            || solicitud.comentario() == null || solicitud.comentario().isBlank() || solicitud.comentario().length() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Opinión inválida");
        var o = new Opinion(); o.setProductoId(solicitud.productoId()); o.setUsuario(usuario);
        o.setEstrellas(solicitud.estrellas()); o.setComentario(solicitud.comentario().trim());
        o.setFecha(LocalDateTime.now()); o.setVisible(true); return opiniones.save(o);
    }
    public record Moderacion(Boolean visible, String respuesta) {}
    @PutMapping("/opiniones/admin/{id}")
    public Opinion moderar(@PathVariable Long id, @RequestBody Moderacion m) {
        var o = opiniones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (m.visible() != null) o.setVisible(m.visible());
        if (m.respuesta() != null && m.respuesta().length() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        o.setRespuesta(m.respuesta()); return opiniones.save(o);
    }
}
