package com.ejemplo.msventas.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Component
public class CatalogoFallback implements FallbackFactory<CatalogoFeign> {
    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-catalogo no disponible");
    }
    public CatalogoFeign create(Throwable cause) {
        org.slf4j.LoggerFactory.getLogger(getClass()).warn("Fallo en llamada Feign", cause);
        return new CatalogoFeign() {
            public Map<String,Object> producto(Long id) { throw unavailable(); }
            public Map<String,Object> configuracion() { throw unavailable(); }
        };
    }
}
