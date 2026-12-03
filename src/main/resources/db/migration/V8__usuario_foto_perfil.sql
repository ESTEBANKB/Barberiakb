-- Foto y notas de perfil en usuarios + menú Mi perfil

ALTER TABLE usuarios
    ADD COLUMN foto_url VARCHAR(255) NULL AFTER telefono,
    ADD COLUMN notas VARCHAR(250) NULL AFTER foto_url;

INSERT INTO menus (nombre, ruta, icono, orden, visible, activo)
VALUES ('Mi perfil', '/mi-perfil.html', 'fa-user-pen', 6, 1, 1);

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo IN ('CLIENTE', 'BARBERO')
WHERE m.ruta = '/mi-perfil.html';
