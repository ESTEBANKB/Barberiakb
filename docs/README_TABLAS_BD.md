# Tablas de base de datos recomendadas para el proyecto

Este archivo te muestra **qué tablas necesitas**, **para qué sirven** y **cómo se relacionan** para que entiendas cómo va todo el proyecto.

La idea es que luego puedas usar estas tablas para:

- login y registro,
- roles y permisos,
- menú dinámico,
- citas,
- servicios,
- productos,
- ventas,
- y administración.

---

# 1) Tablas básicas del sistema

## 1.1 `rol`

### Para qué sirve
Guarda los tipos de usuario del sistema.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del rol |
| codigo | varchar | Código corto del rol, por ejemplo `ADMIN`, `CLIENTE`, `BARBERO` |
| nombre | varchar | Nombre visible del rol |
| activo | boolean | Si el rol está habilitado |
| fecha_creacion | datetime | Fecha en que se creó |

### Ejemplo de datos
| id | codigo | nombre | activo |
|---|---|---|---|
| 1 | ADMIN | Administrador | true |
| 2 | CLIENTE | Cliente | true |
| 3 | BARBERO | Barbero | true |

### Relación
- Un `rol` puede tener muchos `usuarios`.

---

## 1.2 `usuario`

### Para qué sirve
Guarda las cuentas de acceso al sistema.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del usuario |
| nombre_completo | varchar | Nombre del usuario |
| correo | varchar | Correo de inicio de sesión |
| contrasena | varchar | Contraseña encriptada |
| telefono | varchar | Teléfono |
| activo | boolean | Si el usuario está activo |
| fecha_creacion | datetime | Fecha de registro |
| rol_id | bigint / int | Relación con `rol` |

### Relación
- Muchos `usuario` pertenecen a un `rol`.

### Importante
- La contraseña debe guardarse **encriptada**, no en texto plano.

---

# 2) Tablas para el menú dinámico

Estas tablas son las que te sirven para que el admin pueda **mostrar u ocultar opciones** del menú.

## 2.1 `menu`

### Para qué sirve
Guarda cada opción del menú del sistema.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del menú |
| nombre | varchar | Nombre visible, por ejemplo `Agendar cita` |
| ruta | varchar | URL o ruta del enlace, por ejemplo `/agendar-cita` |
| icono | varchar | Clase o nombre del icono si usas uno |
| orden | int | Orden en que aparece en el menú |
| visible | boolean | Si se muestra o no |
| activo | boolean | Si está habilitado |

### Ejemplo de datos
| id | nombre | ruta | visible | orden |
|---|---|---|---|---|
| 1 | Inicio | /cliente-dashboard | true | 1 |
| 2 | Agendar cita | /agendar-cita | true | 2 |
| 3 | Mis citas | /mis-citas | true | 3 |
| 4 | Cortes | /cortes | true | 4 |
| 5 | Cerrar sesión | /logout | true | 99 |

### Relación
- Un `menu` puede estar ligado a varios roles.

---

## 2.2 `menu_rol`

### Para qué sirve
Define qué menú puede ver cada rol.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador |
| menu_id | bigint / int | Relación con `menu` |
| rol_id | bigint / int | Relación con `rol` |
| visible | boolean | Si ese rol puede verlo |

### Relación
- Muchos `menu` pueden pertenecer a muchos `rol`.
- Esta es una tabla intermedia.

### Ejemplo de uso
| rol | menú permitido |
|---|---|
| ADMIN | todo |
| CLIENTE | inicio, agendar cita, mis citas, cortes, cerrar sesión |
| BARBERO | inicio, citas barbero, cerrar sesión |

---

# 3) Tablas para clientes y barberos

## 3.1 `cliente`

### Para qué sirve
Guarda datos extra del cliente si quieres separarlos del usuario.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del cliente |
| nombre_completo | varchar | Nombre del cliente |
| correo | varchar | Correo del cliente |
| telefono | varchar | Teléfono |
| direccion | varchar | Dirección opcional |
| activo | boolean | Si está habilitado |
| usuario_id | bigint / int | Relación opcional con `usuario` |

### Relación
- Puede estar conectado a un `usuario`.
- Un cliente puede tener muchas citas y muchas ventas si las manejas por cliente.

---

## 3.2 `barbero`

### Para qué sirve
Guardar datos específicos del barbero si quieres manejarlo aparte.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del barbero |
| nombre_completo | varchar | Nombre del barbero |
| telefono | varchar | Teléfono |
| especialidad | varchar | Tipo de corte o habilidad |
| activo | boolean | Si está disponible |
| usuario_id | bigint / int | Relación opcional con `usuario` |

### Relación
- Un barbero puede tener muchas citas.

### Nota
Si ya usas `usuario` con rol `BARBERO`, esta tabla puede ser opcional.

---

# 4) Tablas para citas

## 4.1 `cita`

### Para qué sirve
Guarda las citas agendadas.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador de la cita |
| fecha | date | Fecha de la cita |
| hora | time | Hora de la cita |
| estado | varchar | `PENDIENTE`, `CONFIRMADA`, `ATENDIDA`, `CANCELADA` |
| observaciones | varchar | Comentarios opcionales |
| cliente_id | bigint / int | Relación con `cliente` |
| barbero_id | bigint / int | Relación con `barbero` o usuario barbero |
| servicio_id | bigint / int | Relación con `servicio` |
| fecha_creacion | datetime | Cuándo se creó |

### Relación
- Una cita pertenece a un cliente.
- Una cita puede asignarse a un barbero.
- Una cita usa un servicio.

### Ejemplo de flujo
1. El cliente agenda.
2. La cita queda `PENDIENTE`.
3. El barbero la confirma.
4. Se marca como `ATENDIDA` o `CANCELADA`.

---

# 5) Tablas para servicios y cortes

## 5.1 `servicio`

### Para qué sirve
Guarda los servicios o cortes que ofrece la barbería.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del servicio |
| nombre | varchar | Nombre del servicio |
| descripcion | varchar | Detalle del servicio |
| precio | decimal | Costo |
| duracion_minutos | int | Tiempo estimado |
| activo | boolean | Si se puede usar |
| fecha_creacion | datetime | Fecha de creación |

### Ejemplo de datos
| id | nombre | precio | activo |
|---|---|---|---|
| 1 | Corte clásico | 50.00 | true |
| 2 | Barba | 30.00 | true |
| 3 | Corte + barba | 70.00 | true |

### Relación
- Un servicio puede estar en muchas citas.

---

# 6) Tablas para productos e inventario

## 6.1 `producto`

### Para qué sirve
Guarda productos que vende la barbería.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador del producto |
| nombre | varchar | Nombre del producto |
| descripcion | varchar | Descripción |
| precio | decimal | Precio unitario |
| stock | int | Cantidad disponible |
| categoria | varchar | Categoría opcional |
| activo | boolean | Si se vende |
| fecha_creacion | datetime | Fecha de creación |

### Relación
- Un producto puede aparecer en muchos detalles de venta.

---

# 7) Tablas para ventas

## 7.1 `venta`

### Para qué sirve
Guarda la venta principal.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador de la venta |
| fecha | datetime | Fecha y hora |
| total | decimal | Total de la venta |
| estado | varchar | `PAGADA`, `PENDIENTE`, `ANULADA` |
| cliente_id | bigint / int | Relación con cliente si aplica |
| usuario_id | bigint / int | Quién registró la venta |

### Relación
- Una venta tiene varios detalles.

---

## 7.2 `venta_detalle`

### Para qué sirve
Guarda los productos o servicios que forman parte de una venta.

### Campos recomendados
| Campo | Tipo | Descripción |
|---|---|---|
| id | bigint / int | Identificador |
| venta_id | bigint / int | Relación con `venta` |
| producto_id | bigint / int | Relación con `producto` |
| cantidad | int | Cantidad vendida |
| precio_unitario | decimal | Precio al momento de la venta |
| subtotal | decimal | Resultado de cantidad por precio |

### Relación
- Una venta tiene muchos detalles.
- Cada detalle puede apuntar a un producto.

---

# 8) Relaciones resumidas

## Relación general
| Tabla principal | Se relaciona con | Tipo de relación |
|---|---|---|
| `rol` | `usuario` | 1 a muchos |
| `rol` | `menu` | muchos a muchos mediante `menu_rol` |
| `usuario` | `cliente` | opcional 1 a 1 o 1 a muchos según diseño |
| `usuario` | `barbero` | opcional 1 a 1 o 1 a muchos según diseño |
| `cliente` | `cita` | 1 a muchos |
| `barbero` | `cita` | 1 a muchos |
| `servicio` | `cita` | 1 a muchos |
| `venta` | `venta_detalle` | 1 a muchos |
| `producto` | `venta_detalle` | 1 a muchos |

---

# 9) Qué tablas son obligatorias y cuáles son opcionales

## Obligatorias para que el sistema funcione bien
- `rol`
- `usuario`
- `servicio`
- `producto`
- `cita`
- `venta`
- `venta_detalle`

## Muy recomendadas si quieres menú dinámico
- `menu`
- `menu_rol`

## Opcionales si quieres separar más el modelo
- `cliente`
- `barbero`

---

# 10) Cómo va el flujo del sistema

## Login y menú
1. El usuario entra con `usuario` y `rol`.
2. Según el rol, ve un menú distinto.
3. El menú sale de `menu` y `menu_rol`.

## Citas
1. El cliente entra.
2. Ve servicios.
3. Agenda una cita.
4. La cita se guarda en `cita`.
5. El barbero la cambia de estado.

## Ventas
1. El admin o barbero registra una venta.
2. Se guarda la cabecera en `venta`.
3. Se guardan los productos en `venta_detalle`.
4. Se actualiza el stock si lo manejas.

---

# 11) Recomendación simple para no complicarte

Si estás aprendiendo, empieza con estas tablas primero:

1. `rol`
2. `usuario`
3. `servicio`
4. `producto`
5. `cita`
6. `venta`
7. `venta_detalle`

Luego agregas:

8. `menu`
9. `menu_rol`

Y al final, si te hace falta:

10. `cliente`
11. `barbero`

---

# 12) Resumen corto

Si quieres que todo vaya ordenado, la idea es esta:

- `rol` y `usuario` controlan acceso.
- `menu` y `menu_rol` controlan qué ve cada rol.
- `servicio` alimenta citas y catálogo.
- `cita` organiza la agenda.
- `producto` y `venta` controlan inventario y ventas.

Con eso ya entiendes cómo va todo el sistema.

---

# 13) Lo que te puedo hacer después

Si quieres, el siguiente paso te lo puedo dejar en una de estas dos formas:

1. **tabla lista para pegar en MySQL/Flyway** con los campos exactos,
2. **diagrama textual sencillo** para que veas las relaciones de un vistazo.

