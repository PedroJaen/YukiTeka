# Formato JSON de YukiTeka

> **Estado:** Fases 1, 2 y 2b aprobadas. El contrato está en versión 2 y existe serialización en `:app:shared`; el ejemplo se valida contra el esquema en pruebas JVM. La escritura remota de `library.json` en `appDataFolder` está implementada en la rama de Fase 3 y probada con HTTP simulado; la importación real sigue pendiente. La compatibilidad Android/web de `appDataFolder` no está validada.

## 1. Propósito

El formato JSON es el contrato de intercambio entre la aplicación Android y la futura aplicación web. Ambos clientes guardan la biblioteca en la carpeta privada `appDataFolder` de Google Drive como un único documento JSON.

El formato no depende de Kotlin ni de TypeScript. La fuente de verdad formal es:

- `schemas/library.schema.json` (JSON Schema 2020-12).
- `docs/DATA_MODEL.md` (modelo y reglas de negocio).

## 2. Codificación

- Codificación UTF-8 sin BOM.
- Los textos se almacenan en Unicode, sin escapes innecesarios.
- Los finales de línea del archivo son LF.
- El archivo se escribe completo y de forma atómica: primero en un archivo temporal y después se reemplaza el contenido remoto.
- No se usa JSON Lines ni NDJSON.

## 3. Estructura del documento

```json
{
  "format": "yukiteka-library",
  "schemaVersion": 2,
  "minReaderVersion": 2,
  "libraryId": "0f0f5c4e-4b1a-4b7e-9c6a-2f6d0f1a9b3c",
  "generator": {
    "app": "ANDROID",
    "version": "0.1.0"
  },
  "createdAt": "2026-12-11T10:00:00Z",
  "updatedAt": "2026-12-11T10:15:30Z",
  "checksum": {
    "algorithm": "sha256",
    "value": "0000000000000000000000000000000000000000000000000000000000000000"
  },
  "publications": []
}
```

El campo `checksum` es opcional. El ejemplo anterior usa un valor de relleno solo para ilustrar la forma; un valor real debe calcularse sobre el contenido.

### 3.1. Publicaciones sueltas y colecciones

Cada elemento de `publications` incluye `kind`:

- `SINGLE`: publicación suelta, incluido un especial separado.
- `COLLECTION`: revista o colección con volúmenes y extras.

Campos adicionales de la versión 2:

| Campo | Tipo | Aplica a | Descripción |
|---|---|---|---|
| `kind` | enum | Todas | Obligatorio: `SINGLE` o `COLLECTION` |
| `totalPublished` | integer ≥ 1 | `COLLECTION` | Total publicado, editable y creciente |
| `units` | array<`PublicationUnit`> | `COLLECTION` | Volúmenes y extras con propiedad, formatos y estado |
| `collectionId` | UUID | `SINGLE` | Colección a la que pertenece un especial separado |

Cada `PublicationUnit` contiene:

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `label` | string 1–64 | Sí | Número o nombre de la unidad |
| `type` | enum | No | `MAIN` (cuenta para el total) o `EXTRA` |
| `owned` | boolean | No | El usuario tiene la unidad |
| `formats` | array<`UnitFormat`> | No | `PHYSICAL`, `DIGITAL` o ambos; vacío si no se posee |
| `status` | enum `ReadingStatus` | No | Estado de lectura de la unidad |

Reglas que aplica el esquema:

- Un `SINGLE` no puede declarar `totalPublished` ni `units`.
- Una `COLLECTION` no puede declarar `collectionId`.
- Los formatos son por unidad y se serializan en orden de enum para no alterar el checksum según el orden de inserción.
- Los volúmenes faltantes no se serializan: se derivan al leer la colección.
- El estado de la colección se deriva de las unidades y debe coincidir con el resumen; ver `docs/DATA_MODEL.md`.

## 4. Versionado

### 4.1. Campos de versión

- `schemaVersion`: versión del esquema usada por el escritor.
- `minReaderVersion`: versión mínima de lector capaz de interpretar el documento sin pérdida.

En la versión 1, ambos valían `1`. En la versión 2, ambos valen `2`: la versión 2 añade `kind`, `totalPublished`, `units` y `collectionId`, y un lector de la versión 1 no puede interpretarlos sin pérdida.

### 4.2. Reglas

1. Un lector que solo soporta la versión `N` puede leer documentos con `minReaderVersion ≤ N`.
2. Si `minReaderVersion > N`, el cliente abre el documento en **modo solo lectura** y avisa al usuario.
3. Un cliente nunca escribe un documento que no puede interpretar por completo.
4. Si un cliente lee una versión superior pero compatible, conserva los campos que no entiende.
5. Los cambios incompatibles incrementan `schemaVersion` y `minReaderVersion`.
6. Los cambios compatibles incrementan solo `schemaVersion` cuando sea necesario.

### 4.3. Migraciones

- Las migraciones se aplican en memoria al leer y se escriben en el nuevo formato al guardar.
- Antes de migrar, se crea una copia de seguridad con el formato anterior.
- Las migraciones deben ser deterministas y probadas con fixtures de cada versión.
- No se migra un documento si la migración no puede completarse sin pérdida.

## 5. Serialización canónica

El checksum necesita una representación determinista. La serialización canónica se define así:

1. Codificación UTF-8.
2. Sin espacios ni saltos de línea insignificantes.
3. Claves de objeto ordenadas por punto de código Unicode ascendente.
4. Arrays en el orden significativo del modelo. No se reordenan `authors`, `tags` ni `publications`.
5. Cadenas con el mínimo escape necesario; se escapan `"`, `\` y los caracteres de control.
6. Números sin ceros a la izquierda, sin `+` y sin exponente cuando no sea necesario.
7. Sin campos con valor `undefined` (no existen en JSON).
8. El checksum se calcula sobre el valor de `publications` serializado de forma canónica, no sobre el documento completo.

Los escritores pueden producir JSON legible (con indentación) para depuración. El checksum se calcula siempre sobre la forma canónica, no sobre el texto del archivo.

## 6. Checksum

```json
"checksum": {
  "algorithm": "sha256",
  "value": "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
}
```

- Algoritmo: SHA-256.
- Entrada: serialización canónica de `publications`.
- Salida: 64 caracteres hexadecimales en minúsculas.
- El checksum detecta corrupción y sirve para comparar contenido.
- El checksum **no** es una firma digital ni aporta autenticidad.
- Si el checksum no coincide, el cliente no sobrescribe el documento remoto y muestra un error.

## 7. Tombstones

Un borrado no elimina el registro del array. Se marca con `deletedAt`:

```json
{
  "id": "5b0f6a2e-1c3d-4e5f-8a9b-0c1d2e3f4a5b",
  "title": "Publicación eliminada",
  "authors": [],
  "type": "BOOK",
  "status": "UNREAD",
  "createdAt": "2026-12-01T09:00:00Z",
  "updatedAt": "2026-12-11T10:15:30Z",
  "revision": 4,
  "deletedAt": "2026-12-11T10:15:30Z"
}
```

Reglas:

- Un tombstone conserva `id`, `createdAt`, `updatedAt`, `revision` y `deletedAt`.
- El resto de campos puede conservarse para diagnóstico, pero no se muestra en la interfaz.
- Los tombstones se purgan solo con una política explícita y tras confirmar que todos los clientes conocidos los han visto. Esa política se definirá en la Fase 3.
- Un registro borrado no se reutiliza con el mismo `id`.

## 8. Copias de conflicto

Cuando dos clientes modifican el mismo registro sin sincronizar, no se aplica «la última modificación gana». Se conservan ambas versiones:

- La versión remota conserva el `id` original.
- La versión local se guarda como un registro nuevo con `id` nuevo y `conflictOf` apuntando al original.
- El título de la copia se marca en la interfaz, por ejemplo `Título (conflicto)`.
- Ambas versiones son visibles y editables.
- El usuario decide cuál conservar o si fusiona manualmente.

Ejemplo:

```json
{
  "id": "d2f1b7c4-8e9a-4b3d-a1c2-5e6f7a8b9c0d",
  "title": "El nombre del viento (conflicto)",
  "conflictOf": "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
  "authors": ["Patrick Rothfuss"],
  "type": "BOOK",
  "status": "READING",
  "createdAt": "2026-12-11T10:12:00Z",
  "updatedAt": "2026-12-11T10:12:00Z",
  "revision": 1,
  "lastModifiedBy": "android-device-a"
}
```

La lógica completa está en `docs/SYNC.md`.

## 9. Campos desconocidos y compatibilidad

- La versión 2 del esquema es estricta: todos los objetos usan `additionalProperties: false`.
- El decodificador de la versión 2 rechaza las propiedades desconocidas en lugar de descartarlas en silencio.
- Leer y reescribir un documento no debe perder datos.
- Un lector de la versión 1 que encuentre un documento con `minReaderVersion` 2 debe abrirlo en solo lectura y no reescribirlo.
- Si una versión futura introduce campos nuevos y mantiene `minReaderVersion` en 2, el lector de la versión 2 deberá conservarlos mediante un mapa de campos adicionales antes de reescribir.
- Esa conservación se implementará junto con la primera versión compatible que la necesite; no se simula ahora.
- La compatibilidad se gestiona por `schemaVersion` y `minReaderVersion`, no relajando el esquema de la versión actual.

## 10. Importación y exportación

### 10.1. Exportación

- Genera un documento completo y válido.
- Incluye tombstones y copias de conflicto.
- Incluye `checksum`.
- Usa un nombre de archivo con fecha UTC, por ejemplo `yukiteka-library-2026-12-11.json`.
- No incluye tokens, credenciales ni rutas locales.

### 10.2. Importación

1. Leer y validar sintaxis JSON.
2. Validar contra el esquema de la versión indicada.
3. Comprobar `minReaderVersion`.
4. Verificar `checksum` si existe.
5. Detectar `id` duplicados.
6. Mostrar un resumen antes de aplicar cambios.
7. No sobrescribir la biblioteca local sin confirmación explícita.
8. Guardar una copia de seguridad antes de importar.

La importación nunca debe dejar la biblioteca en un estado parcial.

## 11. Ejemplo completo

`schemas/examples/library.example.json` contiene un documento de ejemplo con:

- Varias publicaciones de distintos tipos.
- Autores múltiples.
- Fechas de publicación parciales.
- Unicode en varios alfabetos.
- Una valoración personal.
- Etiquetas y campos personalizados.
- Una copia de conflicto.
- Un tombstone.
- Una colección con total publicado, volúmenes `MAIN` y un `EXTRA`.
- Un especial separado con `collectionId` que apunta a la colección.

El ejemplo tiene 7 publicaciones. Es ilustrativo y no contiene datos personales reales.

## 12. Validación

Ejecutado en Fase 0:

- El esquema y el ejemplo son JSON sintácticamente válidos (`ConvertFrom-Json`).
- El ejemplo se validó formalmente contra el esquema con `ajv-cli` 5 y `ajv-formats` 3, draft 2020-12, y el resultado fue **válido**.

Ejecutado en Fase 1:

- La validación se incorporó a `:app:shared` como prueba JVM automatizada con `com.networknt:json-schema-validator` 3.0.9 y dialecto 2020-12.
- `JsonSchemaValidationTest` comprueba los casos válidos e inválidos del contrato. En la ampliación se añadieron casos de colecciones, unidades y combinaciones `SINGLE`/`COLLECTION`.
- `LibraryJsonTest` comprueba la serialización, el rechazo de JSON inválido o no soportado, la estabilidad del checksum y el recorrido completo de colecciones.

Ejecutado en la ampliación del modelo (2026-12-13):

- Resultado real: 84 pruebas JVM, 0 fallos (`JsonSchemaValidationTest` 7, `LibraryJsonTest` 13, `PublicationValidatorTest` 26, entre otras).
- El ejemplo de 7 publicaciones con colección y especial separado se valida contra `schemas/library.schema.json`.

## 13. Decisiones relacionadas

- ADR-0004: formato JSON versionado.
- ADR-0005: conflictos de sincronización.
- ADR-0009: colecciones, volúmenes y formatos físico/digital.
- `docs/DATA_MODEL.md`: modelo de dominio.
- `docs/SYNC.md`: uso del archivo en Drive.
