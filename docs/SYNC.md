# Sincronización de YukiTeka

> **Estado:** Fase 3 en progreso (rama `app/Fase-3-Sincronizacion-Drive`). Implementado: motor de fusión conservador en `:app:shared`, orquestador, store local de metadatos/snapshot, gateway remoto local de archivo para pruebas manuales, gateway Drive `appDataFolder` por REST (probado con mock HTTP) y flujo de autorización Google Identity en Android para el scope `drive.appdata`. Pendiente: smoke test real D-043 con cuenta Google/Drive, manejo completo de errores/reintentos, UI de conflictos y WorkManager. La compatibilidad de `appDataFolder` entre Android y web es una puerta crítica aún no validada.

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
- Copias de seguridad: `backups/library-<timestamp>.json` o nombre equivalente, con retención limitada.
- Portadas embebidas: archivos de imagen separados, gestionados en la Fase 3.
- No se comparte un archivo SQLite.
- No se usa una base de datos remota propia.

### 3.1. Propiedades de `appDataFolder`

- Es privado de la aplicación y de la cuenta autorizada.
- No aparece en la interfaz normal de Drive.
- Está ligado a la cuenta autenticada.
- Para compartir datos entre Android y web, ambos clientes deben pertenecer al **mismo proyecto de Google Cloud**, usar el scope `https://www.googleapis.com/auth/drive.appdata` y autenticarse con la **misma cuenta Google**.
- **Supuesto aprobado (2026-12-14):** se da por hecho que Android y web pueden acceder al mismo `appDataFolder` bajo esas condiciones. La sincronización se planifica con este supuesto.

### 3.2. Validación temprana recomendada

Aunque se asume la compatibilidad, al iniciar la implementación se hará una validación temprana (smoke test):

1. La app Android crea `library.json` en `appDataFolder`.
2. La web, con otro cliente OAuth del mismo proyecto y la misma cuenta, lo lee.
3. La web lo modifica y Android ve el cambio.

Si en la práctica falla, se tratará como incidencia bloqueante de implementación y se propondrá una alternativa antes de continuar. La alternativa elegida requerirá aprobación del usuario.

## 4. Modelo de sincronización

Cada registro tiene:

- `id` estable.
- `revision` incremental.
- `updatedAt`.
- `deletedAt` para borrados lógicos.
- `conflictOf` para copias de conflicto.
- `lastModifiedBy` para diagnóstico.

Cada cliente mantiene además, en su base local:

- El estado de sincronización de cada registro.
- El último documento remoto conocido (o su checksum).
- Una cola de operaciones pendientes.
- La fecha de la última sincronización correcta.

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
12. Actualizar el estado local y la cola.
13. Guardar copia de seguridad si ha cambiado mucho contenido.
```

### 5.1. Lectura

- Se descarga el documento completo.
- Se verifica el checksum.
- Se valida el esquema.
- Si `minReaderVersion` es superior a la soportada, se abre en modo solo lectura y no se escribe.
- Si el documento está corrupto, no se sobrescribe; se avisa y se ofrece recuperar una copia.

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

- Se escribe el documento completo y se verifica después.
- Se usan los mecanismos de concurrencia disponibles en la API de Drive: ETag/`If-Match` cuando estén soportados, `headRevisionId` o `modifiedTime`, y verificación posterior.
- El mecanismo exacto se confirmará en la prueba de concepto de la Fase 3.
- Si la escritura falla por conflicto, se vuelve a leer y se repite la fusión.
- Nunca se sobrescribe a ciegas un documento que cambió desde la última lectura.
- Si el checksum remoto no coincide con el descargado, se aborta la escritura.

## 6. Borrado

- El borrado local marca `deletedAt` y `updatedAt` y aumenta `revision`.
- El tombstone se propaga a los demás clientes.
- No se elimina físicamente el registro hasta que exista una política de purga aprobada.
- Si un cliente tiene una edición local posterior al borrado remoto, se conserva como copia de conflicto.
- Restaurar un registro borrado requiere una acción explícita y crea una nueva revisión.

## 7. Reintentos y errores

### 7.1. Errores transitorios

- Sin conexión.
- Timeout.
- Error 5xx.
- Límite de peticiones.

Se reintentan con retroceso exponencial y jitter.

### 7.2. Errores permanentes

- Credenciales revocadas.
- Permisos insuficientes.
- Documento inválido.
- Versión no soportada.
- Checksum incorrecto.

No se reintentan indefinidamente. Se muestran al usuario con una acción concreta.

### 7.3. Backoff propuesto

- Intento 1: inmediato.
- Intentos siguientes: 2 s, 4 s, 8 s, 16 s, 32 s, 60 s.
- Máximo de reintentos automáticos: 5.
- Después, se requiere reintento manual o una nueva ejecución programada.

### 7.4. Estado visible

La interfaz mostrará:

- Sincronizado.
- Cambios pendientes.
- Sincronizando.
- Sin conexión.
- Error con reintento.
- Conflicto pendiente de revisión.
- Solo lectura por versión no soportada.

## 8. Sincronización en segundo plano

- Android usará WorkManager cuando exista la implementación.
- Restricciones: red disponible y batería no crítica.
- No se promete sincronización instantánea.
- La sincronización manual siempre estará disponible.
- La web sincronizará al abrir, al recuperar el foco y tras cambios relevantes.
- No se usa un servicio permanente en primer plano.

## 9. Concurrencia entre dispositivos

- Cada dispositivo tiene un identificador opaco en `lastModifiedBy`.
- Las revisiones permiten detectar divergencias.
- No se confía únicamente en relojes: dos dispositivos pueden tener horas distintas.
- `updatedAt` sirve para mostrar y ordenar, no como única regla de conflicto.
- La detección se basa en revisión base, cambios y checksum.

## 10. Copias de seguridad

- Antes de una migración de esquema, se crea una copia.
- Antes de una importación masiva, se crea una copia.
- Se conservan copias periódicas con retención limitada.
- Las copias no sustituyen a la biblioteca principal.
- El usuario puede exportar un JSON completo en cualquier momento.
- La restauración es explícita y nunca automática.

## 11. Pruebas previstas

- Sin conexión: crear y editar; sincronizar al recuperar red.
- Dos dispositivos editan el mismo registro: se generan dos versiones y ninguna se pierde.
- Un dispositivo borra y otro edita: se conserva la edición como conflicto.
- Dos dispositivos borran: un único tombstone.
- Escritura remota concurrente: se detecta y se reintenta sin corrupción.
- Checksum incorrecto: no se sobrescribe.
- Versión superior: modo solo lectura.
- Reintentos: no se duplican registros.
- Sincronización repetida: idempotente.
- Documento grande: tiempo y memoria aceptables.
- `appDataFolder` entre Android y web: prueba de concepto específica.

Los escenarios se automatizarán con un remoto falso en la Fase 3, sin depender de cuentas reales.

## 12. Límites conocidos

- Google Drive no es una base de datos transaccional.
- La API tiene cuotas y límites de peticiones.
- `appDataFolder` no está pensado para acceso multiusuario.
- La sincronización en segundo plano depende del sistema operativo.
- La web tiene restricciones de OAuth y de origen.
- El tamaño del documento crecerá con la biblioteca; se medirá antes de optimizar.

## 13. Decisiones relacionadas

- ADR-0005: conflictos de sincronización.
- `docs/JSON_FORMAT.md`: formato del documento.
- `docs/SECURITY_PRIVACY.md`: OAuth, tokens y privacidad.
