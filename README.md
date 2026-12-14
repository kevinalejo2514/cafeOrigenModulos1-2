# Ruta de Origen Quindío — API (M01 y M02)

Backend REST en **Java 21** y **Spring Boot 3.5** para los módulos **M01 (Gestión de Inicio)** y **M02 (Gestión de Turistas)** del proyecto formativo Ruta de Origen Quindío (SENA ADSO, ficha `3409871`).

- Autenticación con JWT y bloqueo temporal de cuentas
- Migraciones con Flyway y validación del esquema con Hibernate
- Documentación interactiva con Swagger (OpenAPI 3)

## Arranque rápido

```powershell
# Secreto de 256 bits en Base64 para firmar los tokens
$env:JWT_SECRET = [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))

# Contraseña del administrador inicial (cámbiala siempre en tu entorno)
$env:ADMIN_INITIAL_PASSWORD = "CambiarEstaClaveAntesDeUsar2026*"

mvn spring-boot:run
```

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Especificación OpenAPI: <http://localhost:8080/v3/api-docs>

El perfil por defecto es `h2` (base de datos en memoria). Para MySQL 8, define `SPRING_PROFILES_ACTIVE=mysql` y las variables de conexión descritas en `.env.example`.

## Documentación

La documentación técnica completa —descripción del recurso, catálogo de endpoints, anotaciones, códigos HTTP y evidencias de las pruebas— está en **[DOCUMENTACION.md](DOCUMENTACION.md)**.

## Pruebas

```powershell
mvn -B test
```

Suite actual: **7 pruebas, 0 fallos** (M01: 4 · M02: 3). El detalle queda en `target/surefire-reports/`.
