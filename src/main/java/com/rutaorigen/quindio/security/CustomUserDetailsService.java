package com.rutaorigen.quindio.security;

import com.rutaorigen.quindio.common.model.EstadoRegistro;
import com.rutaorigen.quindio.common.usuario.Usuario;
import com.rutaorigen.quindio.common.usuario.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// Carga los datos y el estado activo del usuario desde la BD para Spring Security
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));

        boolean habilitado = usuario.getEstado() == EstadoRegistro.ACTIVO;
        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getPassword())
                .disabled(!habilitado)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name())))
                .build();
    }
}
