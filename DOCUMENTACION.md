# Documentación - API Ruta de Origen Quindío (M01 y M02 - v3.0)

Backend REST desarrollado en **Java 21** y **Spring Boot 3.5** para la entrega de los módulos **M01 (Gestión de Inicio)** y **M02 (Gestión de Turistas)** del proyecto formativo **Ruta de Origen Quindío** (SENA ADSO - Ficha `3409871`), con documentación interactiva en **Swagger (OpenAPI 3)**, migraciones de base de datos con **Flyway** y autenticación mediante **JWT**.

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

---

## 6. Pruebas automatizadas y evidencias

Cada controlador cuenta con su propia clase de pruebas de integración contra Flyway (`V1__init_schema.sql`) y Hibernate (`ddl-auto: validate`):

```powershell
# Ejecutar toda la suite de M01 y M02
mvn clean test

# O probar un controlador de forma aislada (ejemplo: SesionController)
mvn test -Dtest=SesionControllerIntegrationTest
```

## 5. Evidencias de las pruebas realizadas

Al ejecutar la suite con `mvn test`, Maven Surefire genera los reportes detallados de cada prueba en la ruta local `target/surefire-reports/`.

Entre los archivos generados se encuentran `TEST-<NombreDeLaPrueba>.xml` y `<NombreDeLaPrueba>.txt`. Estos reportes indican, para cada clase de prueba, la cantidad de pruebas ejecutadas, fallos, errores y pruebas omitidas. Por ejemplo:

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

Esta carpeta se genera en el equipo que ejecuta la suite y no se publica en el repositorio, porque `target/` contiene artefactos de compilación temporales.

### Resultado de la última ejecución

La suite se ejecutó el **10 de diciembre de 2026** con el perfil `test`, base de datos H2 en memoria y Flyway aplicando la migración `V1__init_schema.sql`.

```text
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Clase de prueba | Pruebas ejecutadas | Resultado |
| :--- | ---: | :--- |
| `ContrasenaControllerIntegrationTest` | 1 | Exitosa |
| `PaginaInicioControllerIntegrationTest` | 1 | Exitosa |
| `SesionControllerIntegrationTest` | 2 | Exitosas |
| `AdminTuristaControllerIntegrationTest` | 1 | Exitosa |
| `PerfilTuristaControllerIntegrationTest` | 1 | Exitosa |
| `RegistroTuristaControllerIntegrationTest` | 1 | Exitosa |

La evidencia detallada de Surefire queda disponible después de ejecutar la suite en `target/surefire-reports/`.
