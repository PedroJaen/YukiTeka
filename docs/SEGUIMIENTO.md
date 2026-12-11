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
