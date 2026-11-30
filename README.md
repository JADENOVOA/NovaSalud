# NovaSalud — Clínica

Proyecto reorganizado en carpetas separadas, siguiendo el esquema de `GestionClinica-Frontend_Medico`.

## Estructura

- `backend/`: API y aplicación Spring Boot (Java 17, Maven, MySQL, Spring Security, JWT).
- `frontend/novasalud-frontend/`: interfaz React + TypeScript + Vite.
- `database.sql`: script SQL original de NovaSalud.

## Requisitos

- Java 17+
- MySQL 8+
- Node.js LTS y npm

## Backend

1. Crear la base `clinica_novasalud` en MySQL y ejecutar `database.sql`.
2. Copiar `backend/.env.example` como referencia y configurar variables de entorno.
3. Desde `backend`, ejecutar `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

Variables:
- `DB_PASSWORD`: contraseña MySQL.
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

- Spring Security + filtro JWT (firmado, validado y con expiración configurable).
- Roles `ROLE_ADMIN`, `ROLE_RECEPCIONISTA` y `ROLE_MEDICO`.
- **BCrypt** para todas las contraseñas (login, registro y edición de usuarios).
- Swagger/OpenAPI habilitado.

### Migración de contraseñas antiguas (texto plano → BCrypt)

- `database.sql` ya trae hashes BCrypt y roles con prefijo `ROLE_`. La contraseña de los usuarios de ejemplo sigue siendo `1234` (solo para desarrollo; cámbiala).
- Si ya tienes una BD con contraseñas en texto plano, **no necesitas hacer nada**: al iniciar el backend, `PasswordMigrationRunner` cifra con BCrypt lo que siga en texto plano y normaliza los roles (`ADMIN` → `ROLE_ADMIN`). Es idempotente.
- Alternativa manual en MySQL: `migracion_bcrypt.sql`.
- Los usuarios desactivados (`activo = 0`) no pueden iniciar sesión ni usar un token ya emitido.
