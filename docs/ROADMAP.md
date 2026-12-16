# Roadmap de YukiTeka

> **Estado:** Fases 0, 1, 2 y ampliación 2b aprobadas. La Fase 3 está en progreso en la rama `app/Fase-3-Sincronizacion-Drive`: autenticación Google, gateway Drive, reintentos, WorkManager y UI de conflictos implementados; pendiente de validación real con cuenta Google y entre dos instalaciones Android. Las fases 4–9 siguen planificadas. Cada fase requiere la aprobación del usuario antes de comenzar la siguiente.

## 1. Reglas del roadmap

- No se comienza una fase hasta completar y revisar la anterior.
- Cada fase tiene tareas, dependencias y criterios de aceptación.
- Las decisiones nuevas se consultan antes de implementarlas.
- No se implementan funcionalidades futuras por conveniencia técnica.
- El estado debe reflejar el código real, no la intención.

## 2. Resumen de fases

| Fase | Nombre | Estado |
|---|---|---|
| 0 | Análisis, arquitectura y documentación | Aprobada |
| 1 | Estructura Android, dominio y contrato JSON | Aprobada |
| 2 | Persistencia local Room y CRUD | Aprobada |
| 2b | Ampliación: colecciones, volúmenes y formatos | Aprobada |
| 3 | Autenticación Google y sincronización Drive | En progreso (rama `app/Fase-3-Sincronizacion-Drive`; validación real pendiente) |
| 4 | Funcionalidades completas Android | Planificada |
| 5 | Publicación y AdMob | Planificada |
| 6 | Aplicación web | Planificada |
| 7 | Docker y distribución web | Planificada |
| 8 | APIs bibliográficas externas | Planificada |
| 9 | Estabilización y mejoras | Planificada |

---

## 3. Fase 0 — Análisis, arquitectura y documentación

**Objetivo:** fijar las decisiones y el contrato antes de escribir código.

### Tareas

| ID | Tarea | Prioridad | Depende de | Salida |
|---|---|---|---|---|
| F0-01 | Confirmar decisiones base | P0 | — | `docs/DECISIONS.md` |
| F0-02 | Registrar baseline y compatibilidad | P0 | F0-01 | `docs/BUILD.md`, ADR-0002 |
| F0-03 | Crear reglas y presentación | P0 | F0-01 | `AGENTS.md`, `README.md` |
| F0-04 | Documentar arquitectura | P0 | F0-02 | `docs/ARCHITECTURE.md` |
| F0-05 | Documentar modelo de datos | P0 | F0-01 | `docs/DATA_MODEL.md` |
| F0-06 | Diseñar formato JSON y esquema | P0 | F0-05 | `docs/JSON_FORMAT.md`, `schemas/` |
| F0-07 | Documentar sincronización y conflictos | P0 | F0-05, F0-06 | `docs/SYNC.md`, ADR-0005 |
| F0-08 | Documentar seguridad y privacidad | P0 | F0-04 | `docs/SECURITY_PRIVACY.md` |
| F0-09 | Documentar i18n | P1 | F0-04 | `docs/I18N.md`, ADR-0006 |
| F0-10 | Documentar pruebas y build | P0 | F0-02 | `docs/TESTING.md`, `docs/BUILD.md` |
| F0-11 | Crear roadmap y seguimiento | P0 | F0-04 a F0-10 | `docs/ROADMAP.md`, `docs/SEGUIMIENTO.md` |
| F0-12 | Crear índice de decisiones y ADRs | P1 | F0-02 a F0-07 | `docs/DECISIONS.md`, `docs/adr/` |
| F0-13 | Preparar higiene del repositorio | P0 | F0-01 | `.gitignore`, `.gitattributes`, `.editorconfig` |
| F0-14 | Inicializar Git local y commits | P0 | F0-13 | Repositorio y rama |
| F0-15 | Revisión y cierre de Fase 0 | P0 | Todas | Aprobación del usuario |

### Criterios de aceptación

1. Todos los documentos existen y están enlazados desde `README.md`.
2. No hay contradicciones entre arquitectura, modelo, JSON, sync y roadmap.
3. El modelo cubre los campos y decisiones aprobados.
4. El esquema JSON y el ejemplo son sintácticamente válidos.
5. No existe código de aplicación, Gradle, web, Docker ni publicidad.
6. No existe `LICENSE`.
7. No hay secretos ni remoto de Git.
8. Git está inicializado en la rama `app/Fase-0-Documentacion`.
9. El usuario aprueba el paso a Fase 1.

---

## 4. Fase 1 — Estructura Android, dominio y contrato JSON

**Objetivo:** crear la base compilable de Android y el contrato de datos compartido, sin persistencia ni sincronización reales.

### Dependencias

- Fase 0 aprobada.
- SDK Platform 36 instalado.
- JDK 17 disponible.
- Build Tools compatible instalada por AGP.

### Tareas

| ID | Tarea | Prioridad | Depende de | Salida |
|---|---|---|---|---|
| F1-01 | Validar toolchain con build mínimo | P0 | Fase 0 | Build correcto o contingencia documentada |
| F1-02 | Crear wrapper Gradle 9.6.1 y catálogo de versiones | P0 | F1-01 | `gradlew`, `libs.versions.toml` |
| F1-03 | Crear módulos `:app:shared` y `:app:android` | P0 | F1-02 | Estructura Gradle |
| F1-04 | Implementar modelo de dominio y validaciones | P0 | F1-03 | Modelos en `shared` |
| F1-05 | Implementar DTOs JSON y serialización | P0 | F1-04 | Contrato serializable |
| F1-06 | Validar el ejemplo contra el JSON Schema | P0 | F1-05 | Prueba JVM ejecutada |
| F1-07 | Definir interfaces de repositorio, sync y auth | P0 | F1-04 | Interfaces sin implementaciones ficticias |
| F1-08 | Crear app Compose mínima y tema | P0 | F1-03 | App arrancable |
| F1-09 | Añadir inglés y español | P0 | F1-08 | `values/` y `values-es/` |
| F1-10 | Crear pantalla placeholder sin CRUD simulado | P0 | F1-08 | Pantalla inicial |
| F1-11 | Crear `web/README.md` y marcadores de documentación | P1 | Fase 0 | Sin proyecto React |
| F1-12 | Ejecutar pruebas, lint, build e instalación en AVD | P0 | F1-04 a F1-11 | Resultados reales |
| F1-13 | Actualizar documentación y seguimiento | P0 | F1-12 | `SEGUIMIENTO.md` actualizado |

### Criterios de aceptación

- El proyecto compila con JDK 17 y AGP 9.5.3.
- `:app:shared` no depende de Android.
- El ejemplo JSON se valida contra el esquema en una prueba real.
- La app arranca y muestra la pantalla placeholder.
- Inglés y español funcionan.
- No hay CRUD simulado ni datos ficticios en producción.
- No hay conexión a Drive, Room ni AdMob.
- `web/` solo contiene documentación.
- Las pruebas y el build se han ejecutado y documentado.
- El usuario revisa y aprueba.

### Resultado de la ejecución (2026-12-11)

| Criterio | Evidencia | Estado |
|---|---|---|
| Compila con JDK 17 y AGP 9.5.3 | `:app:android:assembleDebug` correcto | Cumplido |
| `:app:shared` independiente de Android | Solo Kotlin/JVM, `java.time` y kotlinx | Cumplido |
| Ejemplo validado contra el esquema | `JsonSchemaValidationTest`, 5 pruebas | Cumplido |
| App arrancable con placeholder | 2 pruebas instrumentadas en AVD API 37 | Cumplido |
| Inglés y español | `values/` y `values-es/` | Cumplido |
| Sin CRUD simulado ni datos ficticios | Solo dominio, DTOs, validaciones e interfaces | Cumplido |
| Sin Drive, Room ni AdMob | Dependencias revisadas | Cumplido |
| `web/` solo documentación | `web/README.md` | Cumplido |
| Pruebas y build ejecutados | 42 JVM + 2 unitarias + 2 instrumentadas; lint 0 errores | Cumplido |
| Aprobación del usuario | Aprobada el 2026-12-12 | Cumplido |

El detalle de comandos y resultados está en `docs/BUILD.md` y `docs/SEGUIMIENTO.md`.

---

## 5. Fase 2 — Persistencia local Room y CRUD

**Objetivo:** biblioteca local funcional sin sincronización.

### Tareas

| ID | Tarea | Prioridad | Depende de | Salida |
|---|---|---|---|---|
| F2-01 | Definir entidades Room alineadas con el modelo | P0 | Fase 1 | `PublicationEntity` |
| F2-02 | Implementar DAO y consultas parametrizadas | P0 | F2-01 | `PublicationDao`, `PublicationQuerySql` |
| F2-03 | Exportar el esquema y fijar la versión 1 | P0 | F2-01 | `schemas/…/1.json` |
| F2-04 | Implementar el repositorio local | P0 | F2-02 | `RoomPublicationRepository` |
| F2-05 | Implementar casos de uso y validación | P0 | Fase 1 | `PublicationService`, `PublicationFactory` |
| F2-06 | CRUD con borrado lógico | P0 | F2-04, F2-05 | Crear, editar, consultar y borrar |
| F2-07 | Búsqueda, filtros y ordenación | P0 | F2-02 | `SearchNormalizer`, `PublicationQuery` |
| F2-08 | Navegación y pantallas Compose | P0 | F2-06, F2-07 | Lista, detalle y formulario |
| F2-09 | Datos de demostración solo en `debug` | P1 | F2-06 | `DebugSeed` |
| F2-10 | Pruebas y documentación de la fase | P0 | F2-01 a F2-09 | Resultados reales |

### Criterios de aceptación

- Crear, leer, editar y borrar publicaciones.
- Los datos persisten tras reiniciar.
- La búsqueda funciona con Unicode.
- Las migraciones están probadas.
- No hay sincronización todavía.

### Resultado de la ejecución (2026-12-12)

| Criterio | Evidencia | Estado |
|---|---|---|
| Crear, leer, editar y borrar | `PublicationService`, formularios y borrado lógico con confirmación; pruebas de servicio y DAO | Cumplido |
| Persistencia tras reiniciar | `DatabasePersistenceTest` cierra y reabre la base de datos y recupera la publicación | Cumplido |
| Búsqueda con Unicode | `SearchNormalizerTest`, `PublicationSearchTextTest` y `PublicationDaoTest` con español, japonés y cirílico | Cumplido |
| Migraciones probadas | `DatabaseSchemaTest` valida la creación del esquema v1 exportado con `MigrationTestHelper`; todavía no existe una migración histórica | Parcial, justificado |
| Sin sincronización | No hay dependencias ni código de Google Drive | Cumplido |
| Pruebas y build ejecutados | 59 JVM + 13 unitarias Android + 20 instrumentadas; lint 0 errores y 2 avisos intencionados; `assembleDebug` correcto | Cumplido |
| Aprobación del usuario | Aprobada el 2026-12-14 | Cumplido |

La prueba de esquema v1 es honesta: en la entrega de la Fase 2 no se presentó como una migración. La primera migración real (`1 → 2`) se añadió en la ampliación 2b. El detalle de comandos y resultados está en `docs/BUILD.md`, `docs/TESTING.md` y `docs/SEGUIMIENTO.md`.

> **Nota de dependencias:** `navigation-compose 2.10.2` exige `compileSdk 37`. Para mantener el baseline aprobado de API 36 se fijó `navigation-compose 2.9.8` (D-035).

---

## 6. Ampliación 2b — Colecciones, volúmenes y formatos físico/digital

**Objetivo:** ampliar el modelo antes de la Fase 3 para cubrir colecciones, volúmenes y formatos, sin romper las bibliotecas existentes. Se implementa en la rama `app/Modelo-Colecciones` y requiere aprobación antes de fusionarse.

### Alcance

- Un mismo libro en varios idiomas y un mismo manga en distintas ediciones o formatos son registros separados, mostrados como tarjetas distintas.
- Una revista o colección es un único registro con total publicado editable y volúmenes que el usuario tiene o le faltan.
- El formato físico/digital, la propiedad y el estado de lectura se guardan por volumen.
- El estado general de una colección se deriva de sus volúmenes y puede aplicarse de forma masiva desde la colección.
- Especiales, guías y números dobles pueden ser una fila `EXTRA` dentro de la colección o una publicación separada con `collectionId`, según elija el usuario.

### Tareas

| ID | Tarea | Prioridad | Depende de | Salida |
|---|---|---|---|---|
| F2b-01 | Ampliar el dominio con `PublicationKind`, `PublicationUnit` y `CollectionProgress` | P0 | Fase 2 | Modelo en `:app:shared` |
| F2b-02 | Normalizar unidades y derivar el estado en `PublicationFactory` | P0 | F2b-01 | Creación y edición coherentes |
| F2b-03 | Validar colecciones, unidades y referencias `collectionId` | P0 | F2b-01 | `PublicationValidator`, `LibraryValidator` |
| F2b-04 | Ampliar el contrato JSON a versión 2 | P0 | F2b-03 | `Dtos`, `DtoMappers`, esquema v2 y ejemplo |
| F2b-05 | Migrar Room a versión 2 con migración real | P0 | F2b-04 | `MIGRATION_1_2`, esquema `2.json` |
| F2b-06 | Editor de unidades, estado masivo y selector de colección en la UI | P0 | F2b-02 | Formulario y detalle |
| F2b-07 | Pruebas JVM, unitarias, instrumentadas y de migración | P0 | F2b-01 a F2b-06 | Resultados reales |
| F2b-08 | Documentación y ADR | P0 | F2b-07 | `ADR-0009`, documentos actualizados |

### Criterios de aceptación

- Las publicaciones sueltas existentes siguen funcionando como antes.
- Las colecciones muestran progreso, volúmenes faltantes y estado derivado coherente.
- El formato físico/digital y el estado se gestionan por volumen.
- La migración `1 → 2` conserva las filas existentes.
- El contrato JSON v2 se valida contra el esquema con el ejemplo ampliado.
- Documentación actualizada y aprobación del usuario pendiente.

### Resultado de la ejecución (2026-12-13)

| Criterio | Evidencia | Estado |
|---|---|---|
| Publicaciones sueltas existentes | `kind` por defecto `SINGLE`; migración conserva filas | Cumplido |
| Colecciones con progreso y estado derivado | `CollectionProgress`, `PublicationFactory`, pruebas de dominio y UI | Cumplido |
| Formato y estado por volumen | `PublicationUnit`, `setUnitStatus` y `setUnitOwnership` | Cumplido |
| Migración `1 → 2` | `DatabaseSchemaTest` con `MigrationTestHelper` | Cumplido |
| Contrato JSON v2 validado | Esquema v2 y ejemplo de 7 publicaciones | Cumplido |
| Pruebas y build ejecutados | 84 JVM + 16 unitarias Android + 21 instrumentadas; lint 0 errores; `assembleDebug` correcto | Cumplido |
| Aprobación del usuario | Aprobada el 2026-12-14 | Cumplido |

El detalle de decisiones está en `docs/adr/ADR-0009-colecciones-y-volumenes.md` y en `docs/DECISIONS.md` (D-036 a D-042).

---

## 7. Fase 3 — Autenticación Google y sincronización Drive

**Estado:** Aprobada por el usuario el 2026-12-16, con integración en `main`. Implementado: motor de fusión/orquestador en `:app:shared`, store local de metadatos/snapshot y backups, coordinador Android con `Mutex`, gateway Drive `appDataFolder` con ETag/`If-Match`, reintentos/backoff y manejo de 401/403/409/412/429/5xx, flujo de autorización Google Identity, token cifrado, WorkManager y UI con detalle de conflictos y error copiable. La conexión con cuenta Google real está verificada en Android. Quedan como pendientes documentados, no bloqueantes para la aprobación: smoke test D-043 completo, validación real entre dos instalaciones Android y compatibilidad Android/web.

**Objetivo:** sincronizar la biblioteca entre dispositivos Android mediante `appDataFolder`.

### Tareas

| ID | Tarea | Estado | Evidencia |
|---|---|---|---|
| F3-01 | Validación temprana de `appDataFolder` con cuenta real | Parcial: conexión verificada | `docs/SYNC.md` §3.2.1; falta smoke test D-043 completo |
| F3-02 | Autenticación Google Android y scope `drive.appdata` | Implementada y verificada en dispositivo | `GoogleDriveAuth`, `YukiTekaNavHost` |
| F3-03 | Lectura/escritura de `library.json` en Drive | Implementada; conexión real verificada | `DriveAppDataRemoteGateway` y pruebas dedicadas |
| F3-04 | Motor de sincronización y orquestador | Implementada | `LibraryMergeEngine`, `SyncOrchestrator` |
| F3-05 | Metadatos, snapshot y copia previa local | Implementada | `FileSyncStateStore`; sin cola por registro |
| F3-06 | Control de concurrencia, errores y reintentos | Implementada con mock HTTP | ETag/`If-Match`, backoff acotado, política de WorkManager |
| F3-07 | Sincronización en segundo plano | Implementada | WorkManager periódico y one-time |
| F3-08 | Estados y detalle de conflictos en UI | Implementada | `LibraryViewModel`, `LibraryScreen` |
| F3-09 | Pruebas con remoto falso y dos coordinadores | Implementadas | 104 pruebas `:app:shared`, 47 unitarias Android |
| F3-10 | Validación Android/web del mismo `appDataFolder` | Pendiente | No existe cliente web todavía |
| F3-11 | Revisión, cierre y aprobación de fase | Aprobada 2026-12-16 | Usuario; merge a `main` y push autorizados |

### Criterios de aceptación

- La biblioteca se sincroniza entre dos instalaciones Android.
- Los conflictos conservan ambas versiones.
- Los borrados se propagan.
- El modo sin conexión no pierde cambios.
- Los reintentos son seguros.
- La compatibilidad de `appDataFolder` entre Android y web se valida tempranamente (supuesto aprobado; si falla, se decide alternativa antes de continuar).
- No hay tokens en logs ni en el repositorio.

### Resultado de la ejecución (2026-12-16)

| Criterio | Evidencia | Estado |
|---|---|---|
| Sincronización entre dos instalaciones Android | `AndroidSyncCoordinatorTest` usa dos coordinadores con stores separados y remoto falso compartido | Cumplido en simulación; validación real pendiente |
| Conflictos conservan ambas versiones | `LibraryMergeEngineTest`, `SyncOrchestratorTest` y prueba de dos instalaciones | Cumplido en pruebas; validación real pendiente |
| Borrados se propagan como tombstones | `LibraryMergeEngineTest` y prueba de dos instalaciones | Cumplido en pruebas; validación real pendiente |
| Modo sin conexión no pierde cambios | Arquitectura local-first y pruebas con remoto falso | Cumplido en pruebas; la expiración del token exige reautorización |
| Reintentos seguros | `DriveAppDataRemoteGatewayTest` y `DriveWorkerPolicyTest` con HTTP simulado | Cumplido con mock; prueba real de errores 409/429/5xx pendiente |
| Compatibilidad `appDataFolder` Android/web | D-043 asumida; cliente web no creado | Pendiente |
| Conexión con cuenta Google real | Usuario: autorización y “Sync Drive” sin HTTP 400 en dispositivo | Cumplido |
| Sin tokens en logs ni repositorio | Revisión de código, recursos y diff previo al push | Cumplido |

El detalle de comandos, resultados y limitaciones está en `docs/TESTING.md` y `docs/SEGUIMIENTO.md`.

---

## 8. Fase 4 — Funcionalidades completas Android

**Objetivo:** completar la experiencia de biblioteca.

### Tareas previstas

- Detalle de publicación.
- Portadas.
- Etiquetas y campos personalizados.
- Importación y exportación JSON.
- Ajustes.
- Búsqueda avanzada.
- Accesibilidad.
- Rendimiento con bibliotecas grandes.
- Manejo de errores completo.

### Criterios de aceptación

- Flujos completos y probados.
- Importación y exportación seguras.
- Accesibilidad revisada.
- Rendimiento aceptable.
- Documentación actualizada.

---

## 9. Fase 5 — Publicación y AdMob

**Objetivo:** preparar la publicación en Google Play y la publicidad.

### Tareas previstas

- Variantes `releaseStaging` y `release`.
- Firma de release.
- Icono y recursos de tienda.
- AdMob con banners adaptativos.
- UMP y consentimiento.
- Política de privacidad.
- Formulario de seguridad de datos.
- Pruebas de anuncios.
- AAB de release.

### Criterios de aceptación

- La app se puede publicar.
- La publicidad no interrumpe.
- El consentimiento funciona.
- La política refleja el comportamiento real.
- No hay secretos en el repositorio.
- Publicación solo con autorización expresa.

---

## 10. Fase 6 — Aplicación web

**Objetivo:** cliente web con funcionalidades equivalentes.

### Tareas previstas

- Proyecto React + TypeScript + Vite.
- IndexedDB.
- Autenticación Google web.
- Lectura y escritura del mismo formato JSON.
- Interfaz equivalente.
- Importación y exportación.
- Pruebas unitarias, de integración y E2E.
- Interoperabilidad con Android.

### Criterios de aceptación

- La web lee y escribe la misma biblioteca.
- Los conflictos se gestionan igual.
- La interfaz es usable y accesible.
- Las pruebas pasan.
- No hay servidor de datos propio.

---

## 11. Fase 7 — Docker y distribución web

**Objetivo:** distribuir la web de forma reproducible.

### Tareas previstas

- Dockerfile multi-stage.
- Nginx.
- `docker-compose`.
- HTTPS y orígenes OAuth.
- Variables de configuración.
- Pruebas de despliegue.

### Criterios de aceptación

- La web se construye y arranca con Docker.
- HTTPS y orígenes funcionan.
- La configuración no contiene secretos.
- El despliegue está documentado.

---

## 12. Fase 8 — APIs bibliográficas externas

**Objetivo:** facilitar la introducción de datos bibliográficos.

### Tareas previstas

- Arquitectura de proveedores.
- Google Books, Open Library y otras fuentes.
- Búsqueda y selección.
- Revisión antes de guardar.
- Manejo de errores y límites.
- La valoración personal nunca se rellena automáticamente.

### Criterios de aceptación

- Los datos externos se revisan antes de guardar.
- El dominio no depende de un proveedor.
- Los fallos no bloquean la biblioteca.
- Las pruebas usan respuestas simuladas.

---

## 13. Fase 9 — Estabilización y mejoras

**Objetivo:** pulir y preparar el mantenimiento.

### Tareas previstas

- Corrección de errores.
- Rendimiento.
- Accesibilidad.
- Documentación final.
- Revisión de dependencias y licencias.
- Copias de seguridad y recuperación.
- Preparación de futuras versiones.

### Criterios de aceptación

- No hay errores críticos conocidos.
- La documentación refleja el estado final.
- Las pruebas pasan.
- Las licencias están revisadas.

---

## 14. Riesgos transversales

| Riesgo | Fase | Mitigación |
|---|---|---|
| `appDataFolder` no compartido | 3, 6 | Prueba de concepto temprana |
| Conflictos de sincronización | 3 | Copias de conflicto y pruebas |
| Toolchain incompatible | 1 | Build mínimo y contingencia |
| SDK 36 no instalado | 1 | Instalar antes de compilar |
| OAuth web con dominios variables | 6, 7 | Orígenes exactos y HTTPS |
| Crecimiento del documento | 3, 4 | Medición y optimización |
| Licencias de dependencias | 5, 9 | Revisión antes de publicar |
