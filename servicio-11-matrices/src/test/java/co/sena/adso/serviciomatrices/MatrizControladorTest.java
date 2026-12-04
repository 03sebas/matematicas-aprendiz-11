package co.sena.adso.serviciomatrices;

import co.sena.adso.serviciomatrices.controller.MatrizControlador;
import co.sena.adso.serviciomatrices.service.MatrizServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MatrizControlador.class)
@Import(MatrizServicio.class)
class MatrizControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void determinante2x2Exitoso() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[2,3],[1,4]]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.determinante").value(5.0))
                .andExpect(jsonPath("$.compatibilidad").doesNotExist())
                .andExpect(jsonPath("$.*", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void determinante3x3ConDecimalesExitoso() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[1.5,0,0],[0,2,0],[0,0,1.25]]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.determinante").value(3.75));
    }

    @Test
    void determinanteDimensionInvalida() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[1,2,3],[4,5,6]]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DIMENSION_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void determinanteSinCampoMatrizRetornaSolicitudInvalida() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void determinanteTipoIncorrectoRetornaSolicitudInvalida() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[\"abc\",2],[3,4]]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void determinanteCoercionCadenaANumeroRechazada() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[\"1\",2],[3,4]]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void inversa2x2Exitosa() throws Exception {
        mockMvc.perform(post("/api/matrices/inversa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[4,7],[2,6]]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.inversa[0][0]").value(0.6))
                .andExpect(jsonPath("$.inversa[0][1]").value(-0.7))
                .andExpect(jsonPath("$.inversa[1][0]").value(-0.2))
                .andExpect(jsonPath("$.inversa[1][1]").value(0.4))
                .andExpect(jsonPath("$.compatibilidad").doesNotExist())
                .andExpect(jsonPath("$.*", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void inversaMatrizSingularRetorna400() throws Exception {
        mockMvc.perform(post("/api/matrices/inversa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[1,2],[2,4]]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MATRIZ_SINGULAR"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void inversaDimensionNo2x2Retorna400() throws Exception {
        mockMvc.perform(post("/api/matrices/inversa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[1,0,0],[0,1,0],[0,0,1]]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DIMENSION_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void inversaSolicitudInvalidaRetorna400() throws Exception {
        mockMvc.perform(post("/api/matrices/inversa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void inversaTipoIncorrectoRetorna400() throws Exception {
        mockMvc.perform(post("/api/matrices/inversa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[\"a\",1],[2,3]]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void determinanteMatrizVaciaRetornaDimensionInvalida() throws Exception {
        mockMvc.perform(post("/api/matrices/determinante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DIMENSION_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void inversaRedondeoHalfUpACuatroDecimales() throws Exception {
        mockMvc.perform(post("/api/matrices/inversa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matriz\":[[1,2],[0,3]]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inversa[0][0]").value(1.0))
                .andExpect(jsonPath("$.inversa[0][1]").value(-0.6667))
                .andExpect(jsonPath("$.inversa[1][0]").value(0.0))
                .andExpect(jsonPath("$.inversa[1][1]").value(0.3333));
    }
}
