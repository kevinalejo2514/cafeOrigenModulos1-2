package com.rutaorigen.quindio.m02turista.service;

import com.rutaorigen.quindio.common.exception.ReglaNegocioException;
import com.rutaorigen.quindio.m02turista.dto.RegistroTuristaRequest;
import com.rutaorigen.quindio.m02turista.dto.TuristaResponse;
import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroTuristaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistroTuristaService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public TuristaResponse registrar(RegistroTuristaRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta registrada con el correo: " + correo);
        }

        Usuario turista = new Usuario(
                request.nombreCompleto().trim(),
                correo,
                passwordEncoder.encode(request.password()),
                Rol.TURISTA
        );
        Usuario guardado = usuarioRepository.save(turista);
        return new TuristaResponse(
                guardado.getId(),
                guardado.getNombreCompleto(),
                guardado.getCorreo(),
                guardado.getEstado(),
                guardado.getFechaCreacion()
        );
    }
}
