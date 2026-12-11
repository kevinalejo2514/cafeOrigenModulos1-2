package com.rutaorigen.quindio.m01inicio.service;

import com.rutaorigen.quindio.common.config.AppProperties;
import com.rutaorigen.quindio.common.exception.RecursoNoEncontradoException;
import com.rutaorigen.quindio.common.exception.ReglaNegocioException;
import com.rutaorigen.quindio.common.model.EstadoRegistro;
import com.rutaorigen.quindio.m01inicio.dto.CambiarContrasenaRequest;
import com.rutaorigen.quindio.m01inicio.dto.ConfirmarRecuperacionRequest;
import com.rutaorigen.quindio.m01inicio.dto.MensajeResponse;
import com.rutaorigen.quindio.m01inicio.dto.SolicitarRecuperacionRequest;
import com.rutaorigen.quindio.m01inicio.entity.TokenRecuperacion;
import com.rutaorigen.quindio.m01inicio.repository.TokenRecuperacionRepository;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ContrasenaService {

    private static final Logger log = LoggerFactory.getLogger(ContrasenaService.class);

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRecuperacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public ContrasenaService(
            UsuarioRepository usuarioRepository,
            TokenRecuperacionRepository tokenRecuperacionRepository,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRecuperacionRepository = tokenRecuperacionRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Transactional
    public MensajeResponse solicitarRecuperacion(SolicitarRecuperacionRequest request) {
        String correo = request.correo().trim().toLowerCase();
        usuarioRepository.findByCorreoIgnoreCase(correo).ifPresent(usuario -> {
            if (usuario.getEstado() == EstadoRegistro.ACTIVO) {
                String token = UUID.randomUUID().toString().replace("-", "");
                LocalDateTime expira = LocalDateTime.now()
                        .plusMinutes(appProperties.getSecurity().getMinutosTokenRecuperacion());
                tokenRecuperacionRepository.save(new TokenRecuperacion(usuario, token, expira));
                log.info("Token de recuperación generado para {} (vence en {} min): {}",
                        correo, appProperties.getSecurity().getMinutosTokenRecuperacion(), token);
            }
        });
        // Respuesta uniforme para no exponer si un correo existe en el sistema
        return new MensajeResponse(
                "Si el correo está registrado y activo, recibirás un enlace temporal para restablecer tu contraseña.");
    }

    @Transactional
    public MensajeResponse confirmarRecuperacion(ConfirmarRecuperacionRequest request) {
        TokenRecuperacion registro = tokenRecuperacionRepository.findByToken(request.token().trim())
                .orElseThrow(() -> new ReglaNegocioException("El token de recuperación no es válido."));

        if (registro.isUsado() || registro.getExpiraEn().isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("El token de recuperación ya fue usado o se encuentra vencido.");
        }

        Usuario usuario = registro.getUsuario();
        usuario.setPassword(passwordEncoder.encode(request.nuevaContrasena()));
        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        usuarioRepository.save(usuario);

        registro.setUsado(true);
        tokenRecuperacionRepository.save(registro);
        return new MensajeResponse("Contraseña restablecida correctamente. Ya puedes iniciar sesión.");
    }

    @Transactional
    public MensajeResponse cambiarContrasena(String correoAutenticado, CambiarContrasenaRequest request) {
        if (!request.nuevaContrasena().equals(request.confirmacionContrasena())) {
            throw new ReglaNegocioException("La nueva contraseña y su confirmación no coinciden.");
        }

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoAutenticado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        if (!passwordEncoder.matches(request.contrasenaActual(), usuario.getPassword())) {
            throw new BadCredentialsException("La contraseña actual ingresada es incorrecta.");
        }

        usuario.setPassword(passwordEncoder.encode(request.nuevaContrasena()));
        usuarioRepository.save(usuario);
        return new MensajeResponse("Contraseña actualizada correctamente.");
    }
}
