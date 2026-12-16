package com.ejemplo.mscompras.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "compra")
@lombok.Getter
@lombok.Setter
public class Compra {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long proveedorId;
    @Column(length = 100)
    private String documento;
    private LocalDateTime fecha;
    private BigDecimal total;
    private String estado;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "detalle_compras", joinColumns = @JoinColumn(name = "operacion_id"))
    private java.util.List<DetalleCompra> detalles;
}
