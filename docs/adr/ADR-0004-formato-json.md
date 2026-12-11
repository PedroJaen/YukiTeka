# ADR-0004 — Formato JSON versionado

- **Estado:** Aceptado
- **Fecha:** 2026-12-11
- **Fase:** 0

## Contexto

Android y web deben compartir la biblioteca a través de Google Drive sin un servidor propio. El formato debe ser legible, versionado, validable y capaz de evolucionar sin romper datos existentes.

## Decisión

- Un único documento `library.json` en `appDataFolder`.
- JSON UTF-8 con un sobre que incluye:
  - `format` constante `yukiteka-library`.
  - `schemaVersion`.
  - `minReaderVersion`.
  - `libraryId`.
  - `generator`.
  - `createdAt` y `updatedAt`.
  - `checksum` SHA-256 opcional.
  - `publications`.
- JSON Schema 2020-12 en `schemas/library.schema.json`.
- Serialización canónica para el checksum.
- Borrados lógicos mediante `deletedAt`.
- Copias de conflicto con `conflictOf`.
- Un cliente no escribe versiones que no puede interpretar.
- Los campos desconocidos se conservan al reescribir.
- No se comparte SQLite ni un formato binario.

## Alternativas consideradas

1. **JSON Lines o un archivo por publicación:** más escrituras pequeñas, pero multiplica los conflictos y la complejidad.
2. **SQLite en Drive:** no es seguro para escritura concurrente ni para clientes distintos.
3. **Formato binario (protobuf, CBOR):** eficiente, pero difícil de inspeccionar y de implementar en la web sin compartir código.
4. **Sin versión de esquema:** imposible evolucionar con seguridad.
5. **Última modificación gana a nivel de archivo:** perdería datos.

## Consecuencias

- El documento completo se reescribe; se medirá el rendimiento con bibliotecas grandes.
- El checksum detecta corrupción, pero no autentica.
- La migración de esquema es una operación crítica y se prueba con fixtures.
- La web debe implementar el mismo contrato en TypeScript.

## Referencias

- `docs/JSON_FORMAT.md`
- `docs/DATA_MODEL.md`
- `schemas/library.schema.json`
- `schemas/examples/library.example.json`
