# ADR-0002 — Baseline Android y toolchain

- **Estado:** Aceptado
- **Fecha:** 2026-12-11
- **Fase:** 0

## Contexto

Hay que fijar versiones estables y compatibles antes de crear el proyecto Gradle. El usuario prefiere API 37, pero ha comprobado que figura como Preview y ha pedido usar API 36 de forma temporal si hay limitaciones, dejando preparada la actualización.

## Decisión

| Elemento | Valor |
|---|---|
| `applicationId` | `com.yukiteka.app` (definitivo) |
| `namespace` | `com.yukiteka` |
| `minSdk` | 26 |
| `compileSdk` | 36 |
| `targetSdk` | 36 |
| Java | 17 |
| AGP | 9.5.3 |
| Gradle | 9.6.1 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.06.01 (ajustado en Fase 1) |
| Build Tools | Seleccionada por AGP; no se fija |

Notas:

- AGP 9.5 soporta oficialmente hasta API 37; la actualización desde 36 no exige cambiar AGP.
- La API 37 se adoptará cuando se confirme estable y se pruebe el build completo.
- Kotlin 2.4.21 se usa porque es la versión aprobada; AGP 9 integra Kotlin y no se aplicará `org.jetbrains.kotlin.android` en el módulo Android.
- La combinación se validará con un build mínimo en F1-01.
- Si falla, se probará Kotlin 2.2.10 y versiones compatibles, documentando la decisión.

## Alternativas consideradas

1. **API 37 inmediata:** descartada por ser Preview según la comprobación del usuario.
2. **Kotlin 2.2.10 desde el inicio:** más conservadora, pero el usuario pidió explícitamente 2.4.21.
3. **Fijar Build Tools 36.0.0:** descartado para dejar que AGP elija la versión compatible.

## Consecuencias

- El proyecto necesita Android SDK Platform 36, instalado el 2026-12-11.
- La versión real de Build Tools se documenta tras el primer build: 36.0.0.
- La actualización a API 37 será una tarea futura con pruebas completas.
- El `applicationId` no debe cambiarse después de publicar; se considera definitivo.

## Actualización tras la validación de la Fase 1

Fecha: 2026-12-11.

El build real confirmó que Kotlin 2.4.21 funciona con AGP 9.5.3 y que Build Tools 36.0.0 es la versión elegida por AGP. También reveló una incompatibilidad entre `compileSdk 36` y las versiones inicialmente previstas:

- Compose UI 1.13.x (Compose BOM 2026.11.01 y 2026.12.00) exige `compileSdk 37.1`.
- Material3 1.5.0 exige `compileSdk 37`.
- Lifecycle 2.11.x exige `compileSdk 37`.

Para mantener el `compileSdk 36` aprobado se fijaron:

| Elemento | Valor ajustado | `compileSdk` mínimo |
|---|---|---|
| Compose BOM | 2026.06.01 (UI 1.11.4, Material3 1.4.0) | 35 |
| Lifecycle | 2.10.0 | 34/35 |
| Activity Compose | 1.13.0 | 36 |
| Core KTX | 1.18.0 | 36 |

Estas versiones se revisarán al adoptar API 37. La decisión queda registrada como D-029 en `docs/DECISIONS.md`.

## Referencias

- `docs/BUILD.md`
- `docs/DECISIONS.md`
- `docs/ARCHITECTURE.md`
