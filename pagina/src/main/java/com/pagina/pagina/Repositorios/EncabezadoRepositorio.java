package com.pagina.pagina.Repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pagina.pagina.Modelos.Encabezado;

@Repository
public interface EncabezadoRepositorio extends JpaRepository<Encabezado, Long> {
    Optional<Encabezado> findFirstByActivoTrue();
}
