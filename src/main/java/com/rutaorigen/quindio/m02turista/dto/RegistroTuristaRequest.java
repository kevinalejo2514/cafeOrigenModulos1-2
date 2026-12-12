package com.rutaorigen.quindio.m02turista.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroTuristaRequest(
        @Schema(description = "Nombre completo del turista", example = "Camila Andrea Morales")
        @NotBlank(message = "El nombre completo es obligatorio.")
        @Size(min = 3, max = 120, message = "El nombre completo debe tener entre 3 y 120 caracteres.")
        String nombreCompleto,

        @Schema(description = "Correo electrónico único", example = "camila.turista@correo.com")
        @NotBlank(message = "El correo electrónico es obligatorio.")
        @Email(message = "El correo electrónico no tiene un formato válido.")
        @Size(max = 150, message = "El correo electrónico no debe superar los 150 caracteres.")
        String correo,

        @Schema(description = "Contraseña (mínimo 8 caracteres, con letras y números)", example = "CafeQuindio2026")
        @NotBlank(message = "La contraseña es obligatoria.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,100}$",
                message = "La contraseña debe tener mínimo 8 caracteres, incluyendo letras y números."
        )
        String password
) {
}
