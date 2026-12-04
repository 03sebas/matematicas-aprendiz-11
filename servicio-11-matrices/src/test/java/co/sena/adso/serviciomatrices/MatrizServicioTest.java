package co.sena.adso.serviciomatrices;

import co.sena.adso.serviciomatrices.error.ApiException;
import co.sena.adso.serviciomatrices.service.MatrizServicio;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatrizServicioTest {

    private final MatrizServicio servicio = new MatrizServicio();

    @Test
    void determinante2x2Enteros() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("1"), new BigDecimal("2")),
                List.of(new BigDecimal("3"), new BigDecimal("4"))
        );

        assertEquals(0, new BigDecimal("-2.0000").compareTo(servicio.determinante(matriz)));
    }

    @Test
    void determinante2x2RedondeoHalfUpACuatroDecimales() {
        List<List<BigDecimal>> matrizPositiva = List.of(
                List.of(new BigDecimal("1.00005"), BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ONE)
        );
        assertEquals(0, new BigDecimal("1.0001").compareTo(servicio.determinante(matrizPositiva)));

        List<List<BigDecimal>> matrizNegativa = List.of(
                List.of(new BigDecimal("-1.00005"), BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ONE)
        );
        assertEquals(0, new BigDecimal("-1.0001").compareTo(servicio.determinante(matrizNegativa)));
    }

    @Test
    void determinante3x3ReglaDeSarrus() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("2"), new BigDecimal("0"), new BigDecimal("1")),
                List.of(new BigDecimal("3"), new BigDecimal("0"), new BigDecimal("0")),
                List.of(new BigDecimal("5"), new BigDecimal("1"), new BigDecimal("1"))
        );

        assertEquals(0, new BigDecimal("3.0000").compareTo(servicio.determinante(matriz)));
    }

    @Test
    void determinante3x3NegativoYRedondeoHalfUp() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("1.111"), new BigDecimal("2"), new BigDecimal("0")),
                List.of(new BigDecimal("0"), new BigDecimal("-1.005"), new BigDecimal("1")),
                List.of(new BigDecimal("0"), new BigDecimal("0"), new BigDecimal("1.001"))
        );
        // 1.111 * (-1.005) * 1.001 = -1.117671555 -> -1.1177
        assertEquals(0, new BigDecimal("-1.1177").compareTo(servicio.determinante(matriz)));
    }

    @Test
    void determinante3x3SingularEsCero() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")),
                List.of(new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")),
                List.of(new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("9"))
        );

        assertEquals(0, new BigDecimal("0.0000").compareTo(servicio.determinante(matriz)));
    }

    @Test
    void determinanteRechazaDimensionInvalida1x1() {
        List<List<BigDecimal>> matriz = List.of(List.of(BigDecimal.ONE));

        ApiException ex = assertThrows(ApiException.class, () -> servicio.determinante(matriz));
        assertEquals("DIMENSION_INVALIDA", ex.getCodigo());
    }

    @Test
    void determinanteRechazaDimensionInvalida4x4() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE)
        );

        ApiException ex = assertThrows(ApiException.class, () -> servicio.determinante(matriz));
        assertEquals("DIMENSION_INVALIDA", ex.getCodigo());
    }

    @Test
    void determinanteRechazaMatrizNoCuadrada() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ONE)
        );

        ApiException ex = assertThrows(ApiException.class, () -> servicio.determinante(matriz));
        assertEquals("DIMENSION_INVALIDA", ex.getCodigo());
    }

    @Test
    void determinanteRechazaMatrizNula() {
        ApiException ex = assertThrows(ApiException.class, () -> servicio.determinante(null));
        assertEquals("SOLICITUD_INVALIDA", ex.getCodigo());
    }

    @Test
    void determinanteRechazaFilaNulaOElementoNulo() {
        List<List<BigDecimal>> conFilaNula = Arrays.asList(
                List.of(BigDecimal.ONE, BigDecimal.ZERO),
                null
        );
        ApiException exFila = assertThrows(ApiException.class, () -> servicio.determinante(conFilaNula));
        assertEquals("SOLICITUD_INVALIDA", exFila.getCodigo());

        List<List<BigDecimal>> conElementoNulo = List.of(
                Arrays.asList(BigDecimal.ONE, null),
                List.of(BigDecimal.ZERO, BigDecimal.ONE)
        );
        ApiException exElem = assertThrows(ApiException.class, () -> servicio.determinante(conElementoNulo));
        assertEquals("SOLICITUD_INVALIDA", exElem.getCodigo());
    }

    @Test
    void inversa2x2ExitosaContrato() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("4"), new BigDecimal("7")),
                List.of(new BigDecimal("2"), new BigDecimal("6"))
        );

        List<List<BigDecimal>> inversa = servicio.inversa(matriz);

        assertEquals(0, new BigDecimal("0.6000").compareTo(inversa.get(0).get(0)));
        assertEquals(0, new BigDecimal("-0.7000").compareTo(inversa.get(0).get(1)));
        assertEquals(0, new BigDecimal("-0.2000").compareTo(inversa.get(1).get(0)));
        assertEquals(0, new BigDecimal("0.4000").compareTo(inversa.get(1).get(1)));
    }

    @Test
    void inversa2x2RedondeaHalfUpACuatroDecimales() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("1"), new BigDecimal("2")),
                List.of(new BigDecimal("0"), new BigDecimal("3"))
        );

        List<List<BigDecimal>> inversa = servicio.inversa(matriz);

        assertEquals(0, new BigDecimal("1.0000").compareTo(inversa.get(0).get(0)));
        assertEquals(0, new BigDecimal("-0.6667").compareTo(inversa.get(0).get(1)));
        assertEquals(0, new BigDecimal("0.0000").compareTo(inversa.get(1).get(0)));
        assertEquals(0, new BigDecimal("0.3333").compareTo(inversa.get(1).get(1)));
    }

    @Test
    void inversaRechazaMatrizSingular() {
        List<List<BigDecimal>> matriz = List.of(
                List.of(new BigDecimal("1"), new BigDecimal("2")),
                List.of(new BigDecimal("2"), new BigDecimal("4"))
        );

        ApiException ex = assertThrows(ApiException.class, () -> servicio.inversa(matriz));
        assertEquals("MATRIZ_SINGULAR", ex.getCodigo());
    }

    @Test
    void inversaRechazaMatrizNo2x2() {
        List<List<BigDecimal>> matriz3x3 = List.of(
                List.of(BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE)
        );

        ApiException ex = assertThrows(ApiException.class, () -> servicio.inversa(matriz3x3));
        assertEquals("DIMENSION_INVALIDA", ex.getCodigo());
    }

    @Test
    void inversaRechazaSolicitudInvalida() {
        ApiException exNula = assertThrows(ApiException.class, () -> servicio.inversa(null));
        assertEquals("SOLICITUD_INVALIDA", exNula.getCodigo());

        List<List<BigDecimal>> conElementoNulo = List.of(
                Arrays.asList(BigDecimal.ONE, null),
                List.of(BigDecimal.ZERO, BigDecimal.ONE)
        );
        ApiException exElem = assertThrows(ApiException.class, () -> servicio.inversa(conElementoNulo));
        assertEquals("SOLICITUD_INVALIDA", exElem.getCodigo());
    }
}
