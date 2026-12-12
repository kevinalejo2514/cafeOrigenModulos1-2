package com.rutaorigen.quindio.m02turista.service;

import com.rutaorigen.quindio.common.exception.RecursoNoEncontradoException;
import com.rutaorigen.quindio.common.model.EstadoRegistro;
import com.rutaorigen.quindio.m02turista.dto.TuristaResponse;
import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminTuristaService {

    private final UsuarioRepository usuarioRepository;

    public AdminTuristaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Page<TuristaResponse> consultarTuristas(
            String nombre, String correo, EstadoRegistro estado, Pageable pageable) {
        String filtroNombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : null;
        String filtroCorreo = (correo != null && !correo.isBlank()) ? correo.trim() : null;
        return usuarioRepository.buscarPorFiltros(Rol.TURISTA, filtroNombre, filtroCorreo, estado, pageable)
                .map(this::mapear);
    }

    @Transactional(readOnly = true)
    public TuristaResponse obtenerPorId(Long id) {
        Usuario turista = usuarioRepository.findByIdAndRol(id, Rol.TURISTA)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el turista con ID: " + id));
        return mapear(turista);
    }

    @Transactional
    public TuristaResponse cambiarEstado(Long id, EstadoRegistro nuevoEstado) {
        Usuario turista = usuarioRepository.findByIdAndRol(id, Rol.TURISTA)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el turista con ID: " + id));
        turista.setEstado(nuevoEstado);
        return mapear(usuarioRepository.save(turista));
    }

    private TuristaResponse mapear(Usuario u) {
        return new TuristaResponse(u.getId(), u.getNombreCompleto(), u.getCorreo(), u.getEstado(), u.getFechaCreacion());
    }
}
