package com.ejemplo.msventas.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Component
public class InventarioFallback implements FallbackFactory<InventarioFeign> {
    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-inventario no disponible");
    }
    public InventarioFeign create(Throwable cause) {
        org.slf4j.LoggerFactory.getLogger(getClass()).warn("Fallo en llamada Feign", cause);
        return new InventarioFeign() {
            public void ajustar(Object body) { throw unavailable(); }
            public void confirmar(String token, Object body) { throw unavailable(); }
        };
    }
}
