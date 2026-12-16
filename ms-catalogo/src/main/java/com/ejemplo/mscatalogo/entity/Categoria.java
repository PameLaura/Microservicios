package com.ejemplo.mscatalogo.entity;
import jakarta.persistence.*;
@Entity
@lombok.Getter
@lombok.Setter
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nombre;
}
