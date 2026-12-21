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
| `backend/` | API en Spring Boot (próximamente) |
| `frontend/` | App en Angular (próximamente) |
| `docs/adr/` | Decisiones de arquitectura |
| `.github/workflows/` | Pipelines de CI/CD (próximamente) |

## Desarrollo en local

### Requisitos

- Java 25 (Eclipse Temurin)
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
.\mvnw spring-boot:run
```

Para comprobar que funciona: `http://localhost:8080/api/info` y `http://localhost:8080/actuator/health`.

| Variable | Por defecto |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5433/dym` |
| `DB_USERNAME` | `dym` |
| `DB_PASSWORD` | sin valor; obligatoria |

### Tests

```powershell
.\mvnw test
```

Necesitan Docker Desktop abierto: Testcontainers levanta un PostgreSQL desechable para cada ejecución.
