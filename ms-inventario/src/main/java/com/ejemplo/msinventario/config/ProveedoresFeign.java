package com.ejemplo.msinventario.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-proveedores", contextId="ms-inventarioProveedores", fallbackFactory=ProveedoresFallback.class)
public interface ProveedoresFeign { @GetMapping("/proveedores/{id}") Map<String,Object> proveedor(@PathVariable("id") Long id); }
