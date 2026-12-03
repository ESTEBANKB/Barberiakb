# Cheat sheet de sustentación — Error → Causa → Archivo

Úsalo cuando te pregunten: **“¿qué pasa si…?”** o **“¿dónde se valida eso?”**.

Formato: lo que ves → por qué pasa → archivo exacto.

---

## 1) Login y registro

| Error / comportamiento | Causa | Archivo exacto |
|---|---|---|
| `Las contraseñas no coinciden` | Password y confirmación son distintas | `AuthController.java` |
| `El correo ya está registrado` | Ya existe un usuario con ese correo | `AuthController.java` + `UsuarioRepository.java` |
| `No se encontró el rol CLIENTE` | En la BD no está el rol semilla `CLIENTE` | `AuthController.java` + `RolService.java` / tabla `roles` |
| `Correo o contraseña incorrectos` | Correo no existe, clave mala, o usuario inactivo | `AuthController.java` + `UsuarioService.claveValida` |
| Entra bien y lo manda a otro panel | Redirección según rol (`ADMIN`, `BARBERO`, `CAJERO`, `CLIENTE`) | `AuthController.java` |
| Contraseña ya no se ve en texto plano en BD | Se guarda/encripta con BCrypt | `UsuarioService.java` + `PasswordConfig.java` |

---

## 2) Seguridad de rutas

| Error / comportamiento | Causa | Archivo exacto |
|---|---|---|
| Te manda al login sin haber iniciado sesión | No hay `usuarioLogueado` en la sesión | `AuthInterceptor.java` |
| Te manda a `acceso-denegado.html` | Entraste a una URL de otro rol | `AuthInterceptor.java` |
| Cliente no puede abrir admin | Rol `CLIENTE` no tiene acceso a `/admin-*` | `AuthInterceptor.java` + `WebConfig.java` |
| Cajero sí entra a ventas | Rol `CAJERO` permitido en ventas/productos | `AuthInterceptor.java` |
| Index, login, registro y cortes sí abren sin login | Están en la lista de exclusiones | `WebConfig.java` |

---

## 3) Citas

| Error / comportamiento | Causa | Archivo exacto |
|---|---|---|
| Te manda al login al agendar | No eres `CLIENTE` o no hay sesión | `CitaViewController.java` |
| `La fecha y hora deben ser futuras` | Agendaste en el pasado o ahora mismo | `CitaService.java` |
| `El servicio no existe` | El `idServicio` no está en BD | `CitaService.java` |
| `El servicio no está disponible` | El servicio está inactivo | `CitaService.java` + tabla `servicios` |
| `El barbero no existe` | El `idBarbero` no está en BD | `CitaService.java` |
| `El usuario seleccionado no es un barbero` | El usuario no tiene rol `BARBERO` | `CitaService.java` |
| `El barbero no está activo` | `activo = 0` en usuarios | `CitaService.java` |
| `Ese horario ya está ocupado...` | Mismo barbero + misma fecha/hora (no cancelada) | `CitaService.java` + `CitaRepository.java` |
| `No puedes cancelar una cita que no es tuya` | El `id_cliente` no coincide con el logueado | `CitaService.java` |
| `Solo puedes cancelar citas pendientes o confirmadas` | La cita ya está atendida o cancelada | `CitaService.java` |
| `No puedes modificar una cita que no te pertenece` | El barbero logueado no es el de la cita | `CitaService.java` |
| `No se puede cambiar la cita de X a Y` | Transición de estado inválida | `CitaService.java` |
| `El estado seleccionado no es válido` | Estado fuera de confirmada/atendida/cancelada | `CitaService.java` |

### Transiciones válidas de cita (para explicar en viva voz)

| Desde | A | Quién |
|---|---|---|
| `pendiente` | `confirmada` | Barbero |
| `confirmada` | `atendida` | Barbero |
| `pendiente` o `confirmada` | `cancelada` | Barbero o cliente |

---

## 4) Ventas

| Error / comportamiento | Causa | Archivo exacto |
|---|---|---|
| Te manda al login en ventas | No eres `ADMIN` ni `CAJERO` | `VentaViewController.java` / `AuthInterceptor.java` |
| `Debes iniciar sesión para registrar una venta` | No hay usuario en sesión al guardar | `VentaService.java` |
| `Selecciona un método de pago válido` | No es `efectivo`, `tarjeta` o `transferencia` | `VentaService.java` |
| `Los productos de la venta no son válidos` | Listas de producto/cantidad vacías o desparejas | `VentaService.java` |
| `Agrega al menos un producto a la venta` | No mandaste ninguna línea válida | `VentaService.java` |
| `El usuario de la venta no existe` | El id del cajero/admin no está en BD | `VentaService.java` |
| `El cliente seleccionado no existe` | Elegiste un cliente inválido | `VentaService.java` |
| `Uno de los productos no existe` | Producto borrado o id incorrecto | `VentaService.java` |
| `El producto X no está activo` | Producto desactivado | `VentaService.java` |
| `No hay stock suficiente de X` | Cantidad mayor al stock | `VentaService.java` + tabla `productos` |

---

## 5) Admin (usuarios / servicios / productos)

| Error / comportamiento | Causa | Archivo exacto |
|---|---|---|
| Te saca al login al editar | No tienes permiso del módulo | `AdminManagementController.java` |
| `El rol seleccionado no existe` | Mandaste un código de rol que no está en BD | `AdminCrudController.java` |
| Al crear cliente también sale en citas después | Se crea fila en `clientes` al registrar/crear | `AuthController.java` / `AdminCrudController.java` + `ClienteService.java` |
| Editas usuario y dejas clave vacía | No cambia la contraseña | `AdminManagementController.java` |

---

## 6) Menú dinámico

| Error / comportamiento | Causa | Archivo exacto |
|---|---|---|
| Cada rol ve opciones distintas | Menú sale de `menus` + `menu_rol` | `MenuService.java` + `MenuRepository.java` |
| No aparece una opción del menú | `visible=0` o `activo=0` en menú/relación | Tablas `menus` / `menu_rol` |
| El navbar se repite en todas las pantallas | Fragmento común | `templates/fragments/navbar.html` + `MenuModelAdvice.java` |

---

## 7) Frases listas para la sustentación

**“¿Dónde validas el login?”**  
→ En `AuthController`, y la clave la verifica `UsuarioService.claveValida` con BCrypt.

**“¿Quién protege las URLs?”**  
→ `AuthInterceptor`, registrado en `WebConfig`.

**“¿Qué pasa si dos personas agendan la misma hora con el mismo barbero?”**  
→ `CitaService` detecta conflicto con `CitaRepository` y lanza horario ocupado.

**“¿Cómo evitas vender sin inventario?”**  
→ `VentaService` compara cantidad vs stock y descuenta solo si alcanza.

**“¿Cómo cambia el menú por rol?”**  
→ `MenuModelAdvice` pide a `MenuService` las opciones visibles del rol en sesión.

---

## 8) Orden recomendado para explicar en 2 minutos

1. Capas: Controller → Service → Repository → BD  
2. Seguridad: login + interceptor + roles  
3. Citas: validaciones de negocio  
4. Ventas: stock y método de pago  
5. Menú dinámico desde BD  

Documento hermano: `README_ARQUITECTURA_Y_VALIDACIONES.md`
