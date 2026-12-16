package com.ejemplo.mscompras.entity;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
@lombok.Getter
@lombok.Setter
public class DetalleCompra {
    private Long productoId;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    protected DetalleCompra() {}
    public DetalleCompra(Long productoId, Integer cantidad, BigDecimal precioUnitario) {
        this.productoId = productoId; this.cantidad = cantidad; this.precioUnitario = precioUnitario;
    }
}
