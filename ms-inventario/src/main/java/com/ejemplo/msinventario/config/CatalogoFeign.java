package com.ejemplo.msinventario.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-catalogo", contextId="ms-inventarioCatalogo", fallbackFactory=CatalogoFallback.class)
public interface CatalogoFeign { @GetMapping("/productos/{id}") Map<String,Object> producto(@PathVariable("id") Long id); }
