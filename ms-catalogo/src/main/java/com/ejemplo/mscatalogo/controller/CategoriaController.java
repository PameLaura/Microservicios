package com.ejemplo.mscatalogo.controller;
import com.ejemplo.mscatalogo.entity.Categoria;
import com.ejemplo.mscatalogo.repository.CategoriaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaRepository repository;
    public CategoriaController(CategoriaRepository repository) { this.repository = repository; }
    @GetMapping public List<Categoria> listar() { return repository.findAll(); }
    @GetMapping("/{id}") public Categoria buscar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private void validar(Categoria c) {
        if (c.getNombre() == null || c.getNombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre requerido");
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Categoria crear(@RequestBody Categoria c) {
        validar(c); c.setId(null); return repository.save(c);
    }
    @PutMapping("/{id}") public Categoria actualizar(@PathVariable Long id, @RequestBody Categoria c) {
        buscar(id); validar(c); c.setId(id); return repository.save(c);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) {
        repository.delete(buscar(id));
    }
}
