package com.ejemplo.msventas.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-catalogo", contextId="ms-ventasCatalogo", fallbackFactory=CatalogoFallback.class)
public interface CatalogoFeign {
    @GetMapping("/productos/{id}") Map<String,Object> producto(@PathVariable("id") Long id);
    @GetMapping("/productos/tienda/configuracion") Map<String,Object> configuracion();
}
