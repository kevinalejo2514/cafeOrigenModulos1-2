package com.rutaorigen.quindio.m01inicio.controller;

import com.rutaorigen.quindio.m01inicio.dto.InicioResponse;
import com.rutaorigen.quindio.m01inicio.service.PaginaInicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inicio")
@Tag(name = "M01.1 - Página de Inicio", description = "Información pública de bienvenida y accesos principales")
public class PaginaInicioController {

    private final PaginaInicioService paginaInicioService;

    public PaginaInicioController(PaginaInicioService paginaInicioService) {
        this.paginaInicioService = paginaInicioService;
    }

    @GetMapping
    @Operation(summary = "Consultar página de inicio pública (Visitante)")
    public InicioResponse obtenerPaginaInicio() {
        return paginaInicioService.obtenerPaginaInicio();
    }
}
