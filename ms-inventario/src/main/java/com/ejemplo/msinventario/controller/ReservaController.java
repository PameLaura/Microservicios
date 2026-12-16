package com.ejemplo.msinventario.controller;

import com.ejemplo.msinventario.entity.Reserva;
import com.ejemplo.msinventario.service.ReservaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventario/reservas")
public class ReservaController {
    private final ReservaService service;
    public ReservaController(ReservaService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Reserva crear(@RequestBody ReservaService.Solicitud solicitud) { return service.crear(solicitud); }
    @PostMapping("/{token}/confirmar") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmar(@PathVariable String token, @RequestBody ReservaService.Solicitud solicitud) {
        service.confirmar(token, solicitud);
    }
    @DeleteMapping("/{token}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable String token) { service.cancelar(token); }
}
