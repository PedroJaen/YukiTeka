# ADR-0011: WorkManager, token cifrado y reintentos de Drive

- Estado: Propuesto (implementado en la rama de Fase 3; pendiente de revisión y validación real)
- Fecha: 2026-12-15
- Fase: 3

## Contexto

La Fase 3 necesita sincronizar `library.json` en `appDataFolder` sin depender de que la aplicación esté en primer plano. La autorización Google Identity `AuthorizationClient` devuelve un token de acceso, pero no expone un refresh token utilizable por el cliente. La sincronización debe sobrevivir a la muerte del proceso con un token válido, tratar errores transitorios de Drive sin perder cambios y hacer visibles los conflictos en la interfaz.

## Decisión

- Persistir el token de acceso con `androidx.security:security-crypto` 1.1.0-alpha06 (`EncryptedSharedPreferences` con `MasterKey` AES256_GCM) a través de `EncryptedDriveTokenStore` y `PersistedAccessTokenProvider`.
- No intentar renovación automática: si el token caduca o Drive responde 401/403, limpiar el token y exigir una nueva autorización desde la interfaz.
- Usar WorkManager 2.10.0 con dos trabajos:
  - Periódico cada 12 horas con flexibilidad de 15 minutos y política `KEEP`.
  - Único tras una autorización correcta con política `REPLACE`.
  - Ambos con restricciones `NetworkType.CONNECTED` y batería no baja.
- En `DriveAppDataRemoteGateway`:
  - Enviar ETag como cabecera `If-Match` en actualizaciones cuando se conozca la referencia remota.
  - Traducir 409 y 412 a `DriveConflictException`, sin reintentar la escritura dentro de la petición.
  - Reintentar 408, 429, 5xx y excepciones de red hasta 3 intentos totales con backoff exponencial de 500 ms, duplicado y limitado a 30 s.
  - Respetar `Retry-After` numérico con límite de 30 s; propagar cancelaciones sin reintento.
  - Limpiar el token en 401/403.
- En `DriveSyncWorker`, clasificar el resultado como `success`, `failure` o `retry`. Los errores de autorización y los conflictos agotados terminan en `failure`; el resto de errores se reprograman.
- Ejecutar la sincronización manual en `Dispatchers.IO` y envolver `read`/`write` del gateway en `withContext(Dispatchers.IO)`, porque `HttpURLConnection` es bloqueante y en el hilo principal Android lanza `NetworkOnMainThreadException`.
- Propagar `PublicationConflict` hasta `SyncRunResult`, `LibraryViewModel` y `LibraryScreen` para mostrar título conservado, título de la copia y motivo del conflicto, además de mensajes específicos por categoría de fallo.

## Consecuencias

- La sincronización programada puede ejecutarse tras reiniciar el proceso mientras el token siga siendo válido.
- Un token caducado interrumpe la sincronización en segundo plano y requiere intervención del usuario; no se promete renovación silenciosa.
- Las escrituras no sobrescriben a ciegas un documento remoto modificado.
- Los conflictos remotos no se resuelven automáticamente: se conserva la copia y se ofrece volver a sincronizar.
- El backoff acotado evita bucles largos, pero no incluye jitter.
- `security-crypto` se incorpora en versión alpha; debe revisarse antes de una publicación.

## Alternativas consideradas

- Mantener el token solo en memoria: descartado porque WorkManager no podría sincronizar tras la muerte del proceso.
- Usar un refresh token: descartado porque `AuthorizationClient` no lo entrega en esta integración.
- Sobrescribir con última-modificación-gana: descartado porque contradice la política de no pérdida silenciosa (ADR-0005 y ADR-0010).
- Reintentar todos los errores HTTP: descartado porque 401/403 y 409/412 requieren una acción concreta.

## Validación

- Cubierto con `DriveAppDataRemoteGatewayTest` mediante `HttpServer` local: creación/lectura, 503, 429 con `Retry-After`, 409, limpieza de token en 401 y ejecución de la petición en el dispatcher configurado.
- Cubierto con `DriveWorkerPolicyTest`, `PersistedAccessTokenProviderTest` y `LibraryViewModelSyncStatusTest`.
- Cubierto con `AndroidSyncCoordinatorTest` para dos instalaciones simuladas con remoto falso compartido.
- Fase 3 aprobada con conexión real verificada. Pendiente documentado: smoke test D-043 completo, validación entre dos dispositivos y comprobación de caducidad de token en dispositivo.
