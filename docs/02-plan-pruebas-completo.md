# Plan de pruebas completo — Barbería El KB

Guía práctica: **qué probar** y **cómo hacerlo** (manual, API y automatizado).

---

## Antes de empezar

### Ambiente

1. MySQL con base `barberia_el_kb` (o la configurada en `application.properties`).
2. Arrancar la app:

```bash
cd barberia
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

3. Abrir: `http://localhost:8081`
4. Herramientas: navegador + **Postman** (o Insomnia) + opcionalmente Excel/Notion para registrar PASS/FAIL.

### Datos de prueba sugeridos

| Usuario | Rol | Uso |
|---------|-----|-----|
| admin@... | ADMIN | CRUD completo |
| barbero@... | BARBERO | Panel barbero |
| cliente@... | CLIENTE | Panel cliente / citas |
| limitado@... | CLIENTE u otro | Solo 1 permiso admin |
| cajero@... | CAJERO | Documentar redirect |

Catálogo: 2 servicios, 2 productos (uno inactivo).

### Plantilla de registro de resultado

| ID | Fecha | Tester | Resultado | Evidencia | Notas |
|----|-------|--------|-----------|-----------|-------|
| AUTH-04 | | | PASS/FAIL/BLOCKED | captura | |

---

# A. Pruebas funcionales manuales (UI)

## ESC-01 — Autenticación

### AUTH-01 — Registro válido

**Cómo:**
1. Ir a `http://localhost:8081/registro.html`
2. Llenar nombres, apellidos, correo nuevo, documento, teléfono, password y confirmación iguales.
3. Enviar formulario.

**Esperado:** mensaje de éxito / redirect a login; luego puedes iniciar sesión como CLIENTE.

**CA:** CA-AUTH registro OK → usuario CLIENTE activo.

---

### AUTH-02 — Contraseñas no coinciden

**Cómo:** mismo formulario, password ≠ confirmPassword.

**Esperado:** vuelve a registro con error `Las contraseñas no coinciden`. No se crea usuario.

---

### AUTH-03 — Correo duplicado

**Cómo:** registrar dos veces el mismo correo.

**Esperado:** error `El correo ya está registrado`.

---

### AUTH-04 / 05 / 06 — Login por rol

**Cómo:**
1. Ir a `/inicio_seccion.html`
2. Ingresar correo y password del usuario.
3. Enviar.

**Esperado:**
- ADMIN → `/admin-dashboard.html`
- BARBERO → `/barbero-dashboard.html`
- CLIENTE → `/cliente-dashboard.html`

---

### AUTH-07 — Login CAJERO

**Cómo:** login con usuario rol CAJERO.

**Esperado actual a documentar:** redirect a `/index.html` (no hay panel cajero). Marcar como hallazgo si el negocio exige panel propio.

---

### AUTH-08 — Login incorrecto

**Cómo:** password mal o correo inexistente.

**Esperado:** error `Correo o contraseña incorrectos`; no entra a paneles.

---

### AUTH-09 — Logout real

**Cómo:**
1. Login como admin.
2. En la barra de dirección ir a `http://localhost:8081/logout`
3. Intentar abrir de nuevo una acción admin (editar servicio) o volver atrás.

**Esperado:** sesión invalidada; redirige a login. Sin sesión no debería operar como admin (según controles del backend).

---

### AUTH-10 — Cerrar sesión desde dashboards

**Cómo:** en `admin-dashboard.html` / `cliente-dashboard.html` / `barbero-dashboard.html` hacer clic en “Cerrar sesión” (si apunta a `index.html`).

**Esperado ideal:** invalidar sesión.  
**Si solo abre index sin `/logout`:** FAIL / hallazgo de usabilidad-seguridad.

---

## ESC-02 — Servicios (Admin)

### SERV-01 — Listar

**Cómo:** login ADMIN → menú servicios → `/servicios-admin.html`

**Esperado:** lista con datos de BD (no HTML vacío/estático).

---

### SERV-02 — Crear

**Cómo:** formulario crear → nombre, precio, duración (y campos que pida la vista) → guardar → recargar.

**Esperado:** aparece en la lista con los mismos datos.

---

### SERV-03 — Editar

**Cómo:** editar un servicio existente → cambiar precio/nombre → guardar → recargar.

**Esperado:** cambios persistidos.

---

### SERV-04 — Datos inválidos

**Cómo:** intentar crear con nombre vacío o precio negativo/vacío (según permita el form).

**Esperado:** no guarda o muestra error. Si guarda basura → FAIL + defect.

---

### SERV-05 — Sin permiso

**Cómo:**
1. Crear usuario con `puedeGestionarServicios = false` (y no ADMIN).
2. Login con ese usuario.
3. Intentar `POST` crear/editar servicio (por UI o URL de acción).

**Esperado:** acción bloqueada (según `AdminManagementController`). Documentar si **crear** no valida permiso (posible hallazgo en `AdminCrudController`).

---

## ESC-03 — Productos (Admin)

Misma forma que servicios:

| ID | Cómo | Esperado |
|----|------|----------|
| PROD-01 | Abrir `/productos-admin.html` | Lista real |
| PROD-02 | Crear producto | Persiste |
| PROD-03 | Editar | Persiste |
| PROD-04 | Precio/stock inválido | Rechazo o error |
| PROD-05 | Sin `puedeGestionarProductos` | Bloqueo |
| PROD-06 | Ver producto inactivo en lista vs API activos | Coherencia |

---

## ESC-04 — Usuarios (Admin)

### USR-01 — Listar

**Cómo:** `/usuarios-admin.html` logueado como admin.

**Esperado:** usuarios de BD.

### USR-02 — Crear usuario con rol

**Cómo:** crear barbero o cliente desde admin → login con ese usuario.

**Esperado:** redirect al panel del rol asignado.

### USR-03 — Editar flags de permiso

**Cómo:** marcar/desmarcar `puedeGestionarServicios` etc. → guardar → login de ese usuario → verificar menús/acciones.

**Esperado:** permisos efectivos según flags (ADMIN fuerza todos en true al login).

### USR-04 — Cambiar rol

**Cómo:** editar usuario CLIENTE → pasar a BARBERO → login.

**Esperado:** entra como barbero. Si se corrompe el catálogo de roles → FAIL crítico.

### USR-05 — Desactivar

**Cómo:** `desactivar` usuario → intentar login.

**Esperado:** no inicia sesión (usuario inactivo).

### USR-06 — Sin permiso gestionar usuarios

**Cómo:** usuario sin flag → intentar crear/editar/desactivar.

**Esperado:** bloqueo.

### USR-07 — URL admin sin login

**Cómo:** cerrar sesión (o ventana privada) → abrir directo:
- `http://localhost:8081/usuarios-admin.html`
- `http://localhost:8081/servicios-admin.html`
- `http://localhost:8081/productos-admin.html`

**Esperado ideal:** redirect a login.  
**Si carga la página:** hallazgo de seguridad (documentar).

---

## ESC-05 — Matriz de permisos (rápida)

| Usuario | Servicios | Productos | Usuarios | Reportes |
|---------|-----------|-----------|----------|----------|
| ADMIN | Sí | Sí | Sí | Sí |
| Solo servicios | Sí | No | No | No |
| Solo productos | No | Sí | No | No |
| BARBERO típico | No | No | No | No |
| CLIENTE | No | No | No | No |

**Cómo:** un login por fila + intentar cada módulo. Anotar PASS/FAIL por celda.

---

## ESC-06 — Citas (P2 — validar estado real)

| ID | Cómo | Qué anotar |
|----|------|------------|
| CIT-01 | Cliente → `agendar-cita.html` → llenar y enviar | ¿Se crea fila en BD / `GET /api/citas`? |
| CIT-02 | `mis-citas.html` | ¿Lista citas del usuario o es mock? |
| CIT-03 | `citas-barbero.html` → confirmar/cancelar | ¿Cambia estado vía API? |
| CIT-04 | Dos citas misma hora mismo barbero | ¿Hay validación de conflicto? |
| CIT-05 | Tras registro, ¿existe `Cliente` ligado? | FK citas vs usuario login |

Si la UI no llama al backend → marcar **FAIL / N/A mock** y evidencia (Network vacío).

---

## ESC-07 — Ventas (P2)

| ID | Cómo | Qué anotar |
|----|------|------------|
| VEN-01 | Abrir `ventas-admin.html` | ¿Números hardcodeados o de API? |
| VEN-02 | Crear venta por Postman (sección B) | Persiste cabecera/detalle |
| VEN-03 | Vender producto y revisar stock | ¿Descuenta? |
| VEN-04 | Usuario sin `puedeVerReportes` | ¿Puede ver la pantalla? |

---

## Sitio público (P3)

| ID | Cómo | Esperado |
|----|------|----------|
| PUB-01 | Abrir `/` o `index.html` | Landing carga |
| PUB-02 | `cortes.html` | Contenido visible |
| PUB-03 | Links login/registro | Navegan bien |
| PUB-04 | Probar en móvil (DevTools) | Formularios usables |

---

# B. Pruebas de API (Postman)

## Configuración

1. Crear colección **BarberiaElKB**.
2. Variable `baseUrl` = `http://localhost:8081`
3. Header en POST/PUT: `Content-Type: application/json`

## Checklist por recurso

Para **cada** recurso (`servicios`, `productos`, `clientes`, `citas`, `ventas`) ejecuta:

| # | Método | URL | Validar |
|---|--------|-----|---------|
| 1 | GET | `{{baseUrl}}/api/{recurso}` | 200 + array JSON |
| 2 | POST | `{{baseUrl}}/api/{recurso}` | 201 + body con id |
| 3 | GET | `{{baseUrl}}/api/{recurso}/{id}` | 200 + mismo registro |
| 4 | PUT | `{{baseUrl}}/api/{recurso}/{id}` | 200 + campos actualizados |
| 5 | GET | id inexistente (ej. 999999) | 404 |
| 6 | DELETE | `{{baseUrl}}/api/{recurso}/{id}` | 204 |
| 7 | GET | tras delete | 404 |

### Extra productos

- `GET {{baseUrl}}/api/productos/activos` → solo activos.

### Ejemplos de body (ajusta nombres de campos según entidad)

**POST producto (ejemplo):**

```json
{
  "nombre": "Cera mate",
  "precio": 35000,
  "stock": 10,
  "activo": true
}
```

**POST servicio (ejemplo):**

```json
{
  "nombre": "Corte clásico",
  "precio": 25000,
  "duracionMinutos": 30,
  "activo": true
}
```

> Si el JSON falla por nombres de campos, abre la entidad Java (`Producto.java`, `Servicio.java`, etc.) y copia los nombres exactos de atributos.

### Validaciones a marcar en cada request

1. **Status code** correcto  
2. **Body** con estructura esperada  
3. **Persistencia** (GET después de POST/PUT)  
4. **Negativos:** body vacío, id inexistente  
5. **Seguridad (hallazgo):** las APIs hoy no exigen login → anotar riesgo

---

# C. Pruebas automatizadas (JUnit)

## Qué ya puedes correr

```bash
cd barberia
mvn test
```

- `AuthControllerTest` → registro crea CLIENTE  
- `Proyecto1ApplicationTests` → contexto carga  

## Qué te conviene agregar después (ideas)

| Test | Qué haría |
|------|-----------|
| Login ADMIN/BARBERO/CLIENTE | Verifica redirect por rol |
| Login password incorrecta | Redirect con error |
| Registro correo duplicado | No guarda |
| Registro passwords distintas | Error |
| ServicioService / ProductoService | Guardar y listar (mock repo) |
| Controllers API | MockMvc: GET/POST status |

Ejemplo de comando para un test:

```bash
mvn test -Dtest=AuthControllerTest
```

---

# D. Orden recomendado de ejecución (1 día)

### Mañana (P0) — ~2–3 h

1. AUTH-01 a AUTH-10  
2. SERV-01 a SERV-05  
3. PROD-01 a PROD-05  
4. USR-01 a USR-07  
5. Smoke de la sección siguiente  

### Tarde (P1–P2 + API) — ~2–3 h

1. Matriz de permisos ESC-05  
2. Colección Postman (servicios + productos mínimo; luego citas/ventas)  
3. CIT y VEN como documentación de gaps  
4. Llenar hoja de resultados y lista de defectos  

---

# E. Smoke de 15 minutos (regresión)

1. Registro + login cliente  
2. Login admin → crear 1 servicio + 1 producto + 1 usuario  
3. Desactivar ese usuario → login debe fallar  
4. `GET /logout`  
5. `GET /api/servicios` y `GET /api/productos` en Postman → 200  

Si algo de esto falla → **bloquear** entrega / priorizar fix.

---

# F. Hoja de defectos (plantilla)

| ID | Severidad | Módulo | Descripción | Pasos | Esperado | Obtenido | Estado |
|----|-----------|--------|-------------|-------|----------|----------|--------|
| DEF-01 | Alta | Auth | Logout dashboard no invalida sesión | ... | Invalida | Solo index | Abierto |

Severidad sugerida: **Crítica / Alta / Media / Baja**.

---

# G. Criterio de cierre del plan

El plan se considera **ejecutado** cuando tengas:

1. Esta guía seguida (al menos P0 completo)  
2. Hoja de resultados con PASS/FAIL  
3. Lista de defectos  
4. % de casos P0 OK (meta sugerida ≥ 80% o justificación)  
5. Evidencias (capturas / export Postman)

**Frase de cierre ejemplo:**

> Se ejecutaron X casos P0: Y PASS, Z FAIL. Principales hallazgos: … Riesgo residual: citas/ventas en mock; APIs sin autenticación.

---

# H. Relación con el otro documento

- **Lo que ya tienes:** `docs/01-pruebas-existentes.md`  
- **Lo que puedes hacer y cómo:** este archivo (`docs/02-plan-pruebas-completo.md`)
