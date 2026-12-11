package com.rutaorigen.quindio.m01inicio.controller;

import com.rutaorigen.quindio.m01inicio.dto.CambiarContrasenaRequest;
import com.rutaorigen.quindio.m01inicio.dto.ConfirmarRecuperacionRequest;
import com.rutaorigen.quindio.m01inicio.dto.MensajeResponse;
import com.rutaorigen.quindio.m01inicio.dto.SolicitarRecuperacionRequest;
import com.rutaorigen.quindio.m01inicio.service.ContrasenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inicio/contrasena")
@Tag(name = "M01.3 - Gestión de Contraseña", description = "Recuperación temporal por correo y cambio de contraseña en sesión")
public class ContrasenaController {

    private final ContrasenaService contrasenaService;

    public ContrasenaController(ContrasenaService contrasenaService) {
        this.contrasenaService = contrasenaService;
    }

    @PostMapping("/recuperacion/solicitar")
    @Operation(summary = "Solicitar recuperación de contraseña por correo")
    public MensajeResponse solicitarRecuperacion(@Valid @RequestBody SolicitarRecuperacionRequest request) {
        return contrasenaService.solicitarRecuperacion(request);
    }

    @PostMapping("/recuperacion/confirmar")
    @Operation(summary = "Restablecer contraseña usando el token temporal")
    public MensajeResponse confirmarRecuperacion(@Valid @RequestBody ConfirmarRecuperacionRequest request) {
        return contrasenaService.confirmarRecuperacion(request);
    }

    @PutMapping
    @Operation(summary = "Cambiar contraseña actual estando autenticado", security = @SecurityRequirement(name = "BearerAuth"))
    public MensajeResponse cambiarContrasena(
            Authentication authentication,
            @Valid @RequestBody CambiarContrasenaRequest request) {
        return contrasenaService.cambiarContrasena(authentication.getName(), request);
    }
}
