package com.rutaorigen.quindio.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutaorigen.quindio.common.config.AppProperties;
import com.rutaorigen.quindio.common.exception.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

// Configuracion de seguridad para M01 y M02: JWT sin estado, roles y CORS
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final RequestMappingHandlerMapping handlerMapping;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ObjectMapper objectMapper,
            AppProperties appProperties,
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
        this.appProperties = appProperties;
        this.handlerMapping = handlerMapping;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/h2-console/**"
                        ).permitAll()
                        // M01 Inicio: rutas publicas (pagina principal, login y recuperacion)
                        .requestMatchers(
                                "/api/v1/inicio",
                                "/api/v1/inicio/sesion/login",
                                "/api/v1/inicio/contrasena/recuperacion/**"
                        ).permitAll()
                        // M02 Turistas: registro publico para visitante
                        .requestMatchers("/api/v1/turistas/registro").permitAll()
                        // M02 Turistas: perfil propio del turista autenticado
                        .requestMatchers("/api/v1/turistas/mi-perfil/**").hasRole("TURISTA")
                        // M02 Turistas: administracion exclusiva del administrador
                        .requestMatchers("/api/v1/admin/turistas/**").hasRole("ADMIN")
                        // Cualquier otra ruta (logout, cambio de contrasena) requiere autenticacion
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

                            if (!existeHandlerParaRuta(request)) {
                                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                                ApiErrorResponse notFound = new ApiErrorResponse(
                                        LocalDateTime.now(),
                                        HttpServletResponse.SC_NOT_FOUND,
                                        "Recurso no encontrado",
                                        "La ruta solicitada no existe en la API: " + request.getRequestURI(),
                                        request.getRequestURI(),
                                        null
                                );
                                objectMapper.writeValue(response.getWriter(), notFound);
                                return;
                            }

                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            ApiErrorResponse error = new ApiErrorResponse(
                                    LocalDateTime.now(),
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "No autenticado",
                                    "Debes iniciar sesión y enviar un token JWT válido en el encabezado Authorization.",
                                    request.getRequestURI(),
                                    null
                            );
                            objectMapper.writeValue(response.getWriter(), error);
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            ApiErrorResponse error = new ApiErrorResponse(
                                    LocalDateTime.now(),
                                    HttpServletResponse.SC_FORBIDDEN,
                                    "Acceso denegado",
                                    "No tienes permisos para realizar esta acción.",
                                    request.getRequestURI(),
                                    null
                            );
                            objectMapper.writeValue(response.getWriter(), error);
                        })
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(appProperties.getCors().getAllowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private boolean existeHandlerParaRuta(HttpServletRequest request) {
        try {
            return handlerMapping.getHandler(request) != null;
        } catch (HttpRequestMethodNotSupportedException ex) {
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
