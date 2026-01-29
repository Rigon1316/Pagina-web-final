package com.pagina.pagina.Controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pagina.pagina.Modelos.Encabezado;
import com.pagina.pagina.Servicios.EncabezadoServicio;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/encabezado")
@Tag(name = "Encabezado", description = "API para obtener configuración del encabezado")
public class EncabezadoControlador {

    @Autowired
    private EncabezadoServicio encabezadoServicio;

    @Operation(summary = "Obtener el encabezado activo", description = "Retorna la configuración del encabezado activo")
    @GetMapping("/activo")
    public ResponseEntity<Encabezado> obtenerEncabezadoActivo() {
        return encabezadoServicio.obtenerEncabezadoActivo()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
