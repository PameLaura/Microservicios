package com.ejemplo.msinventario.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Component
public class ProveedoresFallback implements FallbackFactory<ProveedoresFeign> {
    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-proveedores no disponible");
    }
    public ProveedoresFeign create(Throwable cause) {
        org.slf4j.LoggerFactory.getLogger(getClass()).warn("Fallo en llamada Feign", cause);
        return new ProveedoresFeign() { public Map<String,Object> proveedor(Long id) { throw unavailable(); } };
    }
}
