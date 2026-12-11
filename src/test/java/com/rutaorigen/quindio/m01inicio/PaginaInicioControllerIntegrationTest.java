package com.rutaorigen.quindio.m01inicio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PaginaInicioControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("M01.1 - Pagina de inicio publica, OpenAPI y 404 en rutas inexistentes")
    void paginaInicioYErroresRuta() throws Exception {
        mockMvc.perform(get("/api/v1/inicio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proyecto").value("Ruta de Origen Quindío"))
                .andExpect(jsonPath("$.accesos.inicioSesion").value("/api/v1/inicio/sesion/login"))
                .andExpect(jsonPath("$.accesos.registroTurista").value("/api/v1/turistas/registro"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());

        mockMvc.perform(get("/api/v1/no-existe"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/inicio/no-existe"))
                .andExpect(status().isNotFound());
    }
}
