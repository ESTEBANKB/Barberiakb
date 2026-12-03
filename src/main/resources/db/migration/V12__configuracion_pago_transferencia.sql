CREATE TABLE IF NOT EXISTS configuracion_pago (
    id_configuracion BIGINT NOT NULL AUTO_INCREMENT,
    numero_cuenta VARCHAR(100) NOT NULL,
    qr_url VARCHAR(255),
    PRIMARY KEY (id_configuracion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO configuracion_pago (numero_cuenta, qr_url)
SELECT '', NULL
WHERE NOT EXISTS (SELECT 1 FROM configuracion_pago);
