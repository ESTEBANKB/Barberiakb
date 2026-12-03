INSERT INTO menus (nombre, ruta, icono, orden, visible, activo)
SELECT 'Pedidos', '/pedidos-cajero.html', 'fa-bag-shopping', 7, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM menus WHERE ruta = '/pedidos-cajero.html');

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo IN ('ADMIN', 'CAJERO')
WHERE m.ruta = '/pedidos-cajero.html'
  AND NOT EXISTS (
      SELECT 1
      FROM menu_rol mr
      WHERE mr.id_menu = m.id_menu
        AND mr.id_rol = r.id_rol
  );
