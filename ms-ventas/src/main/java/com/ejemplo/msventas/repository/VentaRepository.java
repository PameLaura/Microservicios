package com.ejemplo.msventas.repository;

import com.ejemplo.msventas.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    java.util.List<Venta> findByClienteAndEntregaIsNotNull(String cliente);
    java.util.List<Venta> findByEntregaIsNotNull();

}
