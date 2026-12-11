package com.rutaorigen.quindio.m01inicio.controller;

import com.rutaorigen.quindio.m01inicio.dto.AuthResponse;
import com.rutaorigen.quindio.m01inicio.dto.LoginRequest;
import com.rutaorigen.quindio.m01inicio.dto.MensajeResponse;
import com.rutaorigen.quindio.m01inicio.service.SesionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inicio/sesion")
@Tag(name = "M01.2 - Gestión de Sesión", description = "Inicio de sesión con JWT (1 hora), bloqueo por intentos fallidos y cierre de sesión")
public class SesionController {

    private final SesionService sesionService;

    public SesionController(SesionService sesionService) {
        this.sesionService = sesionService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con correo y contraseña")
    public AuthResponse iniciarSesion(@Valid @RequestBody LoginRequest request) {
        return sesionService.iniciarSesion(request);
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión revocando el token JWT actual", security = @SecurityRequirement(name = "BearerAuth"))
    public MensajeResponse cerrarSesion(@RequestHeader("Authorization") String authorizationHeader) {
        return sesionService.cerrarSesion(authorizationHeader);
    }
}
