package co.sena.adso.simuladorclub;

import co.sena.adso.simuladorclub.dto.SimilitudRespuesta;
import co.sena.adso.simuladorclub.dto.SimilitudSolicitud;
import co.sena.adso.simuladorclub.service.SimilitudServicio;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulador")
public class SimuladorControlador {

    private final SimilitudServicio similitudServicio;

    public SimuladorControlador(SimilitudServicio similitudServicio) {
        this.similitudServicio = similitudServicio;
    }

    @PostMapping("/similitud")
    public SimilitudRespuesta calcularSimilitud(@RequestBody SimilitudSolicitud solicitud) {
        return similitudServicio.calcular(solicitud.perfilA(), solicitud.perfilB());
    }
}
