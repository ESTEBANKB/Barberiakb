# Documentación — Chat cliente–barbero (barberia01)

Módulo migrado a **barberia01** (`com.barberia` + Thymeleaf).

El cliente y el barbero chatean **solo si existe una cita** entre ambos. Mensajes en MySQL + polling cada ~4 s.

---

## Resumen

| Aspecto | Detalle |
|---------|---------|
| Proyecto | `barberia01` |
| Paquete | `com.barberia` |
| Condición | 1 conversación por `id_cita` |
| UI | Thymeleaf `templates/chat.html` + JS fetch |
| Auth | Sesión + `AuthInterceptor` (whitelist `/chat.html` y `/api/chat`) |
| Menú | Dinámico: `menus` / `menu_rol` (Flyway V4) |

---

## Migraciones

| Archivo | Contenido |
|---------|-----------|
| `V3__chat.sql` | `clientes.id_usuario` + tablas `conversaciones` / `mensajes` |
| `V4__chat_menu.sql` | Menú **Chat** para roles CLIENTE y BARBERO |

> Si la misma BD ya recibió el V3 de BarberiaElKB, el checksum debe coincidir (mismo SQL). V4 solo agrega el menú.

---

## Archivos clave

- Entidades: `Conversacion`, `Mensaje`, `Cliente` (con `usuario`)
- `ChatService`, `ChatController` (`/api/chat`)
- `ChatViewController` → `GET /chat.html`
- `AuthInterceptor` — acceso CLIENTE/BARBERO a chat
- `ClienteService.obtenerOCrearDesdeUsuario` — vincula `id_usuario`
- Templates: `chat.html`, dashboards, `mis-citas.html`, `citas-barbero.html`

---

## API

| Método | Ruta | Uso |
|--------|------|-----|
| GET | `/api/chat/conversaciones` | Lista del usuario en sesión |
| POST | `/api/chat/conversaciones` | `{ "idCita": N }` abre/crea |
| GET | `/api/chat/conversaciones/{id}/mensajes` | Historial |
| POST | `/api/chat/conversaciones/{id}/mensajes` | `{ "cuerpo": "..." }` |

Códigos: `401` sin sesión, `403` no participante, `404` no encontrado, `400` mensaje inválido.

---

## Cómo probar

1. Arrancar `barberia01` (perfil local, puerto 8081).
2. Login como **cliente** → Agendar cita con un barbero.
3. En **Mis citas** → **Chatear con el barbero**.
4. Login como **barbero** → **Citas** → **Chatear**.
5. Enviar mensajes; se refrescan solos (~4 s).

También desde el menú **Chat** o la card del dashboard.

---

## Criterios de aceptación

- **CA-CHAT-01:** Con cita válida, cliente o barbero participante abre chat → una sola conversación por cita.
- **CA-CHAT-02:** Mensaje enviado se persiste y el otro lo ve (poll/recarga).
- **CA-CHAT-03:** Usuario no participante → 403.
- **CA-CHAT-04:** Cliente logueado queda vinculado (`clientes.id_usuario`) vía `obtenerOCrearDesdeUsuario`.
