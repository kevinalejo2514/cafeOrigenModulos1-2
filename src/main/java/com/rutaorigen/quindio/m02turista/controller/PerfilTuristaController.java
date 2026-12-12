package com.rutaorigen.quindio.m02turista.controller;

import com.rutaorigen.quindio.m01inicio.dto.MensajeResponse;
import com.rutaorigen.quindio.m02turista.dto.ActualizarPerfilRequest;
import com.rutaorigen.quindio.m02turista.dto.EliminarCuentaRequest;
import com.rutaorigen.quindio.m02turista.dto.TuristaResponse;
import com.rutaorigen.quindio.m02turista.service.PerfilTuristaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/turistas/mi-perfil")
@Tag(name = "M02.2 - Perfil Propio del Turista", description = "Consulta, actualización y eliminación de cuenta del turista autenticado")
public class PerfilTuristaController {

    private final PerfilTuristaService perfilTuristaService;

    public PerfilTuristaController(PerfilTuristaService perfilTuristaService) {
        this.perfilTuristaService = perfilTuristaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('TURISTA')")
    @Operation(summary = "Consultar perfil propio (Turista)", security = @SecurityRequirement(name = "BearerAuth"))
    public TuristaResponse consultarMiPerfil(Authentication authentication) {
        return perfilTuristaService.obtenerPerfilPropio(authentication.getName());
    }

    @PutMapping
    @PreAuthorize("hasRole('TURISTA')")
    @Operation(summary = "Actualizar nombre o correo del perfil propio (Turista)", security = @SecurityRequirement(name = "BearerAuth"))
    public TuristaResponse actualizarMiPerfil(
            Authentication authentication,
            @Valid @RequestBody ActualizarPerfilRequest request) {
        return perfilTuristaService.actualizarPerfilPropio(authentication.getName(), request);
    }

    @DeleteMapping
    @PreAuthorize("hasRole('TURISTA')")
    @Operation(summary = "Eliminar cuenta propia confirmando contraseña (Turista)", security = @SecurityRequirement(name = "BearerAuth"))
    public MensajeResponse eliminarMiCuenta(
            Authentication authentication,
            @Valid @RequestBody EliminarCuentaRequest request) {
        return perfilTuristaService.eliminarCuentaPropia(authentication.getName(), request);
    }
}
