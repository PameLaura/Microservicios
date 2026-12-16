package com.ejemplo.mscatalogo.service;

import com.ejemplo.mscatalogo.entity.Producto;
import java.util.List;

public interface ProductoService {
    List<Producto> listar();
    Producto buscar(Long id);
    Producto crear(Producto producto);
    Producto actualizar(Long id, Producto producto);
    void eliminar(Long id);
}
