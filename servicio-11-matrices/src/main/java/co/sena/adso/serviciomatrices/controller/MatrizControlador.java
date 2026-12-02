package co.sena.adso.serviciomatrices.controller;

import co.sena.adso.serviciomatrices.dto.DeterminanteRespuesta;
import co.sena.adso.serviciomatrices.dto.DeterminanteSolicitud;
import co.sena.adso.serviciomatrices.service.MatrizServicio;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matrices")
public class MatrizControlador {

    private final MatrizServicio servicio;

    public MatrizControlador(MatrizServicio service) {
        this.servicio = service;
    }

    @PostMapping("/determinante")
    public DeterminanteRespuesta determinante(@RequestBody DeterminanteSolicitud solicitud) {
        return new DeterminanteRespuesta(servicio.determinante(solicitud.matriz()));
    }
}