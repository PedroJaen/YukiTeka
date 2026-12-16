# Estrategia de pruebas

> **Estado:** Fases 0, 1, 2 y 2b aprobadas. Existen pruebas JVM, unitarias Android e instrumentadas sobre dominio, contrato JSON y persistencia Room. La Fase 3 está en progreso en `app/Fase-3-Sincronizacion-Drive`: motor de fusión, gateway Drive con HTTP simulado, WorkManager y UI de conflictos cubiertos por pruebas automáticas; falta validación real con cuenta Google y dos dispositivos.

## 1. Principios

- Una prueba solo cuenta si se ha ejecutado y ha pasado.
- No se usan datos reales del usuario en pruebas.
- Los datos de prueba viven en `debug` o en fixtures de test.
- Las pruebas no dependen de cuentas reales ni de servicios de pago.
- Los fallos no se ocultan con excepciones genéricas.
- Las pruebas cubren el comportamiento, no solo la implementación.
- La documentación registra comandos y resultados reales.

## 2. Pirámide de pruebas

```text
        Pruebas E2E / UI (pocas)
      Integración (moderadas)
    Unitarias de dominio y contrato (muchas)
```

- **Unitarias:** dominio, validaciones, fechas, ISBN/ISSN, serialización, conflictos.
- **Integración:** Room, repositorios, mappers, sincronización con un remoto falso.
- **UI:** pantallas Compose, navegación, accesibilidad.
- **E2E:** flujos completos en emulador y, en el futuro, en web.
- **Build:** compilación, lint y empaquetado.

## 3. Herramientas previstas

| Área | Herramienta |
|---|---|
| JVM | JUnit 4.13.2 |
| Aserciones | JUnit + aserciones propias legibles |
| Coroutines | `kotlinx-coroutines-test` |
| JSON | `kotlinx.serialization` y `com.networknt:json-schema-validator` 3.0.9 |
| Android | AndroidX Test, Espresso y Compose UI Test |
| Room | Pruebas instrumentadas y de migración |
| Web | Vitest, Testing Library y Playwright (fase 6) |
| Cobertura | Herramienta estándar del ecosistema, sin umbral arbitrario inicial |
| Lint | Android Lint y reglas del proyecto |

## 4. Pruebas por fase

### Fase 0

Ejecutado realmente:

- Comprobación de que `schemas/library.schema.json` y `schemas/examples/library.example.json` son JSON sintácticamente válidos con `ConvertFrom-Json` de PowerShell.
- Validación formal del ejemplo contra el esquema con `ajv-cli` 5 y `ajv-formats` 3, draft 2020-12: **válido**.
- Revisión de que no hay `LICENSE`, código de aplicación ni secretos.
- Revisión de que no existe repositorio remoto tras inicializar Git.

Pendiente para la Fase 1:

- Incorporar la validación del esquema a una prueba JVM automatizada del proyecto Gradle.
- Añadir casos inválidos que el validador deba rechazar.
- No se afirma que exista todavía una prueba automatizada dentro del proyecto.

### Fase 1

Ejecutado realmente el 2026-12-11:

| Comprobación | Método | Resultado |
|---|---|---|
| Ejemplo contra el esquema | `JsonSchemaValidationTest` con networknt 3.0.9 y draft 2020-12 | 5 pruebas, 0 fallos |
| Serialización y contrato | `LibraryJsonTest` | 12 pruebas, 0 fallos |
| Identificadores ISBN/ISSN y rutas | `IdentifiersTest` | 6 pruebas, 0 fallos |
| Validación de publicaciones | `PublicationValidatorTest` | 16 pruebas, 0 fallos |
| Validación de la biblioteca | `LibraryValidatorTest` | 3 pruebas, 0 fallos |
| Configuración Android | `BuildConfigurationTest` | 2 pruebas, 0 fallos |
| Pantalla Compose | `PlaceholderScreenTest` en AVD API 37 | 2 pruebas, 0 fallos |
| Lint | `:app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `:app:android:assembleDebug` | APK generado |
| Arranque de la app | Prueba instrumentada de `MainActivity` | Correcto |

Total: 42 pruebas JVM de `:app:shared`, 2 pruebas unitarias Android y 2 pruebas instrumentadas.

Casos cubiertos:

- El ejemplo JSON valida contra `schemas/library.schema.json`.
- Se rechazan propiedades desconocidas, campos obligatorios ausentes, valoraciones fuera de rango y fechas con formato incorrecto.
- El decodificador rechaza JSON inválido, formato no soportado y propiedades desconocidas.
- Round-trip de codificación/decodificación sin pérdida.
- Checksum determinista, sensible al contenido y estable con Unicode y con distinto orden de claves en mapas.
- Validación de ISBN-10, ISBN-13, ISSN, BCP-47, fechas parciales, año bisiesto, rutas de portada y referencias de conflicto.
- Recursos en inglés y español.
- La pantalla placeholder muestra el nombre de la aplicación y el título traducido.

Pendiente para fases posteriores:

- Pruebas de Room, migraciones y CRUD (Fase 2).
- Pruebas de sincronización con remoto falso (Fase 3).
- Pruebas de importación y exportación completas (Fase 4).
- Pruebas E2E de la web (Fase 6).

### Fase 2

Ejecutado realmente el 2026-12-12:

| Comprobación | Método | Resultado |
|---|---|---|
| Normalización de búsqueda | `SearchNormalizerTest` | 7 pruebas, 0 fallos |
| Texto derivado de búsqueda | `PublicationSearchTextTest` | 3 pruebas, 0 fallos |
| Casos de uso y validación | `PublicationServiceTest` | 7 pruebas, 0 fallos |
| Mapper entidad/dominio | `PublicationMapperTest` | 5 pruebas, 0 fallos |
| SQL de búsqueda, filtros y orden | `PublicationQuerySqlTest` | 6 pruebas, 0 fallos |
| DAO con base en memoria | `PublicationDaoTest` en AVD | 7 pruebas, 0 fallos |
| Persistencia tras cerrar y reabrir | `DatabasePersistenceTest` en AVD | 1 prueba, 0 fallos |
| Esquema v1 exportado | `DatabaseSchemaTest` con `MigrationTestHelper` | 1 prueba, 0 fallos |
| Lista Compose | `LibraryScreenTest` en AVD | 4 pruebas, 0 fallos |
| Detalle Compose | `PublicationDetailScreenTest` en AVD | 3 pruebas, 0 fallos |
| Formulario Compose | `PublicationEditScreenTest` en AVD | 4 pruebas, 0 fallos |
| Lint | `:app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `:app:android:assembleDebug` | APK generado |

Total: 59 pruebas JVM de `:app:shared`, 13 pruebas unitarias Android y 20 pruebas instrumentadas.

Casos cubiertos:

- Crear, consultar, actualizar y borrar lógicamente publicaciones.
- Persistencia real tras cerrar y reabrir la base de datos.
- Búsqueda con mayúsculas, diacríticos latinos y textos en español, japonés y cirílico.
- Filtros por tipo y estado, y orden por título, actualización, creación, valoración y fecha de publicación.
- Las publicaciones borradas se ocultan por defecto y se conservan como tombstones.
- La validación del formulario muestra errores por campo.
- La lista muestra el estado vacío, el estado sin resultados y el botón para limpiar filtros.
- El detalle muestra datos bibliográficos y personales, y el borrado exige confirmación.
- El formulario muestra errores de carga y de guardado, y permite reintentar.

Nota sobre migraciones: la Fase 2 solo tenía la versión 1 del esquema. `DatabaseSchemaTest` validaba que el JSON exportado creaba la tabla y los índices esperados; no se presentó como una migración histórica. La ampliación 2b añadió la versión 2 y la primera migración real.

Pendiente para fases posteriores:

- Pruebas de sincronización con remoto falso (Fase 3).
- Pruebas de importación y exportación completas (Fase 4).
- Pruebas E2E de la web (Fase 6).

### Ampliación 2b — Colecciones, volúmenes y formatos

Ejecutado realmente el 2026-12-13 en la rama `app/Modelo-Colecciones` (base de colecciones) y actualizado el 2026-12-14 con mejoras de UX de volúmenes:

| Comprobación | Método | Resultado |
|---|---|---|
| Progreso, faltantes y resumen de estado | `CollectionProgressTest` | 4 pruebas, 0 fallos |
| Orden canónico de unidades | `PublicationUnitOrderTest` | 3 pruebas, 0 fallos |
| Validación de colecciones y unidades | `PublicationValidatorTest` | 26 pruebas, 0 fallos |
| Servicio con estado y propiedad por unidad | `PublicationServiceTest` | 12 pruebas, 0 fallos |
| Referencias `collectionId` | `LibraryValidatorTest` | 5 pruebas, 0 fallos |
| Contrato JSON v2 y ejemplo ampliado | `JsonSchemaValidationTest` | 7 pruebas, 0 fallos |
| Round-trip de colecciones y especiales | `LibraryJsonTest` | 13 pruebas, 0 fallos |
| Búsqueda por etiquetas de unidades | `PublicationSearchTextTest` | 4 pruebas, 0 fallos |
| Mapper con unidades y `collectionId` | `PublicationMapperTest` | 7 pruebas, 0 fallos |
| SQL con filtro de colección | `PublicationQuerySqlTest` | 7 pruebas, 0 fallos |
| Alta masiva y orden de unidades en formulario | `UnitFormOrderingTest` | 5 pruebas, 0 fallos |
| Esquema v2 y migración `1 → 2` | `DatabaseSchemaTest` con `MigrationTestHelper` | 2 pruebas, 0 fallos |
| UI de colección y selector | `PublicationEditScreenTest`, `PublicationDetailScreenTest`, `LibraryScreenTest` | 13 pruebas, 0 fallos |
| Lint | `:app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `:app:android:assembleDebug` | APK generado |

Total real (última ejecución completa Android + shared antes de Fase 3): 87 pruebas JVM de `:app:shared`, 21 pruebas unitarias Android y 23 pruebas instrumentadas, todas en verde (0 fallos, 0 omitidas).

Casos cubiertos:

- Un `SINGLE` no puede declarar unidades ni total; una `COLLECTION` no puede tener `collectionId`.
- Los `EXTRA` no cuentan para el total y las etiquetas de unidades son únicas.
- El resumen de estado respeta la prioridad cerrada y la validación lo exige.
- Los faltantes se derivan del total y de los `MAIN` numéricos.
- Un especial separado conserva su `collectionId` en dominio, JSON y Room.
- La migración `1 → 2` conserva las filas existentes como publicaciones sueltas y añade `kind`, `totalPublished`, `unitsJson` y `collectionId`.
- La UI permite elegir tipo, editar unidades, aplicar estado masivo y seleccionar la colección de un especial.
- El formulario permite añadir varios volúmenes principales de una vez y numera consecutivamente desde el siguiente número disponible.
- La cabecera de cada unidad muestra la etiqueta (`label`) introducida por el usuario.
- Las unidades se muestran ordenadas: `MAIN` numéricos primero y `EXTRA` después por texto (sin distinción de mayúsculas/minúsculas en la comparación principal).

### Fase 3

El detalle de ejecución, casos y limitaciones está al final de este documento, en "Fase 3 — Sincronización".

### Fase 4

- Flujos completos de edición.
- Importación y exportación.
- Accesibilidad.
- Rendimiento con bibliotecas grandes.

### Fase 5

- Anuncios de prueba.
- Consentimiento UMP.
- Sin anuncios en pantallas críticas.
- Variantes de build.

### Fase 6

- Web: unitarias, integración y E2E.
- Interoperabilidad del formato JSON con Android.
- OAuth en orígenes permitidos.

### Fase 7

- Docker: construcción, arranque y salud.
- HTTPS y orígenes.
- Persistencia y actualización.

### Fase 8

- Proveedores externos con respuestas simuladas.
- Revisión de datos antes de guardar.
- La valoración personal nunca se rellena automáticamente.

## 5. Datos de prueba

- Fixtures en `src/test/resources` o equivalente.
- Datos de demostración solo en `debug`.
- Nombres y títulos ficticios.
- Unicode representativo: español, inglés, japonés, chino, ruso y árabe.
- Fechas parciales válidas e inválidas.
- Casos límite de longitud.
- Ningún dato personal real.
- Ningún token ni credencial.

## 6. Comandos

Windows, desde `mobile/`:

```powershell
cd mobile
.\gradlew.bat :app:shared:test
.\gradlew.bat :app:android:testDebugUnitTest
.\gradlew.bat :app:android:lintDebug
.\gradlew.bat :app:android:assembleDebug
.\gradlew.bat :app:android:connectedDebugAndroidTest
```

Web (Fase 6):

```powershell
npm.cmd test
npm.cmd run build
```

Docker (Fase 7):

```powershell
docker compose build
docker compose up -d
```

Estos comandos se han ejecutado en las Fases 1, 2, 2b y 3 sobre Windows, con `JAVA_HOME` apuntando a JDK 17. Los resultados están en `docs/SEGUIMIENTO.md` y en `docs/BUILD.md`. `connectedDebugAndroidTest` no se ha vuelto a ejecutar en el slice actual de Fase 3.

## 7. Criterios de aceptación de pruebas

- Todas las pruebas aplicables pasan.
- No hay pruebas omitidas sin justificación documentada.
- Los fallos conocidos están registrados como limitaciones.
- Las pruebas nuevas cubren el comportamiento añadido.
- La documentación refleja los comandos ejecutados.
- `docs/SEGUIMIENTO.md` incluye el resultado real.

## 8. Pruebas de sincronización

Las pruebas automáticas ejecutadas contra remotos falsos y HTTP simulado cubren creación, edición y borrado, propagación entre dos coordinadores, conflictos, tombstones, idempotencia, backoff de 5xx/429, 409/401 y checksum inválido. Quedan pendientes doble borrado explícito, versión futura no soportada, documento grande y acceso real desde Android y web. Los casos y resultados están en la sección "Fase 3 — Sincronización".

## 9. Pruebas de interfaz

- Estado vacío.
- Lista con datos.
- Búsqueda sin resultados.
- Validación de formularios.
- Cambio de idioma.
- Tema claro y oscuro.
- Fuente ampliada.
- Navegación con teclado en web.
- Anuncios de prueba sin bloquear contenido.

## 10. Integración continua

- No se configura ningún servicio de CI remoto.
- Si en el futuro se añade CI, se hará con autorización y sin publicar secretos.
- Los comandos locales son la validación oficial de cada fase.

## 11. Limitaciones actuales

- Existe persistencia Room y CRUD local; la autenticación y la conexión con Drive están implementadas y verificadas manualmente en un dispositivo real con cuenta Google.
- Existen motor de fusión, orquestador, store local, gateway Drive simulado, WorkManager y UI de conflictos con pruebas automáticas; falta el smoke test real completo de Drive y la validación entre dos dispositivos.
- No existe proyecto web.
- La migración histórica `1 → 2` está cubierta; no hay migraciones anteriores.
- No hay prueba automatizada de paridad de claves entre `values/` y `values-es/`; la revisión es manual.
- El AVD utilizado es API 37; la aplicación compila contra API 36 y tiene `minSdk 26`.

### Fase 3 — Sincronización (2026-12-15)

**Estado:** Fase aprobada el 2026-12-16 e integrada en `main`; verificación local completa y conexión con cuenta Google real confirmada en Android. Quedan documentados como pendientes el smoke test D-043 completo, la validación entre dos dispositivos y la compatibilidad web.

| Comprobación | Método | Resultado |
|---|---|---|
| Compilación Kotlin Android | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** |
| Pruebas compartidas completas | `.\gradlew.bat :app:shared:test --console=plain --no-daemon` | **BUILD SUCCESSFUL**: 104 pruebas, 0 fallos |
| Subconjunto sync/UI Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --tests "com.yukiteka.android.ui.library.*" --console=plain --no-daemon` | **BUILD SUCCESSFUL**: 23 pruebas, 0 fallos |
| Suite unitaria Android completa | `.\gradlew.bat :app:android:testDebugUnitTest --console=plain --no-daemon` | **BUILD SUCCESSFUL**: 47 pruebas, 0 fallos |
| APK de depuración | `.\gradlew.bat :app:android:assembleDebug --console=plain --no-daemon` | **BUILD SUCCESSFUL** |
| Lint de depuración | `.\gradlew.bat :app:android:lintDebug --console=plain --no-daemon` | **BUILD SUCCESSFUL**: 0 errores, 2 avisos (`OldTargetApi`, `GradleDependency`) |
| Revisión de diff | `git diff --check` | Sin errores; solo avisos CRLF→LF en cinco archivos compartidos de sync |
| Comprobación manual en dispositivo real | Usuario: autorización Google y “Sync Drive” con el APK corregido | **Correcto**: ya conecta, sin HTTP 400 |

Distribución real de pruebas en la última ejecución:

- `:app:shared`: 104 pruebas; `LibraryMergeEngineTest` 12, `SyncOrchestratorTest` 5 y el resto de dominio/JSON/validación 87.
- `:app:android`: 47 pruebas; `AndroidSyncCoordinatorTest` 4, `DriveAppDataRemoteGatewayTest` 9, `DriveWorkerPolicyTest` 4, `FileSyncStateStoreTest` 4, `JsonFileSyncRemoteGatewayTest` 2, `PersistedAccessTokenProviderTest` 1, `LibraryViewModelSyncStatusTest` 2 y el resto 21.

Casos cubiertos por las pruebas nuevas:

- Motor de fusión: sin remoto, descarga remota, idempotencia, subida local, fusión disjunta, conflicto por mismo campo, borrado propagado, borrado vs edición y ausencia de base común.
- Orquestador: subida/descarga/fusión, checksum inválido rechazado y `conflictDetails` propagado.
- Coordinador: dos instalaciones con un remoto falso compartido; creación en A, edición en B, borrado en A y conflicto offline conservando `keptTitle`/`conflictCopyTitle`.
- Gateway Drive con `HttpServer` local: creación y lectura, listado con `fields=files(...)`, reintento de 503, reintento de 429 con `Retry-After`, 409 sin reintento, limpieza de token en 401, ejecución de las peticiones en el dispatcher configurado y conservación del cuerpo de error HTTP para copiarlo. El mapeo de 412 está implementado en código, sin prueba dedicada.
- Persistencia del token cifrado, política de reintentos del worker y clasificación de fallos de la interfaz.
- La sincronización manual se lanza en `Dispatchers.IO`; la prueba del gateway comprueba que su trabajo de red no se ejecuta en el hilo de la prueba.

Pendiente:

- Smoke test real de `appDataFolder` con cuenta Google (D-043). No ejecutable desde el entorno de trabajo: `adb devices` sin dispositivos y sin acceso a la cuenta Google. Procedimiento guiado y formato de reporte en `docs/SYNC.md` §3.2.1.
- Validación real entre dos instalaciones/dispositivos Android.
- Pruebas instrumentadas de sincronización y del flujo Google; `connectedDebugAndroidTest` no se ejecutó en este slice.
- Versión futura no soportada, doble borrado, documento grande y paridad con la web.
- El token de `AuthorizationClient` no se renueva automáticamente: si caduca exige reautorización desde la UI.
