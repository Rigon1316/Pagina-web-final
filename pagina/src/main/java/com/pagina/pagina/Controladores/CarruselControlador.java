package com.pagina.pagina.Controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pagina.pagina.Modelos.CarruselSlide;
import com.pagina.pagina.Servicios.CarruselServicio;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/carrusel")
@Tag(name = "Carrusel", description = "API para gestión del carrusel de imágenes")
public class CarruselControlador {

    @Autowired
    private CarruselServicio carruselServicio;

    @Operation(summary = "Obtener slides activos", description = "Retorna slides activos ordenados para mostrar en el carrusel")
    @GetMapping
    public ResponseEntity<List<CarruselSlide>> obtenerSlidesActivos() {
        List<CarruselSlide> slides = carruselServicio.obtenerSlidesActivos();
        return ResponseEntity.ok(slides);
    }

    @Operation(summary = "Obtener todos los slides (admin)", description = "Retorna todos los slides incluyendo inactivos")
    @GetMapping("/admin")
    public ResponseEntity<List<CarruselSlide>> obtenerTodosLosSlides() {
        List<CarruselSlide> slides = carruselServicio.obtenerTodosLosSlides();
        return ResponseEntity.ok(slides);
    }

    @Operation(summary = "Obtener slide por ID", description = "Retorna un slide específico")
    @GetMapping("/{id}")
    public ResponseEntity<CarruselSlide> obtenerSlidePorId(
            @Parameter(description = "ID del slide", required = true) @PathVariable Long id) {
        return carruselServicio.obtenerSlidePorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear slide", description = "Crea un nuevo slide para el carrusel")
    @PostMapping
    public ResponseEntity<CarruselSlide> crearSlide(
            @Parameter(description = "Datos del slide", required = true) @RequestBody CarruselSlide slide) {
        CarruselSlide nuevoSlide = carruselServicio.crearSlide(slide);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoSlide);
    }

    @Operation(summary = "Actualizar slide", description = "Actualiza un slide existente")
    @PutMapping("/{id}")
    public ResponseEntity<CarruselSlide> actualizarSlide(
            @Parameter(description = "ID del slide", required = true) @PathVariable Long id,
            @Parameter(description = "Datos actualizados", required = true) @RequestBody CarruselSlide slide) {
        try {
            CarruselSlide slideActualizado = carruselServicio.actualizarSlide(id, slide);
            return ResponseEntity.ok(slideActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Eliminar slide", description = "Elimina un slide del carrusel")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSlide(
            @Parameter(description = "ID del slide", required = true) @PathVariable Long id) {
        if (!carruselServicio.existeSlide(id)) {
            return ResponseEntity.notFound().build();
        }
        carruselServicio.eliminarSlide(id);
        return ResponseEntity.noContent().build();
    }
}
