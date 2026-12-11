# ADR-0003 — Modelo de datos

- **Estado:** Aceptado
- **Fecha:** 2026-12-11
- **Fase:** 0

## Contexto

La biblioteca debe cubrir libros, cómics, mangas, revistas y otras publicaciones con un modelo común. El usuario ha fijado varias decisiones: autores como lista, editorial y volumen como texto, valoración opcional de 1 a 5, cuatro estados de lectura, fechas UTC y fechas de publicación parciales.

## Decisión

- Autores como `authors: string[]`.
- Editorial como texto libre (`publisher`).
- Volumen como texto libre (`volume`) para admitir `1`, `2`, `3.5`, `Omnibus`.
- Valoración personal `rating`: entero 1–5 o `null`.
- Estados: `UNREAD`, `READING`, `READ`, `ABANDONED`.
- `createdAt` y `updatedAt` en UTC.
- `publicationDate` como objeto parcial `{ year, month?, day? }`.
- `status` y `type` como enumeraciones estables.
- `customFields` para datos adicionales.
- Metadatos de sincronización desde la primera versión: `revision`, `lastModifiedBy`, `deletedAt`, `conflictOf`.
- La valoración personal nunca se rellena desde APIs externas.

## Alternativas consideradas

1. **Autores como una sola cadena:** más simple, pero impide estructurar y filtrar por autor.
2. **Editorial y volumen normalizados:** exigiría catálogos externos y no cubre casos reales como `Omnibus`.
3. **Volumen numérico:** rompe con `3.5` y ediciones especiales.
4. **Fecha de publicación obligatoria y completa:** no refleja publicaciones sin día o mes conocido.
5. **Estado libre:** dificulta filtros y estadísticas.
6. **Sin metadatos de sync hasta la Fase 3:** obligaría a migrar todos los registros.

## Consecuencias

- El modelo es flexible y cubre los tipos previstos.
- La validación debe comprobar fechas parciales y enumeraciones.
- La búsqueda y ordenación se diseñan para texto Unicode.
- Los datos bibliográficos y personales se separan conceptualmente.
- El esquema JSON debe reflejar exactamente estas reglas.

## Referencias

- `docs/DATA_MODEL.md`
- `schemas/library.schema.json`
- `docs/DECISIONS.md`
