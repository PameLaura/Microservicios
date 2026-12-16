package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@lombok.Getter
@lombok.Setter
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;
    @Column(length = 80)
    private String sku;
    private Long categoriaId;
    @Column(precision = 12, scale = 2)
    private BigDecimal costoCompra;
    @Column(length = 1000)
    private String fotoUrl;
    @Column(length = 150)
    private String variantes;
    @Column(length = 150)
    private String material;
    private Boolean publicado;
    @Column(length = 150)
    private String coleccion;
    private Double alto;
    private Double ancho;
    private Double fondo;
    @Column(length = 4000)
    private String galeria;
    @Column(length = 4000)
    private String caracteristicas;
    @Column(precision = 12, scale = 2)
    private BigDecimal precioLista;
    private Long productoPadreId;
    @Column(length = 80) private String color;

}
