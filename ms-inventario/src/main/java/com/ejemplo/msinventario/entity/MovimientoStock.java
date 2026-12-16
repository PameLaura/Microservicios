package com.ejemplo.msinventario.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento_stock")
@lombok.Getter
@lombok.Setter
public class MovimientoStock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productoId;
    private Integer cantidad;
    private String tipo;
    private LocalDateTime fecha;

    protected MovimientoStock() {}
    public MovimientoStock(Long productoId, Integer cantidad, String tipo) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.tipo = tipo;
        this.fecha = LocalDateTime.now();
    }
}
