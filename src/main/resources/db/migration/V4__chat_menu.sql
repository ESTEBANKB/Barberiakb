INSERT INTO menus (nombre, ruta, icono, orden, visible, activo) VALUES
  ('Chat', '/chat.html', 'fa-comments', 5, 1, 1);

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo IN ('CLIENTE', 'BARBERO')
WHERE m.ruta = '/chat.html';
