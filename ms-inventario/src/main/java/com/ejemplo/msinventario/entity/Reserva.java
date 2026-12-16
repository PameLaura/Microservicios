package com.ejemplo.msinventario.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reserva_stock")
@lombok.Getter
@lombok.Setter
public class Reserva {
    @Id
    public String token;
    @Column(nullable = false)
    public Long productoId;
    @Column(nullable = false)
    public Integer cantidad;
    @Column(nullable = false)
    public Instant vence;
    @Column(nullable = false)
    public String estado;
}
