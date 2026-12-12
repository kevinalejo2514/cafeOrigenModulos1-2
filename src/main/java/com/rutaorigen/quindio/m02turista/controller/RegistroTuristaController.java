package com.rutaorigen.quindio.m02turista.controller;

import com.rutaorigen.quindio.m02turista.dto.RegistroTuristaRequest;
import com.rutaorigen.quindio.m02turista.dto.TuristaResponse;
import com.rutaorigen.quindio.m02turista.service.RegistroTuristaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/turistas/registro")
@Tag(name = "M02.1 - Registro de Turista", description = "Creación pública de cuentas para visitantes")
public class RegistroTuristaController {

    private final RegistroTuristaService registroTuristaService;

    public RegistroTuristaController(RegistroTuristaService registroTuristaService) {
        this.registroTuristaService = registroTuristaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una nueva cuenta de turista (Visitante)")
    public TuristaResponse registrar(@Valid @RequestBody RegistroTuristaRequest request) {
        return registroTuristaService.registrar(request);
    }
}
