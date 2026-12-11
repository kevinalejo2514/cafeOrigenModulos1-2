package com.rutaorigen.quindio.m01inicio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambiarContrasenaRequest(
        @Schema(description = "Contraseña actual de la cuenta", example = "ClaveActual2026")
        @NotBlank(message = "La contraseña actual es obligatoria.")
        String contrasenaActual,

        @Schema(description = "Nueva contraseña (mínimo 8 caracteres, con letras y números)", example = "ClaveNueva2026")
        @NotBlank(message = "La nueva contraseña es obligatoria.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,100}$",
                message = "La contraseña debe tener mínimo 8 caracteres, incluyendo letras y números."
        )
        String nuevaContrasena,

        @Schema(description = "Confirmación de la nueva contraseña", example = "ClaveNueva2026")
        @NotBlank(message = "La confirmación de la contraseña es obligatoria.")
        String confirmacionContrasena
) {
}
