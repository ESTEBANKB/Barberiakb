# Guía simple para terminar el proyecto y aprender en el proceso

Este archivo es una versión más fácil del plan. La idea es que **tú mismo vayas poniendo lo necesario** paso por paso mientras aprendes cómo funciona el proyecto.

---

## Cómo usar esta guía

No intentes hacer todo de una vez. Ve en este orden:

1. Entiende qué hace cada parte.
2. Cambia una cosa.
3. Prueba que funcione.
4. Sigue con la siguiente.

Si te atoras, vuelve a esta guía y revisa el punto correspondiente.

---

# 1) Primero entiende la estructura del proyecto

## Qué debes revisar
- `src/main/java/com/barberia/entity/`
- `src/main/java/com/barberia/repository/`
- `src/main/java/com/barberia/service/`
- `src/main/java/com/barberia/controller/`
- `src/main/resources/static/`
- `src/main/resources/templates/`

## Qué debes poner o aprender aquí
- **Entities**: representan las tablas de la base de datos.
- **Repositories**: sirven para hablar con la base de datos.
- **Services**: llevan la lógica del negocio.
- **Controllers**: reciben las peticiones y devuelven respuestas o vistas.
- **HTML estático / templates**: son las pantallas que ve el usuario.

## Lo que debes lograr
Que sepas decir:
- qué guarda cada entidad,
- quién usa cada repositorio,
- qué lógica tiene cada servicio,
- y qué pantalla depende de cada controlador.

---

# 2) Luego arregla el login y el registro

## Qué debes revisar
- `src/main/java/com/barberia/controller/AuthController.java`
- `src/main/java/com/barberia/service/UsuarioService.java`
- `src/main/java/com/barberia/entity/Usuario.java`

## Qué debes poner
- Guardar contraseñas de forma segura.
- Validar correo y contraseña.
- Revisar que cada usuario entre con su rol correcto.

## Qué aprenderás
- cómo funciona el registro,
- cómo se guarda un usuario,
- por qué no se debe guardar la contraseña en texto plano.

## Qué debes probar
- registrar un usuario nuevo,
- iniciar sesión,
- verificar que entre al panel correcto.

---

# 3) Después conecta las páginas con el backend

## Qué debes revisar
- `src/main/resources/static/`
- `src/main/resources/templates/`
- `src/main/java/com/barberia/controller/PageController.java`

## Qué debes poner
- Formularios con `action` y `method`.
- Campos que realmente manden datos al servidor.
- Listas que muestren datos de la base.

## Qué aprenderás
- cómo viajan los datos del HTML al backend,
- cómo se llenan las páginas con información real.

## Qué debes probar
- crear un registro,
- guardar una cita,
- editar un producto o servicio,
- ver si la pantalla muestra lo guardado.

---

# 4) Arregla el módulo de citas

## Qué debes revisar
- `src/main/java/com/barberia/controller/CitaController.java`
- `src/main/java/com/barberia/service/CitaService.java`
- `src/main/java/com/barberia/entity/Cita.java`
- `src/main/java/com/barberia/repository/CitaRepository.java`

## Qué debes poner
- Reglas para que no se repitan horarios.
- Estados claros: pendiente, confirmada, atendida, cancelada.
- Asociación correcta con cliente y barbero.

## Qué aprenderás
- lógica de negocio,
- validación de horarios,
- control del flujo de una cita.

## Qué debes probar
- crear una cita nueva,
- intentar repetir horario,
- cambiar el estado de la cita.

---

# 5) Luego revisa ventas y productos

## Qué debes revisar
- `src/main/java/com/barberia/controller/VentaController.java`
- `src/main/java/com/barberia/service/VentaService.java`
- `src/main/java/com/barberia/entity/Venta.java`
- `src/main/java/com/barberia/entity/VentaDetalle.java`
- `src/main/java/com/barberia/entity/Producto.java`

## Qué debes poner
- Crear ventas con varios detalles.
- Calcular el total.
- Revisar inventario si aplica.
- Mostrar ventas reales en vez de datos de prueba.

## Qué aprenderás
- cómo se relaciona una venta con sus productos,
- cómo se calcula un total,
- cómo funciona una relación padre-hijo en base de datos.

## Qué debes probar
- registrar una venta,
- agregar varios productos,
- confirmar que el total sea correcto.

---

# 6) Corrige usuarios, roles y permisos

## Qué debes revisar
- `src/main/java/com/barberia/controller/AdminManagementController.java`
- `src/main/java/com/barberia/controller/AdminCrudController.java`
- `src/main/java/com/barberia/entity/Rol.java`
- `src/main/java/com/barberia/entity/Usuario.java`
- `src/main/java/com/barberia/service/RolService.java`

## Qué debes poner
- Comprobar que el rol exista antes de guardar.
- Evitar usuarios sin rol.
- Limitar acciones según el tipo de usuario.

## Qué aprenderás
- control de acceso,
- protección de rutas,
- manejo de roles.

## Qué debes probar
- editar un usuario,
- cambiarle el rol,
- verificar que no rompa la pantalla.

---

# 7) Revisa la base de datos y las entidades

## Qué debes revisar
- `src/main/resources/db/migration/V1__schema.sql`
- `src/main/resources/db/migration/V2__seed.sql`
- `src/main/java/com/barberia/entity/`

## Qué debes poner
- Columnas que coincidan con las entidades.
- Relaciones bien definidas.
- Datos iniciales que sí se puedan cargar.

## Qué aprenderás
- cómo se relaciona Java con SQL,
- cómo funciona Flyway,
- cómo evitar errores por nombres distintos.

## Qué debes probar
- arrancar la app,
- revisar que la base no falle,
- confirmar que los datos semilla entren bien.

---

# 8) Agrega validaciones simples

## Qué debes revisar
- controladores
- servicios
- formularios HTML

## Qué debes poner
- campos obligatorios,
- correos válidos,
- fechas correctas,
- mensajes de error fáciles de entender.

## Qué aprenderás
- cómo evitar datos malos,
- cómo mostrar errores al usuario.

## Qué debes probar
- enviar formularios vacíos,
- enviar correos inválidos,
- poner fechas mal escritas.

---

# 9) Limpia las pantallas

## Qué debes revisar
- `src/main/resources/static/css/`
- `src/main/resources/static/*.html`
- `src/main/resources/templates/*.html`

## Qué debes poner
- mismo estilo en toda la app,
- botones claros,
- textos entendibles,
- páginas sin duplicados.

## Qué aprenderás
- organización visual,
- experiencia de usuario básica,
- cómo mantener ordenado el frontend.

## Qué debes probar
- abrir cada pantalla,
- verificar que se vea bien,
- confirmar que los botones sí lleven a donde deben.

---

# 10) Haz pruebas pequeñas

## Qué debes revisar
- `src/test/java/com/barberia/`

## Qué debes poner
- pruebas de que la app arranca,
- pruebas de servicios,
- pruebas simples de controladores si puedes.

## Qué aprenderás
- cómo comprobar que no rompiste algo,
- cómo detectar errores antes de usar la app.

## Qué debes probar
- ejecutar los tests,
- revisar que pasen,
- corregir lo que falle.

---

# Orden recomendado si vas empezando

Si te sientes crudo, haz esto en este orden:

1. Entender la estructura.
2. Arreglar login y registro.
3. Conectar una sola pantalla al backend.
4. Hacer funcionar citas.
5. Luego ventas.
6. Después usuarios y roles.
7. Revisar base de datos.
8. Agregar validaciones.
9. Limpiar el diseño.
10. Hacer pruebas.

---

# Qué deberías aprender en cada paso

- **Entities**: modelan datos.
- **Repositories**: consultan la base.
- **Services**: hacen lógica.
- **Controllers**: conectan usuario y backend.
- **Thymeleaf / HTML**: muestran información.
- **Flyway**: crea y organiza tablas.
- **Tests**: aseguran que todo siga funcionando.

---

# Forma fácil de avanzar sin enredarte

Usa siempre esta secuencia:

**Revisar -> Cambiar -> Probar -> Corregir -> Seguir**

Si haces eso con calma, sí vas a aprender de verdad.

---

# Mini checklist para ti

- [ ] Entendí qué hace cada carpeta
- [ ] Revisé login y registro
- [ ] Conecté una vista con backend
- [ ] Probé citas
- [ ] Probé ventas
- [ ] Revisé roles y usuarios
- [ ] Comparé entidades con SQL
- [ ] Agregué validaciones
- [ ] Limpié el frontend
- [ ] Ejecuté pruebas

---

# Mensaje final

No tienes que saber todo desde el inicio. Lo importante es avanzar por partes y entender cada cambio.

Si quieres, el siguiente paso te lo puedo hacer todavía más fácil: **te puedo escribir una lista de tareas exactas en modo “haz esto, luego esto, luego esto” para que solo vayas copiando y aprendiendo**.

