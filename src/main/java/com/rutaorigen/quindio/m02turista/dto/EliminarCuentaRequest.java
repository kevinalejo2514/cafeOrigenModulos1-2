package com.rutaorigen.quindio.m02turista.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record EliminarCuentaRequest(
        @Schema(description = "Contraseña actual para confirmar la eliminación de la cuenta", example = "CafeQuindio2026")
        @NotBlank(message = "Debes confirmar tu contraseña actual para eliminar la cuenta.")
        String password
) {
}
