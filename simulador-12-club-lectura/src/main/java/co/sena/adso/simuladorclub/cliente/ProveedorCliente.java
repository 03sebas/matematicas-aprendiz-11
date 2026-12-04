
package co.sena.adso.simuladorclub.cliente;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ProveedorCliente {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ProveedorCliente(
            RestClient proveedorRestClient,
            ObjectMapper objectMapper) {

        this.restClient = proveedorRestClient;
        this.objectMapper = objectMapper;
    }

    public BigDecimal calcularProductoPunto(
            List<BigDecimal> perfilA,
            List<BigDecimal> perfilB) {

        if (perfilA == null || perfilB == null) {
            throw new ProveedorRechazadoException("Los vectores 'a' y 'b' son obligatorios.");
        }

        Map<String, List<BigDecimal>> solicitud = Map.of(
                "a", perfilA,
                "b", perfilB
        );

        RespuestaProducto respuesta = ejecutar(() ->
                restClient.post()
                        .uri("/api/vectores/producto-punto")
                        .body(solicitud)
                        .retrieve()
                        .body(RespuestaProducto.class)
        );

        if (respuesta == null || respuesta.resultado() == null) {
            throw new ProveedorNoDisponibleException();
        }

        return respuesta.resultado();
    }

    public BigDecimal calcularNorma(List<BigDecimal> perfil) {

        if (perfil == null) {
            throw new ProveedorRechazadoException("El campo 'vector' es obligatorio.");
        }

        Map<String, List<BigDecimal>> solicitud =
                Map.of("vector", perfil);

        RespuestaNorma respuesta = ejecutar(() ->
                restClient.post()
                        .uri("/api/vectores/norma")
                        .body(solicitud)
                        .retrieve()
                        .body(RespuestaNorma.class)
        );

        if (respuesta == null || respuesta.norma() == null) {
            throw new ProveedorNoDisponibleException();
        }

        return respuesta.norma();
    }

    private <T> T ejecutar(java.util.function.Supplier<T> llamada) {
        try {
            return llamada.get();

        } catch (RestClientResponseException ex) {

            HttpStatusCode status = ex.getStatusCode();

            if (status.value() == 400) {
                throw new ProveedorRechazadoException(
                        obtenerMensajeError(ex.getResponseBodyAsString())
                );
            }

            throw new ProveedorNoDisponibleException();

        } catch (RestClientException ex) {

            throw new ProveedorNoDisponibleException();
        }
    }

    private String obtenerMensajeError(String cuerpo) {

        try {
            JsonNode json = objectMapper.readTree(cuerpo);

            if (json.hasNonNull("mensaje")) {
                String mensaje = json.get("mensaje").asText();
                if (!mensaje.isBlank()) {
                    return mensaje;
                }
            }

        } catch (Exception ignored) {
            // El proveedor no devolvió un JSON de error válido.
        }

        return "El proveedor rechazó los datos.";
    }

    public record RespuestaProducto(BigDecimal resultado) {}

    public record RespuestaNorma(BigDecimal norma) {}

    public static class ProveedorRechazadoException
            extends RuntimeException {

        public ProveedorRechazadoException(String mensaje) {
            super(mensaje);
        }
    }

    public static class ProveedorNoDisponibleException
            extends RuntimeException {
    }
}
