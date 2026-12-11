package com.rutaorigen.quindio.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

// Parametros generales del proyecto cargados desde application.yml
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Security security = new Security();
    private Cors cors = new Cors();
    private AdminInicial adminInicial = new AdminInicial();

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }

    public Cors getCors() {
        return cors;
    }

    public void setCors(Cors cors) {
        this.cors = cors;
    }

    public AdminInicial getAdminInicial() {
        return adminInicial;
    }

    public void setAdminInicial(AdminInicial adminInicial) {
        this.adminInicial = adminInicial;
    }

    public static class Security {
        private String jwtSecret;
        private long jwtExpirationMs = 3600000L;
        private int maxIntentosFallidos = 5;
        private int minutosBloqueo = 10;
        private int minutosTokenRecuperacion = 30;

        public String getJwtSecret() {
            return jwtSecret;
        }

        public void setJwtSecret(String jwtSecret) {
            this.jwtSecret = jwtSecret;
        }

        public long getJwtExpirationMs() {
            return jwtExpirationMs;
        }

        public void setJwtExpirationMs(long jwtExpirationMs) {
            this.jwtExpirationMs = jwtExpirationMs;
        }

        public int getMaxIntentosFallidos() {
            return maxIntentosFallidos;
        }

        public void setMaxIntentosFallidos(int maxIntentosFallidos) {
            this.maxIntentosFallidos = maxIntentosFallidos;
        }

        public int getMinutosBloqueo() {
            return minutosBloqueo;
        }

        public void setMinutosBloqueo(int minutosBloqueo) {
            this.minutosBloqueo = minutosBloqueo;
        }

        public int getMinutosTokenRecuperacion() {
            return minutosTokenRecuperacion;
        }

        public void setMinutosTokenRecuperacion(int minutosTokenRecuperacion) {
            this.minutosTokenRecuperacion = minutosTokenRecuperacion;
        }
    }

    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:3000", "http://localhost:5173"));

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class AdminInicial {
        private boolean habilitado = true;
        private String nombreCompleto;
        private String correo;
        private String password;

        public boolean isHabilitado() {
            return habilitado;
        }

        public void setHabilitado(boolean habilitado) {
            this.habilitado = habilitado;
        }

        public String getNombreCompleto() {
            return nombreCompleto;
        }

        public void setNombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
        }

        public String getCorreo() {
            return correo;
        }

        public void setCorreo(String correo) {
            this.correo = correo;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
