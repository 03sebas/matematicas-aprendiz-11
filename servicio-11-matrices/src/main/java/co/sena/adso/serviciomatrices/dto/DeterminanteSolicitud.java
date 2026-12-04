package co.sena.adso.serviciomatrices.dto;

import java.math.BigDecimal;
import java.util.List;

public record DeterminanteSolicitud(List<List<BigDecimal>> matriz) {
}
