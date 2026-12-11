package com.rutaorigen.quindio.security;

import com.rutaorigen.quindio.common.config.AppProperties;
import com.rutaorigen.quindio.common.usuario.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HexFormat;
import java.util.Map;

// Genera, firma y valida los tokens JWT de autenticacion
@Service
public class JwtService {

    private final AppProperties appProperties;
    private SecretKey secretKey;

    public JwtService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @PostConstruct
    void inicializarLlave() {
        String rawSecret = appProperties.getSecurity().getJwtSecret();
        if (rawSecret == null || rawSecret.isBlank()) {
            throw new IllegalStateException(
                    "La variable de entorno JWT_SECRET es obligatoria y no puede estar vacía.");
        }
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(rawSecret.trim());
        } catch (DecodingException | IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "JWT_SECRET debe ser una cadena Base64 válida de al menos 256 bits (32 bytes).", ex);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET debe contener al menos 256 bits (32 bytes) codificados en Base64.");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + appProperties.getSecurity().getJwtExpirationMs());

        return Jwts.builder()
                .claims(Map.of(
                        "userId", usuario.getId(),
                        "rol", usuario.getRol().name(),
                        "nombre", usuario.getNombreCompleto()
                ))
                .subject(usuario.getCorreo())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(secretKey)
                .compact();
    }

    public String extraerCorreo(String token) {
        return extraerTodosLosClaims(token).getSubject();
    }

    public LocalDateTime extraerExpiracion(String token) {
        Instant exp = extraerTodosLosClaims(token).getExpiration().toInstant();
        return LocalDateTime.ofInstant(exp, ZoneId.systemDefault());
    }

    public boolean esTokenValido(String token, UserDetails userDetails) {
        String correo = extraerCorreo(token);
        return correo.equalsIgnoreCase(userDetails.getUsername()) && !estaExpirado(token);
    }

    public String calcularHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("No se pudo inicializar SHA-256.", ex);
        }
    }

    private boolean estaExpirado(String token) {
        return extraerTodosLosClaims(token).getExpiration().before(new Date());
    }

    private Claims extraerTodosLosClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
