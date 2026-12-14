# ADR-0010: Motor de sincronización local-first con fusión conservadora

- Estado: Aprobada (base técnica inicial)
- Fecha: 2026-12-14
- Fase: 3

## Contexto

La Fase 3 necesita sincronizar `library.json` en `appDataFolder` entre dispositivos. El diseño de `docs/SYNC.md` exige funcionamiento offline, sin pérdida silenciosa, conflictos conservando ambas copias y reintentos seguros.

## Decisión

- La sincronización se implementa como motor puro en `:app:shared` (`LibraryMergeEngine`) con entradas `local`, `remoto` y `última instantánea sincronizada`.
- Si no existe base común (`lastSynced`) y hay diferencias sobre el mismo registro, se crea copia de conflicto en lugar de adivinar una fusión.
- Si existe base común, se permite fusión automática solo cuando los campos modificados son disjuntos; cualquier solapamiento genera conflicto.
- Los borrados usan tombstones (`deletedAt`). El caso borrado-vs-modificación conserva la edición como copia de conflicto y mantiene el tombstone del original.
- `needsUpload` indica si el resultado fusionado debe subirse al remoto; descargar cambios remotos no fuerza una subida adicional.
- La autenticación Google/Drive, persistencia de metadatos de sync y UI se implementan en capas Android en tareas posteriores.

## Consecuencias

- Positivas: lógica de fusión testeable sin cuentas reales ni Drive; comportamiento conservador ante ambigüedad.
- Negativas: sin base común la primera sincronización divergente genera conflictos; la fusión por campos es conservadora y puede no fusionar cambios compatibles complejos.
- Pendientes: metadatos locales de sync (Room/almacenamiento), cliente Drive, auth, WorkManager, UI y pruebas de integración con remoto falso a nivel servicio.
