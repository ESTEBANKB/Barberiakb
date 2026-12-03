# Arquitectura y validaciones — Barbería El KB

Este documento explica **cómo está armado el proyecto**, **qué hace cada capa** y **qué validaciones existen**, conectadas con qué pantalla, servicio o tabla.

---

## 1. Qué es el sistema

Aplicación web de barbería con Spring Boot + Thymeleaf + MySQL.

Permite:

- registro e inicio de sesión
- roles: `ADMIN`, `BARBERO`, `CAJERO`, `CLIENTE`
- agendar y gestionar citas
- administrar servicios, productos y usuarios
- registrar ventas con descuento de stock
- menú dinámico según el rol (tablas `menus` y `menu_rol`)

---

## 2. Arquitectura por capas

El proyecto sigue una arquitectura en capas. Cada capa tiene una responsabilidad y se conecta con la siguiente.

```text
[ Navegador / HTML ]
        ↓
[ Controller ]  ← recibe peticiones HTTP, revisa sesión/rol
        ↓
[ Service ]     ← reglas de negocio y validaciones
        ↓
[ Repository ]  ← consulta la base de datos (JPA)
        ↓
[ Entity ]      ← representa una tabla
        ↓
[ MySQL ]       ← datos reales (Flyway crea el esquema)
```

### Carpetas importantes

| Carpeta | Para qué sirve |
|---|---|
| `entity/` | Tablas: Usuario, Rol, Cliente, Cita, Servicio, Producto, Venta, Menu, etc. |
| `repository/` | Acceso a BD (`findByCorreo`, listar citas, etc.) |
| `service/` | Lógica y validaciones de negocio |
| `controller/` | Rutas de pantallas y APIs |
| `config/` | Seguridad, interceptor, menú, BCrypt |
| `templates/` | Pantallas dinámicas (Thymeleaf) |
| `static/` | Páginas públicas e imágenes (`index`, login, registro) |
| `db/migration/` | Scripts Flyway (`V1` esquema, `V2` datos semilla) |

### Flujo típico (ejemplo: agendar cita)

1. El cliente abre `/agendar-cita.html`
2. `CitaViewController` valida que haya sesión y rol `CLIENTE`
3. Llama a `CitaService.agendar(...)`
4. El service valida fecha, servicio, barbero y horario libre
5. Guarda con `CitaRepository`
6. Redirige a `/mis-citas.html` con mensaje

---

## 3. Capas y cómo se conectan

### Controllers (entrada)

| Controller | Se conecta con | Qué hace |
|---|---|---|
| `AuthController` | `UsuarioService`, `RolService`, `ClienteService` | Login, registro, logout |
| `CitaViewController` | `CitaService`, `ServicioService`, `UsuarioService`, `ClienteService` | Agendar, mis citas, citas barbero |
| `VentaViewController` | `VentaService`, `ProductoService`, `ClienteService` | Pantalla y registro de ventas |
| `DashboardViewController` | Varios services | Paneles admin/cliente/barbero y cortes |
| `AdminViewController` | Services de CRUD | Listados admin (usuarios, servicios, productos) |
| `AdminCrudController` / `AdminManagementController` | Services admin | Crear/editar usuarios, servicios, productos |
| `*Controller` bajo `/api/...` | Su service | API REST (JSON) |

### Services (reglas)

| Service | Valida / decide | Usa |
|---|---|---|
| `UsuarioService` | Contraseña BCrypt, barberos activos | `UsuarioRepository`, `PasswordEncoder` |
| `CitaService` | Fecha futura, horario libre, estados | `CitaRepository`, `ServicioRepository`, `UsuarioRepository`, `ClienteService` |
| `VentaService` | Método de pago, stock, productos activos | `VentaRepository`, `ProductoRepository`, `UsuarioRepository`, `ClienteService` |
| `ClienteService` | Crear cliente desde usuario logueado | `ClienteRepository` |
| `MenuService` | Menú visible por rol | `MenuRepository` |
| `ServicioService` / `ProductoService` / `RolService` | Consultas y guardado | Sus repositories |

### Config (seguridad y menú)

| Clase | Conecta con | Función |
|---|---|---|
| `AuthInterceptor` + `WebConfig` | Sesión HTTP | Bloquea URLs si no hay login o el rol no corresponde |
| `PasswordConfig` | `UsuarioService` | Bean BCrypt |
| `MenuModelAdvice` | `MenuService` + sesión | Inyecta `menusNav` en todas las vistas |

---

## 4. Roles y a qué tienen acceso

| Rol | Panel principal | Puede hacer |
|---|---|---|
| `ADMIN` | `/admin-dashboard.html` | Todo: usuarios, servicios, productos, ventas, reportes |
| `BARBERO` | `/barbero-dashboard.html` | Ver citas del día, confirmar / atender / cancelar |
| `CAJERO` | `/ventas-admin.html` | Registrar ventas y ver productos |
| `CLIENTE` | `/cliente-dashboard.html` | Ver cortes, agendar, ver/cancelar sus citas |

Rutas públicas (no piden login):

- `/`, `/index.html`
- `/inicio_seccion.html`, `/registro.html`
- `/cortes.html` (catálogo de servicios)
- `/css/**`, `/imagenes/**`

Si alguien entra a una URL que no le toca → `/acceso-denegado.html`.

---

## 5. Validaciones del sistema (qué valida y con qué se conecta)

### A) Login y registro (`AuthController` + `UsuarioService`)

| Validación | Dónde | Se conecta con |
|---|---|---|
| Contraseñas iguales (registro) | `AuthController` | Formulario `registro.html` |
| Correo no repetido | `AuthController` + `UsuarioRepository.findByCorreo` | Tabla `usuarios` |
| Debe existir rol `CLIENTE` | `RolService` | Tabla `roles` |
| Usuario activo | `AuthController` | Columna `usuarios.activo` |
| Contraseña correcta (BCrypt o migración desde texto plano) | `UsuarioService.claveValida` | `password_hash` |
| Al primer login, si la clave estaba plana, se encripta | `UsuarioService.actualizarHashSiEsPlano` | BCrypt |
| Al registrarse se crea también el cliente | `ClienteService.obtenerOCrearDesdeUsuario` | Tabla `clientes` |

### B) Seguridad de rutas (`AuthInterceptor`)

| Validación | Resultado | Se conecta con |
|---|---|---|
| No hay sesión | Redirige a login | `HttpSession` |
| Rol no autorizado para esa URL | Redirige a acceso denegado | `rolUsuario` en sesión |
| Admin pasa a todo | Acceso total | Rol `ADMIN` |
| Flags de permisos (`puedeGestionarServicios`, etc.) | Abren módulos admin a usuarios con permiso | Columnas de `usuarios` |

### C) Citas (`CitaService` + `CitaViewController`)

| Validación | Mensaje / efecto | Se conecta con |
|---|---|---|
| Solo rol `CLIENTE` agenda / ve mis citas | Redirige a login | Sesión |
| Solo rol `BARBERO` gestiona citas barbero | Redirige a login | Sesión |
| Fecha/hora debe ser futura | Error al agendar | Campo `fecha_hora` |
| Servicio debe existir y estar activo | Error | Tabla `servicios` |
| Barbero debe existir, ser rol `BARBERO` y estar activo | Error | Tabla `usuarios` + `roles` |
| Horario no ocupado (mismo barbero, misma fecha, no cancelada) | Error | Tabla `citas` |
| Solo el dueño cancela su cita | Error | `id_cliente` de la cita |
| Solo se cancelan `pendiente` o `confirmada` | Error | Columna `estado` |
| Solo el barbero dueño cambia estado | Error | `id_barbero` |
| Transiciones válidas: pendiente→confirmada / confirmada→atendida / pendiente|confirmada→cancelada | Error | Flujo de estados |

### D) Ventas (`VentaService` + `VentaViewController`)

| Validación | Mensaje / efecto | Se conecta con |
|---|---|---|
| Solo `ADMIN` o `CAJERO` | Redirige a login | Sesión / interceptor |
| Debe haber usuario logueado | Error | Sesión |
| Método de pago: `efectivo`, `tarjeta`, `transferencia` | Error | Campo `metodo_pago` |
| Al menos un producto con cantidad > 0 | Error | Formulario de venta |
| Producto existe y está activo | Error | Tabla `productos` |
| Stock suficiente | Error | Columna `stock` |
| Cliente opcional (si viene, debe existir) | Error | Tabla `clientes` |
| Al vender, descuenta stock y guarda detalle | Persistencia | `ventas` + `venta_detalle` |

### E) Admin CRUD

| Validación | Dónde | Se conecta con |
|---|---|---|
| Permiso de módulo (servicios/productos/usuarios) | `AdminManagementController.tienePermiso` | Sesión + flags |
| Rol seleccionado debe existir al crear usuario | `AdminCrudController` | Tabla `roles` |
| Si el usuario nuevo es `CLIENTE`, crea fila en `clientes` | `ClienteService` | Tabla `clientes` |
| Contraseña vacía al editar no se cambia | `AdminManagementController` | `password_hash` |

### F) Menú dinámico

| Validación / regla | Dónde | Se conecta con |
|---|---|---|
| Solo muestra menús activos y visibles del rol | `MenuRepository` + `MenuService` | `menus`, `menu_rol`, `roles` |
| Sin rol en sesión → menú vacío / botones públicos | `MenuModelAdvice` | Sesión |
| Navbar común en templates | `fragments/navbar.html` | Variable `menusNav` |

---

## 6. Entidades principales y relaciones

```text
roles 1───* usuarios
usuarios (barbero) 1───* citas
clientes 1───* citas
servicios 1───* citas

usuarios (cajero/admin) 1───* ventas
clientes 0..1───* ventas
ventas 1───* venta_detalle *───1 productos

roles 1───* menu_rol *───1 menus
```

Notas:

- Un usuario con rol `CLIENTE` también genera un registro en `clientes` (para poder asociar citas/ventas).
- El barbero de una cita es un `Usuario` con rol `BARBERO`, no una tabla aparte.

---

## 7. Pantallas y qué backend usan

| Pantalla | Tipo | Backend |
|---|---|---|
| `index.html` | Estática | Galería pública |
| `inicio_seccion.html` / `registro.html` | Estática + form | `AuthController` |
| `cortes.html` | Template | `DashboardViewController` + `ServicioService` |
| `cliente-dashboard.html` | Template | Citas próximas del cliente |
| `agendar-cita.html` / `mis-citas.html` | Template | `CitaViewController` |
| `barbero-dashboard.html` / `citas-barbero.html` | Template | Citas del barbero |
| `admin-dashboard.html` | Template | Conteos reales |
| `usuarios-admin.html`, `servicios-admin.html`, `productos-admin.html` | Template | Admin CRUD |
| `ventas-admin.html` | Template | `VentaViewController` |
| `acceso-denegado.html` | Template | Seguridad |

Regla del proyecto:

- Si usa datos reales → va en `templates/`
- Si es pública y sin lógica → puede ir en `static/`

---

## 8. Diagrama rápido de una petición protegida

```mermaid
flowchart TD
  A[Usuario abre URL] --> B{AuthInterceptor}
  B -->|Sin sesión| C[Login]
  B -->|Rol incorrecto| D[Acceso denegado]
  B -->|OK| E[Controller]
  E --> F[Service valida negocio]
  F -->|Error| G[Mensaje flash / redirect]
  F -->|OK| H[Repository / BD]
  H --> I[Vista Thymeleaf]
```

---

## 9. Cómo probar las validaciones (rápido)

1. Registro con contraseñas distintas → debe fallar.
2. Login con clave mala → error.
3. Cliente abre `/admin-dashboard.html` → acceso denegado.
4. Agendar cita en el pasado → error.
5. Dos citas mismo barbero / misma hora → error.
6. Venta con stock 0 → error.
7. Cambiar menú en BD (`menu_rol.visible = 0`) → esa opción desaparece del navbar.

---

## 10. Resumen en una frase

**Controllers** reciben la petición y miran el rol; **Services** aplican las reglas de negocio; **Repositories/Entities** hablan con MySQL; **AuthInterceptor + BCrypt + menú por rol** cierran la seguridad y la navegación.

Si quieres, el siguiente documento puede ser una tabla solo de “error → causa → archivo exacto” para usar en la sustentación.
