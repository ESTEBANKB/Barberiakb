# Análisis de dependencias con Snyk

Registro de los comandos ejecutados en la terminal del proyecto `barberia01` para revisar vulnerabilidades de librerías, y de las dos salidas que quedaron completas.

Fecha del análisis: 23 de noviembre de 2026.  
Proyecto Maven: `com.barberia:barberia01`.  
Archivo analizado: `pom.xml`.  
Directorio: `C:\Users\esteb\Desktop\proyecto_barberia\barberia01`.  
Organización de Snyk: `estebankb8`.

PowerShell guarda el texto de cada comando. La ventana de la terminal solo conservó el resultado final de dos pruebas. Esas dos salidas están transcritas abajo. El resto de comandos figura en la bitácora con su objetivo; su texto en pantalla ya no está disponible y no se reconstruye.

---

## 1. Qué se estaba comprobando

Snyk compara las dependencias que Maven resuelve desde `pom.xml` contra una base de vulnerabilidades publicadas. El proyecto no declara la versión de Tomcat, Spring MVC, Jackson ni Flyway: las fija el padre `spring-boot-starter-parent`.

Al empezar, ese padre estaba en **4.1.0**. Al terminar la sesión, `pom.xml` quedó en **4.1.3**.

---

## 2. Bitácora de comandos

Orden según el historial de PowerShell, ya dentro del trabajo con Snyk en este proyecto. Se omiten comandos de otros directorios (Flutter, Playwright, otros repositorios).

| # | Comando | Para qué se usó | Salida conservada |
| --- | --- | --- | --- |
| 1 | `npm install -g snyk` | Instalar la CLI de Snyk de forma global. Se repitió varias veces mientras se configuraba la cuenta. | No |
| 2 | `snyk auth` y `npx snyk auth` | Abrir el navegador e iniciar sesión en Snyk. | No |
| 3 | `snyk whoami` y `npx snyk whoami` | Comprobar que la sesión quedó autenticada. | No |
| 4 | `nslookup api.snyk.io` | Resolver el host de la API cuando la autenticación no respondía. | No |
| 5 | `nslookup api.us.snyk.io` | Misma comprobación contra la región de Estados Unidos. | No |
| 6 | `nslookup api.eu.snyk.io` | Misma comprobación contra la región de Europa. | No |
| 7 | `$env:SNYK_API = "https://api.us.snyk.io/v1"` | Forzar la API regional y volver a ejecutar `snyk whoami`. | No |
| 8 | `Remove-Item Env:SNYK_API` | Quitar esa variable y dejar la URL por defecto. | No |
| 9 | `npx snyk test` | Primer análisis de dependencias del `pom.xml`, todas las severidades. | No |
| 10 | `npx snyk test --all projects` | Intento de analizar todos los proyectos. El espacio hace que Snyk no reconozca la opción. | No |
| 11 | `npx snyk test --all-projects` | Misma prueba con la opción escrita correctamente. | No |
| 12 | `mvn dependency:tree` | Ver el árbol de dependencias con el Maven instalado en el sistema. | No |
| 13 | `npx snyk code test --all-projects` | Análisis estático del código (SAST), distinto del análisis de librerías. También se probó `snyk code test --all-projects` y la variante incompleta `npx snyk code --all-projects`. | No |
| 14 | `npx snyk test \ --severity-threshold=high --all-projects` | Intento de filtrar por severidad alta. La barra invertida no es continuación de línea en PowerShell. | No |
| 15 | `npx snyk test --severity-threshold=critical` | Análisis solo de hallazgos críticos, con Spring Boot **4.1.0**. | Sí, sección 3 |
| 16 | `mvn clean compile -U` | Recompilar y actualizar dependencias. En esta máquina el comando útil es el wrapper. | No |
| 17 | `.\mvnw.cmd clean compile -U` | Compilar con el Maven Wrapper y forzar la actualización de dependencias. | No |
| 18 | `Select-String -Path .\pom.xml -Pattern "4\.1\.0\|4\.1\.2\|12\.4\.0\|13\.5\.0\|spring-boot"` | Buscar en `pom.xml` las versiones que Snyk pidió cambiar. | No |
| 19 | `.\mvnw.cmd dependency:tree -Dincludes=org.springframework.boot:spring-boot-starter-webmvc,org.flywaydb:flyway-mysql,org.apache.tomcat.embed:tomcat-embed-core,tools.jackson.core:jackson-databind` | Confirmar qué versión real llegaba de WebMVC, Flyway, Tomcat y Jackson. | No |
| 20 | `.\mvnw.cmd -U dependency:resolve` | Descargar el árbol ya con el padre actualizado. | No |
| 21 | `npx snyk test --severity-threshold=critical` | Repetir el filtro de críticas después del cambio de versión. | No |
| 22 | `npx snyk test --severity-threshold` | Intento incompleto: falta el valor (`critical`, `high`, etc.). | No |
| 23 | `snyk test --all-projects` | Análisis completo después de pasar el padre a Spring Boot **4.1.3**. Código de salida: 1, porque aún quedan hallazgos. | Sí, sección 5 |

---

## 3. Resultado antes de actualizar: solo críticas

Comando:

```powershell
npx snyk test --severity-threshold=critical
```

Estado del proyecto en ese momento: `spring-boot-starter-parent` **4.1.0**.

```text
Testing (pom.xml) ...

Tested 113 dependencies for known issues, found 8 issues, 8 vulnerable paths.

Open Security issues: 8
```

| Severidad | Hallazgo | ID | Librería y versión | Cómo entra al proyecto |
| --- | --- | --- | --- | --- |
| Crítica | Replay Attack | [SNYK-JAVA-ORGAPACHETOMCATEMBED-20302842](https://snyk.io/vuln/SNYK-JAVA-ORGAPACHETOMCATEMBED-20302842) | `tomcat-embed-core` 11.0.22 | `spring-boot-starter-webmvc` 4.1.0 → starter Tomcat → `tomcat-embed-core` |
| Crítica | Incorrect Authorization | [SNYK-JAVA-ORGAPACHETOMCATEMBED-20302843](https://snyk.io/vuln/SNYK-JAVA-ORGAPACHETOMCATEMBED-20302843) | `tomcat-embed-core` 11.0.22 | La misma ruta de Tomcat |
| Crítica | Authentication Bypass by Alternate Name | [SNYK-JAVA-ORGAPACHETOMCATEMBED-20552494](https://snyk.io/vuln/SNYK-JAVA-ORGAPACHETOMCATEMBED-20552494) | `tomcat-embed-websocket` 11.0.22 | La misma ruta de Tomcat, artefacto WebSocket |
| Crítica | Missing Critical Step in Authentication | [SNYK-JAVA-ORGAPACHETOMCATEMBED-21707475](https://snyk.io/vuln/SNYK-JAVA-ORGAPACHETOMCATEMBED-21707475) | `tomcat-embed-core` 11.0.22 | La misma ruta de Tomcat |
| Crítica | Access Control Bypass | [SNYK-JAVA-ORGAPACHETOMCATEMBED-21707477](https://snyk.io/vuln/SNYK-JAVA-ORGAPACHETOMCATEMBED-21707477) | `tomcat-embed-core` 11.0.22 | La misma ruta de Tomcat |
| Crítica | HTTP Request Smuggling | [SNYK-JAVA-ORGAPACHETOMCATEMBED-21716509](https://snyk.io/vuln/SNYK-JAVA-ORGAPACHETOMCATEMBED-21716509) | `tomcat-embed-core` 11.0.22 | La misma ruta de Tomcat |
| Crítica | Arbitrary Code Injection | [SNYK-JAVA-ORGSPRINGFRAMEWORK-19267098](https://snyk.io/vuln/SNYK-JAVA-ORGSPRINGFRAMEWORK-19267098) | `spring-webmvc` 7.0.8 | `spring-boot-starter-webmvc` 4.1.0 → `spring-boot-webmvc` 4.1.0 |
| Crítica | Deserialization of Untrusted Data | [SNYK-JAVA-TOOLSJACKSONCORE-21761838](https://snyk.io/vuln/SNYK-JAVA-TOOLSJACKSONCORE-21761838) | `jackson-databind` 3.1.4 | `flyway-mysql` 12.4.0 → `flyway-core` 12.4.0 |

Resumen que imprimió Snyk:

| Dato | Valor |
| --- | --- |
| Tipo de prueba | Software Composition Analysis |
| Dependencias revisadas | 113 |
| Hallazgos abiertos | 8 |
| Críticos | 8 |
| Altos | 0 (el filtro ocultó lo que no fuera crítico) |
| Medios | 0 (mismo motivo) |
| Bajos | 0 (mismo motivo) |
| Ignorados | 0 |

Actualizaciones que Snyk propuso en esa salida:

- `org.flywaydb:flyway-mysql` 12.4.0 → 13.5.0, para el hallazgo de Jackson.
- `org.springframework.boot:spring-boot-starter-webmvc` 4.1.0 → 4.1.2, para Tomcat y Spring WebMVC.

La corrección aplicada no fue cambiar esos dos artefactos por separado. Se subió el padre a **4.1.3**, que es el parche posterior de la misma línea y alinea Tomcat, Spring WebMVC y el Jackson que gestiona Spring Boot.

---

## 4. Cambio aplicado en el proyecto

En `pom.xml`, el padre pasó de `4.1.0` a `4.1.3`:

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.3</version>
    <relativePath/>
</parent>
```

Ese padre, en 4.1.3, gestiona entre otras:

| Librería | Con 4.1.0 | Con 4.1.3 |
| --- | --- | --- |
| Tomcat embebido | 11.0.22 | 11.0.27 |
| Spring Framework (incluye WebMVC) | 7.0.8 | 7.0.11 |
| Jackson BOM | 3.1.4 en el árbol resuelto | 3.1.8 |

---

## 5. Resultado después de actualizar: todas las severidades

Comando:

```powershell
snyk test --all-projects
```

Estado del proyecto: `spring-boot-starter-parent` **4.1.3**.  
Código de salida: **1**. Snyk termina así cuando todavía hay hallazgos abiertos.

```text
Testing (pom.xml) ...

Tested 113 dependencies for known issues, found 4 issues, 4 vulnerable paths.

Open Security issues: 4
```

| Severidad | Hallazgo | ID | Librería y versión | Cómo entra al proyecto | Vía de corrección que indicó Snyk |
| --- | --- | --- | --- | --- | --- |
| Baja | Improper Validation of Specified Type of Input | [SNYK-JAVA-JAKARTAVALIDATION-20936881](https://snyk.io/vuln/SNYK-JAVA-JAKARTAVALIDATION-20936881) | `jakarta.validation-api` 3.1.1 | `spring-boot-starter-validation` 4.1.3 → `hibernate-validator` 9.1.6.Final | Sin parche directo en esta línea. Snyk indica el arreglo en `4.0.0-M1` de esa API. |
| Media | Directory Traversal | [SNYK-JAVA-CHQOSLOGBACK-19882330](https://snyk.io/vuln/SNYK-JAVA-CHQOSLOGBACK-19882330) | `logback-classic` 1.5.38 | `spring-boot-starter-actuator` 4.1.3 → `spring-boot-starter-logging` 4.1.3 | Subir `spring-boot-starter-actuator` a 4.2.0 |
| Media | Directory Traversal | [SNYK-JAVA-CHQOSLOGBACK-20824362](https://snyk.io/vuln/SNYK-JAVA-CHQOSLOGBACK-20824362) | `logback-classic` 1.5.38 | La misma ruta de Logback | La misma: Spring Boot 4.2.0 |
| Alta | XML External Entity (XXE) Injection | [SNYK-JAVA-ORGGLASSFISHJAXB-20883142](https://snyk.io/vuln/SNYK-JAVA-ORGGLASSFISHJAXB-20883142) | `jaxb-core` 4.0.9 | `spring-boot-starter-data-jpa` 4.1.3 → `hibernate-core` 7.4.15.Final → `jaxb-runtime` 4.0.9 | Sin actualización directa indicada |

Resumen que imprimió Snyk:

| Dato | Valor |
| --- | --- |
| Dependencias revisadas | 113 |
| Hallazgos abiertos | 4 |
| Críticos | 0 |
| Altos | 1 |
| Medios | 2 |
| Bajos | 1 |
| Ignorados | 0 |

Las ocho críticas del apartado 3 ya no aparecen en esta salida.

---

## 6. Comparación

| | Antes (`4.1.0`, solo críticas) | Después (`4.1.3`, todas las severidades) |
| --- | --- | --- |
| Comando | `npx snyk test --severity-threshold=critical` | `snyk test --all-projects` |
| Dependencias | 113 | 113 |
| Hallazgos abiertos | 8 | 4 |
| Críticos | 8 | 0 |
| Altos | No se listaron (filtro) | 1 |
| Medios | No se listaron (filtro) | 2 |
| Bajos | No se listaron (filtro) | 1 |

El segundo comando es más amplio que el primero: muestra altas, medias y bajas. Aun así, el grupo crítico de Tomcat, Spring WebMVC y Jackson desapareció al pasar el padre a 4.1.3.

Los cuatro hallazgos que siguen pertenecen a Jakarta Validation, Logback y JAXB, arrastrados por los starters de validación, Actuator y JPA. Cerrar los de Logback, según Snyk, implica saltar a Spring Boot 4.2.0. Eso ya es otra línea de versión, no un parche de la 4.1.

---

## 7. Comandos que sirven para repetir el análisis

Desde la raíz del proyecto:

```powershell
npx snyk whoami
npx snyk test --all-projects
npx snyk test --severity-threshold=critical
.\mvnw.cmd -U dependency:resolve
.\mvnw.cmd dependency:tree "-Dincludes=org.apache.tomcat.embed:tomcat-embed-core,org.springframework:spring-webmvc,tools.jackson.core:jackson-databind,ch.qos.logback:logback-classic,org.glassfish.jaxb:jaxb-core"
```

`snyk test` revisa librerías. `snyk code test` revisa el código fuente. Son dos pruebas distintas.
