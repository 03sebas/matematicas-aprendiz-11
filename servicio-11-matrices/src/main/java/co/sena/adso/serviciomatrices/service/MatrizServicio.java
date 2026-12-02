package co.sena.adso.serviciomatrices.service;

import co.sena.adso.serviciomatrices.error.ApiException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MatrizServicio {

    private static final int ESCALA = 4;

    public BigDecimal determinante(List<List<BigDecimal>> matriz) {
        validarSolicitud(matriz);
        validarDimension(matriz);

        BigDecimal resultado = matriz.size() == 2
                ? determinante2x2(matriz)
                : determinante3x3(matriz);

        return resultado.setScale(ESCALA, RoundingMode.HALF_UP);
    }

    // Presencia y tipos: matriz no nula, filas no nulas, elementos no nulos
    private void validarSolicitud(List<List<BigDecimal>> matriz) {
        if (matriz == null) {
            throw new ApiException("SOLICITUD_INVALIDA", "El campo 'matriz' es obligatorio.");
        }
        for (List<BigDecimal> fila : matriz) {
            if (fila == null || fila.stream().anyMatch(e -> e == null)) {
                throw new ApiException("SOLICITUD_INVALIDA",
                        "La matriz solo puede contener filas con números.");
            }
        }
    }

    // Cuadrada y de tamaño 2x2 o 3x3
    private void validarDimension(List<List<BigDecimal>> matriz) {
        int n = matriz.size();
        boolean tamanoValido = n == 2 || n == 3;
        boolean cuadrada = matriz.stream().allMatch(fila -> fila.size() == n);
        if (!tamanoValido || !cuadrada) {
            throw new ApiException("DIMENSION_INVALIDA",
                    "La matriz debe ser cuadrada de tamaño 2x2 o 3x3.");
        }
    }

    private BigDecimal determinante2x2(List<List<BigDecimal>> m) {
        return m.get(0).get(0).multiply(m.get(1).get(1))
                .subtract(m.get(0).get(1).multiply(m.get(1).get(0)));
    }

    // Regla de Sarrus, con operaciones exactas en BigDecimal
    private BigDecimal determinante3x3(List<List<BigDecimal>> m) {
        BigDecimal a = m.get(0).get(0), b = m.get(0).get(1), c = m.get(0).get(2);
        BigDecimal d = m.get(1).get(0), e = m.get(1).get(1), f = m.get(1).get(2);
        BigDecimal g = m.get(2).get(0), h = m.get(2).get(1), i = m.get(2).get(2);

        BigDecimal positivos = a.multiply(e).multiply(i)
                .add(b.multiply(f).multiply(g))
                .add(c.multiply(d).multiply(h));
        BigDecimal negativos = c.multiply(e).multiply(g)
                .add(a.multiply(f).multiply(h))
                .add(b.multiply(d).multiply(i));

        return positivos.subtract(negativos);
    }
}