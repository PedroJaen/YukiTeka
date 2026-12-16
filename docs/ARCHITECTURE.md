# Arquitectura de YukiTeka

> **Estado:** Fases 0, 1, 2 y 2b aprobadas. Existe la estructura Gradle, el dominio compartido, el contrato JSON serializable, la persistencia local Room y el CRUD con navegación Compose. La Fase 3 está en progreso en `app/Fase-3-Sincronizacion-Drive`: autenticación Google, gateway Drive, reintentos, WorkManager y UI de conflictos implementados; pendiente de validación real con cuenta Google y dos dispositivos.

## 1. Contexto y objetivos

YukiTeka gestiona una biblioteca personal de libros, cómics, mangas, revistas y otras publicaciones. Tendrá dos clientes:

- Android nativo.
- Web.

Ambos compartirán la misma biblioteca mediante Google Drive, en la carpeta privada `appDataFolder` de la cuenta autenticada. La aplicación debe funcionar sin conexión y sincronizar los cambios cuando sea posible.

### Objetivos arquitectónicos

- Mantener una separación clara entre interfaz, dominio y persistencia.
- Evitar dependencias de un servidor propio.
- Compartir el contrato de datos entre Android y web, aunque no se comparta código Kotlin/TypeScript.
- Soportar Unicode y múltiples sistemas de escritura sin asumir caracteres latinos.
- No perder información en conflictos de sincronización.
- Permitir evolución del formato de datos sin romper bibliotecas existentes.
- Aislar la publicidad y la autenticación de la lógica de negocio.
- Facilitar pruebas unitarias sin emulador para el dominio y el contrato JSON.

## 2. Restricciones

- Sin infraestructura propia ni bases de datos externas.
- Sin servidor intermedio para almacenar datos.
- Google Drive como único almacenamiento remoto compartido.
- La aplicación debe seguir siendo útil sin conexión.
- El proyecto es propietario y no se publica bajo una licencia abierta.
- La web se desarrollará después de estabilizar Android.
- La publicidad no debe interrumpir la navegación ni la lectura.

## 3. Arquitectura general

```text
┌────────────────────────────────────────────────────────────┐
│                        Android                             │
│  Compose UI → ViewModels → Casos de uso → Repositorios     │
│                                      │                     │
│                    ┌─────────────────┴──────────────┐      │
│                    │                                │      │
│                 Room (local)                 Sync Engine   │
│                    │                                │      │
└────────────────────┼────────────────────────────────┼──────┘
                     │                                │
                     │                         Google Drive
                     │                       appDataFolder
                     │                                │
┌────────────────────┼────────────────────────────────┼──────┐
│                    │                                │      │
│              IndexedDB (local)                Drive API    │
│                    │                                │      │
│  React UI → Estado → Casos de uso → Repositorios            │
│                        Web (futura)                        │
└────────────────────────────────────────────────────────────┘
```

Cada cliente mantiene su propia persistencia local. Google Drive contiene el archivo JSON compartido. La sincronización es explícita y conserva versiones en caso de conflicto.

## 4. Estructura del repositorio

```text
YukiTeka/
├── mobile/            # Cliente Android (raíz Gradle)
│   ├── app/
│   │   ├── android/   # Aplicación Android
│   │   └── shared/    # Dominio y contrato JSON en Kotlin/JVM
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── gradlew
│   └── gradlew.bat
├── web/               # Aplicación web (Fase 6)
├── docs/
└── schemas/
```

La raíz Gradle está en `mobile/`, separada de `web/`. Los módulos son:

- `:app:shared`: Kotlin/JVM puro. Contiene modelos de dominio, validaciones, normalización, consultas y DTOs del formato JSON. No depende de Android.
- `:app:android`: aplicación Android con Compose, navegación, persistencia Room, repositorios locales y pantallas de lista, detalle y edición.

Los comandos de Gradle se ejecutan desde `mobile/`.

La web tendrá su propio proyecto TypeScript y compartirá el **contrato de datos** definido en `schemas/`, no el código Kotlin.

## 5. Capas

### 5.1. Presentación

- Jetpack Compose.
- Material Design 3.
- ViewModels con estado inmutable y `StateFlow`.
- Navegación.
- Recursos de internacionalización.
- Errores de validación presentados junto al campo correspondiente.

La presentación no accede directamente a Room ni a Google Drive.

### 5.2. Dominio

- Modelos de publicación, autores, portada, estados de lectura y metadatos.
- Colecciones y volúmenes: `PublicationKind`, `PublicationUnit`, progreso derivado y resumen de estado.
- Reglas de validación.
- Consultas, filtros y ordenación.
- Casos de uso.
- Interfaces de repositorio.
- Errores tipados.

El dominio no depende de Android ni de Google.

### 5.3. Datos

Implementado en la Fase 2:

- Entidades Room y DAOs.
- Mappers entre entidades, dominio y DTOs JSON.
- Repositorios locales.
- Búsqueda y ordenación.
- Datos de prueba exclusivos de `debug`.

La presentación no conoce la base de datos: depende de las interfaces de repositorio y de los casos de uso del dominio.

### 5.4. Sincronización

- Motor de sincronización.
- Acceso remoto a Google Drive.
- Detección de cambios.
- Fusión y conflictos.
- Reintentos y estado de sincronización.

Se implementará en la Fase 3.

### 5.5. Plataforma

- Autenticación Google.
- Gestión de tokens.
- Publicidad.
- Configuración de build.

La publicidad se implementará en la Fase 5 y no contaminará el dominio.

### 5.6. Implementado en la Fase 1

| Paquete | Contenido |
|---|---|
| `com.yukiteka.shared.model` | Dominio puro: `Publication`, `LibraryDocument`, `PartialDate`, `Cover`, enumeraciones y metadatos |
| `com.yukiteka.shared.validation` | `PublicationValidator`, `LibraryValidator`, `Identifiers` y errores tipados |
| `com.yukiteka.shared.json` | DTOs internos, mappers, `LibraryJson` y checksum canónico |
| `com.yukiteka.shared.repository` | Interfaces `PublicationRepository` y `LibraryRepository`, sin implementación |
| `com.yukiteka.shared.sync` | Contratos iniciales de sincronización; la implementación concreta está en 5.8 |
| `com.yukiteka.shared.auth` | Contratos iniciales de autenticación; Android usa Google Identity (5.8) |
| `com.yukiteka.android` | `MainActivity` y tema Compose; la pantalla placeholder de la Fase 1 se sustituyó en la Fase 2 |
| `com.yukiteka.android.ui` | Interfaz mínima con recursos en inglés y español |

Las interfaces fijan los límites entre capas. La sincronización y la autenticación tienen una implementación real en la Fase 3 (5.8); no se usan datos simulados en producción.

### 5.7. Implementado en la Fase 2

| Paquete | Contenido |
|---|---|
| `com.yukiteka.shared.model` | `PublicationDraft` como modelo editable separado de la entidad persistida; `PublicationKind`, `PublicationUnit` y `CollectionProgress` para colecciones |
| `com.yukiteka.shared.search` | `SearchNormalizer` y `PublicationSearchText` para índices derivados |
| `com.yukiteka.shared.query` | `PublicationQuery` (incluye `collectionId`) y `PublicationSort` |
| `com.yukiteka.shared.service` | `PublicationService` (con estado y propiedad por unidad), `PublicationFactory` y `PublicationValidationException` |
| `com.yukiteka.shared.repository` | `observe`, `observeById`, `findById` y `save` en la interfaz de publicaciones |
| `com.yukiteka.android.data.local` | `PublicationEntity`, `PublicationDao` y `YukiTekaDatabase` |
| `com.yukiteka.android.data` | `PublicationMapper`, `PublicationQuerySql` y `RoomPublicationRepository` |
| `com.yukiteka.android` | `YukiTekaApplication` y `AppContainer` para composición manual de dependencias |
| `com.yukiteka.android.ui` | `YukiTekaNavHost`, pantallas de lista, detalle y edición con sus ViewModels |
| `com.yukiteka.android.debug` | `DebugSeed` y `DebugYukiTekaApplication`, solo en la variante `debug` |

El CRUD es local. La sincronización con Google Drive implementada en la Fase 3 se describe en 5.8; no hay datos simulados en producción.

### 5.8. Implementado en la Fase 3 (en progreso)

| Paquete o clase | Contenido |
|---|---|
| `com.yukiteka.shared.sync` | `LibraryMergeEngine`, `SyncOrchestrator`, contratos y `SyncRunResult.conflictDetails`; mantiene tombstones y copias de conflicto sin depender de Android |
| `com.yukiteka.android.data.sync` | `AndroidSyncCoordinator` con `Mutex` y backup previo; `FileSyncStateStore`; `JsonFileSyncRemoteGateway` local; `GoogleDriveAuth`; `DriveAppDataRemoteGateway`; excepciones tipadas; `DriveTokenStore`, `EncryptedDriveTokenStore` y `PersistedAccessTokenProvider`; `AndroidDeviceIdProvider`; `DriveSyncWorker` y `DriveWorkerPolicy` |
| `com.yukiteka.android` | `AppContainer` separa el coordinador local del de Drive; `YukiTekaApplication` programa la sincronización periódica |
| `com.yukiteka.android.ui` | `YukiTekaNavHost` autoriza y programa el trabajo inmediato; `LibraryViewModel` clasifica fallos; `LibraryScreen` muestra conflictos y mensajes específicos |

Características verificadas localmente:

- Sincronización local-first del documento completo; no hay cola por registro.
- Control de concurrencia con ETag/`If-Match`; 409/412 son conflictos y 401/403 limpian el token.
- Reintentos de 408/429/5xx y errores de red con backoff exponencial acotado a 3 intentos y `Retry-After` numérico.
- La sincronización manual y las peticiones HTTP del gateway se ejecutan en `Dispatchers.IO`, fuera del hilo principal.
- WorkManager 2.10.0 con periodicidad de 12 h y flexibilidad de 15 min, más una ejecución única tras autorizar.
- Token de acceso cifrado en `EncryptedSharedPreferences`; `AuthorizationClient` no entrega refresh token.
- Copias `pre-sync-<epochMillis>.json` en almacenamiento privado antes de aplicar una fusión.
- Validación real contra Drive, entre dos dispositivos y compatibilidad con la web: pendiente.

## 6. Baseline Android

| Elemento | Valor |
|---|---|
| `applicationId` | `com.yukiteka.app` |
| `namespace` | `com.yukiteka` |
| `minSdk` | 26 |
| `compileSdk` | 36 |
| `targetSdk` | 36 |
| Java | 17 |
| AGP | 9.5.3 |
| Gradle | 9.6.1 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.06.01 (ajustado; ver ADR-0002 y D-029) |
| Navigation Compose | 2.9.8 (fijado por `compileSdk 36`; ver D-035) |
| Room | 2.8.5 |
| KSP | 2.3.15 |
| Play Services Auth | 21.3.0 |
| WorkManager | 2.10.0 |
| Security Crypto | 1.1.0-alpha06 |
| Build Tools | 36.0.0, seleccionada por AGP |

Notas:

- API 37 se actualizará cuando se considere estable. La decisión de usar 36 es deliberada para evitar una configuración preliminar.
- AGP 9.5.3 soporta oficialmente hasta API 37, por lo que la actualización futura no requiere cambiar de AGP por este motivo.
- La combinación Kotlin 2.4.21 + AGP 9.5.3 se validó con el build de la Fase 1.
- El SDK Platform 36 se instaló el 2026-12-11.

## 7. Flujo de datos

### 7.1. Lectura

```text
Room → Repositorio local → Caso de uso → ViewModel → Compose
```

### 7.2. Escritura

```text
Compose → ViewModel → Caso de uso → Repositorio → Room
```

La escritura local es inmediata. La sincronización con Drive se realiza después, de forma explícita o programada, y nunca bloquea la edición.

### 7.3. Sincronización

```text
Room (snapshot local)
    → AndroidSyncCoordinator (backup previo)
    → SyncOrchestrator + LibraryMergeEngine
    → Drive appDataFolder (library.json, ETag/If-Match)
    → resultado fusionado y metadatos
    → Room + FileSyncStateStore
```

## 8. Persistencia local

Android usa Room 2.8.5 con KSP. La base de datos `yukiteka.db` contiene la tabla `publications`:

- Columnas reales para los campos consultables y de ordenación.
- `authorsJson`, `tagsJson`, `customFieldsJson`, `coverJson` y `unitsJson` para colecciones y objetos anidados.
- `searchText` normalizado para búsqueda y `titleSort` para orden alfabético. El texto original se conserva intacto.
- Timestamps en texto RFC3339 y columnas `createdAtMillis`, `updatedAtMillis` y `deletedAtMillis` derivadas para ordenar.
- Metadatos de sincronización desde la versión 1: `revision`, `lastModifiedBy`, `deletedAt` y `conflictOf`.
- Campos de colecciones: `kind`, `totalPublished` y `collectionId`.
- Índices en `updatedAtMillis`, `createdAtMillis`, `titleSort`, `type`, `status`, `deletedAtMillis`, `kind` y `collectionId`.

Las escrituras pasan por `PublicationService`, que valida, asigna identidad, revisión y timestamps monotónicos. En una colección, `PublicationFactory` normaliza las unidades y deriva el estado general; el repositorio solo persiste registros ya validados. El borrado es lógico: el registro se conserva como tombstone y la consulta aplica `deletedAt IS NULL` salvo que se soliciten borrados.

El esquema se exporta a `mobile/app/android/schemas/com.yukiteka.android.data.local.YukiTekaDatabase/` en `1.json` y `2.json`, y el plugin de Room lo copia a los assets de androidTest. La base de datos está en versión 2 y `MIGRATION_1_2` añade `kind`, `totalPublished`, `unitsJson` y `collectionId` con sus índices, conservando las filas existentes como publicaciones sueltas. La migración se verifica con `MigrationTestHelper`.

La web usará IndexedDB, con una capa de repositorio equivalente.

No se compartirá un archivo SQLite en Drive. El formato de intercambio es JSON.

## 9. Formato de intercambio

El contrato canónico está definido en:

- `schemas/library.schema.json`
- `docs/JSON_FORMAT.md`
- `docs/DATA_MODEL.md`

Características:

- JSON UTF-8.
- Versión de esquema y versión mínima de lector; ambas en `2`.
- Identificador de biblioteca.
- Publicaciones sueltas (`SINGLE`) y colecciones (`COLLECTION`) con volúmenes, extras y formatos físico/digital.
- Metadatos de sincronización.
- Borrado lógico.
- Copias de conflicto.
- Checksum de contenido.

Los clientes no deben escribir un archivo con una versión de esquema superior a la que soportan.

## 10. Sincronización y conflictos

La estrategia completa está en `docs/SYNC.md`. Resumen:

- Local-first.
- Un archivo canónico `library.json` en `appDataFolder`.
- Detección de cambios remotos y locales.
- Fusión por identificador.
- Copias de conflicto cuando dos dispositivos han modificado el mismo registro.
- Tombstones para borrados.
- Reintentos y recuperación de errores.
- Ninguna pérdida silenciosa de información.

La compartición de `appDataFolder` entre clientes Android y web sigue siendo una **puerta crítica**: la Fase 3 fue aprobada con la conexión Android real verificada, pero el smoke test D-043 completo y la validación con la web (Fase 6) quedan pendientes y documentados.

## 11. Autenticación y Google Drive

### Android

- Google Identity `AuthorizationClient` con scope mínimo `https://www.googleapis.com/auth/drive.appdata`.
- Cliente OAuth Android vinculado al `applicationId` y a la huella SHA-1 de depuración; la de release se añadirá con la firma de producción.
- Token de acceso cifrado en `EncryptedSharedPreferences`; sin refresh token, la caducidad exige reautorización desde la UI.
- WorkManager programa la sincronización periódica y una ejecución inmediata tras autorizar.

### Web

- Google Identity Services.
- Scope mínimo de Drive.
- Cliente OAuth web con orígenes autorizados.
- Sin servidor propio.

Android y web deben usar el mismo proyecto de Google Cloud para compartir la biblioteca. La compatibilidad exacta de `appDataFolder` entre clientes se validará en Fase 3/6.

La web autohospedada mediante Docker tiene una limitación: Google exige orígenes exactos, incluido el puerto, y HTTPS fuera de `localhost`. Se documentará en `docs/SECURITY_PRIVACY.md` y se resolverá en la Fase 6.

## 12. Aplicación web futura

- React + TypeScript + Vite.
- IndexedDB para persistencia local.
- Google Drive directamente desde el cliente.
- Misma semántica de datos y misma versión de esquema.
- Importación y exportación JSON.
- Docker + Nginx para distribución.
- Sin servidor de datos.

La web no se crea en la Fase 1; solo se reserva su lugar en la estructura.

## 13. Publicidad

- Google AdMob.
- Solo banners adaptativos anclados.
- Sin intersticiales, vídeos obligatorios ni anuncios que interrumpan.
- Espacio reservado para evitar saltos de diseño.
- Configuración independiente por variante.
- IDs de prueba en desarrollo.
- UMP para consentimiento.
- La publicidad se aislará en componentes y configuración; nunca en dominio.

Se implementará en la Fase 5.

## 14. Variantes de build

Previstas:

- `debug`: desarrollo, IDs de prueba, sin publicidad real.
- `releaseStaging`: release de pruebas con IDs de prueba.
- `release`: producción, IDs reales configurados externamente.

La firma y los secretos se gestionarán fuera del repositorio.

## 15. Manejo de errores

- Errores de dominio tipados.
- Validación con lista de problemas por campo.
- Errores de almacenamiento, red, autenticación y conflicto separados.
- No se usarán excepciones genéricas para ocultar fallos.
- La UI mostrará mensajes claros y permitirá reintentar.
- Los fallos de sincronización no deben perder cambios locales.

## 16. Pruebas

- Dominio y contrato JSON en JVM.
- Room y migraciones en tests instrumentados.
- Repositorios con pruebas de integración.
- Sincronización con un remoto falso y escenarios de conflicto.
- Compose UI tests.
- Web: Vitest, Testing Library y pruebas E2E cuando exista.
- Docker: prueba de despliegue y autenticación.

La estrategia completa está en `docs/TESTING.md`.

## 17. Internacionalización y accesibilidad

- Inglés como idioma base.
- Español de España en `values-es`.
- Idioma de publicación separado del idioma de la interfaz.
- Textos en recursos, nunca hardcodeados en composables.
- Soporte de fechas, números y plurales.
- Accesibilidad: contenido descriptivo, tamaños táctiles, contraste y navegación por teclado en web.

Detalle en `docs/I18N.md`.

## 18. APIs bibliográficas externas

Se implementarán en la Fase 8 con una arquitectura modular de proveedores. El dominio no dependerá de un proveedor concreto.

Posibles fuentes:

- Google Books.
- Open Library.
- APIs específicas de mangas/cómics.

La valoración personal nunca se rellenará desde una API externa. El usuario revisará y corregirá los datos antes de guardar.

## 19. Riesgos arquitectónicos

| Riesgo | Impacto | Mitigación |
|---|---|---|
| `appDataFolder` no compartido entre clientes | Crítico | Smoke test pendiente antes de cerrar Fase 3; alternativas requieren aprobación |
| Conflictos de sincronización | Alto | Copias de conflicto, backups y pruebas concurrentes |
| Evolución del esquema | Alto | Versionado estricto y modo lectura para versiones superiores |
| Búsqueda multilingüe | Medio-alto | Normalización Unicode y pruebas con varios alfabetos |
| OAuth web en dominios variables | Alto | Documentar orígenes exactos; evaluar cliente propio o dominio fijo |
| Límites de sincronización en segundo plano | Medio | WorkManager, sincronización manual y estados claros |
| Incompatibilidad de toolchain | Medio | Build mínimo en Fase 1 y versiones fijadas |

## 20. Estado de implementación

| Área | Estado |
|---|---|
| Documentación | Fases 0, 1, 2 y 2b aprobadas; Fase 3 en revisión |
| Estructura Gradle | Implementada (Fase 1) |
| Modelo de dominio | Implementado (Fase 1); colecciones y volúmenes aprobados en 2b |
| Contrato JSON y validación | Implementados (Fase 1); versión 2 aprobada en 2b |
| App Compose e i18n | Implementadas (Fases 1 y 2) |
| Room, repositorios y CRUD local | Implementados (Fase 2); Room v2 con migración `1 → 2` aprobada en 2b |
| Búsqueda, filtros y ordenación | Implementados (Fase 2) |
| Google Drive | Implementado en Fase 3 en progreso; sin validación real |
| Web | Planificada (Fase 6) |
| AdMob | Planificado (Fase 5) |
| Docker | Planificado (Fase 7) |
| APIs externas | Planificado (Fase 8) |
