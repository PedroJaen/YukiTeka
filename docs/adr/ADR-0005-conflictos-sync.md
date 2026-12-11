# ADR-0005 — Conflictos de sincronización

- **Estado:** Aceptado
- **Fecha:** 2026-12-11
- **Fase:** 0

## Contexto

Dos clientes pueden modificar la misma publicación sin haberse sincronizado. Una política de «la última modificación gana» puede descartar cambios legítimos. El usuario ha pedido conservar copias de conflicto y no aplicar esa política automáticamente.

## Decisión

- Estrategia local-first.
- Detección de cambios mediante `revision`, `updatedAt`, estado local y checksum.
- Fusión por campo solo cuando los cambios son disjuntos y la base común es conocida.
- Si hay divergencia real, se crea una copia de conflicto:
  - Nuevo `id`.
  - `conflictOf` apunta al original.
  - Se conserva el contenido completo.
  - Ambas versiones quedan visibles.
- Borrado lógico con tombstones.
- Borrado frente a edición: se conserva la edición como copia de conflicto.
- Reintentos con retroceso exponencial.
- Verificación posterior a la escritura.
- Ninguna pérdida silenciosa.
- La copia de conflicto no se resuelve automáticamente.

## Alternativas consideradas

1. **Última modificación gana:** simple, pero puede perder datos.
2. **Bloqueo exclusivo del documento:** reduce conflictos, pero no funciona sin conexión y depende del soporte de Drive.
3. **Resolución automática por campos siempre:** arriesga fusiones incorrectas.
4. **Sin tombstones:** los borrados reaparecerían al sincronizar.

## Consecuencias

- Puede haber más registros de los esperados hasta que el usuario resuelva conflictos.
- La interfaz debe mostrar y explicar las copias de conflicto.
- Las pruebas deben cubrir concurrencia, borrados y reintentos.
- La política de purga de tombstones se definirá en la Fase 3.
- La compartición de `appDataFolder` entre Android y web es una puerta crítica.

## Referencias

- `docs/SYNC.md`
- `docs/JSON_FORMAT.md`
- `docs/DECISIONS.md`
