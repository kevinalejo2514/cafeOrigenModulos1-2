package com.rutaorigen.quindio.m01inicio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import com.rutaorigen.quindio.m01inicio.dto.CambiarContrasenaRequest;
import com.rutaorigen.quindio.m01inicio.dto.LoginRequest;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SesionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private void crearTuristaPrueba(String nombre, String correo, String clave) {
        if (!usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            usuarioRepository.save(new Usuario(nombre, correo, passwordEncoder.encode(clave), Rol.TURISTA));
        }
    }

    @Test
    @DisplayName("M01.2 - Login JWT 1 hora, logout con revocacion de token y manejo de errores HTTP")
    void loginLogoutYRevocacion() throws Exception {
        crearTuristaPrueba("Laura Sesion", "laura.sesion@correo.com", "Cafe2026");

        MvcResult loginResult = mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("laura.sesion@correo.com", "Cafe2026"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiraEnSegundos").value(3600))
                .andExpect(jsonPath("$.rol").value("TURISTA"))
                .andExpect(jsonPath("$.rutaDestino").value("/turista"))
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(post("/api/v1/inicio/sesion/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // Token revocado es rechazado con 401 en cualquier ruta protegida de M01
        mockMvc.perform(put("/api/v1/inicio/contrasena")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CambiarContrasenaRequest("Cafe2026", "Nueva2027", "Nueva2027"))))
                .andExpect(status().isUnauthorized());

        // Errores HTTP: 405, 400 y 415
        mockMvc.perform(delete("/api/v1/inicio/sesion/login"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{json-roto"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("M01.2 - Bloqueo temporal de 10 minutos tras 5 intentos fallidos consecutivos")
    void bloqueoPorCincoIntentosFallidos() throws Exception {
        crearTuristaPrueba("Carlos Bloqueo", "carlos.bloqueo@correo.com", "Clave1234");

        LoginRequest incorrecto = new LoginRequest("carlos.bloqueo@correo.com", "Incorrecta9");
        for (int i = 0; i < 4; i++) {
            mockMvc.perform(post("/api/v1/inicio/sesion/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(incorrecto)))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incorrecto)))
                .andExpect(status().isLocked());

        mockMvc.perform(post("/api/v1/inicio/sesion/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("carlos.bloqueo@correo.com", "Clave1234"))))
                .andExpect(status().isLocked());
    }
}
