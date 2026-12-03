ALTER TABLE productos
    ADD COLUMN foto_url VARCHAR(255) NULL AFTER activo;

CREATE TABLE pedidos (
    id_pedido BIGINT NOT NULL AUTO_INCREMENT,
    id_cliente BIGINT NULL,
    nombre_cliente VARCHAR(120) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(150),
    metodo_pago VARCHAR(30) NOT NULL DEFAULT 'transferencia',
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    comprobante_url VARCHAR(255),
    notas VARCHAR(255),
    fecha_pedido TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pedido),
    KEY idx_pedidos_cliente (id_cliente),
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (id_cliente) REFERENCES clientes (id_cliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pedido_detalle (
    id_detalle BIGINT NOT NULL AUTO_INCREMENT,
    id_pedido BIGINT NOT NULL,
    id_producto BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_detalle),
    KEY idx_pedido_detalle_pedido (id_pedido),
    KEY idx_pedido_detalle_producto (id_producto),
    CONSTRAINT fk_pedido_detalle_pedido FOREIGN KEY (id_pedido) REFERENCES pedidos (id_pedido) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_detalle_producto FOREIGN KEY (id_producto) REFERENCES productos (id_producto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
