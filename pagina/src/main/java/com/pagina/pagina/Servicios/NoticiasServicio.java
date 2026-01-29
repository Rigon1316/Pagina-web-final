package com.pagina.pagina.Servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pagina.pagina.Modelos.Noticias;
import com.pagina.pagina.Repositorios.NoticiasRepositorio;

@Service
public class NoticiasServicio {

    @Autowired
    private NoticiasRepositorio noticiasRepositorio;

    // Obtener todas las noticias
    public List<Noticias> obtenerTodasLasNoticias() {
        return noticiasRepositorio.findAll();
    }

    // Obtener noticias activas (públicas)
    public List<Noticias> obtenerNoticiasActivas() {
        return noticiasRepositorio.findByActivoTrueOrderByFechaPublicacionDesc();
    }

    // Obtener noticia por ID
    public Optional<Noticias> obtenerNoticiaPorId(Long id) {
        return noticiasRepositorio.findById(id);
    }

    // Crear noticia
    public Noticias crearNoticia(Noticias noticia) {
        return noticiasRepositorio.save(noticia);
    }

    // Actualizar noticia
    public Noticias actualizarNoticia(Long id, Noticias noticiaActualizada) {
        return noticiasRepositorio.findById(id)
                .map(noticia -> {
                    noticia.setTitulo(noticiaActualizada.getTitulo());
                    noticia.setContenido(noticiaActualizada.getContenido());
                    noticia.setImagenUrl(noticiaActualizada.getImagenUrl());
                    noticia.setResumen(noticiaActualizada.getResumen());
                    noticia.setActivo(noticiaActualizada.getActivo());
                    return noticiasRepositorio.save(noticia);
                })
                .orElseThrow(() -> new RuntimeException("Noticia no encontrada con id: " + id));
    }

    // Eliminar noticia
    public void eliminarNoticia(Long id) {
        noticiasRepositorio.deleteById(id);
    }

    // Verificar si existe
    public boolean existeNoticia(Long id) {
        return noticiasRepositorio.existsById(id);
    }

    // Buscar por título
    public List<Noticias> buscarPorTitulo(String titulo) {
        return noticiasRepositorio.findByTituloContainingIgnoreCaseAndActivoTrue(titulo);
    }
}
