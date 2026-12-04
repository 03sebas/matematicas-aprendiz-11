package co.sena.adso.simuladorclub;

import co.sena.adso.simuladorclub.cliente.ProveedorCliente;
import co.sena.adso.simuladorclub.cliente.ProveedorCliente.ProveedorNoDisponibleException;
import co.sena.adso.simuladorclub.cliente.ProveedorCliente.ProveedorRechazadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProveedorClienteTest {

    private MockRestServiceServer server;
    private ProveedorCliente cliente;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8090");
        server = MockRestServiceServer.bindTo(builder).build();
        cliente = new ProveedorCliente(builder.build(), new ObjectMapper());
    }

    @Test
    void calcularProductoPuntoExitoso() {
        server.expect(requestTo("http://localhost:8090/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"a\":[1,2],\"b\":[3,4]}"))
                .andRespond(withSuccess("{\"resultado\":11.0000}", MediaType.APPLICATION_JSON));

        BigDecimal resultado = cliente.calcularProductoPunto(
                List.of(new BigDecimal("1"), new BigDecimal("2")),
                List.of(new BigDecimal("3"), new BigDecimal("4"))
        );

        assertEquals(0, new BigDecimal("11.0000").compareTo(resultado));
        server.verify();
    }

    @Test
    void calcularNormaExitosa() {
        server.expect(requestTo("http://localhost:8090/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"vector\":[3,4]}"))
                .andRespond(withSuccess("{\"norma\":5.0000}", MediaType.APPLICATION_JSON));

        BigDecimal norma = cliente.calcularNorma(
                List.of(new BigDecimal("3"), new BigDecimal("4"))
        );

        assertEquals(0, new BigDecimal("5.0000").compareTo(norma));
        server.verify();
    }

    @Test
    void proveedorRetorna400ConMensajeLanzaProveedorRechazado() {
        server.expect(requestTo("http://localhost:8090/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"codigo\":\"DIMENSION_INVALIDA\",\"mensaje\":\"Los vectores deben tener la misma longitud.\"}"));

        ProveedorRechazadoException ex = assertThrows(ProveedorRechazadoException.class, () ->
                cliente.calcularProductoPunto(List.of(BigDecimal.ONE), List.of(BigDecimal.ONE, BigDecimal.TEN)));

        assertEquals("Los vectores deben tener la misma longitud.", ex.getMessage());
        server.verify();
    }

    @Test
    void proveedorRetorna400ConJsonInvalidoUsaMensajePorDefecto() {
        server.expect(requestTo("http://localhost:8090/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.TEXT_PLAIN)
                        .body("error plano"));

        ProveedorRechazadoException ex = assertThrows(ProveedorRechazadoException.class, () ->
                cliente.calcularNorma(List.of(BigDecimal.ZERO)));

        assertEquals("El proveedor rechazó los datos.", ex.getMessage());
        server.verify();
    }

    @Test
    void proveedorRetorna400ConMensajeEnBlancoUsaMensajePorDefecto() {
        server.expect(requestTo("http://localhost:8090/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"codigo\":\"LONGITUD_INVALIDA\",\"mensaje\":\"   \"}"));

        ProveedorRechazadoException ex = assertThrows(ProveedorRechazadoException.class, () ->
                cliente.calcularNorma(List.of(BigDecimal.ZERO)));

        assertEquals("El proveedor rechazó los datos.", ex.getMessage());
        server.verify();
    }

    @Test
    void proveedorRetorna500LanzaProveedorNoDisponible() {
        server.expect(requestTo("http://localhost:8090/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        assertThrows(ProveedorNoDisponibleException.class, () ->
                cliente.calcularProductoPunto(List.of(BigDecimal.ONE), List.of(BigDecimal.ONE)));
        server.verify();
    }

    @Test
    void proveedorRetornaJsonSinCampoResultadoLanzaProveedorNoDisponible() {
        server.expect(requestTo("http://localhost:8090/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThrows(ProveedorNoDisponibleException.class, () ->
                cliente.calcularProductoPunto(List.of(BigDecimal.ONE), List.of(BigDecimal.ONE)));
        server.verify();
    }

    @Test
    void vectoresNulosRechazadosSinLlamarAlProveedor() {
        ProveedorRechazadoException exProd = assertThrows(ProveedorRechazadoException.class, () ->
                cliente.calcularProductoPunto(null, List.of(BigDecimal.ONE)));
        assertEquals("Los vectores 'a' y 'b' son obligatorios.", exProd.getMessage());

        ProveedorRechazadoException exNorma = assertThrows(ProveedorRechazadoException.class, () ->
                cliente.calcularNorma(null));
        assertEquals("El campo 'vector' es obligatorio.", exNorma.getMessage());
    }

    @Test
    void timeoutDelProveedorLanzaProveedorNoDisponible() {
        server.expect(requestTo("http://localhost:8090/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new java.net.SocketTimeoutException("Read timed out")));

        assertThrows(ProveedorNoDisponibleException.class, () ->
                cliente.calcularProductoPunto(List.of(BigDecimal.ONE), List.of(BigDecimal.ONE)));
        server.verify();
    }

    @Test
    void falloAccesoProveedorLanzaProveedorNoDisponible() {
        server.expect(requestTo("http://localhost:8090/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new java.net.ConnectException("Connection refused")));

        assertThrows(ProveedorNoDisponibleException.class, () ->
                cliente.calcularNorma(List.of(BigDecimal.ONE)));
        server.verify();
    }
}
