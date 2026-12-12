package com.rutaorigen.quindio.m02turista;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutaorigen.quindio.common.model.EstadoRegistro;
import com.rutaorigen.quindio.common.model.EstadoRequest;
import com.rutaorigen.quindio.m01inicio.dto.LoginRequest;
import com.rutaorigen.quindio.m02turista.dto.RegistroTuristaRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminTuristaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String login(String correo, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(correo, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @DisplayName("M02.3 - Consulta paginada, detalle, ordenamiento invalido 400 y cambio de estado (solo ADMIN)")
    void administracionDeTuristas() throws Exception {
        MvcResult creado = mockMvc.perform(post("/api/v1/turistas/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegistroTuristaRequest("Pedro AdminTest", "pedro.admin@correo.com", "Turista123"))))
                .andExpect(status().isCreated())
                .andReturn();
        Long turistaId = objectMapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();

        String tokenTurista = login("pedro.admin@correo.com", "Turista123");
        String tokenAdmin = login("admin@rutaorigenquindio.com", "TestAdminPassword2026*");

        // Un turista no puede acceder a rutas administrativas -> 403
        mockMvc.perform(get("/api/v1/admin/turistas")
                        .header("Authorization", "Bearer " + tokenTurista))
                .andExpect(status().isForbidden());

        // Admin consulta con filtro por nombre
        mockMvc.perform(get("/api/v1/admin/turistas")
                        .param("nombre", "Pedro AdminTest")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].correo").value("pedro.admin@correo.com"));

        // Ordenamiento invalido devuelve 400
        mockMvc.perform(get("/api/v1/admin/turistas")
                        .param("sort", "campoInexistente")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isBadRequest());

        // Admin consulta detalle por ID
        mockMvc.perform(get("/api/v1/admin/turistas/{id}", turistaId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(turistaId));

        // Admin inactiva la cuenta del turista
        mockMvc.perform(patch("/api/v1/admin/turistas/{id}/estado", turistaId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EstadoRequest(EstadoRegistro.INACTIVO))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("INACTIVO"));

        // Cuenta inactiva no puede iniciar sesion -> 423
        mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("pedro.admin@correo.com", "Turista123"))))
                .andExpect(status().isLocked());

        // Admin reactiva la cuenta
        mockMvc.perform(patch("/api/v1/admin/turistas/{id}/estado", turistaId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EstadoRequest(EstadoRegistro.ACTIVO))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }
}
