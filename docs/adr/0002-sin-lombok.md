# ADR-0002: Sin Lombok; records y Java estándar

- **Estado:** Aceptada
- **Fecha:** 2026-12-21

## Contexto

Lombok genera getters, setters, constructores y builders con anotaciones, y es habitual en proyectos Spring. Desde Java 16, los records cubren los objetos de datos inmutables sin dependencias. Lombok se integra en el compilador, necesita soporte en el IDE y ha requerido versiones nuevas con cada JDK nuevo.

## Decisión

No usamos Lombok. Los DTO y objetos de valor son records. Las entidades JPA son clases normales con el código escrito o generado por el IDE. La inyección de dependencias se hace por constructor, escrito a mano.

## Consecuencias

- Sin dependencias extra ni plugins de IDE, y sin riesgo al subir de versión de Java.
- El código muestra lo que hace, sin "magia" de anotaciones.
- Las entidades JPA llevan más código repetitivo.
- Si ese código empieza a pesar, se reevaluará en un nuevo ADR.
