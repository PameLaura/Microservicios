package com.ejemplo.msventas.entity;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
@lombok.Getter
@lombok.Setter
public class DetalleVenta {
    private Long productoId;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    protected DetalleVenta() {}
    public DetalleVenta(Long productoId, Integer cantidad, BigDecimal precioUnitario) {
        this.productoId = productoId; this.cantidad = cantidad; this.precioUnitario = precioUnitario;
    }
}
