package co.sena.adso.simuladorclub.service;

import co.sena.adso.simuladorclub.cliente.ProveedorCliente;
import co.sena.adso.simuladorclub.dto.SimilitudRespuesta;
import co.sena.adso.simuladorclub.error.ApiException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SimilitudServicio {

    private static final int ESCALA = 4;
    private static final BigDecimal UMBRAL_ALTA = new BigDecimal("0.8");
    private static final BigDecimal UMBRAL_MEDIA = new BigDecimal("0.5");

    private final ProveedorCliente proveedorCliente;

    public SimilitudServicio(ProveedorCliente proveedorCliente) {
        this.proveedorCliente = proveedorCliente;
    }

    public SimilitudRespuesta calcular(List<BigDecimal> perfilA, List<BigDecimal> perfilB) {
        validarPerfil(perfilA, "perfilA");
        validarPerfil(perfilB, "perfilB");

        BigDecimal productoPunto = proveedorCliente.calcularProductoPunto(perfilA, perfilB);
        BigDecimal normaA = proveedorCliente.calcularNorma(perfilA);
        BigDecimal normaB = proveedorCliente.calcularNorma(perfilB);

        BigDecimal denominador = normaA.multiply(normaB);
        if (denominador.compareTo(BigDecimal.ZERO) == 0) {
            throw new ProveedorCliente.ProveedorNoDisponibleException();
        }

        BigDecimal similitud = productoPunto.divide(denominador, ESCALA, RoundingMode.HALF_UP);
        String nivel = clasificar(similitud);

        return new SimilitudRespuesta(similitud, nivel);
    }

    private void validarPerfil(List<BigDecimal> perfil, String nombreCampo) {
        if (perfil == null || perfil.isEmpty()) {
            throw new ApiException("SOLICITUD_INVALIDA",
                    "El campo '" + nombreCampo + "' es obligatorio y no puede estar vacío.");
        }
        for (BigDecimal valor : perfil) {
            if (valor == null) {
                throw new ApiException("SOLICITUD_INVALIDA",
                        "El campo '" + nombreCampo + "' solo puede contener números.");
            }
        }
        boolean todosCero = perfil.stream().allMatch(v -> v.compareTo(BigDecimal.ZERO) == 0);
        if (todosCero) {
            throw new ApiException("SOLICITUD_INVALIDA",
                    "El campo '" + nombreCampo + "' no puede tener todos sus valores en 0.");
        }
    }

    private String clasificar(BigDecimal similitud) {
        if (similitud.compareTo(UMBRAL_ALTA) >= 0) {
            return "ALTA";
        }
        if (similitud.compareTo(UMBRAL_MEDIA) >= 0) {
            return "MEDIA";
        }
        return "BAJA";
    }
}
