# Documentación — Chat cliente–barbero

Módulo de mensajería interna de **Barbería El KB**: el cliente y el barbero chatean **solo si existe una cita** entre ambos. Los mensajes se guardan en MySQL y la pantalla se actualiza por **polling** (~cada 4 segundos).

---

## 1. Resumen funcional

| Aspecto | Detalle |
|---------|---------|
| Quién chatea | Usuario con rol `CLIENTE` ↔ usuario con rol `BARBERO` |
| Condición | Debe existir una `cita` que los vincule |
| Modelo | 1 conversación por `id_cita` |
| Tiempo real | No (polling en el navegador) |
| Auth | Sesión HTTP (`usuarioLogueado`) |
| Pantalla | [`chat.html`](../barberia/src/main/resources/static/chat.html) |

### Flujo

```text
Registro CLIENTE → se crea/vincula Cliente (id_usuario)
        ↓
Existe Cita (cliente + barbero + servicio)
        ↓
Cliente o barbero abre chat (Mis citas / Citas / Chat)
        ↓
POST /api/chat/conversaciones { idCita }
        ↓
Envían mensajes → GET mensajes (poll cada 4 s)
```

---

## 2. Archivos principales

| Capa | Archivo |
|------|---------|
| Migración | `barberia/src/main/resources/db/migration/V3__chat.sql` |
| Entidades | `Conversacion.java`, `Mensaje.java`, `Cliente.java` (`usuario`) |
| Repos | `ConversacionRepository`, `MensajeRepository`, `CitaRepository` |
| Servicio | `ChatService.java` |
| API chat | `ChatController.java` → `/api/chat` |
| API citas | `CitaController.java` → `/api/citas/mias`, `/api/citas/barbero` |
| Auth | `AuthController.java` (vincula `Cliente` al registrar) |
| UI | `chat.html`, `mis-citas.html`, `citas-barbero.html`, dashboards |
| Estilos | `css/barber-shop.css` (sección Chat) |
| DTOs | `ConversacionDto`, `MensajeDto`, `AbrirConversacionRequest`, `EnviarMensajeRequest`, `CitaResumenDto` |

---

## 3. Base de datos

Migración **V3__chat.sql**:

- `clientes.id_usuario` (FK a `usuarios`, unique, nullable)
- Tabla `conversaciones` (`id_conversacion`, `id_cita` unique, `fecha_creacion`)
- Tabla `mensajes` (`id_mensaje`, `id_conversacion`, `id_remitente`, `cuerpo` máx. 500, `fecha_envio`, `leido`)

Relación de dominio:

```text
Usuario (CLIENTE) ──1:1──► Cliente ──► Cita ◄── Usuario (BARBERO)
                              │
                              └── Conversacion (1 por cita) ──► Mensajes
```

---

## 4. API REST

Base local típica: `http://localhost:8081`  
Todas las rutas de chat y citas “mías/barbero” **requieren sesión** (cookie tras login).

### Chat — `/api/chat`

| Método | Ruta | Body | Respuesta |
|--------|------|------|-----------|
| `GET` | `/api/chat/conversaciones` | — | Lista de conversaciones del usuario |
| `POST` | `/api/chat/conversaciones` | `{ "idCita": 1 }` | Crea o devuelve la conversación |
| `GET` | `/api/chat/conversaciones/{id}/mensajes` | — | Historial ordenado |
| `POST` | `/api/chat/conversaciones/{id}/mensajes` | `{ "cuerpo": "Hola" }` | Mensaje creado |

**Códigos:**

| Código | Significado |
|--------|-------------|
| 200 / 201 | OK |
| 400 | `idCita` faltante o mensaje vacío / > 500 caracteres |
| 401 | Sin sesión |
| 403 | El usuario no es participante de la cita |
| 404 | Cita o conversación no encontrada |

### Citas (complemento UI)

| Método | Ruta | Quién | Uso |
|--------|------|-------|-----|
| `GET` | `/api/citas/mias` | Cliente logueado | Lista citas del cliente (vía `Cliente.id_usuario`) |
| `GET` | `/api/citas/barbero` | Barbero logueado | Lista citas del barbero |

---

## 5. Pantallas y navegación

| Pantalla | Ruta | Qué hace |
|----------|------|----------|
| Panel cliente | `/cliente-dashboard.html` | Card **Chat** → `chat.html` |
| Panel barbero | `/barbero-dashboard.html` | Card **Chat con clientes** |
| Mis citas | `/mis-citas.html` | Carga `/api/citas/mias` + botón **Chatear** |
| Citas barbero | `/citas-barbero.html` | Carga `/api/citas/barbero` + **Chatear** |
| Chat | `/chat.html` o `/chat.html?citaId=N` | Lista + hilo + envío + polling |

**Cerrar sesión** en paneles cliente/barbero/chat/admin apunta a `/logout` (invalida sesión).

---

## 6. Cómo probar (paso a paso)

### Preparación

1. MySQL con la base configurada en `application.properties`.
2. Arrancar:

```bash
cd barberia
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

3. Abrir `http://localhost:8081`

### Flujo demo

1. **Registrar** un cliente nuevo (crea `Usuario` + `Cliente` vinculados).
2. Tener un **barbero** en BD (seed o creado por admin).
3. Tener al menos un **servicio**.
4. Crear una **cita** (Postman / Thunder Client), con sesión no obligatoria en este endpoint genérico:

```http
POST http://localhost:8081/api/citas
Content-Type: application/json

{
  "cliente": { "idCliente": 1 },
  "barbero": { "idUsuario": 2 },
  "servicio": { "idServicio": 1 },
  "fechaHora": "2026-09-20T15:00:00",
  "estado": "pendiente"
}
```

> Ajusta los IDs según tu BD (`clientes`, `usuarios` barbero, `servicios`).

5. **Login cliente** → Mis citas → **Chatear**.
6. En otra ventana / navegador (o sesión distinta): **Login barbero** → Citas → **Chatear**.
7. Enviar mensajes; deben aparecer al refrescar el poll (~4 s).

### Pruebas rápidas de API (con sesión)

Tras login en el navegador, puedes usar Postman con la cookie `JSESSIONID`, o la pestaña Network del navegador.

```http
GET /api/chat/conversaciones
POST /api/chat/conversaciones
{ "idCita": 1 }

GET /api/chat/conversaciones/1/mensajes
POST /api/chat/conversaciones/1/mensajes
{ "cuerpo": "¿A qué hora llego?" }
```

---

## 7. Reglas de negocio

1. No se puede abrir chat sin `idCita` válido.
2. Solo participan el **barbero de la cita** y el **usuario dueño del cliente** de la cita.
3. Un cliente registrado después de este módulo queda vinculado automáticamente.
4. Clientes viejos sin `id_usuario`: hay que vincularlos (re-registro no sirve si el correo ya existe; actualizar `clientes.id_usuario` en BD o alinear correo/documento y lógica de vínculo).
5. Mensaje vacío o mayor a 500 caracteres → error 400.

---

## 8. Casos de prueba sugeridos

| ID | Caso | Esperado |
|----|------|----------|
| CHAT-01 | Abrir chat con cita propia (cliente) | 201 / conversación creada |
| CHAT-02 | Abrir chat con cita propia (barbero) | Misma conversación |
| CHAT-03 | Abrir chat de cita ajena | 403 |
| CHAT-04 | Sin login | 401 |
| CHAT-05 | Enviar mensaje válido | 201 + aparece en historial |
| CHAT-06 | Enviar mensaje vacío | 400 |
| CHAT-07 | Polling / otra sesión ve el mensaje | Visible en ≤ ~4 s |
| CHAT-08 | Mis citas sin citas | Mensaje vacío en UI |
| CHAT-09 | Logout y volver a chat | Redirige a login / 401 |

---

## 9. Fuera de alcance (actual)

- WebSockets / notificaciones push  
- Chat libre sin cita  
- Spring Security completo  
- Adjuntos / imágenes  
- Indicador “escribiendo…”  

---

## 10. Criterios de aceptación

- **CA-CHAT-01:** Given una cita válida y sesión de cliente o barbero participante, When abre el chat con esa cita, Then se crea o reutiliza una única conversación.
- **CA-CHAT-02:** Given una conversación abierta, When envía un mensaje, Then se persiste y el otro participante puede verlo (poll o recarga).
- **CA-CHAT-03:** Given un usuario que no es participante, When intenta abrir o escribir, Then recibe 403.
- **CA-CHAT-04:** Given registro de un CLIENTE nuevo, When se guarda, Then existe un `Cliente` con `id_usuario` apuntando a ese usuario.

---

## 11. Relación con otros docs

- Pruebas ya existentes del proyecto: [`01-pruebas-existentes.md`](01-pruebas-existentes.md)
- Plan de pruebas completo (UI/API general): [`02-plan-pruebas-completo.md`](02-plan-pruebas-completo.md)
