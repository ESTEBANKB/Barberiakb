# CUADRANTE 1: Planteamiento del Proyecto

## Nombre del Proyecto 



**Barbería El KB**

Aplicación web para administrar citas, servicios, productos y ventas de una barbería, orientada a clientes, barberos, cajeros y administradores.

---

## Planteamiento de la Problemática

Las barberías de barrio suelen gestionar turnos, servicios y ventas de forma manual (llamadas, WhatsApp o agenda en papel). Eso genera:

- **Incertidumbre para el cliente:** no sabe con claridad si hay cupo, qué barbero está disponible ni el estado de su reserva.
- **Sobrecarga operativa:** el personal pierde tiempo confirmando, reprogramando y cruzando información entre agenda y caja.
- **Huecos y solapamientos:** horarios mal controlados provocan tiempos muertos o citas duplicadas.
- **Poca trazabilidad:** no queda un registro ordenado de citas, servicios vendidos, productos y stock.
- **Desplazamiento innecesario:** el cliente llega sin cupo confirmado, lo que implica viajes fallidos y peor experiencia.

En ese contexto, Barbería El KB necesita un sistema digital que centralice la reserva, la atención y la venta, con información confiable y accesible desde el navegador.

---

## Hipótesis de Solución

Si se implementa un **sistema web con backend REST, interfaz responsive (mobile first) y persistencia en base de datos relacional**, entonces:

1. El cliente podrá **agendar, consultar y cancelar citas** sin depender solo de mensajes o llamadas.
2. El barbero podrá **organizar su jornada** confirmando, atendiendo o cancelando turnos según reglas claras.
3. El negocio podrá **registrar ventas y controlar stock** con mayor precisión.
4. Se reducirá la fricción operativa y mejorará la **confianza del cliente** al ver disponibilidad y estados reales.

En síntesis: digitalizar el flujo de citas y ventas permitirá optimizar el uso del tiempo de los barberos y mejorar la experiencia del usuario final.

---

## Alcance del Proyecto

### Abarcará

- Módulo de **agendamiento de citas** (servicio + barbero + fecha/hora + notas).
- Consulta y **cancelación de citas** por parte del cliente.
- Gestión de **estados de cita** por el barbero (`pendiente`, `confirmada`, `atendida`, `cancelada`).
- Catálogo de **servicios/cortes** activos.
- **Registro de ventas** de productos con descuento de stock.
- Roles de negocio: `CLIENTE`, `BARBERO`, `CAJERO`, `ADMIN` (acceso diferenciado a pantallas).
- Persistencia de datos en base de datos relacional (usuarios, clientes, servicios, citas, productos, ventas).
- Backend con APIs REST y controladores de vistas.
- Interfaz web adaptable a dispositivos móviles (enfoque mobile first).

### No abarcará

- Aplicación nativa para Android/iOS (solo web responsive).
- Pagos en línea con pasarelas (PayU, Mercado Pago, etc.).
- Geolocalización GPS ni rutas en tiempo real.
- Inteligencia artificial para recomendación de cortes o predicción de demanda.
- Integración con redes sociales o bots de WhatsApp/Telegram.
- Contabilidad formal, facturación electrónica DIAN ni nómina.
- Multi-sede avanzada (el alcance se centra en una barbería / una instalación).
- Notificaciones push nativas; el flujo principal es web + sesión.

---

## Alcance Técnico Detallado

### Backend REST

- Desarrollo con **Java + Spring Boot**.
- Exposición de recursos bajo el prefijo `/api/*` (citas, servicios, productos, ventas, clientes).
- Capa de servicios con **reglas de negocio** (validación de horarios, stock, estados de cita).
- Controladores MVC para pantallas Thymeleaf y controladores REST para operaciones JSON.
- Separación por capas: Controller → Service → Repository → Entity.

### Interfaz Responsive (Mobile First)

- Vistas HTML con **Thymeleaf + Bootstrap**.
- Prioridad de usabilidad en celular: agendar cita, ver “mis citas” y consultar servicios.
- Navegación según rol (menú dinámico).
- Formularios claros para reserva, cancelación, cambio de estado y registro de venta.

### Persistencia de Datos

- Modelo relacional con tablas: `usuarios`, `roles`, `clientes`, `servicios`, `citas`, `productos`, `ventas`, `venta_detalle`, `menus`, `menu_rol`.
- Acceso mediante **Spring Data JPA / Hibernate**.
- Migraciones con **Flyway** para esquema y datos semilla.
- Integridad referencial por llaves foráneas (cita → cliente/barbero/servicio; venta → detalle/producto).

### Conexión a Base de Datos Oracle

> **Nota de implementación actual:** el prototipo en desarrollo está conectado a **MySQL** (`barberia_el_kb`) vía JDBC/JPA. El modelo de datos es relacional y se alinea al alcance académico de persistencia formal.

Para el alcance técnico del planteamiento (conexión a **Oracle**), se contempla:

- Motor **Oracle Database** como repositorio central de información transaccional.
- Conexión mediante **JDBC** (driver Oracle) configurada en el backend Spring Boot.
- Credenciales y URL de conexión externalizadas (propiedades / variables de entorno).
- Uso de esquemas y tablas normalizadas equivalentes al modelo de negocio (citas, ventas, catálogos).
- Transacciones ACID para operaciones críticas: agendar cita, cancelar, cambiar estado y registrar venta con descuento de stock.

---

## Objetivo General

Diseñar e implementar un **sistema web de gestión para Barbería El KB** que permita a clientes, barberos y personal administrativo **reservar, controlar y registrar** citas y ventas de forma digital, confiable y accesible desde dispositivos móviles y de escritorio, apoyado en un backend REST y una base de datos relacional.

---

## Ejes de Innovación

### 1. Innovación Social (Confianza Comunitaria)

La barbería es un punto de encuentro del barrio. Al transparentar disponibilidad, estados de cita y servicios, el sistema genera **confianza comunitaria**: el cliente siente que el turno es real, el barbero asume compromisos visibles y se reduce la incertidumbre típica de la agenda informal.

### 2. Innovación Operativa (Optimización de Capacidad Instalada)

Cada silla y cada franja horaria son capacidad instalada. Evitar solapamientos, cancelaciones tardías mal gestionadas y tiempos muertos permite **aprovechar mejor la jornada** del barbero, ordenar la demanda y convertir la operación diaria en un flujo medible (citas pendientes, atendidas, ventas del día).

### 3. Sostenibilidad Urbana (Impacto en Huella de Carbono)

Al confirmar la cita antes de desplazarse, se disminuyen **visitas fallidas** al local. Menos desplazamientos innecesarios implica menor consumo de transporte urbano asociado a citas no atendidas o mal coordinadas, aportando de forma indirecta a una operación más sostenible en el entorno de la ciudad.

---

## Referencias Bibliográficas

1. Pressman, R. S., & Maxim, B. R. (2015). *Software Engineering: A Practitioner’s Approach* (8.ª ed.). McGraw-Hill.
2. Sommerville, I. (2011). *Software Engineering* (9.ª ed.). Addison-Wesley.
3. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1995). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
4. Spring Team. (s. f.). *Spring Boot Reference Documentation*. https://docs.spring.io/spring-boot/docs/current/reference/html/
5. Fielding, R. T. (2000). *Architectural Styles and the Design of Network-based Software Architectures* (Tesis doctoral). University of California, Irvine. (Fundamentos de REST).
6. Nielsen, J. (2000). *Designing Web Usability: The Practice of Simplicity*. New Riders. (Usabilidad y diseño centrado en el usuario).
7. W3C. (s. f.). *Mobile Web Best Practices*. https://www.w3.org/TR/mobile-bp/
8. Elmasri, R., & Navathe, S. B. (2016). *Fundamentals of Database Systems* (7.ª ed.). Pearson.
9. ISO/IEC/IEEE 29148:2018. *Systems and software engineering — Life cycle processes — Requirements engineering*.

---

## Resumen ejecutivo (una mirada)

| Elemento | Contenido |
|----------|-----------|
| **Proyecto** |  Barbería El KB |
| **Problema** | Gestión manual de citas/ventas → incertidumbre y desorden |
| **Solución** | Web REST + UI mobile first + BD relacional |
| **Objetivo** | Digitalizar reservas, atención y ventas |
| **Innovación** | Confianza social, mejor uso de capacidad, menos viajes fallidos |
