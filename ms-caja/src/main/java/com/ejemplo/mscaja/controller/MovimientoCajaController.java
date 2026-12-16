package com.ejemplo.mscaja.controller;

import com.ejemplo.mscaja.entity.MovimientoCaja;
import com.ejemplo.mscaja.repository.MovimientoCajaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/caja")
public class MovimientoCajaController {
    private final MovimientoCajaRepository repository;
    public MovimientoCajaController(MovimientoCajaRepository repository) { this.repository = repository; }
    @GetMapping public List<MovimientoCaja> listar() { return repository.findAll(); }
    @GetMapping("/{id}") public MovimientoCaja buscar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private void validar(MovimientoCaja item) {
        if (item.getMonto() == null || item.getMonto().signum() <= 0 || item.getTipo() == null || !java.util.Set.of("INGRESO","EGRESO").contains(item.getTipo())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Movimiento inválido");
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public MovimientoCaja crear(@RequestBody MovimientoCaja item) {
        validar(item); item.setId(null);
        item.setFecha(java.time.LocalDateTime.now());
        return repository.save(item);
    }
    @PutMapping("/{id}") public MovimientoCaja actualizar(@PathVariable Long id, @RequestBody MovimientoCaja item) {
        buscar(id); validar(item); item.setId(id); return repository.save(item);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) {
        repository.delete(buscar(id));
    }
}
