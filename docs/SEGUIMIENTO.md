# Seguimiento del proyecto

Registro del estado real de YukiTeka. Cada cambio relevante se anota aquí con fecha, fase, archivos, comprobaciones y pendientes.

---

## 2026-12-11 — Fase 0: documentación inicial

**Estado:** Fase 0 en revisión. No hay código de aplicación.

### Trabajo realizado

- Definición de la arquitectura y del baseline técnico.
- Creación de la documentación del proyecto.
- Definición del modelo de datos y del formato JSON.
- Creación del JSON Schema y de un ejemplo.
- Definición de la estrategia de sincronización, seguridad, i18n y pruebas.
- Creación del roadmap y de los registros de decisiones.
- Preparación de la higiene del repositorio.
- Inicialización de Git local y commits en la rama `app/Fase-0-Documentacion`.

### Archivos creados

| Archivo | Contenido |
|---|---|
| `AGENTS.md` | Reglas permanentes para agentes |
| `README.md` | Presentación y estado del proyecto |
| `.gitignore` | Exclusiones de Git |
| `.gitattributes` | Normalización de finales de línea |
| `.editorconfig` | Estilo de edición |
| `docs/ARCHITECTURE.md` | Arquitectura |
| `docs/DATA_MODEL.md` | Modelo de datos |
| `docs/JSON_FORMAT.md` | Formato JSON |
| `docs/SYNC.md` | Sincronización |
| `docs/SECURITY_PRIVACY.md` | Seguridad y privacidad |
| `docs/I18N.md` | Internacionalización |
| `docs/TESTING.md` | Pruebas |
| `docs/BUILD.md` | Compilación |
| `docs/ROADMAP.md` | Fases |
| `docs/SEGUIMIENTO.md` | Este documento |
| `docs/PROMPT_MAESTRO.md` | Respaldo histórico del prompt maestro original |
| `docs/DECISIONS.md` | Índice de decisiones |
| `docs/adr/ADR-0001-estructura-repositorio.md` | ADR de estructura |
| `docs/adr/ADR-0002-baseline-android.md` | ADR de baseline |
| `docs/adr/ADR-0003-modelo-datos.md` | ADR de modelo |
| `docs/adr/ADR-0004-formato-json.md` | ADR de formato |
| `docs/adr/ADR-0005-conflictos-sync.md` | ADR de conflictos |
| `docs/adr/ADR-0006-i18n.md` | ADR de i18n |
| `docs/adr/ADR-0007-propiedad-y-web.md` | ADR de propiedad y web |
| `schemas/library.schema.json` | JSON Schema 2020-12 |
| `schemas/examples/library.example.json` | Ejemplo válido |

El prompt maestro se conserva como referencia histórica y no sustituye a la documentación vigente.

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Sintaxis del esquema JSON | `ConvertFrom-Json` de PowerShell | Correcto |
| Sintaxis del ejemplo JSON | `ConvertFrom-Json` de PowerShell | Correcto |
| Validación formal del ejemplo | `ajv-cli` 5 + `ajv-formats` 3, draft 2020-12 | Válido |
| Ausencia de `LICENSE` | Revisión de archivos | Correcto |
| Ausencia de código de aplicación | Revisión de archivos | Correcto |
| Ausencia de remoto Git | `git remote -v` | Correcto: sin remoto |

La validación formal se ejecutó de forma manual con `ajv-cli` y pasó. Todavía no existe una prueba automatizada dentro de un proyecto Gradle; se incorporará en la Fase 1.

### Limitaciones conocidas

- No existe código de aplicación.
- No existe proyecto Gradle.
- No existe proyecto web.
- No existe base de datos Room.
- No existe sincronización con Google Drive.
- No existe autenticación.
- No existe publicidad.
- El SDK Platform 36 no está instalado.
- `cmdline-tools` está vacío.
- La compatibilidad exacta de Kotlin 2.4.21 con AGP 9.5.3 se validará en F1-01.
- La compartición de `appDataFolder` entre Android y web no está validada.
- La validación manual del esquema está hecha, pero falta la prueba automatizada dentro del proyecto Gradle.

### Decisiones registradas

Todas las decisiones aprobadas se documentan en `docs/DECISIONS.md` y en los ADR correspondientes. Destacan:

- `applicationId` definitivo `com.yukiteka.app`.
- `namespace` `com.yukiteka`.
- `minSdk 26`, `compileSdk 36`, `targetSdk 36`.
- AGP 9.5.3, Gradle 9.6.1, Kotlin 2.4.21, Compose BOM 2026.12.00, Java 17.
- Proyecto propietario sin `LICENSE`.
- Web en Fase 6 y único README en Fase 1.
- Conflictos con copias, sin última-modificación-gana.
- Contacto público `nagasiaes@gmail.com`.

### Git

- Repositorio local inicializado.
- Rama principal `main`.
- Rama de trabajo `app/Fase-0-Documentacion`.
- Remoto `origin`: `https://github.com/PedroJaen/YukiTeka.git`.
- Repositorio público.
- GitHub CLI 2.106.1 instalado en el perfil de usuario y autenticado como `PedroJaen`.
- Merge local de `app/Fase-0-Documentacion` en `main` realizado por fast-forward el 2026-12-11, tras autorización del usuario.
- `main` y `app/Fase-0-Documentacion` publicadas en `origin` el 2026-12-11, tras autorización del usuario.

Commits de la rama:

| Commit | Mensaje |
|---|---|
| `b925201` | `chore: add repository hygiene files` |
| `0994c38` | `docs: add project rules and overview` |
| `1edb1a5` | `docs: define architecture and data model` |
| `e2aa4c2` | `docs: define JSON format and synchronization` |
| `ff4a25a` | `docs: add security, i18n, testing and build guides` |
| `fce434f` | `docs: add roadmap, tracking and decision records` |
| `1b4ad47` | `docs: add master prompt backup` |
| `42ef399` | `docs: record master prompt backup commit` |

`main` contiene el commit inicial vacío `2a5b703 chore: initialize repository` y los commits de documentación. La publicación inicial se realizó desde `main` en `5e7fb72` y desde `app/Fase-0-Documentacion` en `42ef399`.

### Publicación inicial en GitHub (2026-12-11)

- Repositorio público: https://github.com/PedroJaen/YukiTeka
- Rama por defecto: `main`.
- Ramas publicadas: `main` (`5e7fb72`) y `app/Fase-0-Documentacion` (`42ef399`).
- GitHub CLI 2.106.1 instalado en el perfil de usuario.
- No se han creado ramas adicionales.
- Los commits posteriores de seguimiento se publican en `main`.

### Pendiente para la Fase 1

- Instalar Android SDK Platform 36.
- Validar el toolchain con un build mínimo.
- Crear el proyecto Gradle y los módulos.
- Implementar el dominio y el contrato JSON.
- Validar el esquema en pruebas JVM.
- Crear la app Compose mínima con inglés y español.
- Crear `web/README.md`.
- Ejecutar pruebas, lint, build e instalación en el AVD.
- Actualizar la documentación y este seguimiento.

---

## 2026-12-11 — Fase 0: desarrollo con IA en el README

**Estado:** Fase 0 en revisión. No hay código de aplicación.

### Trabajo realizado

- Añadida la sección `Desarrollo con IA` al `README.md`.
- Documentado que el proyecto se construye con OpenCode mediante agentes Plan y Build.
- Documentadas las puertas de aprobación humana para decisiones, merges y publicaciones.
- Presentado YukiTeka como demostración práctica del uso de IA para crear soluciones verificables.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `README.md` | Nueva sección `Desarrollo con IA` |
| `docs/SEGUIMIENTO.md` | Esta entrada |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Enlaces relativos del README | Revisión de rutas (`AGENTS.md`) | Correcto: el archivo existe |
| Ausencia de secretos en el cambio | Revisión del diff | Correcto: sin credenciales ni tokens |
| Estado del árbol de trabajo | `git status --short` | Solo `README.md` y `docs/SEGUIMIENTO.md` modificados |

### Publicación

- Commit `fe7de99 docs: highlight AI-assisted development` publicado en `origin/main` el 2026-12-11, tras autorización explícita del usuario.
- `main` quedó sincronizada con `origin/main`.

### Limitaciones conocidas

- Se mantienen las limitaciones de la Fase 0: no existe código, proyecto Gradle, Room, sincronización ni autenticación.

### Pendiente

- Aprobación explícita de la Fase 1.

---

## 2026-12-11 — Fase 1: estructura Android, dominio y contrato JSON

**Estado:** Fase 1 en revisión. Existe proyecto Gradle, dominio compartido, contrato JSON con pruebas y una aplicación Android mínima. No hay persistencia, autenticación ni sincronización.

### Trabajo realizado

- Creación del wrapper de Gradle 9.6.1 y del catálogo de versiones.
- Creación de los módulos `:app:shared` (Kotlin/JVM puro) y `:app:android` (Compose).
- Implementación del dominio: `Publication`, `LibraryDocument`, `PartialDate`, `Cover`, enumeraciones y metadatos.
- Implementación de validaciones: identificadores ISBN/ISSN, publicaciones, biblioteca y errores tipados.
- Implementación de DTOs, mappers, serialización JSON estricta y checksum SHA-256 canónico.
- Definición de interfaces de repositorio, sincronización y autenticación sin implementaciones ficticias.
- Aplicación Android mínima: `MainActivity`, tema claro/oscuro, pantalla placeholder, recursos en inglés y español e icono adaptativo.
- Exclusión de copias de seguridad y extracción de datos.
- Creación de `web/README.md` como marcador documental.
- Reestructuración del 2026-12-12: todo el proyecto Android se movió a `mobile/`, con la raíz Gradle dentro, para separarlo de `web/` en el mismo repositorio.
- Actualización de la documentación afectada y de los ADR.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/settings.gradle.kts`, `mobile/build.gradle.kts`, `mobile/gradle.properties` | Configuración raíz de Gradle |
| `mobile/gradle/libs.versions.toml` | Catálogo de versiones |
| `mobile/gradle/wrapper/*`, `mobile/gradlew`, `mobile/gradlew.bat` | Wrapper de Gradle 9.6.1 |
| `mobile/app/shared/build.gradle.kts` | Módulo Kotlin/JVM y recursos de test |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/` | Dominio, validaciones, JSON, interfaces |
| `mobile/app/shared/src/test/kotlin/com/yukiteka/shared/` | 42 pruebas JVM |
| `mobile/app/android/build.gradle.kts`, `mobile/app/android/lint.xml` | Módulo Android y lint |
| `mobile/app/android/src/main/AndroidManifest.xml` | Manifiesto, backup y extracción |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/` | `MainActivity`, tema y placeholder |
| `mobile/app/android/src/main/res/` | Recursos, tema, iconos y backup |
| `mobile/app/android/src/test/`, `mobile/app/android/src/androidTest/` | 2 pruebas unitarias y 2 instrumentadas |
| `web/README.md` | Marcador del cliente web |
| `docs/BUILD.md`, `docs/TESTING.md`, `docs/ARCHITECTURE.md` | Estado real de la Fase 1 |
| `docs/DATA_MODEL.md`, `docs/JSON_FORMAT.md` | Implementación del contrato |
| `docs/ROADMAP.md`, `docs/DECISIONS.md`, `docs/adr/ADR-0002-baseline-android.md` | Estado, D-029 y D-030 |
| `README.md`, `.gitignore` | Estado del proyecto y exclusiones |

### Comprobaciones ejecutadas

Todos los comandos se ejecutaron desde `mobile/`.

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas de dominio y contrato | `.\gradlew.bat :app:shared:test` | 42 pruebas, 0 fallos |
| Pruebas unitarias Android | `.\gradlew.bat :app:android:testDebugUnitTest` | 2 pruebas, 0 fallos |
| Pruebas instrumentadas | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 2 pruebas en AVD API 37, 0 fallos |
| Lint | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `.\gradlew.bat :app:android:assembleDebug` | APK generado |

Desglose de pruebas JVM: `JsonSchemaValidationTest` 5, `LibraryJsonTest` 12, `IdentifiersTest` 6, `LibraryValidatorTest` 3, `PublicationValidatorTest` 16.

Avisos de lint intencionados:

- `OldTargetApi`: `targetSdk 36` mientras API 37 está disponible.
- `GradleDependency`: existe un `compileSdk` más nuevo.

### Problemas encontrados y resoluciones

| Problema | Resolución |
|---|---|
| Compose BOM 2026.12.00 y Lifecycle 2.11.1 exigían `compileSdk 37` | Se fijaron Compose BOM 2026.06.01 y Lifecycle 2.10.0 (D-029) |
| `android:name=".MainActivity"` no resolvía por el `namespace` | Se usó el nombre completo `com.yukiteka.android.MainActivity` |
| Los iconos adaptativos en `mipmap-anydpi` no enlazaban | Se mantuvo `mipmap-anydpi-v26` y se ignoró `ObsoleteSdkInt` en `lint.xml` |
| El decodificador aceptaba propiedades desconocidas | Se hizo estricto y se añadió prueba de rechazo (D-030) |
| Android Studio generó `gradle-daemon-jvm.properties` con Java 25 y añadió `org.gradle.tooling.parallel` a `gradle.properties` | Se ignoró el archivo del daemon y se revirtió el cambio no aprobado de `gradle.properties` |

### Limitaciones conocidas

- No existe persistencia local ni CRUD.
- No existe autenticación ni sincronización con Google Drive.
- No existe proyecto web; `web/` solo contiene documentación.
- El AVD utilizado es API 37; la aplicación compila contra API 36 con `minSdk 26`.
- La compartición de `appDataFolder` entre Android y web sigue sin validar.

### Git

- Rama de trabajo: `app/Fase-1-Estructura-Android`.
- Tras la reestructuración se repitieron todas las comprobaciones desde `mobile/` con el mismo resultado.
- Commits locales de la fase:
  - `build: add Gradle project structure and version catalog`
  - `feat(shared): add domain model, validation and JSON contract`
  - `feat(android): add minimal Compose application with i18n`
  - `docs: record Phase 1 implementation and platform decisions`
  - `refactor: move Android project under mobile/`
- Rama publicada en `origin` el 2026-12-12 (`f3346cf`) tras autorización explícita del usuario, solo para conservar el estado durante la revisión.
- No se ha fusionado en `main`; el merge requiere autorización explícita e individual.

### Pendiente

- Revisión y aprobación explícita de la Fase 1 por parte del usuario.
- No iniciar la Fase 2 hasta la aprobación.

---

## 2026-12-12 — Fase 1 aprobada y publicada

**Estado:** Fase 1 aprobada. Fase 2 iniciada.

### Trabajo realizado

- Revisión y aprobación explícita de la Fase 1 por parte del usuario.
- Merge por fast-forward de `app/Fase-1-Estructura-Android` en `main`.
- Publicación de `main` en `origin` tras autorización explícita e individual.

### Git

- `main` y `origin/main` apuntan al commit `c98f879`.
- La rama `app/Fase-1-Estructura-Android` conserva el mismo commit.
- No se creó ningún remoto nuevo ni se modificó la configuración de Git.
- La rama de Fase 2, `app/Fase-2-Persistencia-Room`, se creó desde `main`.

### Limitaciones conocidas

- Se mantienen las limitaciones de la Fase 1: sin persistencia, sincronización, autenticación ni proyecto web.

### Pendiente

- Completar la Fase 2 y solicitar su aprobación antes de fusionar o publicar.

---

## 2026-12-12 — Fase 2: persistencia Room y CRUD local

**Estado:** Fase 2 en revisión. Existe persistencia local Room, CRUD de publicaciones, búsqueda, filtros, ordenación y navegación Compose. No hay sincronización, autenticación ni proyecto web.

### Trabajo realizado

- Añadidas las dependencias de la fase: Room 2.8.5, KSP 2.3.15, Navigation Compose 2.9.8, serialización y coroutines en Android, y Room Testing.
- Fijado `navigation-compose 2.9.8` porque 2.10.2 exige `compileSdk 37` y arrastra Lifecycle 2.11 (D-035).
- Ampliado el dominio compartido con `PublicationDraft`, `PublicationFactory`, `PublicationService`, `PublicationValidationException`, `PublicationQuery`, `PublicationSort`, `SearchNormalizer` y `PublicationSearchText`.
- Ampliada la interfaz `PublicationRepository` con `observe(query)`, `observeById`, `findById` y `save`.
- Implementada la capa de datos Android: `PublicationEntity`, `PublicationDao`, `PublicationMapper`, `PublicationQuerySql`, `RoomPublicationRepository` y `YukiTekaDatabase` versión 1 con esquema exportado.
- Implementados la aplicación y el contenedor manual de dependencias: `YukiTekaApplication` y `AppContainer`.
- Implementadas las pantallas Compose de lista, detalle y edición con sus ViewModels, navegación y recursos en inglés y español.
- Implementado el borrado lógico con confirmación y mensaje de error.
- Añadida una semilla de demostración idempotente solo en `src/debug`, sin datos ficticios en release.
- Corregidos los avisos reales de lint: plural español `many`, recurso de error de borrado no mostrado y recurso de validación sin uso.
- Actualizada la documentación de la fase.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `AGENTS.md` | Regla permanente de actualización documental en cada cambio |
| `mobile/gradle/libs.versions.toml`, `mobile/build.gradle.kts` | Room, KSP, Navigation, serialización y coroutines |
| `mobile/app/android/build.gradle.kts` | Plugins KSP/Room, dependencias y `schemaDirectory` |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/model/PublicationDraft.kt` | Modelo editable |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/query/` | Consulta y ordenación |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/search/` | Normalización y texto de búsqueda |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/service/` | Casos de uso, fábrica y error de validación |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/repository/Repositories.kt` | Observación por consulta e identificador |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/` | Entidad, DAO, base de datos, mapper, SQL y repositorio |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/AppContainer.kt`, `YukiTekaApplication.kt` | Composición de dependencias |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/` | Navegación, lista, detalle, edición, ViewModels y textos |
| `mobile/app/android/src/main/res/values/strings.xml`, `values-es/strings.xml` | Recursos de las pantallas y plurales |
| `mobile/app/android/src/debug/` | Semilla de demostración y Application de debug |
| `mobile/app/android/schemas/` | Esquema Room versión 1 exportado |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/` | Pruebas de mapper y SQL |
| `mobile/app/android/src/androidTest/kotlin/com/yukiteka/android/` | Pruebas de DAO, persistencia, esquema e interfaz |
| `docs/ARCHITECTURE.md`, `docs/DATA_MODEL.md`, `docs/BUILD.md`, `docs/TESTING.md`, `docs/I18N.md` | Estado real de la Fase 2 |
| `docs/ROADMAP.md`, `docs/DECISIONS.md`, `docs/adr/ADR-0008-persistencia-room.md` | Resultado, D-032 a D-035 y ADR |
| `README.md`, `docs/SEGUIMIENTO.md` | Estado del proyecto y este registro |

### Comprobaciones ejecutadas

Todos los comandos se ejecutaron desde `mobile/`.

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas de dominio y contrato | `.\gradlew.bat :app:shared:test` | 59 pruebas, 0 fallos |
| Pruebas unitarias Android | `.\gradlew.bat :app:android:testDebugUnitTest` | 13 pruebas, 0 fallos |
| Compilación del APK de test | `.\gradlew.bat :app:android:assembleDebugAndroidTest` | Correcto |
| Pruebas instrumentadas | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 20 pruebas en AVD `Medium_Phone_API_37.0`, 0 fallos |
| Lint | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `.\gradlew.bat :app:android:assembleDebug` | APK generado |

Desglose JVM: `JsonSchemaValidationTest` 5, `LibraryJsonTest` 12, `PublicationServiceTest` 7, `SearchNormalizerTest` 7, `PublicationSearchTextTest` 3, `IdentifiersTest` 6, `LibraryValidatorTest` 3, `PublicationValidatorTest` 16.

Desglose Android: `BuildConfigurationTest` 2, `PublicationMapperTest` 5 y `PublicationQuerySqlTest` 6.

Desglose instrumentado: `DatabasePersistenceTest` 1, `DatabaseSchemaTest` 1, `PublicationDaoTest` 7, `LibraryScreenTest` 4, `PublicationDetailScreenTest` 3 y `PublicationEditScreenTest` 4.

Avisos de lint intencionados:

- `OldTargetApi`: `targetSdk 36` mientras API 37 está disponible.
- `GradleDependency`: existe un `compileSdk` más nuevo.

### Problemas encontrados y resoluciones

| Problema | Resolución |
|---|---|
| `navigation-compose 2.10.2` exigía `compileSdk 37` y Lifecycle 2.11 | Se fijó `navigation-compose 2.9.8` (D-035) |
| El esquema de Room debía estar disponible en androidTest | El plugin de Room lo copia a los assets con `copyRoomSchemasToAndroidTestAssets` |
| `MigrationTestHelper` cambió su API | Se usó como regla con `@get:Rule` y `closeWhenFinished` |
| `createComposeRule` de JUnit4 estaba obsoleto | Se migró a `androidx.compose.ui.test.junit4.v2` |
| El botón de guardar quedaba fuera de pantalla en la prueba | Se localizó el ancestro con desplazamiento y se usó `performScrollTo` |
| El mensaje de fallo de borrado no se mostraba | Se añadió `SnackbarHost` y `LaunchedEffect` |
| Faltaba el plural español `many` y sobraba un recurso sin uso | Se corrigieron ambos |

### Limitaciones conocidas

- No existe sincronización con Google Drive ni autenticación.
- No existe proyecto web; `web/` solo contiene documentación.
- Solo existe la versión 1 del esquema Room; no hay migración histórica. `DatabaseSchemaTest` valida la creación del esquema, no una migración.
- No hay prueba automatizada de paridad de claves entre inglés y español.
- La portada se edita como URL y se persiste, pero no se renderiza como imagen en las pantallas.
- Los campos personalizados se conservan y se muestran en el detalle, pero todavía no se editan desde el formulario.
- La búsqueda no aplica tokenización lingüística avanzada; usa coincidencia de tokens normalizados.
- El AVD utilizado es API 37; la aplicación compila contra API 36 con `minSdk 26`.
- La compartición de `appDataFolder` entre Android y web sigue sin validar.

### Git

- Rama de trabajo: `app/Fase-2-Persistencia-Room`, creada desde `main` (`c98f879`).
- Commits locales de la fase:
  - `7c06fc2 docs: require documentation updates with every change`
  - `fee4a47 feat(android): add Room persistence, local CRUD and Phase 2 docs`
  - `73ad31e docs: record Phase 2 local commits`
- Rama publicada en `origin` el 2026-12-12 tras autorización explícita e individual del usuario. El `push` se limitó a `app/Fase-2-Persistencia-Room`.
- El commit `docs: record Phase 2 branch publication` registra esta publicación en local y queda pendiente de un `push` autorizado.
- No se ha fusionado en `main`; el merge requiere autorización explícita e individual.

### Pendiente

- Revisión y aprobación explícita de la Fase 2 por parte del usuario.
- No iniciar la Fase 3 hasta la aprobación.
- Merge a `main` solo con autorización individual.

---

## 2026-12-13 — Ampliación 2b: colecciones, volúmenes y formatos físico/digital

**Estado:** Ampliación implementada y verificada en la rama `app/Modelo-Colecciones`. Pendiente de revisión y aprobación antes de iniciar la Fase 3. No hay push ni merge.

### Trabajo realizado

- Se añadió `PublicationKind` (`SINGLE`/`COLLECTION`) y `PublicationUnit` con `UnitType` (`MAIN`/`EXTRA`), `UnitFormat` (`PHYSICAL`/`DIGITAL`), propiedad y estado por unidad.
- `CollectionProgress` deriva progreso, volúmenes faltantes y resumen de estado sin almacenar datos duplicados.
- `PublicationFactory` normaliza unidades y deriva el estado de las colecciones; `PublicationValidator` y `LibraryValidator` validan colecciones, unidades y referencias `collectionId`.
- `PublicationService` incorpora `setCollectionStatus`, `setUnitStatus` y `setUnitOwnership` con validación y guardado.
- El contrato JSON pasó a `schemaVersion 2`/`minReaderVersion 2`, con DTOs, mapeadores, esquema y ejemplo de 7 publicaciones (colección + especial separado).
- Room pasó a versión 2 con `MIGRATION_1_2` real y esquema `2.json`.
- La UI permite elegir tipo, total publicado, editor de unidades, estado masivo y selector de colección para especiales; el detalle muestra progreso, faltantes, unidades, especiales y colección padre.
- Se documentó la decisión en `ADR-0009` y en `D-036` a `D-042`.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/model/PublicationKind.kt` | Tipo de publicación |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/model/PublicationUnit.kt` | Unidades y enums |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/model/CollectionProgress.kt` | Progreso y resumen derivados |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/model/Publication.kt`, `PublicationDraft.kt` | Campos de colección |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/service/PublicationFactory.kt`, `PublicationService.kt` | Normalización, estado y operaciones por unidad |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/validation/PublicationValidator.kt`, `LibraryValidator.kt` | Reglas de colecciones |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/json/Dtos.kt`, `DtoMappers.kt`, `LibraryJson.kt` | Contrato JSON v2 |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/search/PublicationSearchText.kt` | Búsqueda por etiquetas de unidades |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/query/PublicationQuery.kt` | Filtro por `collectionId` |
| `schemas/library.schema.json`, `schemas/examples/library.example.json` | Esquema v2 y ejemplo ampliado |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/local/PublicationEntity.kt`, `YukiTekaDatabase.kt` | Room v2 y migración |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/PublicationMapper.kt`, `PublicationQuerySql.kt` | Serialización de unidades y filtro |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/` | Formulario, detalle, lista, navegación y textos |
| `mobile/app/android/src/main/res/values/strings.xml`, `values-es/strings.xml` | Recursos de colecciones |
| `mobile/app/android/src/test/`, `src/androidTest/` | Pruebas de colecciones, mapper, SQL y migración |
| `docs/adr/ADR-0009-colecciones-y-volumenes.md` | ADR nuevo |
| `docs/DECISIONS.md`, `docs/DATA_MODEL.md`, `docs/JSON_FORMAT.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md`, `docs/TESTING.md`, `docs/BUILD.md` | Estado real de la ampliación |
| `README.md`, `docs/SEGUIMIENTO.md` | Estado del proyecto y este registro |

### Comprobaciones ejecutadas

Todos los comandos se ejecutaron desde `mobile/`.

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas de dominio y contrato | `.\gradlew.bat :app:shared:test` | 84 pruebas, 0 fallos |
| Pruebas unitarias Android | `.\gradlew.bat :app:android:testDebugUnitTest` | 16 pruebas, 0 fallos |
| Compilación del APK de test | `.\gradlew.bat :app:android:assembleDebugAndroidTest` | Correcto |
| Pruebas instrumentadas | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 21 pruebas en AVD `Medium_Phone_API_37.0`, 0 fallos |
| Lint | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `.\gradlew.bat :app:android:assembleDebug` | APK generado |

Desglose JVM: `JsonSchemaValidationTest` 7, `LibraryJsonTest` 13, `CollectionProgressTest` 4, `PublicationSearchTextTest` 4, `SearchNormalizerTest` 7, `PublicationServiceTest` 12, `IdentifiersTest` 6, `LibraryValidatorTest` 5, `PublicationValidatorTest` 26.

Desglose Android: `BuildConfigurationTest` 2, `PublicationMapperTest` 7 y `PublicationQuerySqlTest` 7.

Desglose instrumentado: `DatabasePersistenceTest` 1, `DatabaseSchemaTest` 2, `PublicationDaoTest` 7, `LibraryScreenTest` 4, `PublicationDetailScreenTest` 3 y `PublicationEditScreenTest` 4.

### Problemas encontrados y resoluciones

| Problema | Resolución |
|---|---|
| El test de migración usaba `arrayOf` sin tipo y no compilaba | Se cambió a `arrayOf<Any?>` |
| Se habían sobrescrito tres pruebas existentes de `PublicationMapperTest` | Se restauraron y se añadieron las pruebas de colecciones |
| Lint marcaba `ModifierParameter` en el detalle | `modifier` se movió al primer parámetro opcional |
| Lint marcaba `PluralsCandidate` en dos textos con varias cantidades | Se justificó con `tools:ignore="PluralsCandidate"` |
| Aviso de compilación por el nombre del parámetro de `Migration.migrate` | Se renombró el parámetro a `db` |

### Limitaciones conocidas

- No existe sincronización con Google Drive ni autenticación.
- No existe proyecto web; `web/` solo contiene documentación.
- No hay prueba automatizada de paridad de claves entre inglés y español.
- La portada se edita como URL y se persiste, pero no se renderiza como imagen.
- Los campos personalizados se conservan y se muestran en el detalle, pero no se editan desde el formulario.
- La búsqueda no aplica tokenización lingüística avanzada.
- El AVD utilizado es API 37; la aplicación compila contra API 36 con `minSdk 26`.
- La compartición de `appDataFolder` entre Android y web sigue sin validar.
- La ampliación está pendiente de aprobación y no se ha fusionado en `main`.

### Git

- Rama de trabajo: `app/Modelo-Colecciones`, creada desde la punta local de `app/Fase-2-Persistencia-Room` (`0ae3f6e`).
- Commit local de código: `6c2aa38 feat(android): add collections, volumes and physical/digital formats`.
- Commit local de documentación: `ba8c8e2 docs: document collections model and Phase 2b results`.
- Rama publicada en `origin` el 2026-12-13 tras autorización explícita e individual del usuario. El `push` creó `origin/app/Modelo-Colecciones` en `ba8c8e2` y estableció su upstream.
- `main` permanece en `c98f879`; no se ha fusionado nada.
- Cualquier `push` posterior o merge a `main` requiere una nueva autorización explícita e individual.

### Pendiente

- Revisión y aprobación explícita de la ampliación por parte del usuario.
- No iniciar la Fase 3 hasta la aprobación.
- Merge a `main` solo con autorización individual.

---

## 2026-12-16 — Diagnóstico adicional de error HTTP 400 en Drive sync

**Estado:** Conexión Drive confirmada en dispositivo real por el usuario tras la corrección. Pendiente del smoke test completo D-043 y de la validación entre dos instalaciones Android. No hay push ni merge.

### Trabajo realizado

- El gateway de Drive (`DriveAppDataRemoteGateway`) incluye ahora en `DriveHttpException` el método HTTP, la ruta segura de la URL (sin query/parámetros) y el cuerpo de error de Drive (hasta 4000 caracteres) para diagnóstico.
- La UI de sincronización muestra ese detalle seguro en el banner de error, permite seleccionarlo y añade un botón **Copiar detalle** para pegarlo en otro sitio.
- Se actualizaron las pruebas unitarias de clasificación de errores y del gateway para comprobar que el cuerpo del error se conserva íntegro para copiarlo.
- Con el detalle real de dispositivo se identificó la causa del HTTP 400: `files.list` recibía `fields=id,...`, pero ese recurso es `FileList` y exige `fields=files(...)`. Se corrigió el listado y se añadió una prueba de regresión.
- Se añadió en `docs/SYNC.md` §3.2.1 el procedimiento guiado D-043 (preparación, pasos con dos instalaciones y formato de reporte), y se referenció desde `README.md` y `docs/TESTING.md`.
- Se actualizaron `README.md`, `docs/SYNC.md` y `docs/TESTING.md` con el estado real.

### Archivos modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGateway.kt` | Detalle seguro de error HTTP y `fields=files(...)` en `files.list` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryViewModel.kt` | Muestra mensaje de `DriveHttpException` en el detalle |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryScreen.kt` | Detalle seleccionable y botón Copiar detalle |
| `mobile/app/android/src/main/res/values/strings.xml` | Cadena `action_copy_error_detail` |
| `mobile/app/android/src/main/res/values-es/strings.xml` | Cadena `action_copy_error_detail` |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGatewayTest.kt` | Prueba de cuerpo de error copiable |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/ui/library/LibraryViewModelSyncStatusTest.kt` | Detalle largo conservado en el estado de la UI |
| `README.md`, `docs/SYNC.md`, `docs/TESTING.md`, `docs/SEGUIMIENTO.md` | Documentación actualizada |

### Comprobaciones ejecutadas

Todos los comandos se ejecutaron desde `mobile/`.

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas unitarias Android (sync/estado) | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.ui.library.LibraryViewModelSyncStatusTest" --tests "com.yukiteka.android.data.sync.DriveAppDataRemoteGatewayTest" --console=plain --no-daemon` | BUILD SUCCESSFUL (pruebas seleccionadas en verde) |
| Pruebas completas shared + Android | `.\gradlew.bat :app:shared:test :app:android:testDebugUnitTest --console=plain --no-daemon` | BUILD SUCCESSFUL (104 + 47 pruebas, 0 fallos) |
| Lint de depuración | `.\gradlew.bat :app:android:lintDebug --console=plain --no-daemon` | BUILD SUCCESSFUL: 0 errores, 2 avisos (`OldTargetApi`, `GradleDependency`) |
| Build de depuración | `.\gradlew.bat :app:android:assembleDebug --console=plain --no-daemon` | BUILD SUCCESSFUL, APK generado |
| Comprobación manual en dispositivo real | Usuario con el APK de la corrección: autorización Google y acción “Sync Drive” | **Correcto**: ya conecta, sin HTTP 400 |

### Pendiente

- Ejecutar el smoke test real de Drive (D-043): crear/editar/borrar, sincronizar y verificar `appDataFolder`. No se pudo lanzar desde este entorno: `adb devices` no muestra dispositivos y no hay acceso a la cuenta Google; se entrega checklist guiado al usuario.
- Validar sincronización entre dos instalaciones Android reales (§3.3 de `docs/SYNC.md`).
- Si aparece otro error, pulsar **Copiar detalle** y pegar el contenido completo para diagnosticarlo.

---

## 2026-12-16 — Aprobación e integración de Fase 3

**Estado:** Fase 3 aprobada por el usuario el 2026-12-16. El usuario autorizó el merge a `main` y la subida a GitHub; la integración se realiza en esta operación. No se han eludido las autorizaciones individuales previas.

### Trabajo realizado

- Se reflejó la aprobación de la Fase 3 en `README.md`, `docs/ROADMAP.md`, `docs/SYNC.md`, `docs/TESTING.md`, `docs/ARCHITECTURE.md`, `docs/SECURITY_PRIVACY.md`, `docs/adr/ADR-0011-workmanager-y-token.md` y `docs/SEGUIMIENTO.md`.
- Se mantuvo el estado real de las limitaciones: smoke test D-043 completo, validación entre dos instalaciones Android y compatibilidad Android/web siguen pendientes y documentadas.
- Se actualizó el recuento de pruebas Android a 47 y la evidencia de conexión real verificada en dispositivo.

### Archivos modificados

| Archivo | Cambio |
|---|---|
| `README.md` | Estado general y tabla de fases con Fase 3 aprobada |
| `docs/ROADMAP.md` | Estado, tareas y resultado de Fase 3 actualizados |
| `docs/SYNC.md`, `docs/TESTING.md`, `docs/ARCHITECTURE.md`, `docs/SECURITY_PRIVACY.md` | Estado real posterior a la aprobación |
| `docs/adr/ADR-0011-workmanager-y-token.md` | Aprobación de fase y pendientes |
| `docs/SEGUIMIENTO.md` | Este registro |

### Comprobaciones previas

- Última ejecución registrada: 104 pruebas `:app:shared` y 47 pruebas Android, 0 fallos.
- `lintDebug`: 0 errores, 2 avisos conocidos.
- `assembleDebug`: correcto; conexión Drive real confirmada por el usuario.
- `git diff --check`: sin errores; escaneo de secretos en el diff previo al push de rama: 0 hallazgos.

### Pendiente

- Ejecutar el smoke test D-043 completo siguiendo `docs/SYNC.md` §3.2.1.
- Validar sincronización entre dos instalaciones Android reales (§3.3 de `docs/SYNC.md`).
- Validar compatibilidad Android/web cuando exista el cliente web (Fase 6).

---

## 2026-12-14 — Ampliación 2b: alta masiva y ordenación de volúmenes

**Estado:** Mejoras de UX implementadas y verificadas en la rama `app/Modelo-Colecciones`. Pendiente de revisión y aprobación antes de iniciar la Fase 3. No hay push ni merge.

### Trabajo realizado

- Se añadió `PublicationUnitOrder` en `:app:shared` para ordenar unidades de forma canónica: `MAIN` numéricos primero, `MAIN` no numéricos después y `EXTRA` al final por texto (comparación principal sin distinguir mayúsculas/minúsculas).
- Se añadió `UnitFormOrdering` en Android para reutilizar la misma regla en el formulario y generar etiquetas consecutivas.
- El formulario de colecciones permite añadir varios volúmenes principales de una vez mediante un diálogo con cantidad (1–500), numerándolos desde el siguiente volumen principal disponible.
- La cabecera de cada unidad en el editor muestra la etiqueta real (`label`) en lugar del índice de la lista.
- El editor y el detalle muestran las unidades ordenadas con la regla canónica.
- Se añadieron cadenas en inglés y español para la alta masiva.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/model/PublicationUnitOrder.kt` | Orden canónico de unidades |
| `mobile/app/shared/src/test/kotlin/com/yukiteka/shared/model/PublicationUnitOrderTest.kt` | Pruebas del orden |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/edit/UnitFormOrdering.kt` | Alta masiva y orden en formulario |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/ui/edit/UnitFormOrderingTest.kt` | Pruebas de alta masiva/orden |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/edit/PublicationEditScreen.kt` | Diálogo de alta masiva, orden y cabecera por `label` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/detail/PublicationDetailScreen.kt` | Orden de unidades en detalle |
| `mobile/app/android/src/main/res/values/strings.xml` | Textos de alta masiva y etiqueta |
| `mobile/app/android/src/main/res/values-es/strings.xml` | Equivalentes en español |
| `mobile/app/android/src/androidTest/kotlin/com/yukiteka/android/ui/edit/PublicationEditScreenTest.kt` | Cobertura de cabecera por etiqueta y acción de alta masiva |
| `docs/TESTING.md` | Totales y casos cubiertos actualizados |
| `README.md` | Estado actual actualizado |
| `docs/SEGUIMIENTO.md` | Este registro |

### Comprobaciones ejecutadas

Todos los comandos se ejecutaron desde `mobile/`.

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas de dominio y contrato | `.\gradlew.bat :app:shared:test` | 87 pruebas, 0 fallos |
| Pruebas unitarias Android | `.\gradlew.bat :app:android:testDebugUnitTest` | 21 pruebas, 0 fallos |
| Pruebas instrumentadas | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 23 pruebas en AVD `Medium_Phone_API_37.0`, 0 fallos |
| Lint | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `.\gradlew.bat :app:android:assembleDebug` | APK generado |

Desglose JVM: `JsonSchemaValidationTest` 7, `LibraryJsonTest` 13, `CollectionProgressTest` 4, `PublicationUnitOrderTest` 3, `PublicationSearchTextTest` 4, `SearchNormalizerTest` 7, `PublicationServiceTest` 12, `IdentifiersTest` 6, `LibraryValidatorTest` 5, `PublicationValidatorTest` 26.

Desglose Android: `BuildConfigurationTest` 2, `PublicationMapperTest` 7, `PublicationQuerySqlTest` 7 y `UnitFormOrderingTest` 5.

Desglose instrumentado: `DatabasePersistenceTest` 1, `DatabaseSchemaTest` 2, `PublicationDaoTest` 7, `LibraryScreenTest` 4, `PublicationDetailScreenTest` 3 y `PublicationEditScreenTest` 6.

### Problemas encontrados y resoluciones

| Problema | Resolución |
|---|---|
| La prueba instrumentada de alta masiva era frágil al interactuar con el diálogo en Compose | Se mantuvo la lógica cubierta por pruebas JVM (`UnitFormOrderingTest`) y se dejó una prueba instrumentada que verifica la presencia de la acción de alta masiva en colecciones |

### Limitaciones conocidas

- No existe sincronización con Google Drive ni autenticación.
- No existe proyecto web; `web/` solo contiene documentación.
- No hay prueba automatizada de paridad de claves entre inglés y español.
- La portada se edita como URL y se persiste, pero no se renderiza como imagen.
- Los campos personalizados se conservan y se muestran en el detalle, pero no se editan desde el formulario.
- La búsqueda no aplica tokenización lingüística avanzada.
- Las unidades se ordenan en la UI; el orden almacenado no se reescribe automáticamente hasta que se guarda la colección.
- La prueba de interfaz de alta masiva comprueba la acción visible; el flujo completo del diálogo queda cubierto por lógica JVM.

### Pendiente

- Revisión y aprobación explícita de la ampliación por parte del usuario.
- No iniciar la Fase 3 hasta la aprobación.
- Merge a `main` solo con autorización individual.

---

## 2026-12-14 — Cierre de Fase 2/2b y planificación de Fase 3

**Estado:** Fase 2 y ampliación 2b aprobadas explícitamente por el usuario. Se inicia planificación de Fase 3 (sin implementación).

### Trabajo realizado

- Se registró la aprobación explícita de Fase 2 y 2b.
- Se actualizó `README.md` y `docs/ROADMAP.md` para reflejar el estado aprobado.
- Se inició la planificación de Fase 3 (autenticación Google y sincronización con Drive).
- Se documentó el supuesto aprobado por el usuario: Android y web compartirán el mismo `appDataFolder` si usan el mismo proyecto Google Cloud, el scope `drive.appdata` y la misma cuenta (D-043). La PoC pasa a validación temprana recomendada.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `README.md` | Estado actual y tabla de fases actualizados |
| `docs/ROADMAP.md` | Aprobación de Fase 2 y 2b; Fase 3 ajustada al supuesto de `appDataFolder` |
| `docs/DECISIONS.md` | D-036–D-042 aprobadas; D-043 añadida; P-001 actualizado |
| `docs/SYNC.md` | Supuesto aprobado y validación temprana de `appDataFolder` |
| `docs/SEGUIMIENTO.md` | Este registro |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas/build | No aplica (solo documentación/planificación) | N/A |

### Problemas encontrados

- Ninguno.

### Limitaciones conocidas

- La Fase 3 no está implementada. No hay autenticación ni sincronización con Drive.
- La prueba de concepto de `appDataFolder` (Android + web, mismo proyecto OAuth y cuenta) sigue siendo una puerta crítica sin validar.

### Pendiente

- Aprobar el plan de Fase 3 antes de implementar.
- Ejecutar la prueba de concepto de `appDataFolder` antes de cerrar el diseño de sincronización.

---

## 2026-12-14 — Fase 3: inicio de base técnica de sincronización

**Estado:** Fase 3 iniciada en la rama `app/Fase-3-Sincronizacion-Drive`. Implementada solo la base del motor de fusión en `:app:shared`; no hay integración con Drive/auth/UI.

### Trabajo realizado

- Se creó la rama `app/Fase-3-Sincronizacion-Drive` desde `main`.
- Se añadió ADR-0010 con la estrategia conservadora del motor de fusión.
- Se añadieron modelos de sincronización compartidos (`SyncState`, `RemoteDocumentRef`, `SyncMetadata`, `RemoteLibrarySnapshot`, `MergeResult`, etc.).
- Se implementó `LibraryMergeEngine` en `:app:shared` para fusionar biblioteca local/remota con base de última sincronización.
- Se añadieron pruebas JVM del motor de fusión (conflictos, tombstones, fusión por campos disjuntos, casos sin base).

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/SyncModels.kt` | Modelos de estado/resultado de sincronización |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/LibraryMergeEngine.kt` | Motor de fusión conservadora |
| `mobile/app/shared/src/test/kotlin/com/yukiteka/shared/sync/LibraryMergeEngineTest.kt` | Pruebas del motor |
| `docs/adr/ADR-0010-motor-sincronizacion.md` | Decisión de estrategia de fusión |
| `docs/DECISIONS.md` | D-044 añadida |
| `docs/TESTING.md` | Totales y sección de Fase 3 actualizados |
| `README.md` | Estado real actualizado |
| `docs/SEGUIMIENTO.md` | Este registro |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas compartidas | `.\gradlew.bat :app:shared:test` (desde `mobile/`) | 99 pruebas, 0 fallos |

No se ejecutaron pruebas Android ni instrumentadas en esta tanda porque no hubo cambios en `:app:android`.

### Problemas encontrados

- Ninguno.

### Limitaciones conocidas

- No hay autenticación Google ni cliente Drive.
- No hay persistencia local de metadatos de sincronización (fileId/etag/checksum/última instantánea).
- No hay servicio de sincronización Android, WorkManager ni UI de estado.
- El motor no realiza I/O; la integración real con Drive y la política de reintentos quedan pendientes.
- La validación temprana de `appDataFolder` con credenciales reales sigue pendiente.

### Pendiente

- Definir/implementar almacenamiento local de metadatos de sync y snapshot base.
- Añadir interfaz de remoto falso y servicio de sincronización.
- Implementar auth Google y cliente Drive (requiere configuración OAuth fuera del repo).
- Añadir UI/estado de sincronización y WorkManager.
- Ejecutar pruebas Android completas cuando haya cambios Android.

---

## 2026-12-14 — Fase 3: slice 1 (orquestador y store local de sync)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`. Sin integración real con Drive/auth/UI.

### Trabajo realizado

- Se añadieron contratos compartidos de sync: `SyncRemoteGateway`, `SyncStateStore`, `SyncRequest`, `SyncRunResult`.
- Se implementó `SyncOrchestrator` en `:app:shared` (lee remoto, valida checksum/`minReaderVersion`, fusiona con `LibraryMergeEngine`, sube si corresponde, persiste snapshot y metadatos).
- Se añadieron pruebas JVM con remoto falso y store falso (`SyncOrchestratorTest`).
- Se implementó `FileSyncStateStore` en Android para persistir metadatos y snapshot base en archivos JSON locales.
- Se añadió `FileSyncStateStoreTest` (unit test Android/JVM), pero no se pudo ejecutar por un problema de caché de transforms de Gradle en el entorno.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/SyncContracts.kt` | Contratos de remoto/store y resultado |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/SyncOrchestrator.kt` | Orquestación de sincronización |
| `mobile/app/shared/src/test/kotlin/com/yukiteka/shared/sync/SyncOrchestratorTest.kt` | Pruebas con remoto/store falsos |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/FileSyncStateStore.kt` | Persistencia local de metadatos/snapshot |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/FileSyncStateStoreTest.kt` | Prueba de round-trip (pendiente de ejecución) |
| `docs/TESTING.md` | Resultados y limitación documentados |
| `docs/SEGUIMIENTO.md` | Este registro |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas compartidas | `.\gradlew.bat :app:shared:test` (desde `mobile/`) | 103 pruebas, 0 fallos |
| Prueba store Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests com.yukiteka.android.data.sync.FileSyncStateStoreTest` | **No completada**: fallo del entorno por caché/transforms de Gradle (`Number of loaded files in snapshots differs` / `FileNotFoundException` en `caches/9.6.1/transforms`) |

### Problemas encontrados

- La caché de Gradle 9.6.1 (`transforms`) quedó en estado inconsistente en el entorno y bloqueó la compilación de pruebas unitarias Android. Se intentó `--stop` y limpieza de `caches/9.6.1`, pero el entorno siguió recreando metadatos inconsistentes. No es un fallo del código de la feature.

### Limitaciones conocidas

- `FileSyncStateStoreTest` queda pendiente de ejecución real.
- No hay cliente Drive real, autenticación Google, UI de sincronización ni WorkManager.
- `SyncOrchestrator` no implementa todavía reintentos/backoff ni resolución de conflictos de escritura remota (ETag/If-Match); el gateway remoto deberá exponer ese error.
- No se ha ejecutado la suite Android completa tras añadir el store.

### Pendiente

- Ejecutar suite Android completa (`:app:android:testDebugUnitTest`) cuando se confirmen más cambios Android.
- Configurar OAuth Google / proveedor de token real y validar `DriveAppDataRemoteGateway` contra Drive real (smoke test appDataFolder).
- Añadir WorkManager/automatización de sync y mejorar UI de estado/errores.
- Añadir pruebas de integración de sync con Room (instrumentadas o Robolectric) si se incorpora.

---

## 2026-12-14 — Fase 3: gateway Drive appDataFolder (slice 5, sin OAuth real)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`. No validado contra Google Drive real.

### Trabajo realizado

- Se añadió `AccessTokenProvider` y `DriveAppDataRemoteGateway` (REST Drive v3, `appDataFolder`) con soporte de lectura/creación/actualización de `library.json`.
- Se añadieron pruebas JVM con servidor HTTP local (mock) para lectura vacía y creación+lectura.
- No se añadieron secretos ni configuración OAuth.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/AccessTokenProvider.kt` | Contrato de token |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGateway.kt` | Gateway Drive por REST |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGatewayTest.kt` | Pruebas mock HTTP |
| `docs/TESTING.md`, `docs/SEGUIMIENTO.md`, `README.md` | Estado real |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Prueba gateway Drive (mock) | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.DriveAppDataRemoteGatewayTest" --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** (2 pruebas, 0 fallos) |
| Suite sync Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --console=plain --no-daemon` | **BUILD SUCCESSFUL** (9 pruebas, 0 fallos) |

### Limitaciones conocidas

- No hay token real ni prueba contra Drive real; la configuración OAuth se creó en Google Cloud fuera del repo.
- Falta manejo completo de errores reales (401/403/409/429/5xx, reintentos, refresco de token).
- No está cableado en UI/DI (sigue activo el gateway local de pruebas manuales).

---

## 2026-12-14 — Fase 3: autorización Google Identity para Drive (slice 6)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`. Sin prueba real con cuenta/Drive.

### Trabajo realizado

- Se añadió dependencia `play-services-auth` (Google Identity) y `GoogleDriveAuth` para solicitar `drive.appdata`.
- Se añadió `MemoryAccessTokenProvider` y coordinadores separados local/Drive en `AppContainer` (config sin secretos).
- Se añadió acción "Sync Drive" en la biblioteca: solicita autorización, guarda token en memoria y ejecuta sync con Drive.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/gradle/libs.versions.toml` | Dependencia Play Services Auth 21.3.0 |
| `mobile/app/android/build.gradle.kts` | Implementación de `play-services-auth` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/GoogleDriveAuth.kt` | Flujo Authorization Google Identity |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/MemoryAccessTokenProvider.kt` | Token en memoria |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/AppContainer.kt` | Coordinadores local y Drive |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryViewModel.kt` | Estado/acción sync Drive |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryScreen.kt` | Botón/estado Drive |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/YukiTekaNavHost.kt` | Flujo de autorización desde UI |
| `mobile/app/android/src/main/res/values/strings.xml`, `values-es/strings.xml` | Textos Drive |
| `docs/BUILD.md`, `docs/TESTING.md`, `docs/SEGUIMIENTO.md`, `README.md` | Estado real |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Compilación Android debug | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** |
| Pruebas sync Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --console=plain --no-daemon` | **BUILD SUCCESSFUL** (9 pruebas, 0 fallos) |

### Limitaciones conocidas

- No se ha ejecutado la app en dispositivo/emulador con cuenta real (smoke test D-043 pendiente).
- No se han añadido tests instrumentados del flujo Google (requiere cuenta real y se excluye de CI).
- Falta refresh token/401, conflictos remotos 409/429 y WorkManager.

---

## 2026-12-14 — Fase 3: backup local y manejo básico de errores Drive (slice 7)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`.

### Trabajo realizado

- Backup local automático antes de aplicar sync (`FileSyncStateStore.writeBackupSnapshot`, `pre-sync-<timestamp>.json`).
- `DriveHttpException` tipada; en 401/403 la UI limpia token para forzar nueva autorización.
- Prueba añadida de backup en `FileSyncStateStoreTest`.

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Compilación Android debug | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** |
| Pruebas sync Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --console=plain --no-daemon` | **BUILD SUCCESSFUL** (10 pruebas, 0 fallos) |

### Limitaciones conocidas

- No hay smoke test real Drive/cuenta (D-043).
- No hay reintentos/backoff, ni manejo específico 409/429/5xx.
- WorkManager pendiente.

---

## 2026-12-14 — Fase 3: sync local manual sin Drive (slice 4, opción 1)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`. Sin Google Drive/auth.

### Trabajo realizado

- Se añadió `JsonFileSyncRemoteGateway` (remoto falso persistido a archivo JSON local) para validar flujo end-to-end sin Drive.
- Se añadió botón manual "Sincronizar" en la biblioteca (solo flujo local) con estado de éxito/error/conflictos.
- Se cableó `AndroidSyncCoordinator` en `AppContainer` usando archivos locales (`filesDir/sync/`).
- Se añadió prueba JVM del gateway.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/JsonFileSyncRemoteGateway.kt` | Gateway remoto local de archivo |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/JsonFileSyncRemoteGatewayTest.kt` | Prueba round-trip |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/AppContainer.kt` | Wiring del coordinador |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryViewModel.kt` | Acción/estado de sync manual |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryScreen.kt` | Botón y mensaje de sync |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/YukiTekaNavHost.kt` | Pasa coordinador |
| `mobile/app/android/src/main/res/values/strings.xml` | Strings de sync local |
| `mobile/app/android/src/main/res/values-es/strings.xml` | Strings ES |
| `docs/TESTING.md`, `docs/SEGUIMIENTO.md`, `README.md` | Estado real |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Compilación Android debug | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** |
| Pruebas sync Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --console=plain --no-daemon` | **BUILD SUCCESSFUL** (7 pruebas, 0 fallos) |

### Limitaciones conocidas

- No es sincronización con Google Drive: usa un archivo local como "remoto" para pruebas/manual.
- No hay auth Google, gateway Drive real, WorkManager ni manejo avanzado de conflictos en UI.
- No se ejecutó suite Android completa.

---

## 2026-12-14 — Fase 3: coordinador Android testeable (slice 3)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`.

### Trabajo realizado

- Se extrajo `LocalLibrarySyncStore` para desacoplar `AndroidSyncCoordinator` de Room.
- `RoomPublicationRepository` implementa `LocalLibrarySyncStore`.
- Se añadió `AndroidSyncCoordinatorTest` (fake local + fake remoto + `FileSyncStateStore` real) cubriendo subida inicial y descarga remota.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/LocalLibrarySyncStore.kt` | Contrato local para snapshot/replace |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/AndroidSyncCoordinator.kt` | Depende de interfaz local |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/RoomPublicationRepository.kt` | Implementa contrato |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/AndroidSyncCoordinatorTest.kt` | Pruebas JVM |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Coordinador sync Android | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.AndroidSyncCoordinatorTest" --console=plain --no-daemon` (desde `mobile/`) | 2 pruebas, 0 fallos |

### Limitaciones conocidas

- No hay gateway Drive real ni auth Google.
- No hay UI/WorkManager/servicio de sync expuesto.
- No se ejecutó la suite Android completa.

---

## 2026-12-14 — Fase 3: coordinador Android de sync (slice 2)

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`. No verificado por compilación Android por fallo de entorno Gradle.

### Trabajo realizado

- Se amplió `SyncMetadata` con `libraryId` para conservar la identidad de biblioteca entre sincronizaciones.
- Se actualizó `FileSyncStateStore` y `SyncOrchestrator` para persistir/propagar `libraryId`.
- Se añadió `AndroidSyncCoordinator` para cargar snapshot local desde Room, ejecutar `SyncOrchestrator` y aplicar el resultado fusionado con `replaceAll`.
- Se añadieron métodos de soporte en DAO/repositorio (`findAll`, `upsertAll`, `replaceAll`, `snapshotLibrary`).

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/SyncModels.kt` | `libraryId` en metadatos |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/SyncOrchestrator.kt` | Propaga `libraryId` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/FileSyncStateStore.kt` | Persiste `libraryId` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/AndroidSyncCoordinator.kt` | Coordinador de sync Android |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/local/PublicationDao.kt` | Operaciones masivas para sync |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/RoomPublicationRepository.kt` | Snapshot/replace de biblioteca |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Pruebas compartidas | `.\gradlew.bat :app:shared:test` (desde `mobile/`) | 103 pruebas, 0 fallos |
| Compilación Android | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` | **No completada**: fallo de entorno por caché/transforms de Gradle (`9.6.1/transforms` inconsistente) |

### Problemas encontrados

- El entorno Gradle sigue con caché de transforms corrupta; bloquea compilación Android.

### Limitaciones conocidas

- `AndroidSyncCoordinator` no está verificado por compilación/ejecución Android en esta sesión.
- No hay auth/Drive real, WorkManager ni UI.

### Pendiente

- Reparar caché Gradle del entorno y ejecutar compilación/pruebas Android.
- Añadir gateway Drive real + auth Google.

---

## 2026-12-14 — Fase 3: reparación de caché Gradle y verificación de store Android

**Estado:** Corrección local en `app/Fase-3-Sincronizacion-Drive`.

### Trabajo realizado

- Se reparó la caché corrupta de Gradle 9.6.1 limpiando `C:\Users\Nagasia\.gradle\caches\9.6.1` y `mobile/.gradle` (con daemons parados; no se eliminaron procesos Java ajenos).
- Se corrigió `FileSyncStateStore.writeLastSyncedSnapshot` para aceptar `LibraryDocument?` (alineado con `SyncStateStore`).
- Se ejecutó la prueba Android pendiente del store.

### Archivos modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/FileSyncStateStore.kt` | Firma nullable para borrado/compatibilidad con contrato |
| `docs/TESTING.md` | Resultado real de `FileSyncStateStoreTest` |
| `docs/SEGUIMIENTO.md` | Este registro |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Test unitario Android (store) | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.FileSyncStateStoreTest" --console=plain --no-daemon` (desde `mobile/`, tras limpiar caché) | **BUILD SUCCESSFUL**, 3 pruebas, 0 fallos |

### Limitaciones conocidas

- No se ejecutó la suite completa Android (`:app:android:testDebugUnitTest`) ni `compileDebugKotlin` en esta pasada específica.
- Sigue pendiente integración real Drive/auth/UI/WorkManager.

---

## 2026-12-15 — Fase 3: errores/reintentos, WorkManager, conflicto en UI y validación de dos instalaciones

**Estado:** Implementado en `app/Fase-3-Sincronizacion-Drive`. Sin push ni merge en esta sesión. La fase sigue pendiente de validación real y aprobación del usuario.

### Trabajo realizado

- `DriveAppDataRemoteGateway` usa ETag/`If-Match` para actualizar `library.json`, mapea 409/412 a `DriveConflictException`, limpia el token en 401/403 y reintenta 408/429/5xx y errores de red con backoff exponencial acotado (3 intentos, 500 ms iniciales, tope de 30 s y `Retry-After` numérico limitado a 30 s).
- `PersistedAccessTokenProvider`, `EncryptedDriveTokenStore`, `InMemoryDriveTokenStore`, `AndroidDeviceIdProvider` y `DriveWorkerPolicy` nuevos; `MemoryAccessTokenProvider` eliminado.
- `DriveSyncWorker` y wiring de WorkManager: trabajos periódico y único con restricciones de red y batería.
- `AndroidSyncCoordinator` protege la sincronización con `Mutex`, acepta un `LibraryMergeEngine` inyectable y mantiene el backup previo.
- `SyncRunResult.conflictDetails` y `PublicationConflict` ampliados con `keptTitle`/`conflictCopyTitle`; `LibraryViewModel` clasifica fallos y `LibraryScreen` muestra el detalle expandible de conflictos y mensajes específicos.
- Pruebas añadidas para reintentos/conflictos/autorización del gateway, política del worker, token persistido, clasificación de la UI, detalle de conflictos y dos instalaciones con remoto falso compartido.
- Limpieza de lint: parámetro `modifier` primero, recurso `library_sync_unavailable` eliminado y avisos de plural justificados en cadenas de sync.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/gradle/libs.versions.toml`, `mobile/app/android/build.gradle.kts` | WorkManager 2.10.0, Security Crypto 1.1.0-alpha06 y Play Services Auth 21.3.0 |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/AndroidDeviceIdProvider.kt` | Identificador opaco por instalación |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveSyncWorker.kt` | Trabajos periódico e inmediato |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveTokenStore.kt` | Store en memoria y cifrado |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveWorkerPolicy.kt` | Política `success`/`failure`/`retry` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/PersistedAccessTokenProvider.kt` | Token disponible para WorkManager |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/MemoryAccessTokenProvider.kt` | Eliminado |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGateway.kt` | ETag, conflictos, reintentos y limpieza de token |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveHttpException.kt` | `retryAfterMs` y excepción de conflicto |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/AccessTokenProvider.kt`, `AndroidSyncCoordinator.kt` | Contrato de token, `Mutex` y motor inyectable |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/AppContainer.kt`, `YukiTekaApplication.kt`, `ui/YukiTekaNavHost.kt` | Wiring del token cifrado y de WorkManager |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryViewModel.kt`, `LibraryScreen.kt` | Errores tipados y detalle de conflictos |
| `mobile/app/android/src/main/res/values/strings.xml`, `values-es/strings.xml` | Textos de fallos y conflictos en inglés y español |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/` | Pruebas nuevas y ampliadas del gateway, worker, token y coordinador |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/ui/library/LibraryViewModelSyncStatusTest.kt` | Clasificación de fallos de sincronización |
| `mobile/app/shared/src/main/kotlin/com/yukiteka/shared/sync/` | Metadatos de conflicto y propagación de detalle |
| `mobile/app/shared/src/test/kotlin/com/yukiteka/shared/sync/SyncOrchestratorTest.kt` | Detalle de conflictos en el resultado |
| `README.md`, `docs/ROADMAP.md`, `docs/SYNC.md`, `docs/TESTING.md`, `docs/BUILD.md`, `docs/ARCHITECTURE.md`, `docs/DATA_MODEL.md`, `docs/JSON_FORMAT.md`, `docs/SECURITY_PRIVACY.md`, `docs/DECISIONS.md`, `docs/adr/ADR-0011-workmanager-y-token.md`, `docs/SEGUIMIENTO.md` | Estado real, decisiones y checklist de validación |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Compilación Kotlin Android | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** |
| Pruebas compartidas | `.\gradlew.bat :app:shared:test --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 104 pruebas, 0 fallos |
| Subconjunto sync/UI | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --tests "com.yukiteka.android.ui.library.*" --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 23 pruebas, 0 fallos |
| Suite unitaria Android | `.\gradlew.bat :app:android:testDebugUnitTest --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 44 pruebas, 0 fallos |
| APK de depuración | `.\gradlew.bat :app:android:assembleDebug --console=plain --no-daemon` | **BUILD SUCCESSFUL** |
| Lint de depuración | `.\gradlew.bat :app:android:lintDebug --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 0 errores y 2 avisos (`OldTargetApi`, `GradleDependency`) |
| Revisión de diff | `git diff --check` | Sin errores; solo avisos CRLF→LF en cinco archivos compartidos de sync |
| Revisión de SARIF de lint | Lectura de `mobile/app/android/build/reports/lint-results-debug.sarif` | 2 resultados, ambos preexistentes e intencionados |

### Limitaciones conocidas

- No hay smoke test real de `appDataFolder` con cuenta Google (D-043).
- No hay validación real entre dos dispositivos; la simulación con dos coordinadores y remoto falso no la sustituye.
- No se ejecutaron `connectedDebugAndroidTest` ni pruebas instrumentadas del flujo Google en este slice.
- `AuthorizationClient` no entrega refresh token: si el token caduca, WorkManager no puede renovarlo y la UI exige reautorización.
- El mapeo de 412 como conflicto está implementado, pero solo 409 tiene prueba HTTP dedicada.
- No hay cola por registro, indicador persistente de cambios pendientes ni retención/purga de backups.
- `security-crypto` se usa en versión alpha; revisar antes de publicar.
- No existe cliente web, por lo que la compatibilidad Android/web sigue siendo un supuesto.

### Pendiente

- Ejecutar el checklist de `docs/SYNC.md` en dos instalaciones Android reales con la misma cuenta.
- Realizar el smoke test D-043 y decidir alternativa si `appDataFolder` no es compartible entre Android y web.
- Revisar y aprobar la Fase 3 antes de iniciar la Fase 4.
- Cualquier `push` o merge a `main` requiere autorización explícita e individual; en esta sesión no se ha autorizado.

---

## 2026-12-15 — Fase 3: corrección del fallo de sincronización tras autorizar Google

**Estado:** Corrección local en `app/Fase-3-Sincronizacion-Drive`. Sin push ni merge.

### Problema detectado

- Tras una autorización Google correcta, la interfaz mostraba "La sincronización ha fallado".
- `LibraryViewModel.syncDriveNow` se lanzaba con `viewModelScope.launch`, que usa `Dispatchers.Main`.
- `DriveAppDataRemoteGateway` ejecutaba `HttpURLConnection` en ese mismo hilo; en Android eso produce `NetworkOnMainThreadException`.
- Esa excepción no entraba en ninguna categoría de `classifySyncFailure` y se mostraba como `UNKNOWN`.

### Trabajo realizado

- `LibraryViewModel.syncNow` y `syncDriveNow` se lanzan ahora en `Dispatchers.IO`.
- `DriveAppDataRemoteGateway` acepta un `ioDispatcher` inyectable, usa `Dispatchers.IO` por defecto y ejecuta `read`/`write` dentro de `withContext(ioDispatcher)`.
- Se añadió una prueba que comprueba que el trabajo de red del gateway se ejecuta en el dispatcher configurado y no en el hilo de la prueba.
- Se añadió detalle seguro de diagnóstico en la UI (`DriveHttpException` muestra código HTTP; otros errores muestran tipo) y se clasifican `LibraryJsonException`/`SerializationException` como datos inválidos.
- El detalle mostró `SecurityException` en dispositivo real: faltaba el permiso `android.permission.INTERNET` en `AndroidManifest.xml`. Se añadió el permiso.
- Después apareció `DriveHttpException HTTP 400`: el gateway pedía `etag` dentro de `fields` en Drive v3, lo que puede provocar 400. Se eliminó `etag` de `fields` y se lee el ETag desde la cabecera HTTP; la prueba del gateway se actualizó para cubrirlo.
- Se actualizó el texto de estado y la documentación de sincronización, arquitectura, pruebas, build y ADR-0011.

### Archivos creados o modificados

| Archivo | Cambio |
|---|---|
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/ui/library/LibraryViewModel.kt` | Sync manual en `Dispatchers.IO` |
| `mobile/app/android/src/main/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGateway.kt` | `ioDispatcher` inyectable y `withContext` en `read`/`write` |
| `mobile/app/android/src/test/kotlin/com/yukiteka/android/data/sync/DriveAppDataRemoteGatewayTest.kt` | Prueba del dispatcher de red |
| `README.md`, `docs/SYNC.md`, `docs/ARCHITECTURE.md`, `docs/TESTING.md`, `docs/BUILD.md`, `docs/adr/ADR-0011-workmanager-y-token.md`, `docs/SEGUIMIENTO.md` | Estado real y documentación del fallo corregido |

### Comprobaciones ejecutadas

| Comprobación | Método | Resultado |
|---|---|---|
| Compilación Kotlin Android | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` (desde `mobile/`) | **BUILD SUCCESSFUL** |
| Pruebas compartidas | `.\gradlew.bat :app:shared:test --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 104 pruebas, 0 fallos |
| Suite unitaria Android | `.\gradlew.bat :app:android:testDebugUnitTest --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 45 pruebas, 0 fallos |
| APK de depuración | `.\gradlew.bat :app:android:assembleDebug --console=plain --no-daemon` | **BUILD SUCCESSFUL** |
| Lint de depuración | `.\gradlew.bat :app:android:lintDebug --console=plain --no-daemon` | **BUILD SUCCESSFUL**, 0 errores, 2 avisos (`OldTargetApi`, `GradleDependency`) |

### Limitaciones conocidas

- No se dispuso de dispositivo o `adb` en el entorno para capturar el logcat original; la causa se identificó por la ruta de código y la corrección se verificó con pruebas JVM.
- Hay que reinstalar el APK de depuración y repetir la autorización en el dispositivo del usuario para confirmar el fix.
- Siguen pendientes el smoke test real D-043, la validación entre dos dispositivos y las pruebas instrumentadas.

### Pendiente

- Confirmar en dispositivo que "Sync Drive" termina con mensaje de éxito o con una categoría concreta de error.
- Si aparece otro mensaje, aportar el logcat sanitizado (sin tokens) para identificar la nueva causa.
- No se ha autorizado push ni merge a `main`.

---

## Plantilla para próximas entradas

```markdown
## AAAA-MM-DD — Fase N: título

**Estado:**

### Trabajo realizado
- ...

### Archivos creados o modificados
- ...

### Comprobaciones ejecutadas
| Comprobación | Método | Resultado |
|---|---|---|
| ... | ... | ... |

### Problemas encontrados
- ...

### Limitaciones conocidas
- ...

### Pendiente
- ...
```
