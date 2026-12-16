# Sincronización de YukiTeka

> **Estado:** Fase 3 aprobada el 2026-12-16 e integrada en `main`. Implementado: motor de fusión conservador y orquestador en `:app:shared`, store local de metadatos/snapshot y backups, coordinador Android, gateway Drive `appDataFolder` por REST con ETag/`If-Match`, reintentos/backoff y errores tipados, flujo de autorización Google Identity para `drive.appdata`, token cifrado, WorkManager y UI con detalle de conflictos y errores copiables. La conexión y autorización con una cuenta Google real están verificadas en Android. Pendientes documentados: smoke test real D-043 completo, validación real entre dos instalaciones Android y compatibilidad Android/web de `appDataFolder`, aún no validada.

## 1. Objetivos

- Funcionar sin conexión en todo momento.
- Compartir una única biblioteca entre Android y web.
- No perder datos ante conflictos, borrados o errores.
- Recuperarse de fallos de red o de la API de Google Drive.
- Mantener al usuario informado del estado de sincronización.
- No depender de un servidor propio.

## 2. Principios

1. **Local-first:** la base local es la fuente de trabajo inmediata. La interfaz nunca espera a Drive para guardar.
2. **Sin pérdida silenciosa:** si dos versiones divergen, se conservan ambas.
3. **Sin última-modificación-gana automática:** no se descarta una edición por tener un `updatedAt` anterior.
4. **Reintentos seguros:** una operación repetida no debe duplicar datos ni corromper el documento.
5. **Errores visibles:** un fallo de sincronización se muestra y se puede reintentar.
6. **Versiones explícitas:** el documento declara su versión y el cliente no escribe formatos que no entiende.

## 3. Almacenamiento remoto

- Servicio: Google Drive API.
- Espacio: `appDataFolder` de la cuenta autenticada.
- Archivo canónico: `library.json`.
- Copias implementadas: archivos locales `filesDir/sync-drive/backups/pre-sync-<timestamp>.json`, creados antes de aplicar una fusión. No hay retención automática ni copias en Drive.
- Portadas embebidas: diseño pendiente. Actualmente la portada viaja como datos dentro del documento JSON.
- No se comparte un archivo SQLite.
- No se usa una base de datos remota propia.

### 3.1. Propiedades de `appDataFolder`

- Es privado de la aplicación y de la cuenta autorizada.
- No aparece en la interfaz normal de Drive.
- Está ligado a la cuenta autenticada.
- Para compartir datos entre Android y web, ambos clientes deben pertenecer al **mismo proyecto de Google Cloud**, usar el scope `https://www.googleapis.com/auth/drive.appdata` y autenticarse con la **misma cuenta Google**.
- **Supuesto aprobado (2026-12-14):** se da por hecho que Android y web pueden acceder al mismo `appDataFolder` bajo esas condiciones. La implementación Android se basa en este supuesto.

### 3.2. Validación temprana recomendada

Aunque se asume la compatibilidad, antes de cerrar la Fase 3 queda pendiente una validación temprana (smoke test). La parte Android se puede comprobar ya; los pasos con la web quedarán ligados a la Fase 6:

1. La app Android crea `library.json` en `appDataFolder`.
2. Una segunda instalación Android, con la misma cuenta, lo lee y modifica.
3. La primera instalación ve el cambio.
4. Cuando exista el cliente web, otro cliente OAuth del mismo proyecto y la misma cuenta lee y modifica el archivo, y Android ve el cambio.

Si en la práctica falla, se tratará como incidencia bloqueante de implementación y se propondrá una alternativa antes de continuar. La alternativa elegida requerirá aprobación del usuario.

#### 3.2.1. Procedimiento guiado de ejecución

Este procedimiento permite ejecutar la validación temprana con dos instalaciones Android reales. El agente no puede ejecutarlo por completo desde el entorno de trabajo porque no dispone de dispositivo `adb` conectado ni de la cuenta Google del usuario; lo ejecuta el usuario y reporta los resultados.

**Preparación**

- Dos instalaciones de la app: dispositivos distintos o dos perfiles de usuario.
- Misma cuenta Google en ambas instalaciones.
- Misma versión del APK de depuración en ambas.
- Conexión a Internet disponible.
- Un nombre de prueba fácil de identificar, por ejemplo `SMOKE-TEST-A`.

**Pasos**

1. Instalación A: instalar APK, abrir la app, autorizar con Google y pulsar **Sync Drive**. Comprobar mensaje de éxito, sin error HTTP.
2. Instalación A: crear una publicación `SMOKE-TEST-A` y pulsar **Sync Drive** en A. Comprobar éxito.
3. Instalación B: instalar APK, autorizar con la misma cuenta y pulsar **Sync Drive**. Comprobar que aparece `SMOKE-TEST-A`.
4. Instalación B: editar el título a `SMOKE-TEST-B`, pulsar **Sync Drive** en B y luego en A. Comprobar que A ve `SMOKE-TEST-B`.
5. Instalación A: borrar la publicación de prueba, pulsar **Sync Drive** en A y luego en B. Comprobar que B no la resurrecta y queda como borrado/tombstone.
6. Conflicto (recomendado, Ampliación de §3.3): editar distinto el mismo registro en A y B sin conexión, sincronizar ambos en orden y comprobar que ambas copias sobreviven y que se ve el contador y el detalle de conflicto.

**Reporte de resultados**

Si algún paso falla, detener la prueba y pulsar **Copiar detalle** en el banner de error. No pegar contenido de la biblioteca ni tokens; solo el detalle seguro del error.

```text
1 A conecta: OK
2 A crea: OK
3 B ve creación: OK
4 B edita / A ve cambio: OK
5 A borra / B no resurrecta: OK
6 Conflicto: OK / NO PROBADO
```

### 3.3. Checklist de validación entre dos instalaciones Android

Con la misma cuenta Google y dos instalaciones autorizadas:

1. Crear una publicación de prueba en A, sincronizar, sincronizar en B y comprobar que aparece.
2. Editar esa publicación en B, sincronizar, sincronizar en A y comprobar el cambio.
3. Borrar la publicación en A, sincronizar, sincronizar en B y comprobar que queda como tombstone.
4. Editar el mismo registro en A y en B sin conexión, sincronizar ambos en orden y comprobar que ambas copias sobreviven y que el detalle de conflicto es visible.
5. Probar una caducidad o revocación de token y comprobar que los cambios locales siguen en el dispositivo y que la reautorización permite sincronizar.
6. Comprobar que la sincronización periódica no se ejecuta sin red o con batería baja y que se programa tras una autorización correcta.

La simulación automática con dos coordinadores ya cubre los pasos 1–4 con un remoto falso, pero no sustituye esta validación en dispositivos reales.

## 4. Modelo de sincronización

Cada registro tiene:

- `id` estable.
- `revision` incremental.
- `updatedAt`.
- `deletedAt` para borrados lógicos.
- `conflictOf` para copias de conflicto.
- `lastModifiedBy` para diagnóstico.

Cada cliente mantiene además, en su base local:

- El último documento remoto conocido (snapshot) y sus metadatos (`fileId`, ETag, `modifiedTime` y checksum).
- La fecha de la última sincronización correcta y el `libraryId`.
- Un identificador opaco de dispositivo en `lastModifiedBy`.

No existe una cola por registro: la implementación actual sincroniza el documento completo y calcula la fusión a partir del estado local, el remoto y el último snapshot.

## 5. Flujo de una sincronización

```text
1. Comprobar conectividad y autenticación.
2. Leer metadatos del archivo remoto.
3. Si no existe, crear el documento inicial.
4. Descargar el documento y verificar checksum.
5. Validar esquema y versión.
6. Comparar con el último estado remoto conocido.
7. Detectar cambios locales pendientes.
8. Fusionar.
9. Si hay conflicto real, crear copias de conflicto.
10. Escribir el documento fusionado con control de concurrencia.
11. Verificar la escritura.
12. Actualizar el estado local y los metadatos remotos.
13. Guardar copia local de seguridad del estado previo antes de aplicar la fusión.
```

### 5.1. Lectura

- Se descarga el documento completo.
- El listado `files.list` usa `fields=files(...)` porque el recurso devuelto es `FileList`; las peticiones sobre un archivo usan `fields=id,...`.
- Se verifica el checksum.
- Se valida el esquema.
- Si `minReaderVersion` es superior a la soportada, la sincronización falla con error de datos inválidos; el modo solo lectura visible está pendiente.
- Si el documento está corrupto o el checksum no coincide, no se sobrescribe; se muestra un error de datos inválidos. La recuperación desde una copia está pendiente.

### 5.2. Fusión

Para cada `id`:

| Local | Remoto | Acción |
|---|---|---|
| Sin cambios | Sin cambios | Nada |
| Modificado | Sin cambios | Enviar local |
| Sin cambios | Modificado | Aplicar remoto |
| Modificado | Modificado, misma revisión base | Intentar fusión por campos |
| Modificado | Modificado, revisión divergente | Copia de conflicto |
| Borrado local | Sin cambios | Propagar tombstone |
| Sin cambios | Borrado remoto | Aplicar tombstone |
| Borrado local | Modificado remoto | Copia de conflicto; no borrar la edición remota |
| Modificado local | Borrado remoto | Copia de conflicto; no perder la edición local |

Una fusión por campos solo se aplica si los campos modificados son disjuntos y la base común es conocida. Si hay duda, se crea una copia de conflicto.

### 5.3. Copias de conflicto

- Se crea un registro nuevo con `id` nuevo.
- `conflictOf` apunta al `id` original.
- Se conserva el contenido completo de la versión en conflicto.
- El título y la interfaz indican que es una copia de conflicto.
- Ninguna de las dos versiones se elimina automáticamente.
- El usuario puede editar, fusionar o borrar manualmente.

### 5.4. Escritura

- Se escribe el documento completo mediante multipart en `appDataFolder`.
- La actualización usa ETag/`If-Match` cuando se conoce la referencia remota; si no existe archivo, se crea con `parents=["appDataFolder"]`.
- El gateway guarda `fileId`, ETag y `modifiedTime` en la referencia remota para la siguiente sincronización.
- Un HTTP 409 o 412 se traduce a `DriveConflictException`: no se reintenta la escritura dentro de la petición; la UI ofrece volver a sincronizar para releer y fusionar.
- Nunca se sobrescribe a ciegas un documento que cambió desde la última lectura.
- El checksum del orquestador se valida antes de aceptar y aplicar el documento remoto.

## 6. Borrado

- El borrado local marca `deletedAt` y `updatedAt` y aumenta `revision`.
- El tombstone se propaga a los demás clientes.
- No se elimina físicamente el registro hasta que exista una política de purga aprobada.
- Si un cliente tiene una edición local posterior al borrado remoto, se conserva como copia de conflicto.
- Restaurar un registro borrado requiere una acción explícita y crea una nueva revisión.

## 7. Reintentos y errores

### 7.1. Errores transitorios

- Sin conexión, timeout u otras excepciones de red.
- HTTP 408 y 429.
- HTTP 5xx.

Dentro de `DriveAppDataRemoteGateway`, estos casos se reintentan hasta **3 intentos en total** con retroceso exponencial: 500 ms iniciales, duplicados en cada intento y con tope de 30 s. Si Drive devuelve `Retry-After` numérico, se interpreta en segundos y se limita a 30 s. No se aplica jitter. Las excepciones de cancelación se propagan sin reintento.

### 7.2. Errores permanentes o que exigen acción

- HTTP 401/403: se limpia el token almacenado y la sincronización falla con categoría de autorización; hay que autorizar de nuevo desde la UI.
- HTTP 409/412: `DriveConflictException`; no se reintenta la escritura y se muestra conflicto remoto para volver a sincronizar.
- Documento inválido, checksum incorrecto o versión no soportada: `SyncException`, categoría de datos inválidos.
- `DriveNotConnectedException`: falta token; categoría de autorización.

No se reintentan indefinidamente. Los cambios locales permanecen en el dispositivo.

### 7.3. Reintentos de WorkManager

`DriveSyncWorker` devuelve `success`, `failure` o `retry`. Reintenta los errores HTTP distintos de 401/403/409/412 y los errores desconocidos; los conflictos se reintentan hasta 3 intentos de trabajo antes de fallar. La ausencia de autorización y los 401/403 terminan en `failure` porque requieren intervención del usuario. WorkManager aplica su propia política de reprogramación; el backoff del gateway actúa dentro de cada petición HTTP.

### 7.4. Estado visible

La interfaz muestra:

- Sincronizando mientras se ejecuta la acción manual.
- Mensaje de éxito con el número de conflictos.
- Lista expandible de conflictos con título conservado, título de la copia y motivo.
- Mensajes específicos para autorización, conflicto remoto, red, datos inválidos y error desconocido.
- Detalle seguro de fallos HTTP (método, ruta sin query y cuerpo de error truncado a 4000 caracteres), seleccionable y con botón **Copiar detalle** para enviarlo durante las pruebas.

Todavía no hay indicador persistente de "cambios pendientes" ni modo solo lectura visible para versiones futuras.

## 8. Sincronización en segundo plano

- Android usa WorkManager 2.10.0.
- Sincronización periódica cada 12 horas con flexibilidad de 15 minutos y política `KEEP`.
- Sincronización única tras una autorización correcta, con política `REPLACE`.
- Restricciones: red conectada y batería no baja.
- La sincronización manual sigue disponible en la pantalla de biblioteca.
- La sincronización manual se lanza en `Dispatchers.IO`; `DriveAppDataRemoteGateway` ejecuta sus peticiones HTTP con `withContext(Dispatchers.IO)` para no bloquear ni lanzar `NetworkOnMainThreadException` en el hilo principal.
- No se promete sincronización instantánea ni se usa un servicio permanente en primer plano.
- La web, cuando se implemente, sincronizará al abrir, al recuperar el foco y tras cambios relevantes.

## 9. Concurrencia entre dispositivos

- Cada dispositivo tiene un identificador opaco en `lastModifiedBy`.
- Las revisiones permiten detectar divergencias.
- No se confía únicamente en relojes: dos dispositivos pueden tener horas distintas.
- `updatedAt` sirve para mostrar y ordenar, no como única regla de conflicto.
- La detección se basa en revisión base, cambios y checksum.

## 10. Copias de seguridad

- `AndroidSyncCoordinator` escribe siempre `filesDir/sync-drive/backups/pre-sync-<epochMillis>.json` (y el equivalente en `sync-local/backups/`) antes de aplicar una fusión.
- La copia contiene el documento local completo codificado con el contrato JSON v2.
- No hay retención automática, purga ni restauración desde la interfaz; son trabajo pendiente.
- La restauración, cuando se implemente, será explícita y nunca automática.
- Las copias no sustituyen a la biblioteca principal y viven en almacenamiento privado de la aplicación.

## 11. Pruebas ejecutadas y pendientes

Automatizadas y ejecutadas el 2026-12-15:

- Motor de fusión: sin remoto, descarga remota, idempotencia, subida local, fusión por campos disjuntos, conflicto por mismo campo, tombstones, borrado vs edición y sin base común.
- Orquestador: subida inicial, descarga, fusión con subida y rechazo de checksum inválido; además propaga el detalle de conflictos.
- Coordinador Android: subida/aplicación local, descarga remota, dos instalaciones con creación/edición/borrado y dos instalaciones con conflicto conservando ambas versiones.
- Gateway Drive con HTTP simulado: lectura vacía, creación+lectura, reintento de 5xx, reintento de 429 con `Retry-After`, conflicto 409 sin reintento y limpieza de token en 401.
- Política del worker, proveedor de token persistido y clasificación de fallos de la interfaz.
- Backups del store local y round-trip del gateway remoto de archivo.

Pendientes:

- Smoke test real de `appDataFolder` con cuenta Google (D-043).
- Validación real entre dos dispositivos o instalaciones.
- Pruebas instrumentadas del flujo Google y de sincronización en dispositivo.
- Paridad Android/web, documento grande y rendimiento.

## 12. Límites conocidos

- Google Drive no es una base de datos transaccional.
- La API tiene cuotas y límites de peticiones.
- `appDataFolder` no está pensado para acceso multiusuario.
- La sincronización en segundo plano depende del sistema operativo.
- La web tiene restricciones de OAuth y de origen.
- El tamaño del documento crecerá con la biblioteca; se medirá antes de optimizar.
- `AuthorizationClient` no entrega refresh token: si el token caduca, WorkManager no puede renovarlo y la UI debe autorizar de nuevo.
- No hay validación real contra Drive ni entre dos dispositivos; las pruebas usan HTTP simulado y dos coordinadores.
- No hay cola por registro, indicador persistente de cambios pendientes ni retención/purga de backups.
- El mapeo de 412 como conflicto está implementado, pero solo 409 está cubierto por una prueba HTTP.

## 13. Decisiones relacionadas

- ADR-0005: conflictos de sincronización.
- ADR-0010: motor de fusión conservador.
- ADR-0011: WorkManager, token cifrado y reintentos de Drive.
- `docs/JSON_FORMAT.md`: formato del documento.
- `docs/SECURITY_PRIVACY.md`: OAuth, tokens y privacidad.
