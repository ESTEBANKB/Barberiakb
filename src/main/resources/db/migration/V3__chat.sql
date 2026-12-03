ALTER TABLE clientes
    ADD COLUMN id_usuario BIGINT NULL AFTER id_cliente,
    ADD UNIQUE KEY uk_clientes_usuario (id_usuario),
    ADD CONSTRAINT fk_clientes_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario);

CREATE TABLE conversaciones (
    id_conversacion BIGINT NOT NULL AUTO_INCREMENT,
    id_cita BIGINT NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_conversacion),
    UNIQUE KEY uk_conversaciones_cita (id_cita),
    CONSTRAINT fk_conversaciones_cita FOREIGN KEY (id_cita) REFERENCES citas (id_cita)
) ENGINE=InnoDB;

CREATE TABLE mensajes (
    id_mensaje BIGINT NOT NULL AUTO_INCREMENT,
    id_conversacion BIGINT NOT NULL,
    id_remitente BIGINT NOT NULL,
    cuerpo VARCHAR(500) NOT NULL,
    fecha_envio TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leido TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (id_mensaje),
    KEY idx_mensajes_conversacion (id_conversacion),
    KEY idx_mensajes_remitente (id_remitente),
    CONSTRAINT fk_mensajes_conversacion FOREIGN KEY (id_conversacion) REFERENCES conversaciones (id_conversacion),
    CONSTRAINT fk_mensajes_remitente FOREIGN KEY (id_remitente) REFERENCES usuarios (id_usuario)
) ENGINE=InnoDB;
