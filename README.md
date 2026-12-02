# NovaSalud — Clínica

Proyecto reorganizado en carpetas separadas, siguiendo el esquema de `GestionClinica-Frontend_Medico`.

## Estructura

- `backend/`: API y aplicación Spring Boot (Java 17, Maven, MySQL, Spring Security, JWT).
- `frontend/novasalud-frontend/`: interfaz React + TypeScript + Vite.
- `migracion_bcrypt.sql` y `backend/migracion_citas_relaciones.sql`: scripts para actualizar bases existentes.

## Requisitos

- Java 17+
- MySQL 8+
- Node.js LTS y npm

## Backend

1. Crear la base `clinica_novasalud` en MySQL. Hibernate crea/actualiza las tablas al iniciar.
2. Para una base existente, respáldela y ejecute `backend/migracion_citas_relaciones.sql` antes de arrancar esta versión. Revise las citas que el script reporte sin médico o especialidad y asígneles los IDs correctos.
3. Defina las variables de entorno usando `backend/.env.example` como referencia. Spring no carga archivos `.env` automáticamente.
4. Desde `backend`, ejecutar `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

Variables:
- `DB_PASSWORD`: contraseña MySQL.
- `DB_URL` y `DB_USERNAME`: conexión a MySQL.
- `JWT_SECRET`: clave JWT (mínimo 32 caracteres).
- `JWT_EXPIRATION_MS`: expiración del token (por defecto 4 horas).

Swagger UI: `http://localhost:8081/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8081/v3/api-docs`

## Frontend

1. Entrar en `frontend/novasalud-frontend`.
2. `npm install`
3. Copiar `.env.example` a `.env` y ajustar `VITE_API_URL` si el backend no está en `http://localhost:8081/api`.
4. `npm run dev`

## Seguridad

- Spring Security + filtro JWT stateless para `/api/**`; las páginas Thymeleaf mantienen login web.
- Roles `ROLE_ADMIN`, `ROLE_RECEPCIONISTA` y `ROLE_MEDICO`.
- **BCrypt** para todas las contraseñas (login, registro y edición de usuarios).
- Swagger/OpenAPI habilitado con esquema Bearer JWT.
- La API valida roles por endpoint y devuelve DTOs, no entidades JPA.
- Las citas vinculan paciente, médico y especialidad por ID, usan estados enum y rechazan cruces de horario.

### Migración de contraseñas antiguas (texto plano → BCrypt)

- Si hay usuarios de ejemplo en la base, cambia sus contraseñas antes de usar el sistema fuera del entorno local.
- Si ya tienes una BD con contraseñas en texto plano, **no necesitas hacer nada**: al iniciar el backend, `PasswordMigrationRunner` cifra con BCrypt lo que siga en texto plano y normaliza los roles (`ADMIN` → `ROLE_ADMIN`). Es idempotente.
- Alternativa manual en MySQL: `migracion_bcrypt.sql`.
- Los usuarios desactivados (`activo = 0`) no pueden iniciar sesión ni usar un token ya emitido.
