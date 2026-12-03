# Barbería El KB — Módulos de las 4 funcionalidades

Documento para explicar **cómo está armada cada funcionalidad**: qué piezas tiene, **para qué sirven** y **qué hacen** para que el sistema funcione.

| Capa | Tecnología |
|------|------------|
| Frontend | HTML + Thymeleaf + Bootstrap |
| Backend | Java / Spring Boot (controllers + services) |
| Persistencia | MySQL + Spring Data JPA + Flyway |

---

## Las 4 funcionalidades

1. **Chat** (cliente ↔ barbero)
2. **Ver / cancelar citas (barbero)**
3. **Gestionar citas (cliente)**
4. **Registrar venta**

Todas siguen el mismo flujo de capas:

```text
Pantalla HTML (Thymeleaf)
        ↓  GET / POST
Controller (recibe la petición)
        ↓
Service (reglas de negocio)
        ↓
Repository (acceso a datos)
        ↓
MySQL (tablas)
```

---

## 1) Chat

### Para qué sirve
Permite que el **cliente** y el **barbero** se escriban mensajes sobre una **cita ya agendada**. No es un chat libre: siempre está ligado a una cita.

### Qué contiene y para qué funciona cada pieza

| Pieza | Archivo / clase | ¿Para qué sirve? | ¿Qué hace? |
|-------|-----------------|------------------|------------|
| Pantalla | `templates/chat.html` | Mostrar conversaciones y mensajes | Lista chats, abre uno y permite enviar texto |
| Controller vista | `ChatViewController` | Abrir la página del chat | Atiende `GET /chat.html` y carga la vista |
| Controller API | `ChatController` | Exponer endpoints JSON del chat | Listar conversaciones, abrir chat, listar/enviar mensajes (`/api/chat/...`) |
| Service | `ChatService` | Lógica del chat | Valida que exista cita, crea conversación, guarda mensajes, controla quién puede hablar |
| Entidad | `Conversacion` | Representar un chat de una cita | Relación 1:1 con `citas` |
| Entidad | `Mensaje` | Representar cada mensaje | Guarda cuerpo, remitente, fecha y si fue leído |
| Repository | `ConversacionRepository` | Leer/guardar conversaciones | Consultas JPA a la tabla `conversaciones` |
| Repository | `MensajeRepository` | Leer/guardar mensajes | Consultas JPA a la tabla `mensajes` |
| DTOs | `ConversacionDto`, `MensajeDto`, `AbrirConversacionRequest`, `EnviarMensajeRequest` | Transportar datos limpios a la UI/API | Evitan exponer entidades completas; dan formato de respuesta/request |
| BD | tablas `conversaciones`, `mensajes` | Persistencia real del chat | Guardan historial aunque se cierre el navegador |
| Migraciones | `V3__chat.sql`, `V4__chat_menu.sql` | Crear tablas y menú del chat | Preparan la BD y el acceso por rol |

### Rutas importantes
- `GET /chat.html` → pantalla
- `GET /api/chat/conversaciones` → lista de chats
- `POST /api/chat/conversaciones` → abrir chat de una cita
- `GET /api/chat/conversaciones/{id}/mensajes` → mensajes
- `POST /api/chat/conversaciones/{id}/mensajes` → enviar mensaje

### Flujo resumido
Cliente/barbero abre chat → API → `ChatService` valida cita y permisos → guarda en `conversaciones` / `mensajes` → la pantalla se actualiza (polling).

---

## 2) Ver / cancelar citas (barbero)

### Para qué sirve
El **barbero** ve sus citas (por día), confirma, marca atendida, cancela o registra que el cliente no asistió.

### Qué contiene y para qué funciona cada pieza

| Pieza | Archivo / clase | ¿Para qué sirve? | ¿Qué hace? |
|-------|-----------------|------------------|------------|
| Pantalla principal | `templates/citas-barbero.html` | Gestionar todas las citas del barbero | Muestra activas/historial, filtros por día, botones de estado |
| Panel | `templates/barbero-dashboard.html` | Resumen rápido del día | Muestra citas de hoy, próximas y “por cerrar” |
| Controller | `CitaViewController` | Conectar pantallas con el servicio | Atiende listados y `POST /citas/{id}/estado` |
| Service | `CitaService` | Reglas del ciclo de vida de la cita | Lista activas, historial, por cerrar; valida transiciones de estado |
| Método clave | `cambiarEstadoPorBarbero(...)` | Cambiar estado con seguridad | Solo el barbero dueño; solo transiciones permitidas |
| Método clave | `listarActivasPorBarbero(...)` | Ver pendientes/confirmadas | Trae citas activas del barbero |
| Método clave | `construirAgendaPorDia(...)` | Organizar por día | Agrupa martes, miércoles, etc. |
| DTO | `DiaCitas` | Bloque “un día + sus citas” | Facilita la vista agrupada |
| Entidad | `Cita` | Modelo de la cita | Cliente, barbero, servicio, fecha/hora, estado, notas |
| Repository | `CitaRepository` | Consultas a BD | Filtra por barbero, fecha, estado |
| BD | tabla `citas` | Guardar el estado actual | Actualiza el campo `estado` |

### Estados que maneja el barbero
| Desde | Hacia | Significado |
|-------|-------|-------------|
| `pendiente` | `confirmada` | Acepta la cita |
| `pendiente` / `confirmada` | `cancelada` | Anula la cita |
| `confirmada` (o pendiente ya pasada) | `atendida` | Cliente llegó y se atendió |
| activa ya pasada | `no_asistio` | Cliente no llegó |

### Rutas importantes
- `GET /barbero-dashboard.html`
- `GET /citas-barbero.html?vista=activas|historial&fecha=YYYY-MM-DD`
- `POST /citas/{id}/estado` (con `estado=confirmada|atendida|cancelada|no_asistio`)

### Flujo resumido
Barbero abre sus citas → ve bloques por día → pulsa Confirmar / Atendida / Cancelar / No asistió → `CitaService` valida → se actualiza `citas.estado`.

---

## 3) Gestionar citas (cliente)

### Para qué sirve
El **cliente** agenda, ve sus reservas, cancela, reprograma la hora y consulta horarios ocupados del barbero.

### Qué contiene y para qué funciona cada pieza

| Pieza | Archivo / clase | ¿Para qué sirve? | ¿Qué hace? |
|-------|-----------------|------------------|------------|
| Pantalla agendar | `templates/agendar-cita.html` | Pedir una cita nueva | Formulario servicio + barbero + fecha + slots libres/ocupados |
| Pantalla mis citas | `templates/mis-citas.html` | Ver historial y acciones | Lista citas; botones cancelar, cambiar hora, chat |
| Pantalla reprogramar | `templates/reprogramar-cita.html` | Cambiar la hora | Muestra horarios libres y guarda la nueva fecha |
| Controller | `CitaViewController` | Orquestar todas las acciones del cliente | Agendar, listar, cancelar, reprogramar, horarios ocupados |
| Service | `CitaService` | Reglas de negocio de citas | Valida fecha futura, barbero activo, horario libre, dueño de la cita |
| Método | `agendar(...)` | Crear cita | Estado inicial `pendiente` |
| Método | `cancelarPorCliente(...)` | Cancelar | Solo dueño; solo `pendiente`/`confirmada` → `cancelada` |
| Método | `reprogramarPorCliente(...)` | Cambiar hora | Valida conflicto; si estaba confirmada vuelve a `pendiente` |
| Método | `listarHorariosOcupados(...)` | Mostrar disponibilidad | Devuelve horas ocupadas de un barbero en un día |
| Services apoyo | `ClienteService`, `ServicioService`, `UsuarioService` | Datos necesarios para agendar | Crear/obtener cliente, listar servicios y barberos activos |
| Entidades | `Cita`, `Cliente`, `Servicio`, `Usuario` | Modelos del dominio | Representan filas de BD en Java |
| Repository | `CitaRepository` (+ otros) | Persistencia | Guarda y consulta citas |
| BD | `citas`, `clientes`, `servicios`, `usuarios` | Almacenamiento | Relacionan cliente–barbero–servicio–horario |

### Rutas importantes
- `GET /agendar-cita.html` / `POST /citas/agendar`
- `GET /mis-citas.html`
- `POST /citas/{id}/cancelar`
- `GET/POST /citas/{id}/reprogramar`
- `GET /citas/horarios-ocupados?idBarbero=&fecha=`

### Flujo resumido
Cliente elige servicio/barbero/hora libre → se guarda cita `pendiente` → en Mis citas puede cancelar o cambiar hora → el barbero la ve en su panel.

---

## 4) Registrar venta

### Para qué sirve
El **cajero/admin** registra la venta de productos, descuenta stock y guarda el detalle del cobro.

### Qué contiene y para qué funciona cada pieza

| Pieza | Archivo / clase | ¿Para qué sirve? | ¿Qué hace? |
|-------|-----------------|------------------|------------|
| Pantalla | `templates/ventas-admin.html` | Registrar e historial de ventas | Formulario de productos, cantidades, método de pago; muestra totales del día |
| Controller vista | `VentaViewController` | Manejar la pantalla de ventas | `GET /ventas-admin.html`, `POST /ventas/registrar` |
| Controller API | `VentaController` | CRUD/API de ventas | Endpoints `/api/ventas` |
| Service | `VentaService` | Reglas de la venta | Valida pago, stock, calcula totales, descuenta inventario |
| Método | `registrar(...)` | Crear venta completa | Inserta cabecera + líneas y actualiza stock |
| Entidad | `Venta` | Cabecera de la venta | Usuario, cliente (opcional), total, método de pago, fecha |
| Entidad | `VentaDetalle` | Línea de producto vendido | Producto, cantidad, precio unitario, subtotal |
| Entidad | `Producto` | Producto del inventario | Nombre, precio, stock, activo |
| Repository | `VentaRepository`, `VentaDetalleRepository` | Persistencia de venta | Guardan cabecera y detalle |
| BD | `ventas`, `venta_detalle`, `productos`, `clientes`, `usuarios` | Tablas del módulo | Relacionan cobro, productos y quién vendió |

### Reglas importantes
- Método de pago: `efectivo`, `tarjeta` o `transferencia`
- Al menos un producto con cantidad > 0
- Producto activo y con stock suficiente
- Al vender, se descuenta automáticamente el stock

### Rutas importantes
- `GET /ventas-admin.html`
- `POST /ventas/registrar`
- `GET/POST /api/ventas` (API)

### Flujo resumido
Cajero elige productos y pago → `VentaService` valida stock → guarda en `ventas` + `venta_detalle` → baja `productos.stock`.

---

## Resumen rápido para sustentación

| # | Funcionalidad | Pantallas | Controller principal | Service | Tablas clave |
|---|---------------|-----------|----------------------|---------|--------------|
| 1 | Chat | `chat.html` | `ChatController` + `ChatViewController` | `ChatService` | `conversaciones`, `mensajes` |
| 2 | Ver / cancelar (barbero) | `citas-barbero.html`, `barbero-dashboard.html` | `CitaViewController` | `CitaService` | `citas` |
| 3 | Gestionar citas (cliente) | `agendar-cita.html`, `mis-citas.html`, `reprogramar-cita.html` | `CitaViewController` | `CitaService` | `citas`, `clientes`, `servicios`, `usuarios` |
| 4 | Registrar venta | `ventas-admin.html` | `VentaViewController` | `VentaService` | `ventas`, `venta_detalle`, `productos` |

---

## Frase corta para explicar en oral

> “Cada funcionalidad tiene una pantalla, un controller que recibe la petición, un service con las reglas de negocio, repositories que hablan con MySQL y tablas donde queda guardada la información.”

---

## Documentos relacionados

- `docs/DOCUMENTO_4_FUNCIONALIDADES.md`
- `docs/DOCUMENTACION_CHAT.md` / `docs/03-documentacion-chat.md`
- `docs/DOCUMENTACION_ESTADOS_CITAS.md`
- `docs/README_TABLAS_BD.md`
