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
