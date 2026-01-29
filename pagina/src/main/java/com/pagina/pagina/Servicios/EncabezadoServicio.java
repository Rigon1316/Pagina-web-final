package com.pagina.pagina.Servicios;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pagina.pagina.Modelos.Encabezado;
import com.pagina.pagina.Repositorios.EncabezadoRepositorio;

@Service
public class EncabezadoServicio {

    @Autowired
    private EncabezadoRepositorio encabezadoRepositorio;

    public Optional<Encabezado> obtenerEncabezadoActivo() {
        return encabezadoRepositorio.findFirstByActivoTrue();
    }

    public Encabezado guardarEncabezado(Encabezado encabezado) {
        return encabezadoRepositorio.save(encabezado);
    }
}
