# ADR-0001: Un solo repositorio para todo el proyecto

- **Estado:** Aceptada
- **Fecha:** 2026-12-21

## Contexto

El proyecto tiene frontend (Angular), backend (Spring Boot) e infraestructura. Lo desarrolla una sola persona, que suele cambiar la API y su pantalla a la vez.

## Decisión

Todo vive en un único repositorio (monorepo), con una carpeta por aplicación.

## Consecuencias

- Un cambio que toca la API y la pantalla va en un solo PR.
- Cada aplicación tiene su propio pipeline, que solo se ejecuta si cambia su carpeta.
- Si algún día hubiera equipos separados, habría que replantearlo.
