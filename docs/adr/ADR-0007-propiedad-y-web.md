# ADR-0007 — Propiedad, web y distribución

- **Estado:** Aceptado
- **Fecha:** 2026-12-11
- **Fase:** 0

## Contexto

YukiTeka es un proyecto propietario. La web se desarrollará después de estabilizar Android y se distribuirá con Docker. La publicidad se añadirá en una fase posterior. El usuario ha fijado el correo de contacto y ha pedido no crear el proyecto React todavía.

## Decisión

- El proyecto es propietario; no se crea `LICENSE`.
- No se concede licencia de reutilización, modificación ni distribución.
- Las dependencias de terceros conservan sus licencias y se revisarán antes de publicar.
- La web será React + TypeScript + Vite.
- La web compartirá el contrato JSON, no el código Kotlin.
- La web se crea en la Fase 6; en la Fase 1 solo `web/README.md`.
- La distribución web usa Docker + Nginx en la Fase 7.
- La publicidad usa AdMob con banners adaptativos y UMP en la Fase 5.
- La valoración personal nunca se rellena desde APIs externas.
- El contacto público es `nagasiaes@gmail.com`; no es un secreto y no se incluye en código innecesario.
- No se crea repositorio remoto ni se publica sin autorización explícita.

## Alternativas consideradas

1. **Licencia open source:** descartada por decisión del usuario.
2. **Servidor propio para la web:** añade infraestructura y contradice el diseño sin servidor de datos.
3. **Crear la web en la Fase 1:** descartado; primero se estabiliza Android.
4. **Publicidad desde el inicio:** descartado; se añade en la Fase 5.

## Consecuencias

- La web es un cliente independiente que debe mantener el mismo contrato.
- La distribución requiere configuración de OAuth y HTTPS.
- La publicidad se aísla de la lógica de negocio.
- Las licencias de terceros deben revisarse antes de publicar.
- El correo de contacto aparece solo donde aporta valor.

## Referencias

- `docs/ARCHITECTURE.md`
- `docs/SECURITY_PRIVACY.md`
- `docs/ROADMAP.md`
- `docs/DECISIONS.md`
