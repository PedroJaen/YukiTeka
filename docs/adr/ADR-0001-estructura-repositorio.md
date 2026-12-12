# ADR-0001 — Estructura del repositorio y módulos

- **Estado:** Aceptado
- **Fecha:** 2026-12-11
- **Fase:** 0

## Contexto

YukiTeka tendrá una aplicación Android y una aplicación web. Android debe compartir lógica de dominio y contrato de datos. La web usará TypeScript. El proyecto debe mantener el dominio independiente de Android siempre que sea posible.

## Decisión

- La raíz de Gradle está en `mobile/`, separada de `web/`.
- Se usan dos módulos:
  - `:app:shared`: Kotlin/JVM puro, con dominio, validaciones y DTOs JSON.
  - `:app:android`: aplicación Android con Compose, Room y adaptadores de plataforma.
- `:app:shared` no depende de Android.
- La web vivirá en `web/` y compartirá el contrato JSON de `schemas/`, no el código Kotlin.
- La documentación vive en `docs/` y los esquemas en `schemas/`.

## Alternativas consideradas

1. **Un único módulo Android:** más simple al principio, pero mezcla dominio y plataforma y dificulta las pruebas JVM.
2. **Kotlin Multiplatform:** compartiría código con la web solo si la web usara Kotlin/JS; no es el caso.
3. **Módulos por capa (`domain`, `data`, `ui`):** más granular, pero innecesario para el tamaño actual.

## Consecuencias

- El dominio se prueba sin emulador.
- La web no reutiliza código Kotlin; debe implementar el mismo contrato.
- El contrato JSON se convierte en la pieza crítica de interoperabilidad.
- La estructura debe crearse en la Fase 1; en la Fase 0 solo se documenta.

## Actualización (2026-12-12)

Durante la Fase 1 el proyecto Android se movió a `mobile/` para separarlo de `web/` dentro del mismo repositorio. La raíz de Gradle, el wrapper y los módulos `:app:shared` y `:app:android` viven ahora dentro de `mobile/`. Los comandos de Gradle se ejecutan desde esa carpeta. Los nombres de los módulos no cambian.

## Referencias

- `docs/ARCHITECTURE.md`
- `docs/DATA_MODEL.md`
- `docs/JSON_FORMAT.md`
