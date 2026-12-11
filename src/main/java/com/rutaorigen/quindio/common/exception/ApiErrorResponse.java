package com.rutaorigen.quindio.common.exception;

import java.time.LocalDateTime;
import java.util.Map;

// Estructura estandar para las respuestas de error de la API
public record ApiErrorResponse(
        LocalDateTime fechaHora,
        int estado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> camposInvalidos
) {
}
