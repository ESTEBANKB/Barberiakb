# Pantallas HTML que necesitas para terminar el proyecto

Esta guía te dice **qué pantallas HTML deberías tener**, **qué debe llevar cada una** y **con qué controller, service, entity y repository se conecta**.

La idea es que después solo hagas esto:

1. Creas o dejas la pantalla.
2. Le importas tu CSS.
3. Conectas los `form`, `th:each`, `th:text` o `fetch` según tu estilo.
4. Usas los controllers, entities, repositories y services que ya tienes.

---

# Recomendación principal

## Usa una sola carpeta para las vistas dinámicas

Si la pantalla usa datos del backend, lo mejor es que esté en:

- `src/main/resources/templates/`

Si es una página totalmente estática, puede estar en:

- `src/main/resources/static/`

### Lo más importante
No dupliques la misma pantalla en `static` y `templates`.

Para tu proyecto, lo más limpio es:
- dejar **login**, **registro** y páginas públicas simples en `static` si no usan datos dinámicos,
- dejar **admin**, **cliente** y **barbero** en `templates` si van a mostrar datos reales.

---

# 1) Pantallas públicas

## 1.1 `index.html`

### Para qué sirve
Es la portada del sistema.

### Qué debe tener
- Logo o nombre de la barbería.
- Botón para iniciar sesión.
- Botón para registrarse.
- Sección con servicios destacados.
- Sección con horarios o información básica.
- Galería simple o banner.

### Conexión backend
- Puede ser estática si solo muestra información.
- Si quieres mostrar servicios reales, conectarla con `ServicioController`.

### Debe mostrar
- servicios principales,
- promociones,
- llamada a la acción para entrar al sistema.

---

## 1.2 `inicio_seccion.html` o página de login

### Para qué sirve
Aquí el usuario entra al sistema.

### Qué debe tener
- campo correo,
- campo contraseña,
- botón iniciar sesión,
- mensaje de error si falla,
- enlace a registro.

### Conexión backend
- `AuthController`
- `UsuarioService`
- `Usuario`
- `Rol`

### Debe hacer
- enviar usuario y contraseña al backend,
- redirigir según el rol,
- mostrar error si credenciales son incorrectas.

---

## 1.3 `registro.html`

### Para qué sirve
Crear una cuenta nueva.

### Qué debe tener
- nombre completo,
- correo,
- contraseña,
- confirmar contraseña,
- teléfono,
- botón registrar.

### Conexión backend
- `AuthController`
- `UsuarioService`
- `Usuario`
- `Rol`

### Debe hacer
- validar datos obligatorios,
- guardar el usuario,
- asignar rol por defecto si aplica,
- redirigir al login o al panel correspondiente.

---

# 2) Pantallas del cliente

## 2.1 `cliente-dashboard.html`

### Para qué sirve
Es la pantalla principal del cliente cuando entra.

### Qué debe tener
- saludo al usuario,
- acceso a agendar cita,
- acceso a mis citas,
- acceso a cortes o servicios,
- historial si lo quieres agregar,
- botón cerrar sesión.

### Conexión backend
- `AuthController`
- `CitaController`
- `ServicioController`
- `ClienteController`

### Debe mostrar
- nombre del cliente,
- citas próximas,
- acceso rápido a formularios.

---

## 2.2 `agendar-cita.html`

### Para qué sirve
Crear una cita nueva.

### Qué debe tener
- selección de servicio,
- selección de fecha,
- selección de hora,
- selección de barbero si aplica,
- observaciones opcionales,
- botón guardar cita.

### Conexión backend
- `CitaController`
- `CitaService`
- `Cita`
- `ServicioController` o `ServicioRepository`
- `ClienteController` o `ClienteRepository`

### Debe hacer
- mandar el formulario al backend,
- validar que no exista horario ocupado,
- guardar la cita como pendiente.

### Importante
Esta pantalla no debe ser solo visual; debe crear la cita de verdad.

---

## 2.3 `mis-citas.html`

### Para qué sirve
Ver las citas del cliente.

### Qué debe tener
- tabla o tarjetas con citas,
- fecha,
- hora,
- servicio,
- barbero,
- estado,
- botón cancelar si se permite.

### Conexión backend
- `CitaController`
- `CitaService`
- `CitaRepository`

### Debe mostrar
- citas activas,
- historial de citas si deseas,
- estados actualizados.

---

## 2.4 `cortes.html`

### Para qué sirve
Mostrar estilos o cortes disponibles.

### Qué debe tener
- catálogo visual de cortes,
- fotos,
- nombre del corte,
- descripción,
- precio si aplica,
- botón para agendar.

### Conexión backend
- `ServicioController`
- `ServicioService`
- `Servicio`

### Debe mostrar
- lista de cortes o servicios,
- información visual para el cliente.

### Observación
Esta pantalla puede ser casi estática si solo muestra catálogo, pero idealmente debería traer datos de servicios.

---

# 3) Pantallas del barbero

## 3.1 `barbero-dashboard.html`

### Para qué sirve
Pantalla principal del barbero.

### Qué debe tener
- saludo al barbero,
- citas del día,
- citas pendientes,
- botón para ver detalle,
- botón cerrar sesión.

### Conexión backend
- `CitaController`
- `CitaService`
- `UsuarioController` o manejo de sesión si lo tienes

### Debe mostrar
- agenda del día,
- citas asignadas,
- resumen rápido.

---

## 3.2 `citas-barbero.html`

### Para qué sirve
Gestionar las citas asignadas al barbero.

### Qué debe tener
- lista de citas,
- cliente,
- hora,
- servicio,
- estado actual,
- botones para confirmar, atender o cancelar.

### Conexión backend
- `CitaController`
- `CitaService`
- `Cita`

### Debe hacer
- cambiar estado de la cita,
- mostrar solo las citas del barbero logueado,
- permitir actualizar progreso.

### Importante
Aquí el barbero debe trabajar con datos reales, no con lista simulada.

---

# 4) Pantallas del administrador

## 4.1 `admin-dashboard.html`

### Para qué sirve
Es la pantalla inicial del administrador.

### Qué debe tener
- resumen general,
- accesos a usuarios, servicios, productos y ventas,
- estadísticas básicas,
- botones de navegación.

### Conexión backend
- `UsuarioService`
- `ServicioService`
- `ProductoService`
- `VentaService`
- `CitaService`

### Debe mostrar
- conteo de usuarios,
- conteo de servicios,
- conteo de productos,
- citas pendientes,
- ventas recientes.

---

## 4.2 `usuarios-admin.html`

### Para qué sirve
Gestionar usuarios.

### Qué debe tener
- tabla de usuarios,
- nombre,
- correo,
- rol,
- estado,
- botones editar, activar/desactivar, eliminar si aplica,
- formulario para crear o editar usuario.

### Conexión backend
- `AdminCrudController`
- `AdminManagementController`
- `UsuarioService`
- `RolService`
- `Usuario`
- `Rol`

### Debe hacer
- crear usuario,
- editar usuario,
- cambiar rol,
- desactivar usuario.

### Importante
Este módulo debe evitar errores si el rol viene vacío.

---

## 4.3 `servicios-admin.html`

### Para qué sirve
Gestionar servicios de la barbería.

### Qué debe tener
- tabla con servicios,
- nombre,
- descripción,
- precio,
- duración,
- estado activo/inactivo,
- formulario para crear y editar.

### Conexión backend
- `AdminCrudController`
- `AdminManagementController`
- `ServicioService`
- `Servicio`
- `ServicioController`

### Debe hacer
- crear servicio,
- editar servicio,
- desactivar servicio,
- mostrar servicios reales.

---

## 4.4 `productos-admin.html`

### Para qué sirve
Gestionar productos.

### Qué debe tener
- tabla de productos,
- nombre,
- precio,
- stock,
- categoría si aplica,
- estado activo/inactivo,
- formulario para crear y editar.

### Conexión backend
- `AdminCrudController`
- `AdminManagementController`
- `ProductoService`
- `Producto`
- `ProductoController`

### Debe hacer
- crear producto,
- editar producto,
- desactivar producto,
- mostrar inventario.

---

## 4.5 `ventas-admin.html`

### Para qué sirve
Ver y controlar ventas.

### Qué debe tener
- lista de ventas,
- fecha,
- cliente,
- total,
- detalles de venta,
- estado o filtro si lo deseas.

### Conexión backend
- `VentaController`
- `VentaService`
- `Venta`
- `VentaDetalle`
- `VentaDetalleRepository`

### Debe mostrar
- ventas reales,
- detalle de productos vendidos,
- total calculado correctamente.

### Importante
No debe quedar como una página con texto fijo; debe salir de la base de datos.

---

# 5) Pantallas que pueden ser opcionales o de apoyo

## 5.1 `inicio.html` o landing secundaria

Si quieres una pantalla extra antes del login, puede servir para:
- promociones,
- información de la barbería,
- botones a login y registro.

---

## 5.2 Pantalla de error o acceso denegado

### Para qué sirve
Mostrar mensaje cuando el usuario no tiene permiso.

### Qué debe tener
- mensaje claro,
- botón para volver,
- botón cerrar sesión.

---

# 6) Qué pantallas sí necesitas sí o sí para terminar bien

Si quieres dejar el sistema funcional, las pantallas mínimas son estas:

1. `index.html`
2. `inicio_seccion.html` o login
3. `registro.html`
4. `admin-dashboard.html`
5. `usuarios-admin.html`
6. `servicios-admin.html`
7. `productos-admin.html`
8. `ventas-admin.html`
9. `cliente-dashboard.html`
10. `agendar-cita.html`
11. `mis-citas.html`
12. `barbero-dashboard.html`
13. `citas-barbero.html`
14. `cortes.html`

---

# 7) Qué debe llevar cada HTML para que ya solo conectes backend y CSS

Cada pantalla debería tener esta estructura base:

- `header` con logo y navegación,
- `main` con el contenido principal,
- `section` para formularios o tablas,
- `footer` si quieres,
- enlaces a tu CSS,
- formularios con `name`, `id`, `action` y `method`,
- contenedores para datos dinámicos,
- mensajes de error o éxito.

---

# 8) Plantilla mental para que no te enredes

Cuando hagas una pantalla, pregúntate siempre:

- ¿Quién entra aquí?
- ¿Qué datos necesita ver?
- ¿Qué datos va a capturar?
- ¿A qué controller se conecta?
- ¿Qué entity guarda o muestra?
- ¿Qué service procesa la lógica?
- ¿Qué repository habla con la base?

Si respondes eso, ya sabes qué poner en el HTML.

---

# 9) Orden recomendado para hacerlas

Si quieres avanzar sin trabarte, hazlas así:

1. `index.html`
2. `inicio_seccion.html`
3. `registro.html`
4. `cliente-dashboard.html`
5. `agendar-cita.html`
6. `mis-citas.html`
7. `barbero-dashboard.html`
8. `citas-barbero.html`
9. `admin-dashboard.html`
10. `usuarios-admin.html`
11. `servicios-admin.html`
12. `productos-admin.html`
13. `ventas-admin.html`
14. `cortes.html`

---

# 10) Consejo final

Tu trabajo no es hacer HTML bonito solamente.

Tu trabajo es que cada pantalla:

- tenga sentido,
- mande datos correctos,
- reciba datos reales del backend,
- y use tu CSS sin pelearse con la lógica.

Si quieres, el siguiente paso te lo puedo hacer todavía más útil: **te hago una tabla con cada pantalla, sus campos exactos y qué `form` o `th:each` debe llevar** para que solo copies la estructura.

