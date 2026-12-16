package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "configuracion_tienda")
@lombok.Getter @lombok.Setter
public class ConfiguracionTienda {
    @Id private Long id = 1L;
    private String nombre = "FESTA IMPORT";
    private String eslogan = "Elegancia en cada detalle";
    private String moneda = "PEN";
    private Boolean tiendaActiva = true;
    private Boolean valoracionesActivas = true;
    private Boolean enviosActivos = true;
    private String colorPrincipal = "#292b26";
    private String colorAcento = "#ae9063";
}
