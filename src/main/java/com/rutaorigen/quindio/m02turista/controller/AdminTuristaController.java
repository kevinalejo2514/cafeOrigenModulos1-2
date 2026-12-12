package com.rutaorigen.quindio.m02turista.controller;

import com.rutaorigen.quindio.common.model.EstadoRegistro;
import com.rutaorigen.quindio.common.model.EstadoRequest;
import com.rutaorigen.quindio.m02turista.dto.TuristaResponse;
import com.rutaorigen.quindio.m02turista.service.AdminTuristaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/turistas")
@Tag(name = "M02.3 - Administración de Turistas", description = "Consulta paginada con filtros y control de estado de turistas (solo ADMIN)")
public class AdminTuristaController {

    private final AdminTuristaService adminTuristaService;

    public AdminTuristaController(AdminTuristaService adminTuristaService) {
        this.adminTuristaService = adminTuristaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Consultar turistas con filtros opcionales (ADMIN)", security = @SecurityRequirement(name = "BearerAuth"))
    public Page<TuristaResponse> consultarTuristas(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String correo,
            @RequestParam(required = false) EstadoRegistro estado,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return adminTuristaService.consultarTuristas(nombre, correo, estado, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Consultar detalle de un turista por ID (ADMIN)", security = @SecurityRequirement(name = "BearerAuth"))
    public TuristaResponse obtenerPorId(@PathVariable Long id) {
        return adminTuristaService.obtenerPorId(id);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activar o inactivar cuenta de turista (ADMIN)", security = @SecurityRequirement(name = "BearerAuth"))
    public TuristaResponse cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody EstadoRequest request) {
        return adminTuristaService.cambiarEstado(id, request.estado());
    }
}
