-- ==========================================================
-- Tokens para recuperación de contraseña
-- ==========================================================

CREATE TABLE password_reset_tokens (
    id_token BIGINT NOT NULL AUTO_INCREMENT,
    id_usuario BIGINT NOT NULL,
    token VARCHAR(100) NOT NULL,
    expira_en DATETIME NOT NULL,
    usado TINYINT(1) NOT NULL DEFAULT 0,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_token),
    UNIQUE KEY uk_password_reset_token (token),
    KEY idx_prt_usuario (id_usuario),
    KEY idx_prt_expira (expira_en),
    CONSTRAINT fk_prt_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
