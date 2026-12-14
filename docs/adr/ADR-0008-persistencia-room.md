# ADR-0008 — Persistencia local con Room

- **Estado:** Aceptado
- **Fecha:** 2026-12-12
- **Fase:** 2

> **Actualización (2026-12-13):** ADR-0009 eleva la base de datos a la versión 2 con migración `1 → 2` y añade `kind`, `totalPublished`, `unitsJson` y `collectionId`. Las decisiones de este ADR sobre el esquema híbrido, la búsqueda y los timestamps siguen vigentes.

## Contexto

La Fase 2 necesita una biblioteca local funcional sin sincronización. El dominio ya define `Publication`, `PublicationDraft`, consultas y validaciones. Había que decidir cómo representar en SQLite campos escalares, colecciones, búsqueda Unicode, timestamps y metadatos de sincronización futura, manteniendo el modelo de dominio independiente de Android.

## Decisión

Se usa Room 2.8.5 con KSP y una tabla `publications` con esquema híbrido:

- Columnas reales para los campos consultables, filtrables u ordenables.
- Columnas JSON internas (`authorsJson`, `tagsJson`, `customFieldsJson`, `coverJson`) para colecciones y objetos anidados.
- `searchText` y `titleSort` como valores derivados y normalizados; el texto original se conserva.
- Timestamps en texto RFC3339 y columnas `*AtMillis` derivadas para ordenar.
- Metadatos de sincronización desde la versión 1: `revision`, `lastModifiedBy`, `deletedAt` y `conflictOf`.
- Índices en `updatedAtMillis`, `createdAtMillis`, `titleSort`, `type`, `status` y `deletedAtMillis`.

Las decisiones asociadas son:

- **D-032:** esquema híbrido y exportación del esquema.
- **D-033:** borrado lógico con tombstones; no hay borrado físico en esta fase.
- **D-034:** timestamps RFC3339 más milisegundos derivados, con actualizaciones monotónicas.

La normalización de búsqueda aplica `NFD`, elimina diacríticos solo en latino, griego y cirílico, conserva las marcas de árabe, hebreo y escrituras índicas, recompone con `NFC`, pasa a minúsculas con `Locale.ROOT` y colapsa espacios. La consulta divide el texto en tokens y exige que todos coincidan. El `LIKE` escapa `\`, `%` y `_`; filtros y orden usan parámetros y enums cerrados.

Las escrituras pasan por `PublicationService`, que valida y asigna identidad, revisión y timestamps. El repositorio solo persiste registros ya validados. El borrado lógico conserva el registro para una futura propagación.

El esquema se exporta a `mobile/app/android/schemas/com.yukiteka.android.data.local.YukiTekaDatabase/1.json`. El plugin de Room lo copia a los assets de androidTest para validar la creación de la versión 1 con `MigrationTestHelper`.

## Alternativas consideradas

1. **Serializar toda la publicación en una sola columna JSON:** sencillo, pero impide filtrar y ordenar en SQL y obliga a cargar todo en memoria.
2. **Tablas normalizadas para autores y etiquetas:** más purista, pero añade complejidad y migraciones que la Fase 2 no necesita.
3. **Guardar solo texto normalizado:** descartado porque destruiría la información original del usuario.
4. **Borrado físico:** descartado porque impediría propagar borrados en la Fase 3.
5. **Timestamps solo como milisegundos:** descartado porque el contrato JSON usa RFC3339 y se perdería legibilidad en la base local.

## Consecuencias

- El dominio sigue sin depender de Android; los mappers traducen entre `Publication`, `PublicationEntity` y los DTOs JSON.
- Las consultas son parametrizadas y el orden procede de un enum cerrado.
- La primera versión del esquema no tiene migración histórica. La prueba actual valida que el esquema v1 exportado se puede crear; la primera migración real se añadirá con el primer cambio de esquema.
- La búsqueda preserva árabe, hebreo y escrituras índicas, pero no implementa tokenización lingüística avanzada.
- Los datos de demostración viven solo en `src/debug` y nunca se insertan en release.

## Referencias

- `docs/ARCHITECTURE.md`
- `docs/DATA_MODEL.md`
- `docs/BUILD.md`
- `docs/TESTING.md`
- `docs/DECISIONS.md`
