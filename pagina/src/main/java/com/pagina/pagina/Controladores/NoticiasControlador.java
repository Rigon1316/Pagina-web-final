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

import com.pagina.pagina.Modelos.Noticias;
import com.pagina.pagina.Servicios.NoticiasServicio;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/noticias")
@Tag(name = "Noticias", description = "API para la gestión de noticias")
public class NoticiasControlador {

    @Autowired
    private NoticiasServicio noticiasServicio;

    @Operation(summary = "Obtener todas las noticias activas", description = "Retorna una lista de noticias públicas ordenadas por fecha")
    @GetMapping
    public ResponseEntity<List<Noticias>> obtenerNoticiasActivas() {
        List<Noticias> noticias = noticiasServicio.obtenerNoticiasActivas();
        return ResponseEntity.ok(noticias);
    }

    @Operation(summary = "Obtener todas las noticias (admin)", description = "Retorna todas las noticias incluyendo inactivas")
    @GetMapping("/admin")
    public ResponseEntity<List<Noticias>> obtenerTodasLasNoticias() {
        List<Noticias> noticias = noticiasServicio.obtenerTodasLasNoticias();
        return ResponseEntity.ok(noticias);
    }

    @Operation(summary = "Obtener noticia por ID", description = "Retorna una noticia específica")
    @GetMapping("/{id}")
    public ResponseEntity<Noticias> obtenerNoticiaPorId(
            @Parameter(description = "ID de la noticia", required = true) @PathVariable Long id) {
        return noticiasServicio.obtenerNoticiaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear noticia", description = "Crea una nueva noticia (requiere autenticación)")
    @PostMapping
    public ResponseEntity<Noticias> crearNoticia(
            @Parameter(description = "Datos de la noticia", required = true) @RequestBody Noticias noticia) {
        Noticias nuevaNoticia = noticiasServicio.crearNoticia(noticia);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaNoticia);
    }

    @Operation(summary = "Actualizar noticia", description = "Actualiza una noticia existente")
    @PutMapping("/{id}")
    public ResponseEntity<Noticias> actualizarNoticia(
            @Parameter(description = "ID de la noticia", required = true) @PathVariable Long id,
            @Parameter(description = "Datos actualizados", required = true) @RequestBody Noticias noticia) {
        try {
            Noticias noticiaActualizada = noticiasServicio.actualizarNoticia(id, noticia);
            return ResponseEntity.ok(noticiaActualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Eliminar noticia", description = "Elimina una noticia del sistema")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNoticia(
            @Parameter(description = "ID de la noticia", required = true) @PathVariable Long id) {
        if (!noticiasServicio.existeNoticia(id)) {
            return ResponseEntity.notFound().build();
        }
        noticiasServicio.eliminarNoticia(id);
        return ResponseEntity.noContent().build();
    }
}
