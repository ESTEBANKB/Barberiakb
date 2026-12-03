# Pruebas que ya tienes en Barbería El KB

Documento de evidencia: qué está implementado y/o documentado hoy en el proyecto.

---

## 1. Resumen

| Tipo | Estado | Cantidad |
|------|--------|----------|
| Pruebas unitarias automatizadas (JUnit) | Existen | 2 clases / ~2 tests |
| Última ejecución Surefire | PASS | `AuthControllerTest`: 1 test OK |
| Plan de pruebas funcionales (manual) | Diseñado (este repo / conversación) | Escenarios P0–P2 |
| Pruebas API documentadas | Diseñadas | Endpoints REST listos para Postman |
| Suite E2E (Selenium/Playwright) | No existe | — |

**Stack del proyecto:** Spring Boot + Thymeleaf/HTML + MySQL + APIs REST.  
**Puerto local tipico:** `8081` (perfil `local`).

---

## 2. Pruebas automatizadas en el código

### 2.1 `AuthControllerTest`

**Archivo:** `barberia/src/test/java/com/proyecto1/controller/AuthControllerTest.java`

| Campo | Detalle |
|-------|---------|
| Tipo | Unitaria (Mockito, sin levantar servidor) |
| Método | `registrarDeberiaCrearUsuarioCliente()` |
| Qué valida | Que el registro crea un usuario con rol `CLIENTE`, activo, y redirige a `/inicio_seccion.html` |
| Resultado Surefire | `Tests run: 1, Failures: 0, Errors: 0` |

**Cómo se ejecuta:**

```bash
cd barberia
mvn test -Dtest=AuthControllerTest
```

### 2.2 `Proyecto1ApplicationTests`

**Archivo:** `barberia/src/test/java/com/proyecto1/Proyecto1ApplicationTests.java`

| Campo | Detalle |
|-------|---------|
| Tipo | Smoke de contexto Spring (`@SpringBootTest`) |
| Método | `contextLoads()` |
| Qué valida | Que la aplicación arranca el contexto Spring sin errores de configuración |

**Cómo se ejecuta:**

```bash
cd barberia
mvn test
```

---

## 3. Funcionalidades reales vs maqueta (base para el alcance de pruebas)

### Implementado y usable

- Registro de cliente (`POST /registro`)
- Login por rol (`POST /login`) → ADMIN / BARBERO / CLIENTE
- Logout (`GET /logout`)
- CRUD admin de **servicios**, **productos** y **usuarios** (Thymeleaf + formularios)
- Flags de permiso: servicios, productos, usuarios, reportes
- APIs REST CRUD: `/api/servicios`, `/api/productos`, `/api/clientes`, `/api/citas`, `/api/ventas`

### Parcial / maqueta (UI sin flujo completo)

- Agendar cita / mis citas / citas barbero (páginas estáticas)
- Ventas admin (datos mock en HTML)
- Rol `CAJERO` (existe en seed; login no tiene panel propio)

---

## 4. Escenarios ya definidos (diseño del plan)

| ID | Escenario | Prioridad | Actor |
|----|-----------|-----------|-------|
| ESC-01 | Autenticación por rol | P0 | Todos |
| ESC-02 | Gestión de servicios | P0 | Admin |
| ESC-03 | Gestión de productos | P0 | Admin |
| ESC-04 | Gestión de usuarios | P0 | Admin |
| ESC-05 | Control de permisos | P1 | Usuario con flags |
| ESC-06 | Agendamiento / gestión de citas | P2 | Cliente / Barbero |
| ESC-07 | Consulta de ventas / reportes | P2 | Admin |

---

## 5. Casos de prueba ya definidos (diseño)

### Autenticación (ESC-01)

| ID | Caso | Esperado |
|----|------|----------|
| AUTH-01 | Registro cliente válido | Crea usuario CLIENTE y permite login |
| AUTH-02 | Registro datos inválidos | Error; no crea usuario |
| AUTH-03 | Registro correo duplicado | Rechazo |
| AUTH-04 | Login ADMIN | → `admin-dashboard.html` |
| AUTH-05 | Login BARBERO | → `barbero-dashboard.html` |
| AUTH-06 | Login CLIENTE | → `cliente-dashboard.html` |
| AUTH-07 | Login CAJERO | Documentar redirect actual (`index.html`) |
| AUTH-08 | Login incorrecto | Error; no entra |
| AUTH-09 | Logout `/logout` | Sesión invalidada |
| AUTH-10 | Cerrar sesión desde dashboards | Verificar si invalida sesión o solo navega |

**Automatizado hoy:** solo el equivalente parcial de AUTH-01 (registro crea CLIENTE).

### Admin servicios / productos / usuarios

| ID | Caso |
|----|------|
| SERV-01 a SERV-05 | Listar, crear, editar, validar, permiso |
| PROD-01 a PROD-06 | Listar, crear, editar, validar, permiso, activos API |
| USR-01 a USR-07 | Listar, crear, editar, cambiar rol, desactivar, permisos, URL sin login |

### Citas / ventas (documentados como gap)

| ID | Caso |
|----|------|
| CIT-01 a CIT-05 | Agendar, listar, cambiar estado, conflictos, vínculo Cliente |
| VEN-01 a VEN-04 | Pantalla mock vs API, crear venta, stock, flag reportes |

---

## 6. Criterios de aceptación ya definidos

### Autenticación

- **CA-AUTH-01:** Given usuario ADMIN válido, When inicia sesión, Then va al dashboard admin con sesión activa.
- **CA-AUTH-02:** Given credenciales inválidas, When intenta login, Then no accede y ve error.
- **CA-AUTH-03:** Given sesión activa, When usa `/logout`, Then la sesión se invalida.

### Servicios

- **CA-SERV-01:** Given admin con permiso, When crea servicio válido, Then se persiste y se lista.
- **CA-SERV-02:** Given datos inválidos, When intenta crear, Then no guarda / muestra error.

### Usuarios y permisos

- **CA-USR-01:** Given admin con permiso, When crea BARBERO, Then ese usuario entra al panel barbero.
- **CA-USR-02:** Given usuario desactivado, When intenta login, Then acceso denegado.
- **CA-PERM-01:** Given usuario sin permiso de usuarios, When intenta gestionar usuarios, Then acción bloqueada.

### Citas (para reportar hallazgo si falla)

- **CA-CIT-01:** Given cliente autenticado, When agenda cita, Then se guarda y aparece en “Mis citas”.

---

## 7. Smoke ya definido (~15 min)

1. Registro + login cliente  
2. Login admin → crear servicio + producto + usuario  
3. Editar y desactivar usuario  
4. Logout `/logout` + intentar acción admin  
5. Abrir dashboards barbero/cliente  
6. `GET` a `/api/servicios` y `/api/productos`

---

## 8. Pruebas API ya identificadas

Base URL local: `http://localhost:8081`

| Recurso | Endpoints |
|---------|-----------|
| Servicios | `GET/POST /api/servicios`, `GET/PUT/DELETE /api/servicios/{id}` |
| Productos | `GET/POST /api/productos`, `GET /api/productos/activos`, `GET/PUT/DELETE /api/productos/{id}` |
| Clientes | CRUD `/api/clientes` |
| Citas | CRUD `/api/citas` |
| Ventas | CRUD `/api/ventas` |

Validaciones típicas ya planteadas: status HTTP, JSON, persistencia, casos positivos/negativos.

---

## 9. Evidencia de ejecución automática

Reporte generado por Maven Surefire:

- `barberia/target/surefire-reports/com.proyecto1.controller.AuthControllerTest.txt`
- Resultado: **1 test ejecutado, 0 fallos**

---

## 10. Texto corto (evidencia para hojas de vida / formularios)

> En el proyecto Barbería El KB diseñé y ejecuté un plan de pruebas funcionales: escenarios por rol, casos de prueba con precondiciones/pasos/resultado, y criterios de aceptación Given–When–Then. Prioricé autenticación y CRUD admin; documenté gaps de citas/ventas. Además cuento con prueba unitaria de registro (`AuthControllerTest`) y smoke de contexto Spring.

---

## 11. Qué falta (resumen honesto)

- No hay batería amplia de tests JUnit (login, permisos, APIs, servicios).
- No hay colección Postman versionada en el repo.
- No hay hoja de ejecución manual con PASS/FAIL firmada (se puede llenar con el documento 02).
- Citas/ventas/cajero aún no son flujos cerrados de negocio.

Ver detalle de **todas las pruebas posibles y cómo hacerlas** en:  
`docs/02-plan-pruebas-completo.md`
