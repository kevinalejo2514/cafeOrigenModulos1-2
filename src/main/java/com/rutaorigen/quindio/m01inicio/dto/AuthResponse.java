package com.rutaorigen.quindio.m01inicio.dto;

import com.rutaorigen.quindio.common.usuario.Rol;

public record AuthResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        Long usuarioId,
        String nombreCompleto,
        String correo,
        Rol rol,
        String rutaDestino,
        String mensaje
) {
}
