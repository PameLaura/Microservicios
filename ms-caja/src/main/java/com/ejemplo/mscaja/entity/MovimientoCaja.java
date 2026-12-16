package com.ejemplo.mscaja.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientocaja")
@lombok.Getter
@lombok.Setter
public class MovimientoCaja {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String tipo;
    private BigDecimal monto;
    private String referencia;
    private LocalDateTime fecha;
}
