package com.ejemplo.msventas.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-inventario", contextId="ms-ventasInventario", fallbackFactory=InventarioFallback.class)
public interface InventarioFeign {
    @PostMapping("/inventario/ajustes") void ajustar(@RequestBody Object body);
    @PostMapping("/inventario/reservas/{token}/confirmar")
    void confirmar(@PathVariable("token") String token, @RequestBody Object body);
}
