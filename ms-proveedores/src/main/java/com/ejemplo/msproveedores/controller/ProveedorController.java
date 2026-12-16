package com.ejemplo.msproveedores.controller;

import com.ejemplo.msproveedores.entity.Proveedor;
import com.ejemplo.msproveedores.repository.ProveedorRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/proveedores")
public class ProveedorController {
    private final ProveedorRepository repository;
    public ProveedorController(ProveedorRepository repository) { this.repository = repository; }
    @GetMapping public List<Proveedor> listar() { return repository.findAll(); }
    @GetMapping("/{id}") public Proveedor buscar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private void validar(Proveedor item) {
        if (item.getNombre() == null || item.getNombre().isBlank() || item.getDocumento() == null || item.getDocumento().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre y documento requeridos");
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Proveedor crear(@RequestBody Proveedor item) {
        validar(item); item.setId(null);
        
        return repository.save(item);
    }
    @PutMapping("/{id}") public Proveedor actualizar(@PathVariable Long id, @RequestBody Proveedor item) {
        buscar(id); validar(item); item.setId(id); return repository.save(item);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) {
        repository.delete(buscar(id));
    }
}
