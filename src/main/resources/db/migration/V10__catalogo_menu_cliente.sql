INSERT INTO menus (nombre, ruta, icono, orden, visible, activo)
SELECT 'Catálogo', '/catalogo.html', 'fa-store', 5, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM menus WHERE ruta = '/catalogo.html');

INSERT INTO menus (nombre, ruta, icono, orden, visible, activo)
SELECT 'Carrito', '/carrito.html', 'fa-bag-shopping', 6, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM menus WHERE ruta = '/carrito.html');

INSERT INTO menu_rol (id_menu, id_rol, visible)
SELECT m.id_menu, r.id_rol, 1
FROM menus m
JOIN roles r ON r.codigo = 'CLIENTE'
WHERE m.ruta IN ('/catalogo.html', '/carrito.html')
  AND NOT EXISTS (
      SELECT 1
      FROM menu_rol mr
      WHERE mr.id_menu = m.id_menu
        AND mr.id_rol = r.id_rol
  );
