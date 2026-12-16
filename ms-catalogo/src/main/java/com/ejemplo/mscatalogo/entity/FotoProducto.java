package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "foto_producto")
@lombok.Getter
@lombok.Setter
public class FotoProducto {
    @Id
    private String id;
    @Column(nullable = false, length = 40)
    private String tipo;
    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] contenido;
}
