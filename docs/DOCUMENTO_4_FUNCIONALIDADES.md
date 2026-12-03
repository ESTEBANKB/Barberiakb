# Barbería El KB — 4 funcionalidades de usuario

Documento de referencia para explicar **cuatro funcionalidades de negocio** (sin login/registro), mostrando cómo cada una conecta **frontend**, **backend** y **persistencia en base de datos**.

| Capa | Tecnología |
|------|------------|
| Frontend | HTML + Thymeleaf + Bootstrap |
| Backend | Java / Spring Boot (MVC + servicios) |
| Persistencia | MySQL + Spring Data JPA + Flyway |

---

## 1. Agendar una cita (cliente)

El cliente reserva un servicio con un barbero en una fecha y hora futuras.

### Frontend
- Pantalla: `templates/agendar-cita.html`
- Ruta: `GET /agendar-cita.html`
- Formulario con:
  - servicio (`idServicio`)
  - barbero (`idBarbero`)
  - fecha/hora (`fechaHora`)
  - notas opcionales
- Envío: `POST /citas/agendar`
- Si todo sale bien, redirige a **Mis citas** con mensaje de éxito.

### Backend
- Controlador: `CitaViewController`
- Servicio: `CitaService.agendar(...)`
- Validaciones de negocio:
  - la fecha/hora debe ser futura
  - el servicio debe existir y estar activo
  - el barbero debe tener rol `BARBERO` y estar activo
  - el horario no puede estar ocupado (salvo citas canceladas)
  - se crea o reutiliza el registro de `Cliente` a partir del usuario logueado
- Estado inicial de la cita: `pendiente`

### Persistencia (base de datos)
| Tabla | Uso |
|-------|-----|
| `citas` | Guarda la cita (cliente, barbero, servicio, fecha, estado, notas) |
| `clientes` | Perfil del cliente vinculado a la cita |
| `servicios` | Servicio elegido (precio, duración) |
| `usuarios` | Barbero seleccionado (`id_barbero`) |

**Flujo resumido:** formulario → `CitaViewController` → `CitaService` → `CitaRepository.save()` → fila en `citas`.

---

## 2. Ver y cancelar mis citas (cliente)

El cliente consulta su historial de citas y puede cancelar las que aún no se han atendido.

### Frontend
- Pantalla: `templates/mis-citas.html`
- Ruta: `GET /mis-citas.html`
- Lista de citas del cliente (servicio, barbero, fecha, estado)
- Botón/formulario de cancelación: `POST /citas/{id}/cancelar`

### Backend
- Controlador: `CitaViewController`
  - listado: `citaService.listarPorCliente(...)`
  - cancelación: `citaService.cancelarPorCliente(...)`
- Reglas al cancelar:
  - solo el dueño de la cita puede cancelarla
  - solo si el estado es `pendiente` o `confirmada`
  - el nuevo estado queda en `cancelada`

### Persistencia (base de datos)
| Tabla | Uso |
|-------|-----|
| `citas` | Lectura del listado y actualización del campo `estado` |
| `clientes` | Identifica qué citas pertenecen al usuario |
| `servicios` / `usuarios` | Datos mostrados en la pantalla (join vía JPA) |

**Flujo resumido:** pantalla lista citas desde BD → usuario cancela → backend valida → `UPDATE citas SET estado = 'cancelada'`.

---

## 3. Gestionar el estado de las citas (barbero)

El barbero ve sus citas y avanza el flujo de atención: confirmar, atender o cancelar.

### Frontend
- Pantallas:
  - `templates/barbero-dashboard.html` (citas del día)
  - `templates/citas-barbero.html` (listado completo del barbero)
- Rutas: `GET /barbero-dashboard.html`, `GET /citas-barbero.html`
- Acciones de estado: `POST /citas/{id}/estado?estado=...`

### Backend
- Controlador: `CitaViewController.cambiarEstadoCita(...)`
- Servicio: `CitaService.cambiarEstadoPorBarbero(...)`
- Transiciones permitidas:
  - `pendiente` → `confirmada`
  - `confirmada` → `atendida`
  - `pendiente` o `confirmada` → `cancelada`
- Solo puede modificar citas asignadas a ese barbero.

### Persistencia (base de datos)
| Tabla | Uso |
|-------|-----|
| `citas` | Consulta por `id_barbero` y actualización de `estado` |
| `clientes` | Nombre/datos del cliente en la vista |
| `servicios` | Servicio asociado a la cita |

**Flujo resumido:** barbero elige acción en la UI → backend valida transición → se persiste el nuevo `estado` en `citas`.

---

## 4. Registrar una venta de productos (cajero / admin)

Se registra la venta de uno o más productos, se descuenta stock y se guarda el detalle en base de datos.

### Frontend
- Pantalla: `templates/ventas-admin.html`
- Ruta: `GET /ventas-admin.html`
- Formulario con:
  - cliente opcional (`idCliente`)
  - método de pago (`efectivo`, `tarjeta`, `transferencia`)
  - productos y cantidades
- Envío: `POST /ventas/registrar`
- Muestra historial y totales del día.

### Backend
- Controlador: `VentaViewController`
- Servicio: `VentaService.registrar(...)`
- Reglas de negocio:
  - método de pago válido
  - al menos un producto con cantidad > 0
  - producto activo
  - stock suficiente
  - descuento automático de stock
  - cálculo de total y subtotales por línea

### Persistencia (base de datos)
| Tabla | Uso |
|-------|-----|
| `ventas` | Cabecera (cajero, cliente, total, método de pago, fecha) |
| `venta_detalle` | Líneas (producto, cantidad, precio unitario, subtotal) |
| `productos` | Validación de precio/stock y descuento de inventario |
| `clientes` | Cliente asociado (opcional) |
| `usuarios` | Usuario/cajero que registra la venta |

**Flujo resumido:** formulario → `VentaService` valida stock → inserta en `ventas` + `venta_detalle` → actualiza `productos.stock`.

---

## Diagrama general de capas (aplica a las 4)

```text
[ Pantalla Thymeleaf / HTML ]
            │  GET (mostrar) / POST (acción)
            ▼
[ Controller MVC ]
            │
            ▼
[ Service (reglas de negocio) ]
            │
            ▼
[ Repository JPA ]
            │
            ▼
[ MySQL: citas | servicios | productos | ventas | venta_detalle | clientes | usuarios ]
```

---

## Resumen rápido para sustentación

| # | Funcionalidad | Frontend | Backend | Tablas clave |
|---|---------------|----------|---------|--------------|
| 1 | Agendar cita | `agendar-cita.html` | `CitaService.agendar` | `citas`, `clientes`, `servicios`, `usuarios` |
| 2 | Ver / cancelar citas | `mis-citas.html` | `cancelarPorCliente` | `citas`, `clientes` |
| 3 | Gestionar citas (barbero) | `citas-barbero.html` | `cambiarEstadoPorBarbero` | `citas` |
| 4 | Registrar venta | `ventas-admin.html` | `VentaService.registrar` | `ventas`, `venta_detalle`, `productos` |

Estas cuatro funcionalidades demuestran el ciclo completo del sistema de barbería desde la experiencia del usuario hasta el guardado real en MySQL, sin depender del módulo de login.
