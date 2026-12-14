# Documentación - API Ruta de Origen Quindío (M01 y M02 - v3.0)

Backend REST desarrollado en **Java 21** y **Spring Boot 3.5** para la entrega de los módulos **M01 (Gestión de Inicio)** y **M02 (Gestión de Turistas)** del proyecto formativo **Ruta de Origen Quindío** (SENA ADSO - Ficha `3409871`), con documentación interactiva en **Swagger (OpenAPI 3)**, migraciones de base de datos con **Flyway** y autenticación mediante **JWT**.

---

## Descripción del recurso

La **API Ruta de Origen Quindío** es el backend REST del proyecto formativo homónimo. Expone en un único servicio las funcionalidades de dos módulos:

| Módulo | Alcance | Qué resuelve |
| :--- | :--- | :--- |
| **M01 — Gestión de Inicio** | Acceso y sesión | Página de inicio pública, autenticación con JWT, cierre de sesión con revocación y gestión de contraseñas (cambio y recuperación temporal) |
| **M02 — Gestión de Turistas** | Cuentas de visitantes | Registro público, consulta y edición del perfil propio, eliminación de cuenta y administración paginada por parte del rol `ADMIN` |

El recurso central del dominio es el **turista**: una cuenta con rol `TURISTA` que se registra por sí misma, inicia sesión, mantiene su perfil actualizado y puede solicitar la eliminación de sus datos. El rol `ADMIN` administra esas cuentas (consulta paginada, detalle y activación/inactivación), pero no las crea ni las elimina.

### Modelo de datos

El esquema lo administra **Flyway** con la migración `V1__init_schema.sql` y Hibernate lo valida (`ddl-auto: validate`):

| Tabla | Propósito | Restricciones principales |
| :--- | :--- | :--- |
| `usuarios` | Cuentas de turistas y administradores | `uk_usuarios_correo` (correo único); `rol` (`TURISTA`/`ADMIN`); `estado` (`ACTIVO`/`INACTIVO`); `intentos_fallidos` y `bloqueado_hasta` para el bloqueo temporal |
| `tokens_revocados` | Tokens JWT invalidados al cerrar sesión | `uk_tokens_revocados_hash` (SHA-256 del token); `expira_en` permite depurar los ya vencidos |
| `tokens_recuperacion` | Tokens temporales de recuperación de contraseña | `uk_tokens_recuperacion_token`; `usado` impide la reutilización; clave foránea a `usuarios` con `ON DELETE CASCADE` |

### Ciclo de vida del recurso

1. **Registro** — `POST /api/v1/turistas/registro` crea la cuenta con rol `TURISTA` y estado `ACTIVO`.
2. **Inicio de sesión** — `POST /api/v1/inicio/sesion/login` valida credenciales y devuelve un JWT de 1 hora. Tras 5 intentos fallidos consecutivos la cuenta se bloquea 10 minutos (`423`).
3. **Uso autenticado** — el token viaja en `Authorization: Bearer <token>`; `GET` y `PUT /api/v1/turistas/mi-perfil` operan únicamente sobre la cuenta del token.
4. **Cierre de sesión** — `POST /api/v1/inicio/sesion/logout` registra el token en `tokens_revocados`.
5. **Eliminación** — `DELETE /api/v1/turistas/mi-perfil` borra físicamente la cuenta, previa confirmación de la contraseña (Ley 1581 de protección de datos).

### Límites del alcance

Esta entrega cubre **M01 y M02**. Los accesos a `directorio`, `rutas` y `novedades` que devuelve la página de inicio son enlaces informativos a funcionalidades de módulos posteriores: no están implementados en esta versión.

---

## Arquitectura y separación de responsabilidades

Para cumplir el principio de responsabilidad única y evitar que un fallo en una funcionalidad afecte las pruebas de las demás, cada módulo se divide en **controladores y servicios independientes** dentro de `src/main/java/com/rutaorigen/quindio/`:

### `m01inicio/` — M01: Gestión de Inicio
| Funcionalidad | Controlador | Servicio | Responsabilidad |
| :--- | :--- | :--- | :--- |
| Página de inicio | `PaginaInicioController` | `PaginaInicioService` | Información pública de bienvenida, lema y accesos principales |
| Sesión JWT | `SesionController` | `SesionService` | Inicio de sesión (token válido 1 hora, bloqueo de 10 min tras 5 fallos) y cierre de sesión con revocación en BD |
| Contraseñas | `ContrasenaController` | `ContrasenaService` | Recuperación por token temporal (30 min) y cambio de contraseña estando autenticado |

### `m02turista/` — M02: Gestión de Turistas
| Funcionalidad | Controlador | Servicio | Responsabilidad |
| :--- | :--- | :--- | :--- |
| Registro público | `RegistroTuristaController` | `RegistroTuristaService` | Creación de cuentas para visitantes (clave mínimo 8 caracteres con letras y números) |
| Perfil propio | `PerfilTuristaController` | `PerfilTuristaService` | Consulta, edición de datos propios y eliminación física de cuenta confirmando contraseña (Ley 1581) |
| Administración | `AdminTuristaController` | `AdminTuristaService` | Consulta paginada con filtros (`nombre`, `correo`, `estado`), detalle por ID y activación/inactivación (solo `ADMIN`) |

### Paquetes transversales
- **`security/`:** generación, validación y revocación de tokens JWT (hash SHA-256), control de acceso por roles (`TURISTA`, `ADMIN`), respuesta `404` para rutas inexistentes y configuración CORS.
- **`common/`:** manejo centralizado de errores HTTP en español (`400`, `401`, `403`, `404`, `405`, `409`, `415`, `423`, `500`), configuración de OpenAPI, propiedades externas y creación opcional del administrador inicial.
- **`src/main/resources/db/migration/V1__init_schema.sql`:** esquema SQL de las tablas `usuarios`, `tokens_revocados` y `tokens_recuperacion` administrado por Flyway.

---

## Requisitos previos

- **JDK 21** o superior.
- **Apache Maven 3.9+**.
- **MySQL 8** (XAMPP o MySQL Workbench) para el perfil `mysql`. Para pruebas rápidas locales está disponible el perfil en memoria `h2`.

---

## 1. Variables de entorno

El repositorio no almacena secretos ni contraseñas reales. Usa `.env.example` como referencia y define las variables en tu consola PowerShell antes de arrancar:

```powershell
# Genera un secreto aleatorio de 256 bits en Base64 para firmar los tokens JWT
$env:JWT_SECRET = [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))

# Contraseña del administrador inicial (admin@rutaorigenquindio.com)
$env:ADMIN_INITIAL_PASSWORD = "TuClaveAdminSegura2026*"
```

---

## 2. Cómo ejecutar el proyecto

### Opción A: Modo local en memoria (H2)
No requiere instalar ni encender MySQL:

```powershell
mvn spring-boot:run
```

### Opción B: Con MySQL (XAMPP / MySQL Workbench)
Con MySQL encendido en `localhost:3306`, Flyway ejecuta `V1__init_schema.sql` automáticamente al iniciar:

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:DB_USER = "root"
$env:DB_PASSWORD = ""
mvn spring-boot:run
```

---

## 3. Swagger y catálogo de endpoints

Con el servidor corriendo en el puerto `8080`:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Especificación OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

> Para probar endpoints protegidos en Swagger, inicia sesión en `POST /api/v1/inicio/sesion/login`, copia el valor de `token` y pégalo en el botón **Authorize** en la parte superior derecha.

### M01 — Gestión de Inicio
| Controlador | Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `PaginaInicioController` | `GET` | `/api/v1/inicio` | Público | Página de inicio pública con lema y accesos principales |
| `SesionController` | `POST` | `/api/v1/inicio/sesion/login` | Público | Inicia sesión y devuelve token JWT (1 hora) |
| `SesionController` | `POST` | `/api/v1/inicio/sesion/logout` | Autenticado | Cierra sesión y revoca el token actual |
| `ContrasenaController` | `POST` | `/api/v1/inicio/contrasena/recuperacion/solicitar` | Público | Genera token temporal de recuperación (30 min) |
| `ContrasenaController` | `POST` | `/api/v1/inicio/contrasena/recuperacion/confirmar` | Público | Restablece contraseña validando el token temporal |
| `ContrasenaController` | `PUT` | `/api/v1/inicio/contrasena` | Autenticado | Cambia la contraseña actual del usuario en sesión |

### M02 — Gestión de Turistas
| Controlador | Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `RegistroTuristaController` | `POST` | `/api/v1/turistas/registro` | Público | Registra un nuevo turista |
| `PerfilTuristaController` | `GET` | `/api/v1/turistas/mi-perfil` | `TURISTA` | Consulta datos del perfil propio |
| `PerfilTuristaController` | `PUT` | `/api/v1/turistas/mi-perfil` | `TURISTA` | Actualiza nombre o correo del perfil propio |
| `PerfilTuristaController` | `DELETE` | `/api/v1/turistas/mi-perfil` | `TURISTA` | Elimina la cuenta propia confirmando contraseña |
| `AdminTuristaController` | `GET` | `/api/v1/admin/turistas` | `ADMIN` | Lista turistas paginados (`nombre`, `correo`, `estado`) |
| `AdminTuristaController` | `GET` | `/api/v1/admin/turistas/{id}` | `ADMIN` | Consulta detalle de un turista por ID |
| `AdminTuristaController` | `PATCH` | `/api/v1/admin/turistas/{id}/estado` | `ADMIN` | Activa o inactiva la cuenta de un turista |

---

## 4. Anotaciones utilizadas

La API usa anotaciones de Spring Boot, Spring Security, Bean Validation y OpenAPI para definir las rutas, validar los datos, proteger los recursos y generar la documentación interactiva.

| Anotación | Uso en el proyecto |
| :--- | :--- |
| `@RestController` | Declara una clase como controlador REST; sus métodos responden en JSON. Se usa en los controladores de M01 y M02. |
| `@RequestMapping` | Define la ruta base de cada controlador, por ejemplo `/api/v1/inicio/sesion` o `/api/v1/admin/turistas`. |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` | Relacionan cada método Java con el verbo HTTP correspondiente para consultar, crear, actualizar parcial o totalmente y eliminar recursos. |
| `@RequestBody` | Obtiene del cuerpo JSON los datos enviados por el cliente y los asigna al DTO de la solicitud. |
| `@Valid` | Ejecuta las validaciones declaradas en los DTO antes de invocar el servicio; los datos inválidos reciben respuesta `400`. |
| `@RequestParam` y `@PathVariable` | Reciben parámetros de consulta, como filtros de listado, y valores de la ruta, como el `id` de un turista. |
| `@RequestHeader` | Lee la cabecera `Authorization` para operaciones que usan el token JWT, como el cierre de sesión. |
| `@PreAuthorize` | Restringe las operaciones por rol: `TURISTA` para el perfil propio y `ADMIN` para la administración de turistas. |
| `@ResponseStatus(HttpStatus.CREATED)` | Establece `201 Created` al registrar correctamente un turista. |
| `@RestControllerAdvice` y `@ExceptionHandler` | Centralizan las excepciones y entregan respuestas de error JSON uniformes mediante `GlobalExceptionHandler`. |
| `@Tag`, `@Operation` y `@SecurityRequirement` | Agrupan y describen endpoints en Swagger/OpenAPI e indican cuáles requieren autenticación Bearer JWT. |

---

## 5. Códigos HTTP obtenidos

Las respuestas se generan en los controladores, Spring Security y `GlobalExceptionHandler`. La siguiente tabla describe los códigos que puede obtener el cliente al consumir la API.

| Código | Nombre | Cuándo se obtiene |
| :--- | :--- | :--- |
| `200 OK` | Operación exitosa | Consulta, actualización, autenticación, cambio de estado, recuperación o eliminación realizada correctamente. |
| `201 Created` | Recurso creado | Registro exitoso de una cuenta de turista. |
| `400 Bad Request` | Solicitud inválida | Campos requeridos ausentes o inválidos, JSON malformado, tipos de datos incorrectos, parámetros faltantes o campo de ordenamiento no permitido. |
| `401 Unauthorized` | No autenticado | Credenciales incorrectas o token JWT faltante, inválido, expirado o revocado. |
| `403 Forbidden` | Acceso denegado | El usuario está autenticado, pero no cuenta con el rol requerido para el recurso. |
| `404 Not Found` | Recurso no encontrado | No existe la ruta solicitada o no se encuentra el recurso consultado. |
| `405 Method Not Allowed` | Método no permitido | Se utiliza un verbo HTTP que la ruta no admite. |
| `409 Conflict` | Conflicto de negocio o integridad | Se incumple una regla de negocio o una restricción única o relacional de la base de datos, por ejemplo un correo ya registrado. |
| `415 Unsupported Media Type` | Tipo de contenido no soportado | La solicitud no usa el tipo de contenido esperado, como `application/json`. |
| `423 Locked` | Cuenta bloqueada | Se superan los intentos de inicio de sesión permitidos y la cuenta permanece bloqueada temporalmente. |
| `500 Internal Server Error` | Error interno | Ocurre una excepción no controlada al procesar la solicitud. |

### Código HTTP por endpoint

La tabla anterior describe cada código en general. Esta la traduce a los endpoints concretos de la API y a la situación que lo provoca.

| Código | Endpoint | Situación que lo provoca |
| :--- | :--- | :--- |
| `200` | `GET /api/v1/inicio` | Consulta pública correcta (no requiere token) |
| `200` | `POST /api/v1/inicio/sesion/login` | Credenciales válidas y cuenta en estado `ACTIVO` |
| `200` | `POST /api/v1/inicio/sesion/logout` | Token válido, revocado correctamente |
| `200` | `POST /api/v1/inicio/contrasena/recuperacion/solicitar` | Correo registrado; se genera el token temporal |
| `200` | `POST /api/v1/inicio/contrasena/recuperacion/confirmar` | Token vigente y no usado |
| `200` | `PUT /api/v1/inicio/contrasena` | Token válido y contraseña actual correcta |
| `200` | `GET` / `PUT /api/v1/turistas/mi-perfil` | Token de rol `TURISTA` sobre su propia cuenta |
| `200` | `DELETE /api/v1/turistas/mi-perfil` | Contraseña confirmada; cuenta eliminada |
| `200` | `GET /api/v1/admin/turistas` | Token de rol `ADMIN`; listado paginado |
| `200` | `GET /api/v1/admin/turistas/{id}` | Token `ADMIN` y turista existente |
| `200` | `PATCH /api/v1/admin/turistas/{id}/estado` | Token `ADMIN`; estado actualizado |
| `201` | `POST /api/v1/turistas/registro` | Cuenta de turista creada |
| `400` | `POST /api/v1/turistas/registro` | Nombre fuera de 3–120 caracteres, correo inválido o contraseña sin letras y números |
| `400` | `POST /api/v1/inicio/sesion/login` | Cuerpo JSON malformado o campos obligatorios ausentes/inválidos |
| `400` | `PUT /api/v1/inicio/contrasena`, `POST .../recuperacion/confirmar` | Campos obligatorios ausentes o nueva contraseña que no cumple el patrón |
| `400` | `GET /api/v1/admin/turistas` | `sort` con campo inexistente, `estado` con valor no válido o tipo incorrecto en un parámetro |
| `401` | Cualquier endpoint protegido | Token ausente, inválido, expirado o revocado |
| `401` | `POST /api/v1/inicio/sesion/login` | Credenciales incorrectas |
| `403` | `GET` / `PATCH /api/v1/admin/**` | Token válido pero de rol `TURISTA` |
| `403` | `/api/v1/turistas/mi-perfil` | Token válido pero de rol `ADMIN` |
| `404` | Cualquier ruta no registrada | Ruta inexistente (`/api/v1/no-existe`) |
| `404` | `GET /api/v1/admin/turistas/{id}` | El ID no existe o no corresponde a un turista |
| `405` | `POST /api/v1/inicio/sesion/login` | Verbo distinto de `POST` (por ejemplo `DELETE`) |
| `409` | `POST /api/v1/turistas/registro` | Correo ya registrado (restricción única `uk_usuarios_correo`) |
| `409` | `POST /api/v1/inicio/contrasena/recuperacion/confirmar` | Token ya usado o vencido |
| `415` | Endpoints con cuerpo JSON | `Content-Type` distinto de `application/json` |
| `423` | `POST /api/v1/inicio/sesion/login` | 5 intentos fallidos consecutivos: bloqueo temporal de 10 minutos |
| `423` | `POST /api/v1/inicio/sesion/login` | Cuenta con estado `INACTIVO` (inactivada por un administrador) |
| `500` | Cualquier endpoint | Excepción no controlada al procesar la solicitud |

---

## 6. Pruebas automatizadas y evidencias

Cada controlador cuenta con su propia clase de pruebas de integración contra Flyway (`V1__init_schema.sql`) y Hibernate (`ddl-auto: validate`):

```powershell
# Ejecutar toda la suite de M01 y M02
mvn clean test

# O probar un controlador de forma aislada (ejemplo: SesionController)
mvn test -Dtest=SesionControllerIntegrationTest
```

---

## 7. Evidencias de las pruebas realizadas

### Entorno de ejecución

| Dato | Valor |
| :--- | :--- |
| Fecha y hora | 14 de diciembre de 2026, 11:16 (UTC-5) |
| Comando | `mvn -B test` |
| Maven | 3.9.16 |
| JDK | 25.0.4.1 (compilación con `java.version=21`) |
| Perfil | `test` (`src/test/resources/application-test.yml`) |
| Base de datos | H2 en memoria, modo MySQL (`MODE=MySQL`) |
| Esquema | Flyway `V1__init_schema.sql` + Hibernate `ddl-auto: validate` |

### Resultado global

```text
[INFO] Results:
[INFO]
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
[INFO] Total time:  24.677 s
```

### M01 — Gestión de Inicio

| Clase de prueba | Caso cubierto | Pruebas | Resultado | Tiempo |
| :--- | :--- | ---: | :--- | ---: |
| `PaginaInicioControllerIntegrationTest` | Página pública, `/v3/api-docs` y `404` en rutas inexistentes | 1 | PASS | 0,538 s |
| `SesionControllerIntegrationTest` | Login JWT de 1 hora, logout con revocación, `405`, `400`, `415`, `401` y bloqueo `423` | 2 | PASS | 0,800 s |
| `ContrasenaControllerIntegrationTest` | Recuperación temporal, cambio autenticado, `409` al reutilizar el token y `401` con token revocado | 1 | PASS | 13,17 s |

### M02 — Gestión de Turistas

| Clase de prueba | Caso cubierto | Pruebas | Resultado | Tiempo |
| :--- | :--- | ---: | :--- | ---: |
| `RegistroTuristaControllerIntegrationTest` | Contraseña inválida `400`, creación `201` y correo duplicado `409` | 1 | PASS | 0,121 s |
| `PerfilTuristaControllerIntegrationTest` | `401` sin token, consulta, edición y eliminación confirmando contraseña | 1 | PASS | 0,548 s |
| `AdminTuristaControllerIntegrationTest` | `403` con rol `TURISTA`, listado paginado con filtro, detalle, `sort` inválido `400` y cambio de estado | 1 | PASS | 0,514 s |

### Salida por clase (Surefire)

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- ContrasenaControllerIntegrationTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- PaginaInicioControllerIntegrationTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- SesionControllerIntegrationTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- AdminTuristaControllerIntegrationTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- PerfilTuristaControllerIntegrationTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- RegistroTuristaControllerIntegrationTest
```

### Cómo reproducir la evidencia

```powershell
mvn -B test
```

Surefire deja el detalle por clase en `target/surefire-reports/` (`TEST-<Clase>.xml` y `<Clase>.txt`). Esa carpeta no se versiona: `target/` contiene artefactos de compilación temporales.

### Límites de esta verificación

- Las pruebas se ejecutan con **H2 en modo MySQL**, no contra un MySQL 8 real. La coherencia del esquema se comprueba con `ddl-auto: validate`, no con un motor MySQL en funcionamiento.
- No se incluye evidencia de Swagger UI en navegador: se valida la especificación por HTTP (`/v3/api-docs`), no la interfaz gráfica.
- No se han ejecutado pruebas de carga ni de concurrencia, por ejemplo sobre el contador de intentos fallidos.
