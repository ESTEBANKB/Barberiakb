# Documentación — Estados de citas y recordatorios (barberia01)

Módulo de **ciclo de vida de citas** para el barbero: confirmar, marcar atendida, cancelar, registrar no asistencia, y avisar cuando una cita pasada sigue sin cerrar.

Fecha de avance: 11 sep 2026.

---

## Resumen

| Aspecto | Detalle |
|---------|---------|
| Problema | Citas viejas seguían en pantalla sin saber si se atendieron; cancelar ≠ “cliente no llegó” |
| Solución (fase 1) | Estado `no_asistio` + filtros Activas/Historial + bloque **Por cerrar** + badge en dashboard |
| Pendiente (fase 2) | Job/cron, email, enum tipado, auditoría, tabla de notificaciones |

---

## Estados de la cita

Valores guardados en `citas.estado` (String, varchar 20):

| Estado | Quién lo pone | Significado |
|--------|---------------|-------------|
| `pendiente` | Sistema al agendar | Cliente pidió la cita; espera confirmación |
| `confirmada` | Barbero | Cita aceptada |
| `atendida` | Barbero | Cliente llegó y se atendió |
| `cancelada` | Cliente o barbero | Anulación explícita |
| `no_asistio` | Barbero (solo si ya pasó la hora) | Cliente no llegó |

**Importante:** `cancelada` y `no_asistio` son distintos a propósito.

---

## Transiciones permitidas (barbero)

Definidas en `CitaService.cambiarEstadoPorBarbero`:

| Desde | Hacia | Condición |
|-------|-------|-----------|
| `pendiente` | `confirmada` | Siempre |
| `pendiente` | `cancelada` | Siempre |
| `pendiente` | `atendida` | Solo si `fechaHora` ya pasó (atajo para “por cerrar”) |
| `pendiente` | `no_asistio` | Solo si `fechaHora` ya pasó |
| `confirmada` | `atendida` | Siempre |
| `confirmada` | `cancelada` | Siempre |
| `confirmada` | `no_asistio` | Solo si `fechaHora` ya pasó |

Cliente: solo puede cancelar si está en `pendiente` o `confirmada`.

Estados finales (`atendida`, `cancelada`, `no_asistio`): sin más cambios de estado en UI.

---

## Qué se implementó (fase 1)

### Backend

| Pieza | Cambio |
|-------|--------|
| `CitaService` | Constantes de estado (incl. `no_asistio`); listas activas / historial / por cerrar; reglas de transición; horario ocupado solo con estados activos |
| `CitaRepository` | Consultas por estados, rango de fechas, conteo “por cerrar” |
| `CitaViewController` | Vista `activas` / `historial`; redirect opcional a dashboard tras cambiar estado |
| `DashboardViewController` | Pasa `citasPorCerrar` y `totalPorCerrar` al panel barbero |

Métodos útiles del servicio:

- `listarActivasPorBarbero` — próximas en `pendiente` / `confirmada`
- `listarPorCerrarPorBarbero` — pasadas aún activas
- `listarHistorialPorBarbero` — `atendida` / `cancelada` / `no_asistio`
- `contarPorCerrarPorBarbero` — badge / aviso
- `listarHoyPorBarbero` — solo activas **restantes** de hoy (desde ahora)

### Frontend (Thymeleaf)

| Pantalla | Cambio |
|----------|--------|
| `barbero-dashboard.html` | Alerta con contador; bloque **Por cerrar** con acciones rápidas; citas del día solo activas futuras de hoy |
| `citas-barbero.html` | Pestañas Activas / Historial; sección Por cerrar; botones Confirmar / Atendida / No asistió / Cancelar |
| `mis-citas.html` | Etiqueta legible “No asistió” si el estado es `no_asistio` |

### Comportamiento del “recordatorio” actual

No hay cron ni email todavía. El aviso es **derivado del estado**:

1. Si existen citas con `fechaHora < ahora` y estado `pendiente` o `confirmada` → se muestra el badge / bloque.
2. Al pasar a `atendida`, `no_asistio` o `cancelada` → dejan de contar y desaparecen del aviso.

No hizo falta migración Flyway: `estado` ya es `VARCHAR(20)` y cabe `no_asistio`.

---

## Archivos tocados

- `src/main/java/com/barberia/service/CitaService.java`
- `src/main/java/com/barberia/repository/CitaRepository.java`
- `src/main/java/com/barberia/controller/CitaViewController.java`
- `src/main/java/com/barberia/controller/DashboardViewController.java`
- `src/main/resources/templates/citas-barbero.html`
- `src/main/resources/templates/barbero-dashboard.html`
- `src/main/resources/templates/mis-citas.html`

---

## Cómo probar (rápido)

1. Iniciar sesión como **barbero**.
2. Tener (o crear) una cita en `pendiente`/`confirmada` con hora **pasada**.
3. Abrir `/barbero-dashboard.html` → debe verse el aviso “X cita(s) sin cerrar”.
4. Marcar **Atendida** o **No asistió** → el aviso baja o desaparece.
5. En `/citas-barbero.html?vista=historial` debe aparecer esa cita.
6. En **Activas** solo deben quedar próximas pendientes/confirmadas.

---

## Qué falta (fase 2 y siguientes)

### Prioridad media

| Ítem | Descripción |
|------|-------------|
| Job / cron | Tarea `@Scheduled` que detecte citas por cerrar y genere avisos (o reenvíe recordatorio) |
| Email | Usar `spring-boot-starter-mail` (ya en el `pom`) para avisar al barbero |
| Silenciar aviso | Campo tipo `recordatorio_visto` si se quiere ocultar el toast sin cerrar la cita (el badge puede seguir) |

### Mejoras de modelo

| Ítem | Descripción |
|------|-------------|
| Enum `CitaEstado` | Tipar estados en Java en lugar de String suelto |
| Auditoría | Quién y cuándo cambió el estado (`actualizado_por`, `fecha_cambio_estado`) |
| `canceladoPor` | Opcional: `CLIENTE` / `BARBERO` sin multiplicar estados |
| Tabla `notificaciones` | Historial de avisos enviados, leídos, timestamps |

### UX / producto (opcional)

| Ítem | Descripción |
|------|-------------|
| Recordatorio al **cliente** | Aviso 24h / 1h antes de la cita (distinto del “por cerrar” del barbero) |
| Métricas | Conteos de no-shows por barbero/periodo |
| API REST | Alinear `CitaController` con las mismas reglas de transición (hoy el CRUD genérico no las aplica) |
| Pruebas | Unit/integration de transiciones y listados por cerrar |

---

## Decisión de diseño (recordatorio)

| Enfoque | Uso |
|---------|-----|
| **Ahora** | Recordatorio = citas abiertas pasadas; se “apaga” al cerrar estado |
| **Después** | Notificaciones push/email + flags `reminder_sent` / tabla dedicada |

No mezclar “cliente no llegó” con “cancelada”: mantiene historial y métricas claros.

---

## Relación con el plan general

Este avance cierra parte del flujo real de citas del barbero descrito en el plan del proyecto. Lo que sigue fuera de este módulo (seguridad completa, ventas, etc.) sigue en `docs/README.md`.
