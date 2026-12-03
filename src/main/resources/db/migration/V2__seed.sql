-- ==========================================================
-- DATOS SEMILLA: BARBERÍA EL KB
-- Las rutas del menú coinciden con AuthController y las páginas actuales
-- ==========================================================

INSERT INTO roles (codigo, nombre, descripcion) VALUES
  ('ADMIN', 'Administrador', 'Gestiona el sistema completo'),
  ('BARBERO', 'Barbero', 'Atiende citas y servicios'),
  ('CAJERO', 'Cajero', 'Registra ventas y cobros'),
  ('CLIENTE', 'Cliente', 'Reserva citas y consulta servicios');

-- Contraseñas temporales en texto plano (el login actual compara directo).
-- Cuando implementes BCrypt, hay que cambiar estos valores y el AuthController.
INSERT INTO usuarios (
    id_rol, documento, nombres, apellidos, correo, telefono, password_hash, activo,
    puede_gestionar_servicios, puede_gestionar_productos, puede_gestionar_usuarios, puede_ver_reportes
)
SELECT r.id_rol, '1000000001', 'Admin', 'General', 'Estebankb8@gmail.com', '3000000001', '123456', 1, 1, 1, 1, 1
FROM roles r WHERE r.codigo = 'ADMIN';

INSERT INTO usuarios (
    id_rol, documento, nombres, apellidos, correo, telefono, password_hash, activo,
    puede_gestionar_servicios, puede_gestionar_productos, puede_gestionar_usuarios, puede_ver_reportes
)
SELECT r.id_rol, '1000000002', 'Barbero', 'Principal', 'barbero@gmail.com', '3000000002', '123456', 1, 0, 0, 0, 0
FROM roles r WHERE r.codigo = 'BARBERO';

INSERT INTO usuarios (
    id_rol, documento, nombres, apellidos, correo, telefono, password_hash, activo,
    puede_gestionar_servicios, puede_gestionar_productos, puede_gestionar_usuarios, puede_ver_reportes
)
SELECT r.id_rol, '1000000003', 'Cajero', 'Principal', 'cajero@gmail.com', '3000000003', '123456', 1, 0, 1, 0, 1
FROM roles r WHERE r.codigo = 'CAJERO';

INSERT INTO menus (nombre, ruta, icono, orden, visible, activo) VALUES
  ('Panel Admin', '/admin-dashboard.html', 'fa-gauge', 1, 1, 1),
  ('Panel Cliente', '/cliente-dashboard.html', 'fa-user', 1, 1, 1),
  ('Panel Barbero', '/barbero-dashboard.html', 'fa-user-tie', 1, 1, 1),
  ('Agendar Cita', '/agendar-cita.html', 'fa-calendar-check', 2, 1, 1),
  ('Mis Citas', '/mis-citas.html', 'fa-list-check', 3, 1, 1),
  ('Cortes y Servicios', '/cortes.html', 'fa-scissors', 4, 1, 1),
  ('Citas del día', '/citas-barbero.html', 'fa-calendar-day', 2, 1, 1),
  ('Servicios', '/servicios-admin.html', 'fa-scissors', 2, 1, 1),
  ('Usuarios', '/usuarios-admin.html', 'fa-users', 3, 1, 1),
  ('Productos', '/productos-admin.html', 'fa-box-open', 4, 1, 1),
  ('Ventas', '/ventas-admin.html', 'fa-chart-line', 5, 1, 1),
  ('Cerrar Sesión', '/logout', 'fa-right-from-bracket', 99, 1, 1);

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo = 'ADMIN'
WHERE m.ruta IN (
    '/admin-dashboard.html',
    '/servicios-admin.html',
    '/usuarios-admin.html',
    '/productos-admin.html',
    '/ventas-admin.html',
    '/logout'
);

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo = 'CLIENTE'
WHERE m.ruta IN (
    '/cliente-dashboard.html',
    '/agendar-cita.html',
    '/mis-citas.html',
    '/cortes.html',
    '/logout'
);

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo = 'BARBERO'
WHERE m.ruta IN (
    '/barbero-dashboard.html',
    '/citas-barbero.html',
    '/cortes.html',
    '/logout'
);

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo = 'CAJERO'
WHERE m.ruta IN (
    '/ventas-admin.html',
    '/productos-admin.html',
    '/logout'
);

INSERT INTO servicios (nombre, descripcion, duracion_minutos, precio, activo) VALUES
  ('Corte clasico', 'Corte de cabello tradicional', 30, 50.00, 1),
  ('Barba completa', 'Perfilado y arreglo de barba', 20, 35.00, 1),
  ('Corte + barba', 'Paquete completo de imagen', 45, 75.00, 1);

INSERT INTO productos (nombre, descripcion, precio, stock, activo) VALUES
  ('Cera para peinar', 'Producto de fijacion para el cabello', 40.00, 20, 1),
  ('Shampoo premium', 'Shampoo de limpieza y cuidado', 55.00, 15, 1),
  ('Aceite para barba', 'Hidratacion y brillo para barba', 60.00, 10, 1);
