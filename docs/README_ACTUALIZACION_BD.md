# Barbería El KB — Actualización y mejoras de la base de datos

Documento de mejora arquitectónica del modelo de datos: unificar usuarios, recuperar contraseñas con tokens y gestionar permisos por roles (sin columnas quemadas).

| Estado | Descripción |
|--------|-------------|
| **Propuesta** | Diseño de usuarios unificados + tokens (parcialmente pendiente) |
| **Implementación permisos** | Hecha en `V6__permisos_por_rol.sql` + entidades/servicios |
| **Implementación tokens** | Hecha en `V7__password_reset_tokens.sql` + flujo recuperar/restablecer |
| **Motor actual** | MySQL (`barberia_el_kb`) + Flyway + JPA |

---

## 1. Problema actual

Hoy el modelo mezcla responsabilidades y duplica información:

### 1.1 Tablas con datos repetidos

| Tabla `usuarios` | Tabla `clientes` |
|------------------|------------------|
| documento, nombres, apellidos, correo, teléfono | documento, nombres, apellidos, correo, teléfono |
| + password, rol, permisos | + notas, `id_usuario` opcional |

Un mismo cliente puede existir en las dos tablas con la misma información personal.

### 1.2 Permisos “quemados” en columnas

En `usuarios` hay flags fijos:

- `puede_gestionar_servicios`
- `puede_gestionar_productos`
- `puede_gestionar_usuarios`
- `puede_ver_reportes`

Si el negocio necesita un permiso nuevo, hay que **alterar la tabla** otra vez.

### 1.3 Un solo módulo admin mezclado

En `usuarios-admin` se gestionan juntos:

1. Clientes  
2. Barberos / cajeros / admin  
3. Permisos  

Eso dificulta la arquitectura y la explicación del sistema.

---

## 2. Objetivo de la mejora

1. **Una sola tabla de personas** (`usuarios`) para cliente, barbero, cajero y admin.  
2. **Una tabla de tokens** para recuperar contraseñas.  
3. **Permisos por roles** (catálogo + tabla puente), sin columnas quemadas.  
4. Usar **`roles`** como eje de la arquitectura.

---

## 3. Arquitectura propuesta

### 3.1 Núcleo de autenticación y autorización

```text
roles
   │
   ├── usuarios                    ← todos los tipos de persona
   │      │
   │      └── password_reset_tokens
   │
   └── rol_permiso ── permisos     ← qué puede hacer cada rol
```

### 3.2 Tablas nuevas / ajustadas

#### A) `usuarios` — creación de todos

Una sola tabla para **cliente, barbero, cajero, admin**:

| Campo | Tipo | Uso |
|-------|------|-----|
| `id_usuario` | BIGINT PK | Identificador |
| `id_rol` | BIGINT FK → `roles` | Define el tipo (CLIENTE, BARBERO, etc.) |
| `documento` | VARCHAR | Documento único |
| `nombres` | VARCHAR | Nombre |
| `apellidos` | VARCHAR | Apellido |
| `correo` | VARCHAR | Login / contacto (único) |
| `telefono` | VARCHAR | Contacto |
| `password_hash` | VARCHAR | Contraseña cifrada |
| `activo` | TINYINT | Alta / baja |
| `notas` | VARCHAR (opcional) | Notas de cliente u observaciones |
| `fecha_creacion` | TIMESTAMP | Auditoría |

**Resultado:** ya no se necesita `clientes` como tabla duplicada de datos personales.

En citas y ventas, en lugar de `id_cliente` se usaría `id_usuario` (usuario con rol `CLIENTE`).

---

#### B) `password_reset_tokens` — recuperar contraseña

| Campo | Tipo | Uso |
|-------|------|-----|
| `id_token` | BIGINT PK | Identificador |
| `id_usuario` | BIGINT FK → `usuarios` | Dueño del token |
| `token` | VARCHAR UNIQUE | Código único de recuperación |
| `expira_en` | DATETIME | Fecha/hora de vencimiento |
| `usado` | TINYINT | Si ya se utilizó |
| `fecha_creacion` | TIMESTAMP | Cuándo se generó |

**Flujo:**

1. El usuario pide “olvidé mi contraseña”.  
2. El sistema genera un token con vencimiento.  
3. Se valida el token y se permite cambiar la clave.  
4. El token queda marcado como `usado`.

---

#### C) `permisos` — catálogo de acciones

| Campo | Tipo | Uso |
|-------|------|-----|
| `id_permiso` | BIGINT PK | Identificador |
| `codigo` | VARCHAR UNIQUE | Ej. `GESTIONAR_SERVICIOS` |
| `nombre` | VARCHAR | Nombre legible |
| `descripcion` | VARCHAR | Detalle opcional |

Ejemplos de permisos:

- `GESTIONAR_SERVICIOS`
- `GESTIONAR_PRODUCTOS`
- `GESTIONAR_USUARIOS`
- `VER_REPORTES`
- `REGISTRAR_VENTAS` (si se requiere)

---

#### D) `rol_permiso` — gestionar sin columnas quemadas

| Campo | Tipo | Uso |
|-------|------|-----|
| `id_rol_permiso` | BIGINT PK | Identificador |
| `id_rol` | BIGINT FK → `roles` | Rol |
| `id_permiso` | BIGINT FK → `permisos` | Permiso |
| UNIQUE (`id_rol`, `id_permiso`) | — | Evita duplicados |

**Ventaja:** si mañana se agrega un permiso nuevo, se inserta una fila en `permisos` y se asigna en `rol_permiso`. **No se altera `usuarios`.**

---

#### E) `roles` (ya existe)

Se mantiene como catálogo base:

| Código | Significado |
|--------|-------------|
| `ADMIN` | Administrador del sistema |
| `BARBERO` | Atiende citas |
| `CAJERO` | Registra ventas |
| `CLIENTE` | Agenda y gestiona sus citas |

El rol define **qué tipo de usuario es**;  
`rol_permiso` define **qué puede hacer**.

---

## 4. Qué se elimina o deja de usarse

| Elemento actual | Decisión |
|-----------------|---------|
| Tabla `clientes` (datos personales duplicados) | Eliminar o dejar de usar tras migrar FKs |
| Columnas `puede_gestionar_*` en `usuarios` | Reemplazar por `permisos` + `rol_permiso` |
| Pantalla única mezclada (clientes + staff + permisos) | Separar responsabilidades en módulos claros |

---

## 5. Impacto en otras tablas de negocio

Tras unificar usuarios, las FKs de negocio apuntan a `usuarios`:

| Tabla | Antes | Después |
|-------|-------|---------|
| `citas` | `id_cliente` → `clientes` | `id_cliente` / `id_usuario_cliente` → `usuarios` (rol CLIENTE) |
| `citas` | `id_barbero` → `usuarios` | Se mantiene → `usuarios` (rol BARBERO) |
| `ventas` | `id_cliente` → `clientes` (nullable) | → `usuarios` (rol CLIENTE, opcional) |
| `ventas` | `id_usuario` → cajero | Se mantiene |
| `conversaciones` / `mensajes` | ya usan `usuarios` / `citas` | Sin cambio fuerte |

> Nota: el nombre de columna (`id_cliente` vs `id_usuario_cliente`) se puede decidir en la migración; lo importante es que apunte a `usuarios`.

---

## 6. Módulos de aplicación (pantallas)

| Módulo | Para qué sirve | Qué usa de la BD |
|--------|----------------|------------------|
| **Usuarios** | Crear/editar todos (elige rol: cliente, barbero, cajero, admin) | `usuarios` + `roles` |
| **Recuperar contraseña** | Solicitar y restablecer clave | `password_reset_tokens` + `usuarios` |
| **Gestionar permisos** | Asignar qué puede hacer cada rol | `permisos` + `rol_permiso` + `roles` |

---

## 7. Beneficios

1. **Menos duplicación:** una sola fuente de verdad para datos personales.  
2. **Mejor arquitectura:** el rol define el tipo; los permisos son configurables.  
3. **Escalable:** nuevos permisos sin alterar `usuarios`.  
4. **Seguridad:** tokens de recuperación con expiración y uso único.  
5. **Más fácil de explicar en sustentación:** 3 piezas claras (usuarios, tokens, permisos).

---

## 8. Plan de implementación sugerido

### Fase 1 — Esquema
1. Crear migración Flyway (`V5__...sql` o siguiente disponible).  
2. Crear tablas `permisos`, `rol_permiso`, `password_reset_tokens`.  
3. Agregar a `usuarios` lo necesario (ej. `notas`) y preparar retiro de flags quemados.

### Fase 2 — Datos
1. Migrar filas de `clientes` hacia `usuarios` (rol `CLIENTE`) si aún no existen.  
2. Sembrar permisos y asignaciones por rol.  
3. Actualizar FKs de `citas` y `ventas`.

### Fase 3 — Código
1. Ajustar entidades, services y controllers (`ClienteService` → uso de `Usuario` con rol).  
2. Actualizar `AuthInterceptor` / login para leer permisos desde `rol_permiso`.  
3. Pantalla única de usuarios por rol + módulo de recuperación de contraseña.  
4. Retirar uso de tabla `clientes` y columnas `puede_gestionar_*`.

### Fase 4 — Pruebas
1. Registro / login de cada rol.  
2. Agendar cita (cliente) y verla (barbero).  
3. Registrar venta.  
4. Flujo completo de recuperar contraseña.

---

## 9. Frase corta para sustentación

> “Vamos a unificar la base: una tabla `usuarios` para todos los roles, tokens para recuperar contraseña, y permisos por rol en tablas `permisos` y `rol_permiso`, eliminando la duplicación con `clientes` y los flags quemados.”

---

## 10. Relación con el modelo actual

| Hoy (Flyway V1–V4) | Mejora propuesta |
|--------------------|------------------|
| `usuarios` + `clientes` duplicados | Solo `usuarios` + `roles` |
| Flags `puede_gestionar_*` | `permisos` + `rol_permiso` |
| Sin recuperación de clave | `password_reset_tokens` |
| Admin mezclado | Módulos: Usuarios / Tokens / Gestionar permisos |

Documentos relacionados:

- `docs/README_TABLAS_BD.md` — esquema actual  
- `docs/README_MODULOS_FUNCIONALIDADES.md` — funcionalidades de negocio  
- `docs/DOCUMENTO_CUADRANTE_1.md` — planteamiento del proyecto  
- Migraciones: `src/main/resources/db/migration/V1__schema.sql` y siguientes  
