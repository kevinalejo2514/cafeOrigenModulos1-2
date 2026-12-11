package com.rutaorigen.quindio.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(
        @Schema(description = "Nuevo estado del registro", example = "INACTIVO")
        @NotNull(message = "El estado es obligatorio (ACTIVO o INACTIVO).")
        EstadoRegistro estado
) {
}
