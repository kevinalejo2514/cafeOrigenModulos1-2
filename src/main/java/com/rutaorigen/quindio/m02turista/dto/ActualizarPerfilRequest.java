package com.rutaorigen.quindio.m02turista.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilRequest(
        @Schema(description = "Nombre completo actualizado", example = "Camila Andrea Morales Ríos")
        @NotBlank(message = "El nombre completo es obligatorio.")
        @Size(min = 3, max = 120, message = "El nombre completo debe tener entre 3 y 120 caracteres.")
        String nombreCompleto,

        @Schema(description = "Correo electrónico actualizado", example = "camila.nueva@correo.com")
        @NotBlank(message = "El correo electrónico es obligatorio.")
        @Email(message = "El correo electrónico no tiene un formato válido.")
        @Size(max = 150, message = "El correo electrónico no debe superar los 150 caracteres.")
        String correo
) {
}
