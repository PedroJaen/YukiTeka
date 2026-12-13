# Modelo de datos de YukiTeka

> **Estado:** Fase 1 aprobada y Fase 2 en revisión. El modelo está implementado en `:app:shared` como dominio puro, con validaciones y sin dependencia de Android. La persistencia local Room y el CRUD están implementados en el cliente Android; la sincronización todavía no existe. La ampliación de colecciones, volúmenes y formatos físico/digital está implementada en la rama `app/Modelo-Colecciones`, pendiente de aprobación, y elevó el contrato a la versión 2. Este documento es la referencia del dominio y debe mantenerse alineado con `schemas/library.schema.json`.

## 1. Principios

- Una publicación es la unidad básica de la biblioteca.
- El modelo es común para libros, cómics, mangas, revistas y otras publicaciones.
- Los campos específicos de un tipo se resuelven con datos opcionales y `customFields`, sin crear modelos incompatibles.
- El modelo distingue datos bibliográficos de datos personales del usuario.
- La valoración personal nunca se rellena desde una API externa.
- Los textos se almacenan en Unicode (UTF-8) sin asumir alfabeto latino.
- Las fechas de creación y modificación son UTC.
- Las fechas de publicación admiten precisión parcial (año, año-mes o fecha completa).
- Todos los registros incluyen metadatos de sincronización desde la primera versión.
- Los borrados son lógicos (tombstones) para poder propagarse entre dispositivos.

## 2. Entidad `Publication`

| Campo | Tipo | Obligatorio | Descripción | Validación |
|---|---|---|---|---|
| `id` | string (UUID) | Sí | Identificador único e inmutable de la publicación | UUID versión 4 o compatible, minúsculas recomendadas |
| `title` | string | Sí | Título principal | 1–512 caracteres tras `trim`; no vacío |
| `originalTitle` | string | No | Título original si difiere del mostrado | Máx. 512 caracteres |
| `authors` | array<string> | Sí | Autores, guionistas, dibujantes u otros responsables | Elementos no vacíos, máx. 256 caracteres cada uno; sin duplicados exactos |
| `publisher` | string | No | Editorial o entidad publicadora | Máx. 256 caracteres |
| `volume` | string | No | Volumen, número o edición | Texto libre: `1`, `2`, `3.5`, `Omnibus`, `Especial` |
| `publicationDate` | `PartialDate` | No | Fecha de publicación | Ver sección 3 |
| `type` | enum `PublicationType` | Sí | Tipo de publicación | `BOOK`, `COMIC`, `MANGA`, `MAGAZINE`, `OTHER` |
| `language` | string (BCP-47) | No | Idioma de la publicación | Etiqueta BCP-47 válida, p. ej. `es`, `en`, `ja`, `zh-Hant`, `ru` |
| `isbn` | string | No | ISBN-10 o ISBN-13 | Dígitos, guiones y `X`; 10 o 13 dígitos significativos |
| `issn` | string | No | ISSN de revistas y publicaciones periódicas | 8 caracteres significativos, último puede ser `X` |
| `pageCount` | integer | No | Número de páginas | ≥ 1 |
| `description` | string | No | Sinopsis o descripción | Máx. 10 000 caracteres |
| `notes` | string | No | Notas personales del usuario | Máx. 20 000 caracteres |
| `cover` | `Cover` | No | Portada de la publicación | Ver sección 5 |
| `status` | enum `ReadingStatus` | Sí | Estado de lectura | `UNREAD`, `READING`, `READ`, `ABANDONED` |
| `rating` | integer \| null | No | Valoración personal de 1 a 5 | Entero 1–5 o `null` |
| `tags` | array<string> | No | Etiquetas personales | Elementos no vacíos, máx. 64 caracteres; sin duplicados exactos |
| `customFields` | object<string,string> | No | Campos adicionales definidos por el usuario | Claves no vacías; valores de hasta 2 000 caracteres |
| `createdAt` | string (date-time UTC) | Sí | Fecha de creación | RFC 3339 con sufijo `Z` |
| `updatedAt` | string (date-time UTC) | Sí | Última modificación | RFC 3339 con sufijo `Z`; ≥ `createdAt` |
| `revision` | integer | Sí | Número de revisión lógica del registro | ≥ 1; se incrementa en cada escritura local |
| `lastModifiedBy` | string | No | Identificador del dispositivo o cliente que modificó | Máx. 128 caracteres; no contiene datos personales |
| `deletedAt` | string \| null | No | Marca de borrado lógico | Fecha UTC o `null` |
| `conflictOf` | string (UUID) \| null | No | Publicación original de la que esta es copia de conflicto | UUID existente o `null` |
| `kind` | enum `PublicationKind` | Sí | Publicación suelta o colección | `SINGLE`, `COLLECTION` |
| `totalPublished` | integer \| null | No | Total de volúmenes publicados de una colección | ≥ 1; solo en `COLLECTION`; puede crecer |
| `units` | array<`PublicationUnit`> | No | Volúmenes y extras que el usuario tiene o le faltan | Solo en `COLLECTION`; etiquetas únicas |
| `collectionId` | string (UUID) \| null | No | Colección a la que pertenece un especial separado | UUID de una `COLLECTION` existente; solo en `SINGLE` |

### 2.1. Notas sobre los campos

- `id` se genera en el cliente que crea la publicación y no cambia aunque se sincronice en otro dispositivo.
- `title` es el único campo de texto estrictamente obligatorio además de `status`.
- `authors` puede ser una lista vacía para publicaciones sin autor identificable, pero el campo debe existir.
- `publisher` y `volume` son texto libre por decisión explícita: no se normalizan a catálogos externos ni se convierten a números.
- `description` y `notes` son campos distintos: `description` es bibliográfica; `notes` es personal.
- `rating` es estrictamente personal. Ninguna integración externa puede escribirlo.
- `customFields` no sustituye a los campos principales; se usa para información adicional del usuario.
- Los campos desconocidos por una versión del cliente deben conservarse al reescribir el documento, aunque no se muestren en la interfaz.

### 2.2. Colecciones y unidades

Una publicación `COLLECTION` representa una revista o colección completa. Sus volúmenes y extras se describen con `PublicationUnit`:

| Campo | Tipo | Obligatorio | Descripción | Validación |
|---|---|---|---|---|
| `label` | string | Sí | Número o nombre del volumen | 1–64 caracteres tras `trim`; no vacío; único dentro de la colección |
| `type` | enum `UnitType` | No | Volumen principal o extra | `MAIN`, `EXTRA`; por defecto `MAIN` |
| `owned` | boolean | No | El usuario tiene la unidad | Por defecto `true` |
| `formats` | array<`UnitFormat`> | No | Formatos poseídos | `PHYSICAL`, `DIGITAL`; sin duplicados; vacío si `owned = false` |
| `status` | enum `ReadingStatus` | No | Estado de lectura de la unidad | Por defecto `UNREAD` |

Reglas:

- Un registro `SINGLE` no puede declarar `totalPublished` ni `units`.
- Una `COLLECTION` no puede declarar `collectionId`.
- Los `EXTRA` no cuentan para `totalPublished`; los `MAIN` numéricos sí.
- Si hay `totalPublished`, la etiqueta de un `MAIN` debe ser un entero positivo que no supere el total.
- Una unidad poseída debe declarar al menos un formato. Una unidad no poseída no declara formatos.
- El formato es por unidad: una colección puede tener un volumen físico y otro digital.
- Los volúmenes faltantes no se almacenan. Se derivan comparando los `MAIN` numéricos con `totalPublished`.
- El estado de la colección se deriva de las unidades y no se edita libremente. La prioridad está en la sección 4.6.
- Un especial puede ser una fila `EXTRA` dentro de la colección o una publicación `SINGLE` separada con `collectionId`. El usuario elige; no se duplica automáticamente.
- Cada idioma, edición o formato que deba mostrarse como tarjeta independiente es un registro propio. No se agrupa por obra.

## 3. Fechas

### 3.1. Fechas de sincronización

`createdAt`, `updatedAt` y `deletedAt` son fechas completas en UTC, en formato RFC 3339 con sufijo `Z`:

```text
2026-12-11T10:15:30Z
2026-12-11T10:15:30.123Z
```

No se almacenan con zona horaria local. La interfaz las convierte a la zona del dispositivo solo para mostrarlas.

### 3.2. Fechas de publicación parciales

`publicationDate` es un objeto `PartialDate`:

| Campo | Tipo | Obligatorio | Validación |
|---|---|---|---|
| `year` | integer | Sí | 1–9999 |
| `month` | integer | No | 1–12; requiere `year` |
| `day` | integer | No | 1–31; requiere `month`; debe ser válido para el mes y año |

Reglas:

- `{ "year": 1984 }` representa «1984».
- `{ "year": 1984, "month": 6 }` representa «junio de 1984».
- `{ "year": 1984, "month": 6, "day": 8 }` representa la fecha completa.
- No se permiten `month` sin `year` ni `day` sin `month`.
- Los días se validan contra el calendario real, incluidos los años bisiestos.
- No se usa una fecha ficticia como `1984-01-01` para representar un año desconocido.

## 4. Enumeraciones

### 4.1. `PublicationType`

| Valor | Uso |
|---|---|
| `BOOK` | Libros y novelas |
| `COMIC` | Cómics |
| `MANGA` | Mangas |
| `MAGAZINE` | Revistas y publicaciones periódicas |
| `OTHER` | Cualquier otra publicación |

Los valores se almacenan en inglés y en mayúsculas. La traducción se realiza en la capa de presentación.

### 4.2. `ReadingStatus`

| Valor | Significado |
|---|---|
| `UNREAD` | Pendiente de lectura |
| `READING` | En lectura |
| `READ` | Leído |
| `ABANDONED` | Abandonado |

No se añaden estados adicionales sin una decisión registrada.

### 4.3. `PublicationKind`

| Valor | Significado |
|---|---|
| `SINGLE` | Publicación suelta, incluido un especial separado |
| `COLLECTION` | Revista o colección con volúmenes y extras |

### 4.4. `UnitType`

| Valor | Significado |
|---|---|
| `MAIN` | Volumen numerado que cuenta para el total publicado |
| `EXTRA` | Especial, guía o número doble que no cuenta para el total |

### 4.5. `UnitFormat`

| Valor | Significado |
|---|---|
| `PHYSICAL` | El usuario posee la unidad en papel |
| `DIGITAL` | El usuario posee la unidad en formato digital |

Una unidad puede tener ambos formatos a la vez.

### 4.6. Resumen de estado de una colección

El estado de una colección se calcula siempre a partir de sus unidades con esta prioridad cerrada:

1. Sin unidades: `UNREAD`.
2. Todas las unidades tienen el mismo estado: ese estado.
3. Alguna unidad está `READING`: `READING`.
4. Alguna unidad está `READ`, aunque no sea la única: `READING`.
5. Mezcla de `UNREAD` y `ABANDONED`: `UNREAD`.

La interfaz permite aplicar un estado a todas las unidades a la vez y cambiar el estado de una unidad concreta. La validación exige que el `status` almacenado coincida con este resumen.

## 5. Portada (`Cover`)

Objeto opcional:

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `kind` | enum | Sí | `NONE`, `URL` o `EMBEDDED` |
| `url` | string (URI) | Si `kind = URL` | URL remota de la imagen |
| `fileName` | string | Si `kind = EMBEDDED` | Nombre del archivo de imagen almacenado junto a la biblioteca |

Reglas:

- `kind = NONE` no requiere más campos.
- `kind = URL` requiere `url` con esquema `https`.
- `kind = EMBEDDED` requiere `fileName` sin rutas absolutas ni `..`.
- Las imágenes embebidas se almacenarán en Drive en la Fase 3; el formato exacto se decidirá entonces.
- No se descargan imágenes externas sin acción del usuario.
- La ausencia de portada es válida.

## 6. Identificadores bibliográficos

- `isbn` acepta ISBN-10 e ISBN-13, con o sin guiones.
- `issn` acepta el formato de 8 caracteres, con o sin guion.
- La validación de dígito de control se implementará en el dominio y se probará con casos válidos e inválidos.
- Un identificador inválido no se guarda silenciosamente: se muestra un error de validación.
- Los identificadores no son claves primarias; `id` sigue siendo el identificador interno.

## 7. Unicode y búsqueda

- Todos los textos se almacenan en UTF-8.
- Se admite cualquier sistema de escritura: latino, cirílico, griego, árabe, hebreo, devanagari, han, kana, hangul, etc.
- La normalización de búsqueda se aplicará solo en índices derivados, no en el dato almacenado.
- Se normalizará a NFC para comparaciones cuando corresponda.
- La búsqueda debe ignorar mayúsculas y diacríticos de forma configurable, sin destruir el texto original.
- Las pruebas incluirán nombres en español, inglés, japonés, chino, ruso y árabe.

## 8. Datos personales frente a datos bibliográficos

| Dato | Origen | Editable por el usuario | Puede venir de una API externa |
|---|---|---|---|
| `title`, `authors`, `publisher`, `publicationDate`, `isbn`, `issn`, `pageCount`, `description` | Bibliográfico | Sí | Sí, con revisión previa |
| `status`, `rating`, `notes`, `tags`, `customFields` | Personal | Sí | **Nunca** |
| `cover` | Bibliográfico o personal | Sí | Sí, como sugerencia |
| `language` | Bibliográfico | Sí | Sí |
| `kind`, `totalPublished`, `units`, `collectionId` | Personal | Sí | **Nunca** |

Una API externa solo puede proponer datos. El usuario decide qué se guarda y puede corregir cualquier campo.

## 9. Metadatos de sincronización

Cada publicación incluye:

- `revision`: se incrementa en cada modificación local. Sirve para detectar cambios concurrentes.
- `updatedAt`: fecha UTC de la última modificación.
- `lastModifiedBy`: identificador opaco del cliente. No es un identificador de usuario ni un correo.
- `deletedAt`: borrado lógico. Un registro con `deletedAt` no se muestra, pero se conserva para propagar el borrado.
- `conflictOf`: si el registro es una copia de conflicto, apunta al `id` original.

Los metadatos no se muestran en la interfaz salvo en herramientas de diagnóstico.

## 10. Documento raíz

El archivo completo tiene esta estructura:

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `format` | string | Sí | Constante `yukiteka-library` |
| `schemaVersion` | integer | Sí | Versión del esquema; en esta versión, `2` |
| `minReaderVersion` | integer | Sí | Versión mínima de lector necesaria; en esta versión, `2` |
| `libraryId` | string (UUID) | Sí | Identificador estable de la biblioteca |
| `generator` | `Generator` | No | Aplicación y versión que escribieron el archivo |
| `createdAt` | string (date-time UTC) | Sí | Creación del documento |
| `updatedAt` | string (date-time UTC) | Sí | Última escritura del documento |
| `checksum` | `Checksum` | No | SHA-256 del contenido canónico de `publications` |
| `publications` | array<`Publication`> | Sí | Publicaciones, incluidas las copias de conflicto y los tombstones |

### 10.1. `Generator`

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `app` | enum | Sí | `ANDROID` o `WEB` |
| `version` | string | Sí | Versión de la aplicación, p. ej. `0.1.0` |

### 10.2. `Checksum`

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `algorithm` | string | Sí | Constante `sha256` |
| `value` | string | Sí | 64 caracteres hexadecimales en minúsculas |

El checksum se calcula sobre la serialización canónica de `publications`, sin incluir el propio campo `checksum`. Se usa para detectar corrupción y para comparar contenido, no como mecanismo de seguridad.

## 11. Reglas de validación transversales

1. Los identificadores `id` deben ser únicos en `publications`.
2. `updatedAt` no puede ser anterior a `createdAt`.
3. `revision` debe ser ≥ 1.
4. Una copia de conflicto (`conflictOf`) no puede apuntar a sí misma.
5. Los arrays `authors` y `tags` no contienen cadenas vacías ni duplicados exactos.
6. `rating` solo admite enteros de 1 a 5 o `null`.
7. `status` y `type` solo admiten los valores enumerados.
8. `publicationDate` respeta las reglas de precisión parcial.
9. Un registro con `deletedAt` no debe eliminarse físicamente del documento.
10. Los textos no se recortan de forma destructiva: se valida el valor con `trim` sin perder el contenido original.
11. `kind` es obligatorio y solo admite `SINGLE` o `COLLECTION`.
12. Un `SINGLE` no declarar `totalPublished` ni `units`; una `COLLECTION` no declara `collectionId`.
13. Las etiquetas de `units` son únicas dentro de cada colección y no se repiten tras `trim`.
14. Si existe `totalPublished`, cada `MAIN` numérico es un entero positivo que no lo supera; los `EXTRA` no cuentan.
15. Un `collectionId` debe apuntar a una publicación `COLLECTION` existente y distinta del propio `id`.
16. El `status` de una `COLLECTION` debe coincidir con el resumen derivado de sus unidades.

## 12. Implementación

### 12.1. Dominio y contrato (Fase 1)

El modelo vive en `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/`:

| Elemento | Archivo |
|---|---|
| Entidad y enumeraciones | `model/Publication.kt`, `model/PublicationType.kt`, `model/ReadingStatus.kt`, `model/Cover.kt`, `model/CoverKind.kt`, `model/PartialDate.kt` |
| Colecciones | `model/PublicationKind.kt`, `model/PublicationUnit.kt`, `model/CollectionProgress.kt` |
| Construcción y estado | `service/PublicationFactory.kt` |
| Documento de biblioteca | `model/LibraryDocument.kt`, `model/Generator.kt` |
| Validaciones | `validation/PublicationValidator.kt`, `validation/LibraryValidator.kt`, `validation/Identifiers.kt` |
| DTOs y serialización | `json/Dtos.kt`, `json/DtoMappers.kt`, `json/LibraryJson.kt` |
| Checksum canónico | `json/LibraryChecksum.kt` |

Notas:

- `java.time.Instant` y `java.time.YearMonth` se usan desde la JVM; no se ha introducido ninguna dependencia de Android.
- Los DTOs son internos y se mapean al dominio; el dominio no depende de `kotlinx.serialization`.
- Las validaciones devuelven `List<ValidationIssue>` con campo, código y mensaje; no lanzan excepciones genéricas.

### 12.2. Persistencia Room (Fase 2)

La tabla `publications` de la base de datos `yukiteka.db` usa un esquema híbrido:

| Grupo | Columnas | Motivo |
|---|---|---|
| Identidad y bibliografía | `id`, `title`, `titleSort`, `originalTitle`, `publisher`, `volume`, `publicationYear`, `publicationMonth`, `publicationDay`, `type`, `language`, `isbn`, `issn`, `pageCount`, `description`, `notes` | Campos consultables, filtrables u ordenables |
| Colecciones y objetos | `authorsJson`, `tagsJson`, `customFieldsJson`, `coverJson`, `unitsJson` | Se guardan como JSON dentro de la fila |
| Búsqueda | `searchText`, `titleSort` | Valores derivados y normalizados; el texto original no se sustituye |
| Estado personal | `status`, `rating` | Filtros y ordenación |
| Colecciones | `kind`, `totalPublished`, `collectionId` | Clasificación, total publicado y referencia del especial separado |
| Tiempos | `createdAt`, `createdAtMillis`, `updatedAt`, `updatedAtMillis`, `deletedAt`, `deletedAtMillis` | Texto RFC3339 para el contrato y milisegundos para ordenar |
| Sincronización | `revision`, `lastModifiedBy`, `conflictOf` | Preparados desde la versión 1; sin uso remoto todavía |

Índices: `updatedAtMillis`, `createdAtMillis`, `titleSort`, `type`, `status`, `deletedAtMillis`, `kind` y `collectionId`.

Reglas de normalización de `searchText` y `titleSort`:

1. Se conserva siempre el valor original.
2. Se aplica `NFD` y se eliminan marcas combinadas solo en latino, griego y cirílico.
3. No se eliminan marcas en árabe, hebreo ni escrituras índicas, porque cambian la palabra.
4. Se recompone con `NFC`, se pasa a minúsculas con `Locale.ROOT`, se colapsan espacios y se recorta.
5. La búsqueda se divide en tokens distintos; todos deben coincidir.
6. El `LIKE` escapa `\`, `%` y `_`; los filtros y el orden usan parámetros y enums cerrados, nunca texto del usuario como SQL.

Tiempos y borrado:

- Los timestamps se guardan como texto RFC3339 y como milisegundos derivados.
- Las actualizaciones usan un timestamp monotónico: si el reloj retrocede, se suma un milisegundo al anterior.
- El borrado es lógico: `deletedAt` conserva el registro como tombstone. La lista oculta los borrados salvo que se pidan explícitamente.
- `PublicationService` valida y asigna identidad, revisión y timestamps; el repositorio solo persiste registros ya validados.

Esquemas exportados:

- `mobile/app/android/schemas/com.yukiteka.android.data.local.YukiTekaDatabase/1.json`
- `mobile/app/android/schemas/com.yukiteka.android.data.local.YukiTekaDatabase/2.json`

La base de datos está en versión 2. `MIGRATION_1_2` añade las columnas `kind` (`TEXT NOT NULL DEFAULT 'SINGLE'`), `totalPublished` (`INTEGER`), `unitsJson` (`TEXT NOT NULL DEFAULT '[]'`) y `collectionId` (`TEXT`), y crea los índices `kind` y `collectionId`. Las filas existentes quedan como publicaciones sueltas sin unidades. La migración se verifica con `MigrationTestHelper` en `DatabaseSchemaTest`.

## 13. Ejemplo

El ejemplo completo y válido está en:

- `schemas/examples/library.example.json`

El contrato formal está en:

- `schemas/library.schema.json`

## 14. Evolución del modelo

- Cualquier campo nuevo debe ser opcional y tener un valor por defecto claro.
- Si un cambio es incompatible, se incrementa `schemaVersion` y `minReaderVersion`.
- Un cliente que no soporta la versión del documento no debe reescribirlo.
- Los campos desconocidos de una versión compatible futura se conservarán al reescribir; en la versión 2 el esquema es estricto y el decodificador rechaza propiedades desconocidas.
- La versión 2 añadió `kind`, `totalPublished`, `units` y `collectionId`, con migración Room `1 → 2` y sin cambios destructivos en los registros existentes.
- Los cambios se registran en `docs/DECISIONS.md` y, si son arquitectónicos, en un ADR.
