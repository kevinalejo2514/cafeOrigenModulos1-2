package com.rutaorigen.quindio.m02turista.dto;

import com.rutaorigen.quindio.common.model.EstadoRegistro;

import java.time.LocalDateTime;

public record TuristaResponse(
        Long id,
        String nombreCompleto,
        String correo,
        EstadoRegistro estado,
        LocalDateTime fechaCreacion
) {
}
