package com.rutaorigen.quindio.m01inicio.dto;

import java.util.Map;

public record InicioResponse(
        String proyecto,
        String lema,
        Map<String, String> accesos
) {
}
