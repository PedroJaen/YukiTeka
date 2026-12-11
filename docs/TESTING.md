# Estrategia de pruebas

> **Estado:** documentación de Fase 0. No existe código de aplicación ni pruebas automatizadas del producto. Solo se han ejecutado comprobaciones de sintaxis sobre los archivos JSON creados en esta fase.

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
| JSON | `kotlinx.serialization` y un validador JSON Schema |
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

- Validación del ejemplo contra `schemas/library.schema.json`.
- Casos válidos e inválidos del esquema.
- Modelo de dominio: creación, validación y serialización.
- Fechas parciales y UTC.
- ISBN/ISSN.
- Contrato de repositorio sin implementaciones ficticias.
- Build mínimo de Android.
- Prueba de recursos de idioma.
- Prueba de la pantalla placeholder.
- Instalación en el AVD.

### Fase 2

- Room: DAOs, consultas, ordenación y filtros.
- Migraciones.
- CRUD completo.
- Búsqueda Unicode.
- Persistencia tras reinicio.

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

## 6. Comandos previstos

Windows:

```powershell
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

Estos comandos no se han ejecutado en la Fase 0 porque el proyecto Gradle y la web todavía no existen. No se afirmará lo contrario.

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

- No se configura ningún servicio remoto en la Fase 0.
- El proyecto no tiene repositorio remoto.
- Si en el futuro se añade CI, se hará con autorización y sin publicar secretos.
- Los comandos locales deben ser suficientes para validar cada fase.

## 11. Limitaciones actuales

- No existe código de aplicación.
- No existe proyecto Gradle.
- No existe proyecto web.
- No existe emulador probado con la aplicación.
- El SDK Platform 36 no está instalado.
- La validación manual del esquema está hecha; falta la prueba automatizada dentro del proyecto.
- La sincronización no está implementada.
