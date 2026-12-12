# Estrategia de pruebas

> **Estado:** Fase 1 aprobada y Fase 2 en revisión. Existen pruebas JVM, unitarias Android e instrumentadas sobre dominio, contrato JSON y persistencia Room. No hay autenticación ni sincronización.

## 1. Principios

- Una prueba solo cuenta si se ha ejecutado y ha pasado.
- No se usan datos reales del usuario en pruebas.
- Los datos de prueba viven en `debug` o en fixtures de test.
- Las pruebas no dependen de cuentas reales ni de servicios de pago.
- Los fallos no se ocultan con excepciones genéricas.
- Las pruebas cubren el comportamiento, no solo la implementación.
- La documentación registra comandos y resultados reales.

## 2. Pirámide de pruebas

```text
        Pruebas E2E / UI (pocas)
      Integración (moderadas)
    Unitarias de dominio y contrato (muchas)
```

- **Unitarias:** dominio, validaciones, fechas, ISBN/ISSN, serialización, conflictos.
- **Integración:** Room, repositorios, mappers, sincronización con un remoto falso.
- **UI:** pantallas Compose, navegación, accesibilidad.
- **E2E:** flujos completos en emulador y, en el futuro, en web.
- **Build:** compilación, lint y empaquetado.

## 3. Herramientas previstas

| Área | Herramienta |
|---|---|
| JVM | JUnit 4.13.2 |
| Aserciones | JUnit + aserciones propias legibles |
| Coroutines | `kotlinx-coroutines-test` |
| JSON | `kotlinx.serialization` y `com.networknt:json-schema-validator` 3.0.9 |
| Android | AndroidX Test, Espresso y Compose UI Test |
| Room | Pruebas instrumentadas y de migración |
| Web | Vitest, Testing Library y Playwright (fase 6) |
| Cobertura | Herramienta estándar del ecosistema, sin umbral arbitrario inicial |
| Lint | Android Lint y reglas del proyecto |

## 4. Pruebas por fase

### Fase 0

Ejecutado realmente:

- Comprobación de que `schemas/library.schema.json` y `schemas/examples/library.example.json` son JSON sintácticamente válidos con `ConvertFrom-Json` de PowerShell.
- Validación formal del ejemplo contra el esquema con `ajv-cli` 5 y `ajv-formats` 3, draft 2020-12: **válido**.
- Revisión de que no hay `LICENSE`, código de aplicación ni secretos.
- Revisión de que no existe repositorio remoto tras inicializar Git.

Pendiente para la Fase 1:

- Incorporar la validación del esquema a una prueba JVM automatizada del proyecto Gradle.
- Añadir casos inválidos que el validador deba rechazar.
- No se afirma que exista todavía una prueba automatizada dentro del proyecto.

### Fase 1

Ejecutado realmente el 2026-12-11:

| Comprobación | Método | Resultado |
|---|---|---|
| Ejemplo contra el esquema | `JsonSchemaValidationTest` con networknt 3.0.9 y draft 2020-12 | 5 pruebas, 0 fallos |
| Serialización y contrato | `LibraryJsonTest` | 12 pruebas, 0 fallos |
| Identificadores ISBN/ISSN y rutas | `IdentifiersTest` | 6 pruebas, 0 fallos |
| Validación de publicaciones | `PublicationValidatorTest` | 16 pruebas, 0 fallos |
| Validación de la biblioteca | `LibraryValidatorTest` | 3 pruebas, 0 fallos |
| Configuración Android | `BuildConfigurationTest` | 2 pruebas, 0 fallos |
| Pantalla Compose | `PlaceholderScreenTest` en AVD API 37 | 2 pruebas, 0 fallos |
| Lint | `:app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `:app:android:assembleDebug` | APK generado |
| Arranque de la app | Prueba instrumentada de `MainActivity` | Correcto |

Total: 42 pruebas JVM de `:app:shared`, 2 pruebas unitarias Android y 2 pruebas instrumentadas.

Casos cubiertos:

- El ejemplo JSON valida contra `schemas/library.schema.json`.
- Se rechazan propiedades desconocidas, campos obligatorios ausentes, valoraciones fuera de rango y fechas con formato incorrecto.
- El decodificador rechaza JSON inválido, formato no soportado y propiedades desconocidas.
- Round-trip de codificación/decodificación sin pérdida.
- Checksum determinista, sensible al contenido y estable con Unicode y con distinto orden de claves en mapas.
- Validación de ISBN-10, ISBN-13, ISSN, BCP-47, fechas parciales, año bisiesto, rutas de portada y referencias de conflicto.
- Recursos en inglés y español.
- La pantalla placeholder muestra el nombre de la aplicación y el título traducido.

Pendiente para fases posteriores:

- Pruebas de Room, migraciones y CRUD (Fase 2).
- Pruebas de sincronización con remoto falso (Fase 3).
- Pruebas de importación y exportación completas (Fase 4).
- Pruebas E2E de la web (Fase 6).

### Fase 2

Ejecutado realmente el 2026-12-12:

| Comprobación | Método | Resultado |
|---|---|---|
| Normalización de búsqueda | `SearchNormalizerTest` | 7 pruebas, 0 fallos |
| Texto derivado de búsqueda | `PublicationSearchTextTest` | 3 pruebas, 0 fallos |
| Casos de uso y validación | `PublicationServiceTest` | 7 pruebas, 0 fallos |
| Mapper entidad/dominio | `PublicationMapperTest` | 5 pruebas, 0 fallos |
| SQL de búsqueda, filtros y orden | `PublicationQuerySqlTest` | 6 pruebas, 0 fallos |
| DAO con base en memoria | `PublicationDaoTest` en AVD | 7 pruebas, 0 fallos |
| Persistencia tras cerrar y reabrir | `DatabasePersistenceTest` en AVD | 1 prueba, 0 fallos |
| Esquema v1 exportado | `DatabaseSchemaTest` con `MigrationTestHelper` | 1 prueba, 0 fallos |
| Lista Compose | `LibraryScreenTest` en AVD | 4 pruebas, 0 fallos |
| Detalle Compose | `PublicationDetailScreenTest` en AVD | 3 pruebas, 0 fallos |
| Formulario Compose | `PublicationEditScreenTest` en AVD | 4 pruebas, 0 fallos |
| Lint | `:app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| Build de depuración | `:app:android:assembleDebug` | APK generado |

Total: 59 pruebas JVM de `:app:shared`, 13 pruebas unitarias Android y 20 pruebas instrumentadas.

Casos cubiertos:

- Crear, consultar, actualizar y borrar lógicamente publicaciones.
- Persistencia real tras cerrar y reabrir la base de datos.
- Búsqueda con mayúsculas, diacríticos latinos y textos en español, japonés y cirílico.
- Filtros por tipo y estado, y orden por título, actualización, creación, valoración y fecha de publicación.
- Las publicaciones borradas se ocultan por defecto y se conservan como tombstones.
- La validación del formulario muestra errores por campo.
- La lista muestra el estado vacío, el estado sin resultados y el botón para limpiar filtros.
- El detalle muestra datos bibliográficos y personales, y el borrado exige confirmación.
- El formulario muestra errores de carga y de guardado, y permite reintentar.

Nota sobre migraciones: solo existe la versión 1 del esquema. `DatabaseSchemaTest` valida que el JSON exportado crea la tabla y los índices esperados; no se presenta como una migración histórica. La primera migración real se añadirá con el primer cambio de esquema.

Pendiente para fases posteriores:

- Pruebas de sincronización con remoto falso (Fase 3).
- Pruebas de importación y exportación completas (Fase 4).
- Pruebas E2E de la web (Fase 6).

### Fase 3

- Sincronización con remoto falso.
- Conflictos, tombstones, reintentos y modo sin conexión.
- Verificación de checksum.
- Modo solo lectura por versión.
- Prueba de concepto de `appDataFolder`.

### Fase 4

- Flujos completos de edición.
- Importación y exportación.
- Accesibilidad.
- Rendimiento con bibliotecas grandes.

### Fase 5

- Anuncios de prueba.
- Consentimiento UMP.
- Sin anuncios en pantallas críticas.
- Variantes de build.

### Fase 6

- Web: unitarias, integración y E2E.
- Interoperabilidad del formato JSON con Android.
- OAuth en orígenes permitidos.

### Fase 7

- Docker: construcción, arranque y salud.
- HTTPS y orígenes.
- Persistencia y actualización.

### Fase 8

- Proveedores externos con respuestas simuladas.
- Revisión de datos antes de guardar.
- La valoración personal nunca se rellena automáticamente.

## 5. Datos de prueba

- Fixtures en `src/test/resources` o equivalente.
- Datos de demostración solo en `debug`.
- Nombres y títulos ficticios.
- Unicode representativo: español, inglés, japonés, chino, ruso y árabe.
- Fechas parciales válidas e inválidas.
- Casos límite de longitud.
- Ningún dato personal real.
- Ningún token ni credencial.

## 6. Comandos

Windows, desde `mobile/`:

```powershell
cd mobile
.\gradlew.bat :app:shared:test
.\gradlew.bat :app:android:testDebugUnitTest
.\gradlew.bat :app:android:lintDebug
.\gradlew.bat :app:android:assembleDebug
.\gradlew.bat :app:android:connectedDebugAndroidTest
```

Web (Fase 6):

```powershell
npm.cmd test
npm.cmd run build
```

Docker (Fase 7):

```powershell
docker compose build
docker compose up -d
```

Estos comandos se han ejecutado en las Fases 1 y 2 sobre Windows, con `JAVA_HOME` apuntando a JDK 17. Los resultados están en `docs/SEGUIMIENTO.md` y en `docs/BUILD.md`.

## 7. Criterios de aceptación de pruebas

- Todas las pruebas aplicables pasan.
- No hay pruebas omitidas sin justificación documentada.
- Los fallos conocidos están registrados como limitaciones.
- Las pruebas nuevas cubren el comportamiento añadido.
- La documentación refleja los comandos ejecutados.
- `docs/SEGUIMIENTO.md` incluye el resultado real.

## 8. Pruebas de sincronización

Se ejecutarán contra un remoto falso y cubrirán:

- Crear, editar y borrar sin conexión.
- Sincronizar al recuperar conexión.
- Dos ediciones concurrentes del mismo registro.
- Borrado frente a edición.
- Doble borrado.
- Reintentos tras error transitorio.
- Error permanente.
- Checksum incorrecto.
- Versión no soportada.
- Idempotencia.
- Documento grande.
- Acceso desde Android y web.

## 9. Pruebas de interfaz

- Estado vacío.
- Lista con datos.
- Búsqueda sin resultados.
- Validación de formularios.
- Cambio de idioma.
- Tema claro y oscuro.
- Fuente ampliada.
- Navegación con teclado en web.
- Anuncios de prueba sin bloquear contenido.

## 10. Integración continua

- No se configura ningún servicio de CI remoto.
- Si en el futuro se añade CI, se hará con autorización y sin publicar secretos.
- Los comandos locales son la validación oficial de cada fase.

## 11. Limitaciones actuales

- Existe persistencia Room y CRUD local; no existe autenticación ni sincronización.
- No existe proyecto web.
- No hay pruebas de sincronización porque el motor no existe.
- No hay prueba de migración histórica porque solo existe la versión 1 del esquema.
- No hay prueba automatizada de paridad de claves entre `values/` y `values-es/`; la revisión es manual.
- El AVD utilizado es API 37; la aplicación compila contra API 36 y tiene `minSdk 26`.
