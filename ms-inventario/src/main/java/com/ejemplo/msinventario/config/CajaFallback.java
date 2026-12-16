package com.ejemplo.msinventario.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Component
public class CajaFallback implements FallbackFactory<CajaFeign> {
    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-caja no disponible");
    }
    public CajaFeign create(Throwable cause) {
        org.slf4j.LoggerFactory.getLogger(getClass()).warn("Fallo en llamada Feign", cause);
        return new CajaFeign() { public void registrar(Object body) { throw unavailable(); } };
    }
}
