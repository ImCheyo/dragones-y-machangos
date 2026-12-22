# Dragones y Machangos (D&M)

Herramienta para nuestras partidas de D&D 5e: fichas, tiradas y combate, con el máster como administrador de la campaña.

> En construcción. Fase 0: el esqueleto de la aplicación.

## Stack

- **Frontend:** Angular (PWA)
- **Backend:** Spring Boot (Java 25)
- **Base de datos:** PostgreSQL
- **Despliegue:** Render (aplicación) y Neon (base de datos)

## Estructura

| Carpeta | Contenido |
| --- | --- |
| `backend/` | API en Spring Boot |
| `frontend/` | App en Angular |
| `docs/adr/` | Decisiones de arquitectura |
| `.github/workflows/` | Pipelines de CI/CD |

## Entornos

| Entorno | Dónde | URL | Cómo se despliega |
| --- | --- | --- | --- |
| dev | Tu PC, con Docker Compose | `http://localhost:4200` | A mano (ver abajo) |
| test | Render + Neon, en Frankfurt | https://dym-frontend-test.onrender.com | Solo al fusionar en `main`, si pasan los checks |
| prod | Render + Neon | Próximamente | Con tag y aprobación manual |

El entorno de test se define en `render.yaml` (Blueprint de Render). Cada servicio se despliega solo cuando cambia su carpeta. Los secretos (`DB_URL`, `DB_USERNAME` y `DB_PASSWORD`) solo están en el panel de Render, nunca en el repositorio.

> El backend de test usa el plan gratuito: se duerme tras 15 minutos sin uso y la primera petición tarda ~1,5 minutos en responder mientras arranca.

## Desarrollo en local

### Requisitos

- Java 25 (Eclipse Temurin)
- Node.js 26 (o 22/24 LTS) con npm
- Docker Desktop

### Base de datos

1. Copia `.env.example` como `.env` y cambia la contraseña. El `.env` no se sube al repositorio.
2. Arranca PostgreSQL desde la raíz del repositorio:

   ```bash
   docker compose up -d
   ```

PostgreSQL 18 queda disponible en `localhost:5433`. Usamos el 5433 y no el 5432 para no chocar con un PostgreSQL instalado en el equipo. Flyway crea las tablas al arrancar el backend.

### Backend

Desde `backend/`, con `DB_PASSWORD` igual a la contraseña del `.env`:

```powershell
$env:DB_PASSWORD="tu-contraseña"
$env:JWT_SECRET="tu-secreto-en-base64"
.\mvnw spring-boot:run
```

Para comprobar que funciona: `http://localhost:8080/api/info` y `http://localhost:8080/actuator/health`.

| Variable | Por defecto |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5433/dym` |
| `DB_USERNAME` | `dym` |
| `DB_PASSWORD` | sin valor; obligatoria |
| `JWT_SECRET` | sin valor; obligatoria (genera una con `openssl rand -base64 32`) |

### Frontend

Desde `frontend/`, con el backend arrancado:

```powershell
npm install
npm start
```

La app queda en `http://localhost:4200`. Las llamadas a `/api` se redirigen al backend (`localhost:8080`) mediante `src/proxy.conf.json`.

### Tests

| Parte | Dónde | Comando | Necesita |
| --- | --- | --- | --- |
| Backend | `backend/` | `.\mvnw test` | Docker Desktop abierto (Testcontainers) |
| Frontend | `frontend/` | `npx ng test --watch=false` | Nada |
