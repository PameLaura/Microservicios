package com.ejemplo.msventas.config;
import java.util.Map;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
@Component
public class ClienteServicios {
    private final CatalogoFeign catalogo;
    private final ProveedoresFeign proveedores;
    private final InventarioFeign inventario;
    private final CajaFeign caja;
    private final ObjectMapper mapper;
    public ClienteServicios(CatalogoFeign catalogo, ProveedoresFeign proveedores, InventarioFeign inventario, CajaFeign caja, ObjectMapper mapper) {
        this.catalogo=catalogo; this.proveedores=proveedores; this.inventario=inventario; this.caja=caja; this.mapper=mapper;
    }
    public <T> T get(String service, String route, Class<T> type) {
        Long id=Long.valueOf(route.substring(route.lastIndexOf('/')+1));
        Map<String,Object> data = switch(service) {
            case "ms-catalogo" -> catalogo.producto(id);
            case "ms-proveedores" -> proveedores.proveedor(id);
            default -> throw new IllegalArgumentException(service);
        };
        return type == Void.class ? null : mapper.convertValue(data, type);
    }
    public void post(String service, String route, Object body) {
        switch(service) {
            case "ms-inventario" -> { if (route.equals("/inventario/ajustes")) inventario.ajustar(body); else throw new IllegalArgumentException(route); }
            case "ms-caja" -> caja.registrar(body);
            default -> throw new IllegalArgumentException(service);
        }
    }
    public void confirmarReserva(String token, Object body) { inventario.confirmar(token, body); }
    public Map<String,Object> configuracionTienda() { return catalogo.configuracion(); }
}
