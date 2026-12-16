package com.ejemplo.mscatalogo.service.impl;

import com.ejemplo.mscatalogo.entity.Producto;
import com.ejemplo.mscatalogo.repository.ProductoRepository;
import com.ejemplo.mscatalogo.repository.CategoriaRepository;
import com.ejemplo.mscatalogo.service.ProductoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoServiceImpl implements ProductoService {
    private final ProductoRepository repository;
    private final CategoriaRepository categorias;

    public ProductoServiceImpl(ProductoRepository repository, CategoriaRepository categorias) {
        this.repository = repository;
        this.categorias = categorias;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Producto buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    @Override
    @Transactional
    public Producto crear(Producto producto) {
        validar(producto);
        producto.setId(null);
        return repository.save(producto);
    }

    @Override
    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        validar(datos);
        Producto producto = buscar(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setSku(datos.getSku()); producto.setCategoriaId(datos.getCategoriaId());
        producto.setCostoCompra(datos.getCostoCompra()); producto.setFotoUrl(datos.getFotoUrl());
        producto.setVariantes(datos.getVariantes()); producto.setMaterial(datos.getMaterial());
        producto.setPublicado(datos.getPublicado());
        producto.setColeccion(datos.getColeccion()); producto.setAlto(datos.getAlto());
        producto.setAncho(datos.getAncho()); producto.setFondo(datos.getFondo());
        producto.setGaleria(datos.getGaleria()); producto.setCaracteristicas(datos.getCaracteristicas());
        producto.setPrecioLista(datos.getPrecioLista());
        producto.setProductoPadreId(datos.getProductoPadreId()); producto.setColor(datos.getColor());
        return repository.save(producto);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private void validar(Producto producto) {
        if (producto.getProductoPadreId() != null) {
            var padre = repository.findById(producto.getProductoPadreId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto principal inexistente"));
            if (padre.getProductoPadreId() != null || padre.getId().equals(producto.getId()) ||
                producto.getColor() == null || producto.getColor().isBlank() || producto.getColor().length() > 80)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Variante inválida");
        }
        if (producto.getCategoriaId() != null && !categorias.existsById(producto.getCategoriaId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría inexistente");
        if (producto.getCostoCompra() != null && (producto.getCostoCompra().signum() <= 0
                || producto.getCostoCompra().scale() > 2
                || producto.getCostoCompra().compareTo(new java.math.BigDecimal("9999999999.99")) > 0))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Costo de compra inválido");
        if (producto.getGaleria() != null && producto.getGaleria().length() > 4000 ||
            producto.getCaracteristicas() != null && producto.getCaracteristicas().length() > 4000 ||
            producto.getSku() != null && producto.getSku().length() > 80 ||
            producto.getVariantes() != null && producto.getVariantes().length() > 150 ||
            producto.getMaterial() != null && producto.getMaterial().length() > 150 ||
            producto.getFotoUrl() != null && (producto.getFotoUrl().length() > 1000 ||
                !producto.getFotoUrl().isBlank() && !producto.getFotoUrl().startsWith("https://") &&
                !producto.getFotoUrl().matches("/productos/fotos/[0-9a-f-]{36}")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos adicionales inválidos");
        if (producto.getNombre() == null || producto.getNombre().isBlank()
                || producto.getNombre().length() > 150) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre inválido");
        }
        if (producto.getDescripcion() != null && producto.getDescripcion().length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Descripción demasiado larga");
        }
        if (producto.getPrecio() == null || producto.getPrecio().signum() <= 0
                || producto.getPrecio().scale() > 2
                || producto.getPrecio().compareTo(new java.math.BigDecimal("9999999999.99")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Precio inválido");
        }
    }
}
