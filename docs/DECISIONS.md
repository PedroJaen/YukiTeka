# Decisiones arquitectónicas

Registro de decisiones vigentes de YukiTeka. Los detalles de contexto y consecuencias están en los ADR enlazados.

## 1. Decisiones vigentes

| ID | Decisión | Estado | Fecha | Referencia |
|---|---|---|---|---|
| D-001 | `applicationId` definitivo `com.yukiteka.app`; no se cambia sin consulta | Aprobada | 2026-12-11 | `AGENTS.md`, ADR-0002 |
| D-002 | `namespace` `com.yukiteka` | Aprobada | 2026-12-11 | ADR-0002 |
| D-003 | `minSdk` 26 | Aprobada | 2026-12-11 | ADR-0002 |
| D-004 | `compileSdk`/`targetSdk` 36; actualización a 37 cuando sea estable | Aprobada | 2026-12-11 | ADR-0002 |
| D-005 | Módulos `:app:shared` (Kotlin/JVM) y `:app:android`; raíz Gradle en `mobile/` (ver D-031) | Aprobada | 2026-12-11 | ADR-0001 |
| D-006 | `:app:shared` independiente de Android | Aprobada | 2026-12-11 | ADR-0001 |
| D-007 | La web comparte contrato JSON, no código Kotlin | Aprobada | 2026-12-11 | ADR-0007 |
| D-008 | Proyecto propietario; sin archivo `LICENSE` ni licencia de reutilización | Aprobada | 2026-12-11 | ADR-0007 |
| D-009 | AGP 9.5.3, Gradle 9.6.1, Kotlin 2.4.21, Compose BOM 2026.06.01, Java 17 | Aprobada | 2026-12-11 | ADR-0002, D-029 |
| D-010 | Build Tools seleccionada por AGP; no se fija `buildToolsVersion` | Aprobada | 2026-12-11 | ADR-0002 |
| D-011 | Autores como lista de textos | Aprobada | 2026-12-11 | ADR-0003 |
| D-012 | Editorial como texto | Aprobada | 2026-12-11 | ADR-0003 |
| D-013 | Volumen como texto (`1`, `2`, `3.5`, `Omnibus`) | Aprobada | 2026-12-11 | ADR-0003 |
| D-014 | Valoración personal opcional de 1 a 5 | Aprobada | 2026-12-11 | ADR-0003 |
| D-015 | Estados `UNREAD`, `READING`, `READ`, `ABANDONED` | Aprobada | 2026-12-11 | ADR-0003 |
| D-016 | Fechas de creación/modificación en UTC | Aprobada | 2026-12-11 | ADR-0003 |
| D-017 | Fechas de publicación parciales | Aprobada | 2026-12-11 | ADR-0003 |
| D-018 | Conflictos con copias; no última-modificación-gana | Aprobada | 2026-12-11 | ADR-0005 |
| D-019 | Inglés base y español `values-es`; documentación en español; código en inglés | Aprobada | 2026-12-11 | ADR-0006 |
| D-020 | La valoración personal nunca se rellena desde APIs externas | Aprobada | 2026-12-11 | ADR-0003 |
| D-021 | Local-first con Google Drive `appDataFolder` | Aprobada | 2026-12-11 | ADR-0004, ADR-0005 |
| D-022 | Un único `library.json` versionado con checksum | Aprobada | 2026-12-11 | ADR-0004 |
| D-023 | Sin `LICENSE`; dependencias de terceros conservan sus licencias | Aprobada | 2026-12-11 | ADR-0007 |
| D-024 | Contacto público `nagasiaes@gmail.com`; no es secreto | Aprobada | 2026-12-11 | ADR-0007 |
| D-025 | Web React/Vite solo desde Fase 6; en Fase 1 solo `web/README.md` | Aprobada | 2026-12-11 | ADR-0007 |
| D-026 | Git local: `main` vacío y documentación en `app/Fase-0-Documentacion`; sin remoto, push ni merge sin autorización | Aprobada | 2026-12-11 | `AGENTS.md` |
| D-027 | La web se distribuye con Docker + Nginx en Fase 7 | Aprobada | 2026-12-11 | ADR-0007 |
| D-028 | Publicidad AdMob solo con banners adaptativos y UMP, en Fase 5 | Aprobada | 2026-12-11 | ADR-0007 |
| D-029 | Con `compileSdk 36` se fijan Compose BOM 2026.06.01, Lifecycle 2.10.0, Activity Compose 1.13.0 y Core KTX 1.18.0; se revisará al adoptar API 37 | Aprobada | 2026-12-11 | ADR-0002, `docs/BUILD.md` |
| D-030 | El decodificador JSON rechaza propiedades desconocidas; el ejemplo se valida contra el esquema en pruebas JVM con networknt 3.0.9 | Aprobada | 2026-12-11 | ADR-0004, `docs/JSON_FORMAT.md` |
| D-031 | El cliente Android vive en `mobile/` con su propia raíz Gradle, separado de `web/`; se mantienen los módulos `:app:shared` y `:app:android` | Aprobada | 2026-12-12 | ADR-0001, `docs/BUILD.md` |
| D-032 | Room usa columnas reales para campos consultables, JSON para colecciones y `searchText` normalizado; el esquema se exporta | Aprobada | 2026-12-12 | ADR-0008 |
| D-033 | El borrado de publicaciones es lógico con `deletedAt`; los tombstones se conservan y no se borran físicamente en esta fase | Aprobada | 2026-12-12 | ADR-0008 |
| D-034 | Los timestamps se guardan como texto RFC3339 y como columnas `*AtMillis` derivadas; las actualizaciones son monotónicas | Aprobada | 2026-12-12 | ADR-0008 |
| D-035 | `navigation-compose` se fija en 2.9.8 para mantener `compileSdk 36`; 2.10.2 exige API 37 y arrastra Lifecycle 2.11 | Aprobada | 2026-12-12 | ADR-0002, D-029, `docs/BUILD.md` |
| D-036 | `PublicationKind` distingue `SINGLE` y `COLLECTION`; idiomas, ediciones y formatos que deban verse como tarjetas independientes son registros separados | Aprobada | 2026-12-14 | ADR-0009 |
| D-037 | Las colecciones usan `PublicationUnit` con `UnitType` `MAIN`/`EXTRA`, `UnitFormat` `PHYSICAL`/`DIGITAL`, propiedad y estado por unidad; los `EXTRA` no cuentan para el total | Aprobada | 2026-12-14 | ADR-0009 |
| D-038 | `totalPublished` es editable y creciente; los volúmenes faltantes se derivan en `CollectionProgress` y no se almacenan | Aprobada | 2026-12-14 | ADR-0009 |
| D-039 | El estado de una colección se deriva de sus unidades con prioridad cerrada y la validación exige que coincida con el resumen | Aprobada | 2026-12-14 | ADR-0009 |
| D-040 | Los especiales separados son `SINGLE` con `collectionId` a una `COLLECTION`; `LibraryValidator` comprueba que la referencia existe y es una colección | Aprobada | 2026-12-14 | ADR-0009 |
| D-041 | El contrato JSON pasa a `schemaVersion 2` y `minReaderVersion 2` con `kind`, `totalPublished`, `units` y `collectionId`; el esquema impide combinaciones inválidas | Aprobada | 2026-12-14 | ADR-0009 |
| D-042 | Room pasa a versión 2 con migración `1 → 2`, columnas `kind`, `totalPublished`, `unitsJson` y `collectionId`, e índices nuevos | Aprobada | 2026-12-14 | ADR-0009 |
| D-043 | Se asume que Android y web pueden acceder al mismo `appDataFolder` si usan el mismo proyecto de Google Cloud, el scope `drive.appdata` y la misma cuenta Google; se mantiene una validación temprana en Fase 3 | Aprobada | 2026-12-14 | `docs/SYNC.md` |
| D-044 | El motor de fusión de sincronización vive en `:app:shared`, usa base local/remoto/última-sincronizada y aplica estrategia conservadora (conflicto ante ambigüedad; fusión por campos solo disjunta) | Aprobada | 2026-12-14 | ADR-0010 |
| D-045 | Google Identity `AuthorizationClient` con token de acceso cifrado en `EncryptedSharedPreferences`; sin refresh token, la caducidad exige reautorización desde la UI | Implementada; pendiente de revisión de fase | 2026-12-15 | ADR-0011 |
| D-046 | WorkManager 2.10.0: sincronización periódica cada 12 h con flexibilidad de 15 min y ejecución única tras autorizar; restricciones de red conectada y batería no baja | Implementada; pendiente de revisión de fase | 2026-12-15 | ADR-0011 |
| D-047 | Control de concurrencia con ETag/`If-Match`; 409/412 son conflictos, 401/403 limpian token y 408/429/5xx se reintentan con backoff acotado de 3 intentos | Implementada con mock HTTP; pendiente de prueba real | 2026-12-15 | ADR-0011 |
| D-048 | La interfaz clasifica fallos de sync en autorización/conflicto remoto/red/datos inválidos/desconocido y muestra el detalle de conflictos conservando ambas copias | Implementada; pendiente de revisión de fase | 2026-12-15 | `docs/SYNC.md` |
| D-049 | La validación de dos instalaciones se automatiza con dos coordinadores y un remoto falso compartido; la prueba en dispositivos reales sigue siendo obligatoria para cerrar la fase | Simulación implementada; validación real pendiente | 2026-12-15 | `docs/TESTING.md` |

## 2. Decisiones pendientes de validación

| ID | Tema | Qué falta |
|---|---|---|
| P-001 | `appDataFolder` compartido entre Android y web | Supuesto aprobado por el usuario (2026-12-14); queda validación temprana/smoke test en Fase 3 |
| P-002 | Mecanismo exacto de concurrencia de Drive | ETag/`If-Match` implementado y probado con HTTP simulado; falta confirmación contra Drive real |
| P-003 | Almacenamiento de portadas embebidas | Pendiente; actualmente la portada viaja dentro del documento JSON |
| P-004 | OAuth web con orígenes variables | Resolver en Fases 6 y 7 |
| P-005 | Política de purga de tombstones | Definir en Fase 3 |
| P-006 | Sistema de despliegue/CI | Solo con autorización |

## 3. Índice de ADR

| ADR | Título | Estado |
|---|---|---|
| [ADR-0001](adr/ADR-0001-estructura-repositorio.md) | Estructura del repositorio y módulos | Aceptado |
| [ADR-0002](adr/ADR-0002-baseline-android.md) | Baseline Android y toolchain | Aceptado |
| [ADR-0003](adr/ADR-0003-modelo-datos.md) | Modelo de datos | Aceptado |
| [ADR-0004](adr/ADR-0004-formato-json.md) | Formato JSON versionado | Aceptado |
| [ADR-0005](adr/ADR-0005-conflictos-sync.md) | Conflictos de sincronización | Aceptado |
| [ADR-0006](adr/ADR-0006-i18n.md) | Internacionalización | Aceptado |
| [ADR-0007](adr/ADR-0007-propiedad-y-web.md) | Propiedad, web y distribución | Aceptado |
| [ADR-0008](adr/ADR-0008-persistencia-room.md) | Persistencia local con Room | Aceptado |
| [ADR-0009](adr/ADR-0009-colecciones-y-volumenes.md) | Colecciones, volúmenes y formatos físico/digital | Aceptado |
| [ADR-0010](adr/ADR-0010-motor-sincronizacion.md) | Motor de sincronización local-first con fusión conservadora | Aceptado |
| [ADR-0011](adr/ADR-0011-workmanager-y-token.md) | WorkManager, token cifrado y reintentos de Drive | Propuesto (implementado; pendiente de revisión de fase) |

## 4. Cómo añadir una decisión

1. Comprobar si ya existe una decisión relacionada.
2. Si es importante y reversible con coste, crear un ADR.
3. Añadir la decisión a la tabla.
4. Actualizar la documentación afectada.
5. Registrar el cambio en `docs/SEGUIMIENTO.md`.
6. Consultar al usuario si la decisión no está cubierta por las instrucciones.
