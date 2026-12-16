package com.ejemplo.msinventario.repository;

import com.ejemplo.msinventario.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select s from Stock s where s.productoId = :id")
    java.util.Optional<Stock> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
}
