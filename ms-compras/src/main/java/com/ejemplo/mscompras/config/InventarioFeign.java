package com.ejemplo.mscompras.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-inventario", contextId="ms-comprasInventario", fallbackFactory=InventarioFallback.class)
public interface InventarioFeign { @PostMapping("/inventario/ajustes") void ajustar(@RequestBody Object body); }
