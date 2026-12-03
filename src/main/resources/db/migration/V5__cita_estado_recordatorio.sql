ALTER TABLE citas
    ADD COLUMN motivo_estado VARCHAR(100) NULL AFTER estado,
    ADD COLUMN recordatorio_enviado TINYINT(1) NOT NULL DEFAULT 0 AFTER motivo_estado;

CREATE INDEX idx_citas_recordatorio
    ON citas (estado, recordatorio_enviado, fecha_hora);
