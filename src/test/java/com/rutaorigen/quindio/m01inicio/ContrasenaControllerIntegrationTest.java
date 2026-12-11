package com.rutaorigen.quindio.m01inicio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import com.rutaorigen.quindio.m01inicio.dto.*;
import com.rutaorigen.quindio.m01inicio.entity.TokenRecuperacion;
import com.rutaorigen.quindio.m01inicio.repository.TokenRecuperacionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContrasenaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TokenRecuperacionRepository tokenRecuperacionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("M01.3 - Recuperacion temporal y cambio de contrasena estando autenticado")
    void recuperacionYCambioContrasena() throws Exception {
        if (!usuarioRepository.existsByCorreoIgnoreCase("ana.clave@correo.com")) {
            usuarioRepository.save(new Usuario(
                    "Ana Clave", "ana.clave@correo.com", passwordEncoder.encode("Inicial123"), Rol.TURISTA));
        }

        // Solicitar recuperacion
        mockMvc.perform(post("/api/v1/inicio/contrasena/recuperacion/solicitar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SolicitarRecuperacionRequest("ana.clave@correo.com"))))
                .andExpect(status().isOk());

        TokenRecuperacion tokenRec = tokenRecuperacionRepository.findAll().stream()
                .filter(t -> !t.isUsado())
                .reduce((a, b) -> b)
                .orElseThrow();

        // Confirmar recuperacion
        mockMvc.perform(post("/api/v1/inicio/contrasena/recuperacion/confirmar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ConfirmarRecuperacionRequest(tokenRec.getToken(), "NuevaClave1"))))
                .andExpect(status().isOk());

        // Reutilizar el token ya usado devuelve 409
        mockMvc.perform(post("/api/v1/inicio/contrasena/recuperacion/confirmar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ConfirmarRecuperacionRequest(tokenRec.getToken(), "OtraClave2"))))
                .andExpect(status().isConflict());

        // Login con la nueva clave
        MvcResult loginResult = mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("ana.clave@correo.com", "NuevaClave1"))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();

        // Cambio con contrasena actual incorrecta devuelve 401
        mockMvc.perform(put("/api/v1/inicio/contrasena")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CambiarContrasenaRequest("Erronea99", "FinalClave9", "FinalClave9"))))
                .andExpect(status().isUnauthorized());

        // Cambio exitoso
        mockMvc.perform(put("/api/v1/inicio/contrasena")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CambiarContrasenaRequest("NuevaClave1", "FinalClave9", "FinalClave9"))))
                .andExpect(status().isOk());

        // Verifica login con la clave final
        mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("ana.clave@correo.com", "FinalClave9"))))
                .andExpect(status().isOk());
    }
}
