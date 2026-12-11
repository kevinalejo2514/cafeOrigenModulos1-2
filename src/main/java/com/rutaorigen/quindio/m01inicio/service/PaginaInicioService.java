package com.rutaorigen.quindio.m01inicio.service;

import com.rutaorigen.quindio.m01inicio.dto.InicioResponse;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PaginaInicioService {

    public InicioResponse obtenerPaginaInicio() {
        Map<String, String> accesos = new LinkedHashMap<>();
        accesos.put("inicioSesion", "/api/v1/inicio/sesion/login");
        accesos.put("recuperacionContrasena", "/api/v1/inicio/contrasena/recuperacion/solicitar");
        accesos.put("registroTurista", "/api/v1/turistas/registro");
        accesos.put("directorio", "/directorio");
        accesos.put("rutas", "/rutas");
        accesos.put("novedades", "/novedades");

        return new InicioResponse(
                "Ruta de Origen Quindío",
                "Cada grano tiene una historia. Ven a vivirla…",
                accesos
        );
    }
}
