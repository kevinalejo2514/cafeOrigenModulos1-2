package com.rutaorigen.quindio.m01inicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ConfirmarRecuperacionRequest(
        @Schema(description = "Token temporal enviado al correo registrado")
        @NotBlank(message = "El token de recuperación es obligatorio.")
        String token,

        @Schema(description = "Nueva contraseña (mínimo 8 caracteres, con letras y números)", example = "NuevaClave2026")
        @NotBlank(message = "La nueva contraseña es obligatoria.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,100}$",
                message = "La contraseña debe tener mínimo 8 caracteres, incluyendo letras y números."
        )
        String nuevaContrasena
) {
}
