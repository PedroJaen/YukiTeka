# ADR-0009 — Colecciones, volúmenes y formatos físico/digital

- **Estado:** Propuesto
- **Fecha:** 2026-12-13
- **Fase:** Ampliación del modelo antes de la Fase 3

## Contexto

La Fase 2 modelaba cada registro como una publicación suelta con un único estado de lectura. Ese modelo no cubre dos necesidades reales:

1. Un mismo libro puede existir en varios idiomas y un mismo manga en distintas ediciones o formatos. Deben ser registros separados, visibles como tarjetas distintas, sin agruparlos por obra.
2. Una revista o colección es un único registro con un total publicado que puede crecer, y el usuario necesita saber qué volúmenes tiene, cuáles le faltan, en qué formato y en qué estado de lectura está cada uno.

También hay que decidir cómo tratar especiales, guías y números dobles: pueden ser una fila dentro de la colección o una publicación separada que aparezca como otra tarjeta.

## Decisión

Se amplía el dominio compartido, el contrato JSON y Room sin romper el modelo anterior.

### Clasificación de registros

- `PublicationKind` distingue `SINGLE` (publicación suelta) de `COLLECTION` (revista o colección).
- Un `SINGLE` no puede tener unidades ni total publicado.
- Una `COLLECTION` no puede pertenecer a otra colección.
- Cada idioma, edición o formato que deba mostrarse como tarjeta independiente es un registro propio.

### Unidades de una colección

- `PublicationUnit` representa una unidad coleccionable con `label`, `type`, `owned`, `formats` y `status`.
- `UnitType` es `MAIN` (volumen numerado) o `EXTRA` (especial, guía, número doble).
- `UnitFormat` es `PHYSICAL`, `DIGITAL` o ambos; los formatos solo existen por unidad, no por registro.
- Los `EXTRA` no cuentan para `totalPublished`. Los `MAIN` numéricos sí, y no pueden superar el total.
- La propiedad y el estado de lectura se guardan por unidad. Una unidad no poseída no declara formatos.

### Total publicado y volúmenes faltantes

- `totalPublished` es un entero positivo editable que puede crecer con el tiempo.
- Los volúmenes faltantes no se almacenan: se derivan en `CollectionProgress` comparando los `MAIN` numéricos con el total. La UI los muestra y los calcula siempre, de modo que no pueden quedar desincronizados.

### Estado de la colección

El estado de una colección se deriva siempre de sus unidades y no se escribe libremente. Prioridad cerrada:

1. Sin unidades: `UNREAD`.
2. Todas iguales: ese estado.
3. Cualquier unidad `READING`: `READING`.
4. Cualquier unidad `READ`: `READING`.
5. Mezcla de `UNREAD` y `ABANDONED`: `UNREAD`.

`PublicationFactory` aplica este resumen al crear o editar, y `PublicationValidator` exige que `status` coincida con el resumen. La UI permite aplicar un estado a todos los volúmenes a la vez y cambiar el estado de una unidad concreta.

### Especiales como publicaciones separadas

- Un especial separado es un `SINGLE` con `collectionId` apuntando a una `COLLECTION`.
- `PublicationValidator` valida que la referencia sea un UUID distinto del propio `id`.
- `LibraryValidator` valida que la colección referenciada exista y sea realmente una colección.
- Un especial puede mostrarse como fila `EXTRA` dentro de la colección o como `SINGLE` con `collectionId`, según elija el usuario. No se duplica automáticamente.

### Contrato JSON

El documento pasa a `schemaVersion 2` y `minReaderVersion 2`:

- `kind` es obligatorio en cada publicación.
- `totalPublished`, `units` y `collectionId` son opcionales.
- `units` es un array de objetos con `label` obligatorio y `type`, `owned`, `formats`, `status` opcionales.
- El esquema impide que un `SINGLE` declare `totalPublished` o `units`, y que una `COLLECTION` declare `collectionId`.
- Los formatos se serializan en orden de enum para que el checksum no dependa del orden de inserción.

### Room

La base de datos pasa a versión 2 con migración real `1 → 2`:

- Nuevas columnas `kind` (`TEXT NOT NULL DEFAULT 'SINGLE'`), `totalPublished` (`INTEGER`), `unitsJson` (`TEXT NOT NULL DEFAULT '[]'`) y `collectionId` (`TEXT`).
- Nuevos índices `kind` y `collectionId`.
- `unitsJson` guarda las unidades serializadas; el resto del esquema híbrido se mantiene.
- Las filas existentes quedan como publicaciones sueltas sin unidades, conservando su comportamiento.

## Alternativas consideradas

1. **Agrupar por obra:** descartado porque el usuario quiere ver idiomas, ediciones y formatos como tarjetas distintas.
2. **Un registro por volumen:** descartado porque una revista o colección debe editarse como un solo registro con total publicado y faltantes.
3. **Formato físico/digital por registro:** descartado porque una colección puede mezclar volúmenes físicos y digitales.
4. **Guardar los faltantes:** descartado porque se desincronizaría al cambiar el total o añadir volúmenes; se derivan.
5. **Estado de colección libre:** descartado porque permitiría un estado incoherente con los volúmenes; se deriva y se valida.
6. **Duplicar especiales automáticamente:** descartado porque el usuario debe elegir entre fila y publicación separada.

## Consecuencias

- El modelo sigue siendo común para libros, cómics, mangas y revistas.
- Los clientes deben aplicar las mismas reglas de derivación y validación; el contrato JSON y el esquema son la referencia compartida.
- La migración `1 → 2` está cubierta por `MigrationTestHelper`.
- El estado de colección no puede editarse de forma independiente: se cambia a través de las unidades o con la acción masiva.
- Los totales y faltantes se recalculan en cada lectura; no hay datos duplicados que mantener.
- La ampliación se implementa en la rama `app/Modelo-Colecciones` y requiere aprobación antes de fusionarse.

## Referencias

- `docs/DATA_MODEL.md`
- `docs/JSON_FORMAT.md`
- `docs/ARCHITECTURE.md`
- `docs/DECISIONS.md`
- `schemas/library.schema.json`
