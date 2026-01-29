package com.pagina.pagina.Servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pagina.pagina.Modelos.CarruselSlide;
import com.pagina.pagina.Repositorios.CarruselRepositorio;

@Service
public class CarruselServicio {

    @Autowired
    private CarruselRepositorio carruselRepositorio;

    // Obtener todos los slides
    public List<CarruselSlide> obtenerTodosLosSlides() {
        return carruselRepositorio.findAllByOrderByOrdenAsc();
    }

    // Obtener slides activos (públicos)
    public List<CarruselSlide> obtenerSlidesActivos() {
        return carruselRepositorio.findByActivoTrueOrderByOrdenAsc();
    }

    // Obtener slide por ID
    public Optional<CarruselSlide> obtenerSlidePorId(Long id) {
        return carruselRepositorio.findById(id);
    }

    // Crear slide
    public CarruselSlide crearSlide(CarruselSlide slide) {
        return carruselRepositorio.save(slide);
    }

    // Actualizar slide
    public CarruselSlide actualizarSlide(Long id, CarruselSlide slideActualizado) {
        return carruselRepositorio.findById(id)
                .map(slide -> {
                    slide.setImagenUrl(slideActualizado.getImagenUrl());
                    slide.setTitulo(slideActualizado.getTitulo());
                    slide.setSubtitulo(slideActualizado.getSubtitulo());
                    slide.setTextoBoton(slideActualizado.getTextoBoton());
                    slide.setUrlBoton(slideActualizado.getUrlBoton());
                    slide.setOrden(slideActualizado.getOrden());
                    slide.setActivo(slideActualizado.getActivo());
                    return carruselRepositorio.save(slide);
                })
                .orElseThrow(() -> new RuntimeException("Slide no encontrado con id: " + id));
    }

    // Eliminar slide
    public void eliminarSlide(Long id) {
        carruselRepositorio.deleteById(id);
    }

    // Verificar si existe
    public boolean existeSlide(Long id) {
        return carruselRepositorio.existsById(id);
    }
}
