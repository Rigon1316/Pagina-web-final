package com.pagina.pagina.Repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.pagina.pagina.Modelos.Noticias;

@Repository
public interface NoticiasRepositorio extends JpaRepository<Noticias, Long> {

    // Obtener noticias activas ordenadas por fecha (más recientes primero)
    List<Noticias> findByActivoTrueOrderByFechaPublicacionDesc();

    // Obtener las últimas N noticias activas
    @Query("SELECT n FROM Noticias n WHERE n.activo = true ORDER BY n.fechaPublicacion DESC LIMIT :limit")
    List<Noticias> findTopNoticias(int limit);

    // Buscar noticias por título
    List<Noticias> findByTituloContainingIgnoreCaseAndActivoTrue(String titulo);
}
