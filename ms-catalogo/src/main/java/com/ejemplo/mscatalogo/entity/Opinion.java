package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "opinion_producto")
@lombok.Getter @lombok.Setter
public class Opinion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productoId;
    private String usuario;
    private Integer estrellas;
    @Column(length = 1000) private String comentario;
    @Column(length = 1000) private String respuesta;
    private Boolean visible = true;
    private LocalDateTime fecha;
}
