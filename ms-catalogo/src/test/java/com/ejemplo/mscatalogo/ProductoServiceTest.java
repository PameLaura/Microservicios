package com.ejemplo.mscatalogo;

import com.ejemplo.mscatalogo.entity.Producto;
import com.ejemplo.mscatalogo.repository.ProductoRepository;
import com.ejemplo.mscatalogo.service.impl.ProductoServiceImpl;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductoServiceTest {
    private final ProductoRepository repository = mock(ProductoRepository.class);
    private final ProductoServiceImpl service = new ProductoServiceImpl(repository,
        mock(com.ejemplo.mscatalogo.repository.CategoriaRepository.class));

    @Test
    void creaProductoValido() {
        Producto producto = new Producto();
        producto.setNombre("Teclado");
        producto.setPrecio(new BigDecimal("80.00"));
        when(repository.save(producto)).thenReturn(producto);
        assertSame(producto, service.crear(producto));
        verify(repository).save(producto);
    }

    @Test
    void rechazaPrecioNegativo() {
        Producto producto = new Producto();
        producto.setNombre("Teclado");
        producto.setPrecio(new BigDecimal("-1"));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(producto));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void devuelve404SiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.buscar(99L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}
