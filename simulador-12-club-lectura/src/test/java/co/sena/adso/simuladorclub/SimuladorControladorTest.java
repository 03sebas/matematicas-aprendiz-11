package co.sena.adso.simuladorclub;

import co.sena.adso.simuladorclub.cliente.ProveedorCliente;
import co.sena.adso.simuladorclub.cliente.ProveedorCliente.ProveedorNoDisponibleException;
import co.sena.adso.simuladorclub.cliente.ProveedorCliente.ProveedorRechazadoException;
import co.sena.adso.simuladorclub.service.SimilitudServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SimuladorControlador.class)
@Import(SimilitudServicio.class)
class SimuladorControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProveedorCliente proveedorCliente;

    @Test
    void similitudExitosaRetorna200YRealizaTresLlamadas() throws Exception {
        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenReturn(new BigDecimal("27.0000"));
        when(proveedorCliente.calcularNorma(List.of(new BigDecimal("5"), new BigDecimal("3"), new BigDecimal("0"), new BigDecimal("1"))))
                .thenReturn(new BigDecimal("5.9161"));
        when(proveedorCliente.calcularNorma(List.of(new BigDecimal("4"), new BigDecimal("2"), new BigDecimal("1"), new BigDecimal("1"))))
                .thenReturn(new BigDecimal("4.6904"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[5,3,0,1],\"perfilB\":[4,2,1,1]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.similitud").value(0.973))
                .andExpect(jsonPath("$.nivel").value("ALTA"));

        verify(proveedorCliente, times(1)).calcularProductoPunto(anyList(), anyList());
        verify(proveedorCliente, times(2)).calcularNorma(anyList());
    }

    @Test
    void similitudClasificaMediaYBaja() throws Exception {
        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenReturn(new BigDecimal("0.5000"));
        when(proveedorCliente.calcularNorma(anyList()))
                .thenReturn(new BigDecimal("1.0000"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,0],\"perfilB\":[0,1]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.similitud").value(0.5))
                .andExpect(jsonPath("$.nivel").value("MEDIA"));

        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenReturn(new BigDecimal("0.4999"));
        when(proveedorCliente.calcularNorma(anyList()))
                .thenReturn(new BigDecimal("1.0000"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,0],\"perfilB\":[0,1]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.similitud").value(0.4999))
                .andExpect(jsonPath("$.nivel").value("BAJA"));
    }

    @Test
    void similitudClasificaLimitesAltaYMedia() throws Exception {
        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenReturn(new BigDecimal("0.8000"));
        when(proveedorCliente.calcularNorma(anyList()))
                .thenReturn(new BigDecimal("1.0000"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,0],\"perfilB\":[1,0]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.similitud").value(0.8))
                .andExpect(jsonPath("$.nivel").value("ALTA"));

        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenReturn(new BigDecimal("0.7999"));
        when(proveedorCliente.calcularNorma(anyList()))
                .thenReturn(new BigDecimal("1.0000"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,0],\"perfilB\":[1,0]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.similitud").value(0.7999))
                .andExpect(jsonPath("$.nivel").value("MEDIA"));
    }

    @Test
    void validacionLocalSinPerfilARetorna400SinLlamarProveedor() throws Exception {
        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilB\":[1,2,3]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());

        verifyNoInteractions(proveedorCliente);
    }

    @Test
    void validacionLocalPerfilTodosCeroRetorna400SinLlamarProveedor() throws Exception {
        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[0,0,0],\"perfilB\":[1,2,3]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());

        verifyNoInteractions(proveedorCliente);
    }

    @Test
    void validacionLocalPerfilVacioONuloRetorna400SinLlamarProveedor() throws Exception {
        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[],\"perfilB\":[1,2]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        verifyNoInteractions(proveedorCliente);
    }

    @Test
    void proveedorResponde400SimuladorRetorna422() throws Exception {
        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenThrow(new ProveedorRechazadoException("Los vectores tienen longitudes diferentes."));

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2,3],\"perfilB\":[1,2]}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("DATOS_RECHAZADOS"))
                .andExpect(jsonPath("$.mensaje").value("Los vectores tienen longitudes diferentes."));
    }

    @Test
    void proveedorResponde500SimuladorRetorna503() throws Exception {
        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenThrow(new ProveedorNoDisponibleException());

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":[3,4]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.mensaje").value("El servicio de matemáticas no respondió."));
    }

    @Test
    void proveedorNoRespondeOTardaSimuladorRetorna503() throws Exception {
        when(proveedorCliente.calcularProductoPunto(anyList(), anyList()))
                .thenThrow(new ProveedorNoDisponibleException());

        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[1,2],\"perfilB\":[3,4]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void coercionCadenaANumeroRechazadaSinLlamarProveedor() throws Exception {
        mockMvc.perform(post("/api/simulador/similitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"perfilA\":[\"5\",3],\"perfilB\":[4,2]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());

        verifyNoInteractions(proveedorCliente);
    }
}
