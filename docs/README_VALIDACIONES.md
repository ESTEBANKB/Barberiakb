# Validaciones del proyecto — Barbería El KB

Documento solo de **validaciones**: qué se valida, en qué capa y para qué sirve.

Hay 4 niveles:

1. **HTML / navegador** — evita enviar el formulario vacío o mal tipado  
2. **Controller / sesión** — valida login, rol y permisos  
3. **Service / negocio** — reglas reales del sistema  
4. **Base de datos** — `NOT NULL`, únicos y llaves foráneas  

---

## 1. Validaciones en HTML (frontend)

Estas corren en el navegador antes de mandar al servidor.

### Login (`inicio_seccion.html`)
| Campo | Validación |
|---|---|
| Correo | `required` + `type="email"` |
| Contraseña | `required` |

### Registro (`registro.html`)
| Campo | Validación |
|---|---|
| Nombres / apellidos | `required` |
| Correo | `required` + `type="email"` |
| Documento | `required` |
| Teléfono | `required` |
| Contraseña / confirmar | `required` |

### Agendar cita (`agendar-cita.html`)
| Campo | Validación |
|---|---|
| Servicio | `required` |
| Barbero | `required` |
| Fecha/hora | `required` + `min` (no permite fechas pasadas en el input) |
| Notas | opcional, máximo 250 caracteres |

### Ventas (`ventas-admin.html`)
| Campo | Validación |
|---|---|
| Método de pago | `required` |
| Cantidad | `min="1"` |
| Cliente | opcional |

### Admin usuarios / servicios / productos
| Módulo | Campos obligatorios |
|---|---|
| Usuarios | documento, nombres, apellidos, correo, password (crear), rol |
| Servicios | nombre, duración, precio |
| Productos | nombre, precio, stock |

---

## 2. Validaciones de autenticación y sesión

Archivos: `AuthController.java`, `UsuarioService.java`, `AuthInterceptor.java`, `WebConfig.java`

### Registro
| Validación | Qué evita |
|---|---|
| Contraseña = confirmar contraseña | Cuentas con clave mal escrita |
| Correo único | Dos cuentas con el mismo correo |
| Debe existir rol `CLIENTE` | Registrar sin rol válido |
| Al guardar, encripta con BCrypt | Guardar clave en texto plano |
| Crea también el cliente | Que el usuario no pueda agendar citas |

### Login
| Validación | Qué evita |
|---|---|
| Correo exista | Entrar con cuenta inventada |
| Contraseña correcta (BCrypt) | Entrar con clave incorrecta |
| Usuario activo | Entrar con cuenta desactivada |
| Redirección por rol | Que un cliente caiga en panel admin |

### Protección de rutas
| Validación | Qué evita |
|---|---|
| Debe haber sesión | Entrar a paneles sin login |
| El rol debe coincidir con la URL | Que un cliente abra `/admin-dashboard.html` |
| Flags de permiso (`puedeGestionar*`) | Acceso a módulos sin autorización |
| Rutas públicas excluidas | Bloquear index/login/registro/cortes |

---

## 3. Validaciones de citas

Archivos: `CitaViewController.java`, `CitaService.java`, `CitaRepository.java`

### Quién puede qué
| Acción | Rol permitido |
|---|---|
| Agendar / ver mis citas / cancelar | `CLIENTE` |
| Ver citas / cambiar estado | `BARBERO` |

### Al agendar
| Validación | Qué evita |
|---|---|
| Fecha/hora futura | Citas en el pasado |
| Servicio existe | Agendar con id inválido |
| Servicio activo | Agendar un servicio desactivado |
| Barbero existe | Elegir usuario inexistente |
| Rol del usuario = `BARBERO` | Asignar cita a un admin/cliente |
| Barbero activo | Agendar con barbero desactivado |
| Horario libre (mismo barbero + misma fecha, no cancelada) | Doble reserva |
| Cita nace en estado `pendiente` | Estados inconsistentes |

### Al cancelar (cliente)
| Validación | Qué evita |
|---|---|
| La cita existe | Cancelar algo que no está |
| La cita es del cliente logueado | Cancelar citas ajenas |
| Estado `pendiente` o `confirmada` | Cancelar citas ya atendidas |

### Al cambiar estado (barbero)
| Validación | Qué evita |
|---|---|
| Estado válido (`confirmada`, `atendida`, `cancelada`) | Estados inventados |
| La cita es del barbero logueado | Modificar agenda ajena |
| Transición válida | Saltar pasos del flujo |

### Flujo de estados permitido
```text
pendiente ──► confirmada ──► atendida
    │              │
    └──────► cancelada ◄───┘
```

---

## 4. Validaciones de ventas

Archivos: `VentaViewController.java`, `VentaService.java`

### Quién puede
| Rol | Acceso |
|---|---|
| `ADMIN` | Sí |
| `CAJERO` | Sí |
| Otros | No |

### Al registrar venta
| Validación | Qué evita |
|---|---|
| Usuario logueado | Venta sin cajero/admin |
| Método de pago en `efectivo` / `tarjeta` / `transferencia` | Pagos inválidos |
| Listas de producto y cantidad coherentes | Datos rotos del formulario |
| Al menos un producto con cantidad > 0 | Ventas vacías |
| Producto existe | Vender id inexistente |
| Producto activo | Vender producto desactivado |
| Stock suficiente | Sobreventa |
| Cliente opcional, pero si viene debe existir | Asociar venta a cliente falso |
| Descuenta stock al guardar | Inventario desactualizado |

---

## 5. Validaciones de administración

Archivos: `AdminCrudController.java`, `AdminManagementController.java`, `DashboardViewController.java`

| Validación | Qué evita |
|---|---|
| Solo `ADMIN` entra al dashboard admin | Acceso indebido al panel |
| Permiso de módulo servicios/productos/usuarios | Editar sin autorización |
| Rol existe al crear usuario | Crear usuario con rol inventado |
| Si el rol es `CLIENTE`, crea fila en `clientes` | Clientes incompletos |
| Password vacío al editar no se cambia | Borrar la clave por error |
| Desactivar usuario (`activo = false`) | Borrado duro innecesario |

---

## 6. Validaciones de menú dinámico

Archivos: `MenuService.java`, `MenuRepository.java`, `MenuModelAdvice.java`

| Validación / regla | Qué evita |
|---|---|
| Sin rol en sesión → menú vacío | Mostrar opciones privadas a visitante |
| Solo menús `activo = 1` y `visible = 1` | Mostrar opciones apagadas |
| Solo relaciones `menu_rol.visible = 1` | Mostrar menús de otro rol |
| Orden por `orden` y nombre | Menú desordenado |

---

## 7. Validaciones de base de datos

Archivo: `db/migration/V1__schema.sql`

### Campos obligatorios (`NOT NULL`)
- Usuarios: rol, documento, nombres, apellidos, correo, password  
- Citas: cliente, barbero, servicio, fecha_hora, estado  
- Ventas: usuario, total, metodo_pago  
- Detalle: venta, producto, cantidad, precio, subtotal  
- Servicios/productos: nombre, precio (y duración en servicios)

### Únicos (`UNIQUE`)
| Tabla | Campo único |
|---|---|
| `roles` | codigo, nombre |
| `usuarios` | documento, correo |
| `clientes` | documento, correo |
| `servicios` | nombre |
| `productos` | nombre |
| `menu_rol` | id_menu + id_rol |

### Integridad referencial (`FOREIGN KEY`)
| Relación | Evita |
|---|---|
| usuario → rol | Usuario sin rol válido |
| cita → cliente / barbero / servicio | Cita huérfana |
| venta → usuario / cliente | Venta sin cajero (cliente opcional) |
| venta_detalle → venta / producto | Detalle sin venta o producto |
| menu_rol → menu / rol | Permiso de menú inválido |

---

## 8. Validaciones en API REST

Controllers: `CitaController`, `ClienteController`, `ServicioController`, `ProductoController`, `VentaController`

| Validación | Efecto |
|---|---|
| Actualizar/eliminar id inexistente | Responde `404 Not Found` |
| Crear recurso | Responde `201 Created` |

Estas APIs son de apoyo; las pantallas principales validan sobre todo por controllers de vista + services.

---

## 9. Resumen por capa (para sustentación)

| Capa | Ejemplo | Archivo |
|---|---|---|
| HTML | `required`, `type="email"`, `min="1"` | Formularios en `static/` y `templates/` |
| Sesión / rol | Solo cliente agenda | `CitaViewController`, `AuthInterceptor` |
| Negocio | Horario ocupado, stock insuficiente | `CitaService`, `VentaService` |
| Seguridad clave | BCrypt | `UsuarioService`, `PasswordConfig` |
| BD | Correo único, FK de citas | `V1__schema.sql` |

---

## 10. Frase corta para explicar

> El proyecto valida en cascada: el HTML evita basura básica, el controller revisa quién eres, el service aplica la regla de negocio y la base de datos garantiza integridad.

Documentos relacionados:
- `README_ARQUITECTURA_Y_VALIDACIONES.md` — arquitectura completa  
- `README_SUSTENTACION_ERRORES.md` — error → causa → archivo  
