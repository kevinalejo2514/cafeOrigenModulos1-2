package com.rutaorigen.quindio.m02turista;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutaorigen.quindio.m01inicio.dto.LoginRequest;
import com.rutaorigen.quindio.m02turista.dto.ActualizarPerfilRequest;
import com.rutaorigen.quindio.m02turista.dto.EliminarCuentaRequest;
import com.rutaorigen.quindio.m02turista.dto.RegistroTuristaRequest;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerfilTuristaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("M02.2 - Consulta, edicion de perfil propio y eliminacion fisica confirmando clave")
    void gestionPerfilPropio() throws Exception {
        // Sin autenticacion -> 401
        mockMvc.perform(get("/api/v1/turistas/mi-perfil"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/turistas/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegistroTuristaRequest("Mateo Perfil", "mateo.perfil@correo.com", "Perfil2026"))))
                .andExpect(status().isCreated());

        MvcResult loginRes = mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("mateo.perfil@correo.com", "Perfil2026"))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString()).get("token").asText();

        // Consultar perfil propio
        mockMvc.perform(get("/api/v1/turistas/mi-perfil")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Mateo Perfil"));

        // Actualizar perfil propio
        mockMvc.perform(put("/api/v1/turistas/mi-perfil")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ActualizarPerfilRequest("Mateo Editado", "mateo.perfil@correo.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Mateo Editado"));

        // Eliminar cuenta con contrasena incorrecta -> 401
        mockMvc.perform(delete("/api/v1/turistas/mi-perfil")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EliminarCuentaRequest("Erronea123"))))
                .andExpect(status().isUnauthorized());

        // Eliminar cuenta con contrasena valida -> 200 y borrado fisico en BD
        mockMvc.perform(delete("/api/v1/turistas/mi-perfil")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EliminarCuentaRequest("Perfil2026"))))
                .andExpect(status().isOk());

        assertThat(usuarioRepository.existsByCorreoIgnoreCase("mateo.perfil@correo.com")).isFalse();
    }
}
