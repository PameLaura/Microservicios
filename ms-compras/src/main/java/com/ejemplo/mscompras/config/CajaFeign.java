package com.ejemplo.mscompras.config;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-caja", contextId="ms-comprasCaja", fallbackFactory=CajaFallback.class)
public interface CajaFeign { @PostMapping("/caja") void registrar(@RequestBody Object body); }
