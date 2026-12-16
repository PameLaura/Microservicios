package com.ejemplo.mscatalogo.controller;

import com.ejemplo.mscatalogo.entity.FotoProducto;
import com.ejemplo.mscatalogo.repository.FotoProductoRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;

@RestController
@RequestMapping("/productos/fotos")
public class FotoProductoController {
    private final FotoProductoRepository fotos;
    public FotoProductoController(FotoProductoRepository fotos) { this.fotos = fotos; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> guardar(@RequestParam("archivo") MultipartFile archivo) throws IOException {
        if (archivo.isEmpty() || archivo.getSize() > 2 * 1024 * 1024)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto debe pesar hasta 2 MB");
        byte[] b = archivo.getBytes();
        String tipo;
        if (b.length >= 3 && (b[0] & 255) == 255 && (b[1] & 255) == 216 && (b[2] & 255) == 255)
            tipo = "image/jpeg";
        else if (b.length >= 8 && b[0] == (byte) 137 && b[1] == 80 && b[2] == 78 && b[3] == 71
                && b[4] == 13 && b[5] == 10 && b[6] == 26 && b[7] == 10) tipo = "image/png";
        else if (b.length >= 12 && b[0] == 82 && b[1] == 73 && b[2] == 70 && b[3] == 70
                && b[8] == 87 && b[9] == 69 && b[10] == 66 && b[11] == 80) tipo = "image/webp";
        else throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de imagen inválido");
        var foto = new FotoProducto();
        foto.setId(UUID.randomUUID().toString());
        foto.setTipo(tipo);
        foto.setContenido(b);
        fotos.save(foto);
        return Map.of("url", "/productos/fotos/" + foto.getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> obtener(@PathVariable String id) {
        var foto = fotos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(foto.getTipo()))
            .header("X-Content-Type-Options", "nosniff").body(foto.getContenido());
    }
}
