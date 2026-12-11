package com.rutaorigen.quindio.m01inicio.service;

import com.rutaorigen.quindio.common.config.AppProperties;
import com.rutaorigen.quindio.common.exception.CuentaBloqueadaException;
import com.rutaorigen.quindio.common.model.EstadoRegistro;
import com.rutaorigen.quindio.m01inicio.dto.AuthResponse;
import com.rutaorigen.quindio.m01inicio.dto.LoginRequest;
import com.rutaorigen.quindio.m01inicio.dto.MensajeResponse;
import com.rutaorigen.quindio.m01inicio.entity.TokenRevocado;
import com.rutaorigen.quindio.m01inicio.repository.TokenRevocadoRepository;
import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import com.rutaorigen.quindio.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class SesionService {

    private final UsuarioRepository usuarioRepository;
    private final TokenRevocadoRepository tokenRevocadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public SesionService(
            UsuarioRepository usuarioRepository,
            TokenRevocadoRepository tokenRevocadoRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AppProperties appProperties) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRevocadoRepository = tokenRevocadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    // Evita rollback para conservar el contador de intentos fallidos y el bloqueo temporal en BD
    @Transactional(noRollbackFor = {BadCredentialsException.class, CuentaBloqueadaException.class})
    public AuthResponse iniciarSesion(LoginRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos."));

        if (usuario.getEstado() != EstadoRegistro.ACTIVO) {
            throw new CuentaBloqueadaException("La cuenta se encuentra inactiva. Contacte al administrador.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        if (usuario.getBloqueadoHasta() != null) {
            if (usuario.getBloqueadoHasta().isAfter(ahora)) {
                long minutosRestantes = Math.max(1, Duration.between(ahora, usuario.getBloqueadoHasta()).toMinutes() + 1);
                throw new CuentaBloqueadaException(
                        "La cuenta está bloqueada temporalmente por superar el máximo de intentos fallidos. "
                                + "Intente nuevamente en aproximadamente " + minutosRestantes + " minuto(s).");
            }
            usuario.setBloqueadoHasta(null);
            usuario.setIntentosFallidos(0);
        }

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            int maxIntentos = appProperties.getSecurity().getMaxIntentosFallidos();
            int minutosBloqueo = appProperties.getSecurity().getMinutosBloqueo();
            int nuevosIntentos = usuario.getIntentosFallidos() + 1;
            usuario.setIntentosFallidos(nuevosIntentos);

            if (nuevosIntentos >= maxIntentos) {
                usuario.setBloqueadoHasta(ahora.plusMinutes(minutosBloqueo));
                usuarioRepository.save(usuario);
                throw new CuentaBloqueadaException(
                        "Se superó el máximo de " + maxIntentos + " intentos fallidos consecutivos. "
                                + "La cuenta ha sido bloqueada temporalmente por " + minutosBloqueo + " minutos.");
            }

            usuarioRepository.save(usuario);
            int restantes = maxIntentos - nuevosIntentos;
            throw new BadCredentialsException(
                    "Correo o contraseña incorrectos. Te quedan " + restantes + " intento(s) antes del bloqueo temporal.");
        }

        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        usuarioRepository.save(usuario);

        String token = jwtService.generarToken(usuario);
        String rutaDestino = (usuario.getRol() == Rol.ADMIN) ? "/admin" : "/turista";
        long expiraEnSegundos = appProperties.getSecurity().getJwtExpirationMs() / 1000L;

        return new AuthResponse(
                token,
                "Bearer",
                expiraEnSegundos,
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getRol(),
                rutaDestino,
                "Inicio de sesión exitoso."
        );
    }

    @Transactional
    public MensajeResponse cerrarSesion(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            String hash = jwtService.calcularHash(token);
            if (!tokenRevocadoRepository.existsByTokenHash(hash)) {
                LocalDateTime expiraEn = jwtService.extraerExpiracion(token);
                tokenRevocadoRepository.save(new TokenRevocado(hash, expiraEn));
            }
        }
        return new MensajeResponse("Sesión cerrada correctamente.");
    }
}
