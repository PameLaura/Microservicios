package com.ejemplo.msventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "venta")
@lombok.Getter
@lombok.Setter
public class Venta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cliente;
    private String medioPago;
    private LocalDateTime fecha;
    private BigDecimal total;
    private String estado;
    private String entrega;
    private String direccion;
    private String telefono;
    private String nombreContacto;
    private String correo;
    private String departamento;
    private String provincia;
    private String distrito;
    private String referenciaEntrega;
    @Column(length = 500) private String nota;
    private String estadoPedido;
    private String transportista;
    private String guia;
    private String cupon;
    @Column(precision = 12, scale = 2) private BigDecimal descuento;
    @Column(precision = 12, scale = 2) private BigDecimal costoEnvio;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "detalle_ventas", joinColumns = @JoinColumn(name = "operacion_id"))
    private java.util.List<DetalleVenta> detalles;
}
