package com.rutaorigen.quindio.m02turista;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutaorigen.quindio.m02turista.dto.RegistroTuristaRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RegistroTuristaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("M02.1 - Registro de turista: validacion de contrasena, creacion 201 y correo duplicado 409")
    void registroTurista() throws Exception {
        // Sin numeros -> 400
        mockMvc.perform(post("/api/v1/turistas/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegistroTuristaRequest("Sofia Quindio", "sofia.invalida@correo.com", "SoloLetras"))))
                .andExpect(status().isBadRequest());

        // Menor de 8 caracteres -> 400
        mockMvc.perform(post("/api/v1/turistas/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegistroTuristaRequest("Sofia Quindio", "sofia.corta@correo.com", "Abc12"))))
                .andExpect(status().isBadRequest());

        // Registro valido -> 201
        RegistroTuristaRequest valido = new RegistroTuristaRequest(
                "Sofia Quindio", "sofia.quindio@correo.com", "Quindio2026");
        mockMvc.perform(post("/api/v1/turistas/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correo").value("sofia.quindio@correo.com"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));

        // Correo duplicado -> 409
        mockMvc.perform(post("/api/v1/turistas/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valido)))
                .andExpect(status().isConflict());
    }
}
