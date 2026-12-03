# Plan para terminar el proyecto Barbería 01

Este archivo resume **qué falta para dejar el proyecto listo** y en **qué orden conviene hacerlo**.

## Estado general

Después de revisar el proyecto, se ve que:

- El **backend ya está bastante avanzado**: hay entidades, repositorios, servicios y varios controladores.
- Ya existen **pantallas HTML**, pero varias todavía funcionan como prototipo o contenido estático.
- Hay puntos importantes por cerrar en **seguridad**, **integración frontend-backend**, **validaciones de negocio**, **pruebas** y **ordenamiento de vistas**.

---

## Objetivo final

Dejar la aplicación funcionando como un sistema completo de barbería, con:

- registro e inicio de sesión seguros,
- roles correctos,
- citas reales,
- administración de servicios/productos/usuarios,
- ventas y detalles de venta,
- pantallas conectadas al backend,
- base de datos consistente,
- y pruebas básicas que aseguren que no se rompa.

---

# Paso a paso de lo que debes hacer

## 1) Terminar la seguridad y autenticación

### Qué revisar
- `src/main/java/com/barberia/controller/AuthController.java`
- `src/main/java/com/barberia/service/UsuarioService.java`
- `src/main/java/com/barberia/entity/Usuario.java`
- `src/main/resources/application.properties`

### Qué falta hacer
- Encriptar las contraseñas antes de guardarlas.
- Evitar guardar contraseñas en texto plano.
- Revisar cómo se manejan las sesiones y los roles.
- Proteger rutas de admin, barbero y cliente.
- Validar mejor el login y el registro.

### Resultado esperado
- Ningún usuario debe autenticarse con contraseña visible en base de datos.
- Cada rol debe entrar solo a su panel.

---

## 2) Unificar las vistas para que no estén duplicadas

### Qué revisar
- `src/main/resources/static/`
- `src/main/resources/templates/`
- `src/main/java/com/barberia/controller/PageController.java`
- `src/main/java/com/barberia/controller/AdminViewController.java`

### Qué falta hacer
- Decidir qué pantallas van en `static` y cuáles en `templates`.
- Eliminar duplicados o dejar una sola versión de cada vista.
- Si una pantalla usa Thymeleaf, debe estar en `templates`.
- Si es estática, dejarla sin lógica de servidor.

### Resultado esperado
- No tener dos versiones distintas de la misma página.
- Evitar errores por rutas o plantillas duplicadas.

---

## 3) Conectar los formularios con el backend real

### Qué revisar
- `src/main/resources/static/agendar-cita.html`
- `src/main/resources/static/ventas-admin.html`
- `src/main/resources/static/cliente-dashboard.html`
- `src/main/resources/static/barbero-dashboard.html`
- `src/main/resources/static/citas-barbero.html`
- `src/main/resources/static/productos-admin.html`
- `src/main/resources/static/servicios-admin.html`
- `src/main/resources/static/usuarios-admin.html`

### Qué falta hacer
- Poner `action` y `method` correctos en formularios.
- Enviar datos reales al backend.
- Mostrar información desde la base de datos en lugar de contenido fijo.
- Reemplazar botones simulados por acciones reales.
- Hacer que el alta, edición y eliminación funcionen de verdad.

### Resultado esperado
- Las pantallas deben dejar de ser demo y pasar a ser funcionales.

---

## 4) Completar la lógica de citas

### Qué revisar
- `src/main/java/com/barberia/controller/CitaController.java`
- `src/main/java/com/barberia/service/CitaService.java`
- `src/main/java/com/barberia/entity/Cita.java`
- `src/main/java/com/barberia/repository/CitaRepository.java`

### Qué falta hacer
- Validar que no haya citas en horarios ocupados.
- Definir reglas para estados: pendiente, confirmada, atendida, cancelada.
- Verificar que la cita esté asociada al cliente y al barbero correctos.
- Agregar búsqueda o filtros por fecha, estado o barbero si hace falta.

### Resultado esperado
- Las citas deben tener lógica real y no solo guardarse sin control.

---

## 5) Mejorar ventas y detalle de venta

### Qué revisar
- `src/main/java/com/barberia/controller/VentaController.java`
- `src/main/java/com/barberia/service/VentaService.java`
- `src/main/java/com/barberia/entity/Venta.java`
- `src/main/java/com/barberia/entity/VentaDetalle.java`
- `src/main/java/com/barberia/repository/VentaRepository.java`
- `src/main/java/com/barberia/repository/VentaDetalleRepository.java`

### Qué falta hacer
- Verificar que una venta cree bien sus detalles.
- Calcular totales correctamente.
- Revisar que los productos descuenten stock si aplica.
- Generar reportes o listado de ventas reales.

### Resultado esperado
- El módulo de ventas debe funcionar como proceso completo, no como formulario suelto.

---

## 6) Revisar la administración de usuarios, roles y permisos

### Qué revisar
- `src/main/java/com/barberia/controller/AdminManagementController.java`
- `src/main/java/com/barberia/controller/AdminCrudController.java`
- `src/main/java/com/barberia/entity/Rol.java`
- `src/main/java/com/barberia/entity/Usuario.java`
- `src/main/java/com/barberia/service/RolService.java`
- `src/main/java/com/barberia/repository/RolRepository.java`

### Qué falta hacer
- Asegurar que el rol nunca sea nulo cuando se edite un usuario.
- Revisar altas, bajas y ediciones desde el panel admin.
- Validar permisos por rol antes de permitir acciones.
- Confirmar que los roles base existan siempre en la base de datos.

### Resultado esperado
- Los usuarios deben manejarse sin errores y con permisos bien definidos.

---

## 7) Corregir consistencia entre entidades y base de datos

### Qué revisar
- `src/main/resources/db/migration/V1__schema.sql`
- `src/main/resources/db/migration/V2__seed.sql`
- todas las entidades en `src/main/java/com/barberia/entity/`
- `src/main/resources/application.properties`

### Qué falta hacer
- Comparar el esquema SQL con las entidades JPA.
- Verificar nombres de columnas y relaciones.
- Revisar si `Flyway` y `ddl-auto=update` están bien combinados.
- Confirmar que los seeds iniciales carguen sin problemas.

### Resultado esperado
- La base de datos debe coincidir con el modelo Java sin inconsistencias.

---

## 8) Agregar validaciones de datos en formularios y servicios

### Qué revisar
- DTOs o formularios que uses
- servicios en `src/main/java/com/barberia/service/`
- controladores en `src/main/java/com/barberia/controller/`

### Qué falta hacer
- Validar campos obligatorios.
- Validar correo, teléfono, fechas y horarios.
- Mostrar errores claros al usuario.
- Evitar guardar datos vacíos o inválidos.

### Resultado esperado
- Menos errores en ejecución y datos más limpios.

---

## 9) Mejorar la experiencia visual de las pantallas

### Qué revisar
- `src/main/resources/static/css/`
- `src/main/resources/static/*.html`

### Qué falta hacer
- Unificar estilos.
- Revisar que todas las pantallas se vean bien en móvil y escritorio.
- Dar mensajes de éxito y error más claros.
- Quitar contenido de prueba o hardcodeado.

### Resultado esperado
- El sistema se debe ver más profesional y fácil de usar.

---

## 10) Escribir pruebas mínimas antes de cerrar el proyecto

### Qué revisar
- `src/test/java/com/barberia/Barberia01ApplicationTests.java`
- `src/test/java/com/barberia/TestcontainersConfiguration.java`

### Qué falta hacer
- Agregar pruebas de servicios.
- Agregar pruebas de controladores principales.
- Probar conexión a base de datos con test o contenedor.
- Verificar que el proyecto arranca sin errores.

### Resultado esperado
- Tener al menos pruebas básicas para no romper lo que ya funciona.

---

## 11) Limpiar y documentar el proyecto

### Qué revisar
- `HELP.md`
- `README.md` actual
- `src/main/resources/db/seed/README.md`

### Qué falta hacer
- Dejar una documentación simple de uso.
- Explicar cómo ejecutar el proyecto.
- Explicar qué hace cada módulo.
- Indicar qué usuario demo existe y para qué sirve.

### Resultado esperado
- Cualquier persona debe poder levantar el proyecto y entenderlo rápido.

---

# Orden recomendado de trabajo

Si quieres terminarlo sin perder tiempo, hazlo en este orden:

1. **Seguridad y login**
2. **Unificación de vistas**
3. **Conexión real de formularios**
4. **Reglas de negocio de citas**
5. **Ventas y detalles**
6. **Usuarios, roles y permisos**
7. **Consistencia BD + entidades**
8. **Validaciones**
9. **Diseño y experiencia de usuario**
10. **Pruebas**
11. **Documentación final**

---

# Checklist final

- [ ] Contraseñas encriptadas
- [ ] Login y roles protegidos
- [ ] Vistas duplicadas eliminadas o unificadas
- [ ] Formularios conectados al backend
- [ ] Citas con validación real
- [ ] Ventas funcionando con detalle
- [ ] Usuarios y roles sin errores
- [ ] Base de datos consistente con entidades
- [ ] Validaciones en formularios y servicios
- [ ] Diseño visual limpio
- [ ] Pruebas mínimas creadas
- [ ] Documentación final lista

---

# Resumen corto

**Lo que te falta para terminarlo** es convertir el proyecto de una base funcional a una aplicación completa y segura. Lo más importante es:

- seguridad,
- conexión real de frontend con backend,
- reglas de negocio,
- limpieza de vistas duplicadas,
- y pruebas.

Si haces esos pasos en orden, el proyecto quedará listo para uso real.

