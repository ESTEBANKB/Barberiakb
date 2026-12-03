-- ==========================================================
-- Permisos por rol (reemplaza flags quemados en usuarios)
-- ==========================================================

CREATE TABLE permisos (
    id_permiso BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(200),
    PRIMARY KEY (id_permiso),
    UNIQUE KEY uk_permisos_codigo (codigo),
    UNIQUE KEY uk_permisos_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE rol_permiso (
    id_rol_permiso BIGINT NOT NULL AUTO_INCREMENT,
    id_rol BIGINT NOT NULL,
    id_permiso BIGINT NOT NULL,
    PRIMARY KEY (id_rol_permiso),
    UNIQUE KEY uk_rol_permiso (id_rol, id_permiso),
    KEY idx_rol_permiso_rol (id_rol),
    KEY idx_rol_permiso_permiso (id_permiso),
    CONSTRAINT fk_rp_rol FOREIGN KEY (id_rol) REFERENCES roles (id_rol) ON DELETE CASCADE,
    CONSTRAINT fk_rp_permiso FOREIGN KEY (id_permiso) REFERENCES permisos (id_permiso) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO permisos (codigo, nombre, descripcion) VALUES
  ('GESTIONAR_SERVICIOS', 'Gestionar servicios', 'Crear y editar servicios/cortes'),
  ('GESTIONAR_PRODUCTOS', 'Gestionar productos', 'Crear y editar productos e inventario'),
  ('GESTIONAR_USUARIOS', 'Gestionar usuarios', 'Crear y editar usuarios del sistema'),
  ('VER_REPORTES', 'Ver reportes', 'Ver reportes y panel de ventas');

-- ADMIN: todos los permisos
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.codigo = 'ADMIN';

-- CAJERO: productos + reportes/ventas
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
JOIN permisos p ON p.codigo IN ('GESTIONAR_PRODUCTOS', 'VER_REPORTES')
WHERE r.codigo = 'CAJERO';

-- Quitar columnas quemadas de usuarios
ALTER TABLE usuarios
    DROP COLUMN puede_gestionar_servicios,
    DROP COLUMN puede_gestionar_productos,
    DROP COLUMN puede_gestionar_usuarios,
    DROP COLUMN puede_ver_reportes;
