-- Esquema inicial de base de datos - Ruta de Origen Quindio (M01 y M02)

CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    intentos_fallidos INT NOT NULL DEFAULT 0,
    bloqueado_hasta DATETIME(6) NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_correo UNIQUE (correo)
);

CREATE TABLE tokens_revocados (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token_hash VARCHAR(64) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    fecha_revocacion DATETIME(6) NOT NULL,
    CONSTRAINT pk_tokens_revocados PRIMARY KEY (id),
    CONSTRAINT uk_tokens_revocados_hash UNIQUE (token_hash)
);

CREATE TABLE tokens_recuperacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    token VARCHAR(64) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion DATETIME(6) NOT NULL,
    CONSTRAINT pk_tokens_recuperacion PRIMARY KEY (id),
    CONSTRAINT uk_tokens_recuperacion_token UNIQUE (token),
    CONSTRAINT fk_tokens_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);
