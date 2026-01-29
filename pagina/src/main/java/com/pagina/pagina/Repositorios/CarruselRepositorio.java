package com.pagina.pagina.Repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pagina.pagina.Modelos.CarruselSlide;

@Repository
public interface CarruselRepositorio extends JpaRepository<CarruselSlide, Long> {

    // Obtener slides activos ordenados por orden
    List<CarruselSlide> findByActivoTrueOrderByOrdenAsc();

    // Obtener todos los slides ordenados
    List<CarruselSlide> findAllByOrderByOrdenAsc();
}
