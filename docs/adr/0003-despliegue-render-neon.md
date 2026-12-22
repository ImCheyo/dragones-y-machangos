# ADR-0003: Entorno de test en Render y Neon

- **Estado:** Aceptada
- **Fecha:** 2026-12-22

## Contexto

El proyecto tiene que ser gratuito. Render no tiene un entorno nativo de Java y su plan gratuito ofrece 0,1 CPU y 512 MB, y duerme los servicios tras 15 minutos sin uso. Neon ofrece PostgreSQL 18 gratuito y también suspende el cómputo tras 5 minutos sin uso. El frontend y el backend tienen orígenes distintos, así que el navegador bloquearía las llamadas sin CORS o sin un proxy.

## Decisión

- La infraestructura se describe en `render.yaml` (Blueprint), versionado y revisado en PR como el código.
- El backend se despliega como imagen Docker multi-etapa; el frontend, como sitio estático servido por CDN. Los dos en Frankfurt, como Neon.
- El sitio estático reescribe `/api/*` al backend, así que el navegador ve un único origen y el código usa rutas relativas, igual que en local con el proxy de Angular.
- Despliegue automático solo si pasan los checks (`checksPass`) y solo del servicio cuya carpeta cambió (`rootDir`).
- Conexión directa a Neon, sin pooler, con la URL sin credenciales: usuario y contraseña van en variables separadas, como secretos.
- El health check usa el grupo `readiness`, que no depende de la base de datos.

## Consecuencias

- Cero coste, y la configuración del entorno queda escrita y revisada.
- Sin CORS y sin URLs de servidor en el código del frontend.
- Nada en rojo llega a test.
- Arranque en frío de ~1,5 minutos tras 15 minutos sin uso: Spring tarda unos 65 s en arrancar con 0,1 CPU. La reescritura de `/api` mantiene la petición abierta mientras tanto, sin devolver error. Se estudiará la caché AOT de Java 25 en una issue aparte.
- Dependemos de que la reescritura de Render funcione como proxy. Si diera problemas, la alternativa es CORS en el backend.
- Los secretos se introducen a mano una vez por entorno, y al rotarlos hay que actualizarlos en Render.
- Los cambios solo en documentación no redespliegan nada.
