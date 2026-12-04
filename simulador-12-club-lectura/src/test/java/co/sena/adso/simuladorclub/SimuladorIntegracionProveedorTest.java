package co.sena.adso.simuladorclub;

import co.sena.adso.simuladorclub.cliente.ProveedorCliente;
import co.sena.adso.simuladorclub.config.RestClientConfig;
import co.sena.adso.simuladorclub.error.ManejadorErrores;
import co.sena.adso.simuladorclub.service.SimilitudServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SimuladorIntegracionProveedorTest {

    private static final String URL_PRUEBA = "http://proveedor-prueba.local:8090";

    private MockMvc mockMvc;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(URL_PRUEBA);
        server = MockRestServiceServer.bindTo(builder).build();
        ProveedorCliente proveedorCliente = new ProveedorCliente(builder.build(), new ObjectMapper());
        SimilitudServicio servicio = new SimilitudServicio(proveedorCliente);
        SimuladorControlador controlador = new SimuladorControlador(servicio);

        mockMvc = MockMvcBuilders.standaloneSetup(controlador)
                .setControllerAdvice(new ManejadorErrores())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void verificaTresLlamadasAlProveedorYResultadoFinal() throws Exception {
        server.expect(requestTo(URL_PRUEBA + "/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"a\":[5,3,0,1],\"b\":[4,2,1,1]}"))
                .andRespond(withSuccess("{\"resultado\":27.0000}", MediaType.APPLICATION_JSON));

        server.expect(requestTo(URL_PRUEBA + "/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"vector\":[5,3,0,1]}"))
                .andRespond(withSuccess("{\"norma\":5.9161}", MediaType.APPLICATION_JSON));

        server.expect(requestTo(URL_PRUEBA + "/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"vector\":[4,2,1,1]}"))
                .andRespond(withSuccess("{\"norma\":4.6904}", MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[5,3,0,1],\"perfilB\":[4,2,1,1]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.similitud").value(0.973))
                .andExpect(jsonPath("$.nivel", is("ALTA")))
                .andExpect(jsonPath("$.modoTolerante").doesNotExist())
                .andExpect(jsonPath("$.*", hasSize(2)));

        server.verify();
    }

    @Test
    void validacionLocalRetorna400SinLlamarAlProveedor() throws Exception {
        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[0,0,0],\"perfilB\":[1,2,3]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("SOLICITUD_INVALIDA")))
                .andExpect(jsonPath("$.mensaje").isString());

        server.verify();
    }

    @Test
    void rechazoDelProveedor400Retorna422ConMensajeDelProveedor() throws Exception {
        server.expect(requestTo(URL_PRUEBA + "/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"codigo\":\"LONGITUD_DISTINTA\",\"mensaje\":\"Los vectores tienen longitudes diferentes.\"}"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2,3],\"perfilB\":[1,2]}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo", is("DATOS_RECHAZADOS")))
                .andExpect(jsonPath("$.mensaje", is("Los vectores tienen longitudes diferentes.")))
                .andExpect(jsonPath("$.modoTolerante").doesNotExist());

        server.verify();
    }

    @Test
    void error500DelProveedorRetorna503ConContrato() throws Exception {
        server.expect(requestTo(URL_PRUEBA + "/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":[3,4]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo", is("PROVEEDOR_NO_DISPONIBLE")))
                .andExpect(jsonPath("$.mensaje", is("El servicio de matemáticas no respondió.")))
                .andExpect(jsonPath("$.modoTolerante").doesNotExist());

        server.verify();
    }

    @Test
    void proveedorNoDisponibleRetorna503ConContrato() throws Exception {
        server.expect(requestTo(URL_PRUEBA + "/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new ConnectException("Connection refused")));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":[3,4]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo", is("PROVEEDOR_NO_DISPONIBLE")))
                .andExpect(jsonPath("$.mensaje", is("El servicio de matemáticas no respondió.")));

        server.verify();
    }

    @Test
    void proveedorResponde503EnSegundaLlamadaRetorna503() throws Exception {
        server.expect(requestTo(URL_PRUEBA + "/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"resultado\":11.0000}", MediaType.APPLICATION_JSON));

        server.expect(requestTo(URL_PRUEBA + "/api/vectores/norma"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":[3,4]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo", is("PROVEEDOR_NO_DISPONIBLE")))
                .andExpect(jsonPath("$.mensaje", is("El servicio de matemáticas no respondió.")));

        server.verify();
    }

    @Test
    void timeoutDelProveedorSeConvierteEn503ConContrato() throws Exception {
        server.expect(requestTo(URL_PRUEBA + "/api/vectores/producto-punto"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":[3,4]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo", is("PROVEEDOR_NO_DISPONIBLE")))
                .andExpect(jsonPath("$.mensaje", is("El servicio de matemáticas no respondió.")));

        server.verify();
    }

    @Test
    void timeoutConfiguradoEsExactamenteDosSegundos() {
        org.junit.jupiter.api.Assertions.assertEquals(2000L, RestClientConfig.TIMEOUT_PROVEEDOR.toMillis());
    }
}
