package com.rutaorigen.quindio.common.config;

import com.rutaorigen.quindio.common.usuario.Rol;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Crea un administrador inicial al arrancar si la clave viene definida por entorno
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    public void run(String... args) {
        AppProperties.AdminInicial adminCfg = appProperties.getAdminInicial();
        if (!adminCfg.isHabilitado() || adminCfg.getCorreo() == null || adminCfg.getCorreo().isBlank()) {
            return;
        }

        if (adminCfg.getPassword() == null || adminCfg.getPassword().isBlank()) {
            log.warn("No se creó el administrador inicial porque la variable de entorno ADMIN_INITIAL_PASSWORD está vacía.");
            return;
        }

        String correoAdmin = adminCfg.getCorreo().trim().toLowerCase();
        if (!usuarioRepository.existsByCorreoIgnoreCase(correoAdmin)) {
            Usuario admin = new Usuario(
                    adminCfg.getNombreCompleto(),
                    correoAdmin,
                    passwordEncoder.encode(adminCfg.getPassword()),
                    Rol.ADMIN
            );
            usuarioRepository.save(admin);
            log.info("Administrador inicial creado correctamente: {}", correoAdmin);
        }
    }
}
