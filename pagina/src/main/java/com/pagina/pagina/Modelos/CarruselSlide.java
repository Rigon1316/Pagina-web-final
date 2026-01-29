package com.pagina.pagina.Modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "carrusel_slides")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarruselSlide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String imagenUrl;

    @Column(length = 150)
    private String titulo;

    @Column(length = 300)
    private String subtitulo;

    @Column(length = 50)
    private String textoBoton;

    @Column(length = 500)
    private String urlBoton;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(nullable = false)
    private Boolean activo = true;
}
