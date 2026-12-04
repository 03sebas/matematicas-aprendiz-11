package co.sena.adso.simuladorclub.dto;

import java.math.BigDecimal;
import java.util.List;

public record SimilitudSolicitud(List<BigDecimal> perfilA, List<BigDecimal> perfilB) {
}
