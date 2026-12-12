package com.rutaorigen.quindio.m02turista.service;

import com.rutaorigen.quindio.common.exception.RecursoNoEncontradoException;
import com.rutaorigen.quindio.common.exception.ReglaNegocioException;
import com.rutaorigen.quindio.m01inicio.dto.MensajeResponse;
import com.rutaorigen.quindio.m02turista.dto.ActualizarPerfilRequest;
import com.rutaorigen.quindio.m02turista.dto.EliminarCuentaRequest;
import com.rutaorigen.quindio.m02turista.dto.TuristaResponse;
import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilTuristaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilTuristaService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public TuristaResponse obtenerPerfilPropio(String correoAutenticado) {
        return mapear(buscarTuristaPorCorreo(correoAutenticado));
    }

    @Transactional
    public TuristaResponse actualizarPerfilPropio(String correoAutenticado, ActualizarPerfilRequest request) {
        Usuario turista = buscarTuristaPorCorreo(correoAutenticado);
        String nuevoCorreo = request.correo().trim().toLowerCase();

        if (!turista.getCorreo().equalsIgnoreCase(nuevoCorreo)
                && usuarioRepository.existsByCorreoIgnoreCase(nuevoCorreo)) {
            throw new ReglaNegocioException("Ya existe otra cuenta registrada con el correo: " + nuevoCorreo);
        }

        turista.setNombreCompleto(request.nombreCompleto().trim());
        turista.setCorreo(nuevoCorreo);
        return mapear(usuarioRepository.save(turista));
    }

    @Transactional
    public MensajeResponse eliminarCuentaPropia(String correoAutenticado, EliminarCuentaRequest request) {
        Usuario turista = buscarTuristaPorCorreo(correoAutenticado);

        if (!passwordEncoder.matches(request.password(), turista.getPassword())) {
            throw new BadCredentialsException("La contraseña ingresada es incorrecta.");
        }

        // Eliminacion fisica de datos personales segun Ley 1581
        usuarioRepository.delete(turista);
        return new MensajeResponse("Cuenta eliminada correctamente.");
    }

    private Usuario buscarTuristaPorCorreo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        if (usuario.getRol() != Rol.TURISTA) {
            throw new ReglaNegocioException("Esta operación está disponible únicamente para cuentas de turista.");
        }
        return usuario;
    }

    private TuristaResponse mapear(Usuario u) {
        return new TuristaResponse(u.getId(), u.getNombreCompleto(), u.getCorreo(), u.getEstado(), u.getFechaCreacion());
    }
}
