# Compilación y entorno

> **Estado:** Fases 0, 1, 2 y 2b aprobadas. Existe proyecto Gradle, los módulos `:app:shared` y `:app:android`, persistencia Room en versión 2 con migración `1 → 2`, CRUD local y pruebas ejecutadas. Fase 3 en progreso en `app/Fase-3-Sincronizacion-Drive`: motor de sync, gateway Drive con ETag y reintentos, token cifrado, WorkManager y UI de conflictos integrados; sin validación real con cuenta Google/Drive ni entre dos dispositivos. Los comandos de este documento se han ejecutado en Windows; los resultados reales están en `docs/SEGUIMIENTO.md`.

## 1. Requisitos

| Requisito | Versión | Estado local |
|---|---|---|
| JDK | 17 | Instalado (17.0.8) en `C:\Program Files\Java\jdk-17` |
| Android Studio | 2026.2.2 o compatible | Instalado |
| Android SDK Platform | 36 | Instalado (`platforms/android-36`) |
| Android SDK Platform | 37 | Instalado (`platforms/android-37.0`), no usado para compilar |
| Android SDK Build Tools | Compatible con AGP | `36.0.0` instalada |
| Android SDK Command-line Tools | Necesarias para `sdkmanager` | Instaladas (`cmdline-tools/latest`, 19.0) |
| Gradle | 9.6.1 (wrapper) | Creado en Fase 1 |
| Emulador o dispositivo | API 26+ | AVD `Medium_Phone_API_37.0` disponible |
| Node.js | 24.x | Instalado (24.22.1), solo para la futura web |
| Docker | 28.x / Compose 2.33 | Instalado, solo para la futura web |

## 2. Baseline Android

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
| Compose BOM | 2026.06.01 |
| Activity Compose | 1.13.0 |
| Lifecycle | 2.10.0 |
| Core KTX | 1.18.0 |
| Navigation Compose | 2.9.8 (fijado por `compileSdk 36`; ver D-035) |
| Room | 2.8.5 |
| KSP | 2.3.15 |
| Play Services Auth | 21.3.0 (Google Identity para `drive.appdata`) |
| Build Tools | 36.0.0, seleccionada por AGP |

### 2.1. API 37

- El usuario ha decidido usar API 36 por estabilidad.
- AGP 9.5.3 soporta oficialmente hasta API 37.
- La actualización a API 37 se hará cuando se confirme estable y se pruebe el build completo.
- La actualización implicará revisar dependencias y volver a ejecutar pruebas.

### 2.2. Ajuste de versiones por `compileSdk 36`

El baseline inicial fijaba Compose BOM 2026.12.00 y Lifecycle 2.11.1. Esas versiones exigen compilar contra API 37:

- Compose UI 1.13.x (BOM 2026.11.01 y 2026.12.00) requiere `compileSdk 37.1`.
- Material3 1.5.0 (BOM 2026.11.01 y 2026.12.00) requiere `compileSdk 37`.
- Lifecycle 2.11.x requiere `compileSdk 37`.

Para mantener el `compileSdk 36` aprobado se fijaron versiones compatibles:

- Compose BOM **2026.06.01** (Compose UI 1.11.4, Material3 1.4.0; mínimo `compileSdk 35`).
- Lifecycle **2.10.0** (mínimo `compileSdk 35`).
- Activity Compose **1.13.0** (mínimo `compileSdk 36`).
- Core KTX **1.18.0** (mínimo `compileSdk 36`).

En la Fase 2 se comprobó que `navigation-compose 2.10.2` exige `compileSdk 37` y arrastra Lifecycle 2.11. Para mantener el baseline se fijó:

- Navigation Compose **2.9.8** (compatible con `compileSdk 36`). La decisión está registrada como D-035.

La decisión está registrada en ADR-0002 y en `docs/DECISIONS.md` (D-029). Cuando se adopte API 37 se revisarán de nuevo estas versiones.

### 2.3. Build Tools

- No se fija `buildToolsVersion` en Gradle.
- AGP 9.5.3 eligió la versión instalada `36.0.0`.
- Si AGP requiere una versión no instalada, se instalará con el SDK Manager.

## 3. SDK Platform 36

La plataforma se instaló el 2026-12-11 con las command-line tools:

```powershell
sdkmanager "platforms;android-36" "build-tools;36.0.0"
```

`sdkmanager` 19.0 mostró un aviso sobre versiones de XML del SDK, pero la instalación terminó correctamente. `platforms/android-36` existe y el build la usa.

## 4. Estructura Gradle

El proyecto Android vive en `mobile/`, separado de `web/`:

```text
mobile/
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  gradle/
    libs.versions.toml
    wrapper/
      gradle-wrapper.jar
      gradle-wrapper.properties
  gradlew
  gradlew.bat
  app/
    shared/
      build.gradle.kts
      src/main/kotlin/com/yukiteka/shared/
        model/          # Dominio puro y PublicationDraft
        json/           # DTOs, serialización y checksum
        validation/     # Validaciones del dominio
        repository/     # Interfaces de repositorio
        query/          # Consultas y ordenación
        search/         # Normalización de búsqueda
        service/        # Casos de uso y fábrica de publicaciones
        sync/           # Interfaces de sincronización
        auth/           # Interfaces de autenticación
      src/test/kotlin/com/yukiteka/shared/
    android/
      build.gradle.kts
      lint.xml
      schemas/           # Esquemas Room exportados (1.json, 2.json)
      src/main/AndroidManifest.xml
      src/main/kotlin/com/yukiteka/android/
        MainActivity.kt
        YukiTekaApplication.kt
        AppContainer.kt
        data/
          local/         # Entidad, DAO y base de datos Room
          # Mapper, consultas SQL y repositorio local
        ui/              # Navegación, tema, lista, detalle y edición
      src/main/res/      # Inglés, español, tema e iconos
      src/debug/         # Semilla de demostración y Application de debug
      src/test/          # Pruebas unitarias de configuración, mapper y SQL
      src/androidTest/   # Pruebas de Room, esquema e interfaz
```

`mobile/app/shared` añade la carpeta `schemas/` de la raíz del repositorio como recurso de test, de modo que la prueba del contrato usa los mismos archivos versionados que los clientes. El plugin de Room copia el esquema exportado a los assets de `androidTest` para `MigrationTestHelper`.

## 5. Kotlin y AGP 9

- AGP 9 integra Kotlin en el plugin de Android; la combinación se validó con el build real.
- `:app:android` no aplica `org.jetbrains.kotlin.android`.
- `:app:android` aplica `org.jetbrains.kotlin.plugin.compose`.
- `:app:shared` aplica `org.jetbrains.kotlin.jvm` y `org.jetbrains.kotlin.plugin.serialization`.
- La versión de Kotlin se declara una sola vez en `gradle/libs.versions.toml`.
- `:app:shared` usa `jvmToolchain(17)` y no depende de Android.

## 6. Dependencias

| Dependencia | Versión | Módulo | Fase |
|---|---|---|---|
| Compose BOM | 2026.06.01 | `:app:android` | 1 |
| Activity Compose | 1.13.0 | `:app:android` | 1 |
| Lifecycle Runtime KTX | 2.10.0 | `:app:android` | 1 |
| Core KTX | 1.18.0 | `:app:android` | 1 |
| kotlinx.coroutines | 1.11.0 | `:app:shared` | 1 |
| JUnit | 4.13.2 | Ambos | 1 |
| JSON Schema Validator (networknt) | 3.0.9 | `:app:shared` (solo test) | 1 |
| AndroidX Test Ext JUnit | 1.3.0 | `:app:android` (androidTest) | 1 |
| AndroidX Test Runner | 1.7.0 | `:app:android` (androidTest) | 1 |
| Espresso Core | 3.7.0 | `:app:android` (androidTest) | 1 |
| Navigation Compose | 2.9.8 | `:app:android` | 2 |
| Lifecycle ViewModel Compose | 2.10.0 | `:app:android` | 2 |
| Lifecycle Runtime Compose | 2.10.0 | `:app:android` | 2 |
| kotlinx.serialization JSON | 1.13.0 | `:app:shared` y `:app:android` | 1 y 2 |
| kotlinx.coroutines Android | 1.11.0 | `:app:android` | 2 |
| Room Runtime | 2.8.5 | `:app:android` | 2 |
| Room Compiler | 2.8.5 | `:app:android` (KSP) | 2 |
| Room Testing | 2.8.5 | `:app:android` (androidTest) | 2 |
| KSP | 2.3.15 | Plugin de `:app:android` | 2 |
| Play Services Auth | 21.3.0 | `:app:android` | 3 |
| WorkManager Runtime KTX | 2.10.0 | `:app:android` | 3 |
| Security Crypto | 1.1.0-alpha06 | `:app:android` | 3 |

Las versiones se declaran en `gradle/libs.versions.toml`.

## 7. Comandos

Los comandos se ejecutan desde `mobile/`:

```powershell
cd mobile

# Compilar y probar el dominio y el contrato
.\gradlew.bat :app:shared:test

# Pruebas unitarias Android
.\gradlew.bat :app:android:testDebugUnitTest

# Lint
.\gradlew.bat :app:android:lintDebug

# APK de depuración
.\gradlew.bat :app:android:assembleDebug

# Pruebas instrumentadas (requiere emulador o dispositivo)
.\gradlew.bat :app:android:connectedDebugAndroidTest

# Compilar todas las variantes
.\gradlew.bat build
```

En Windows, `JAVA_HOME` debe apuntar a un JDK 17 válido. En este equipo:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
```

## 8. Variantes

| Variante | Uso | Publicidad | Firma |
|---|---|---|---|
| `debug` | Desarrollo y pruebas | Sin publicidad | Debug |
| `releaseStaging` | Pruebas de release | Pendiente de Fase 5 | Pendiente de Fase 5 |
| `release` | Producción | Pendiente de Fase 5 | Pendiente de Fase 5 |

- Las variantes de publicación se configurarán en la Fase 5.
- No se crean claves de firma ahora.
- Los secretos se gestionan fuera del repositorio.

## 9. Notas de Windows

- Usar `.\gradlew.bat` desde `mobile/` y `npm.cmd` desde `web/` cuando exista.
- `npm.ps1` puede estar bloqueado por la política de ejecución.
- Evitar rutas con caracteres problemáticos.
- Los finales de línea se normalizan con `.gitattributes`.
- El wrapper de Gradle debe conservar LF en `gradlew`.
- `mobile/local.properties` contiene la ruta local del SDK y no se versiona.

## 10. Problemas conocidos

| Problema | Estado | Solución |
|---|---|---|
| SDK Platform 36 no instalada | Resuelto el 2026-12-11 | Instalada con `sdkmanager` |
| `cmdline-tools` vacío | Resuelto el 2026-12-11 | Instaladas las command-line tools 19.0 |
| Compose BOM 2026.12.00 exige `compileSdk 37` | Resuelto | Fijado Compose BOM 2026.06.01 |
| Lifecycle 2.11.1 exige `compileSdk 37` | Resuelto | Fijado Lifecycle 2.10.0 |
| Icono adaptativo en `mipmap-anydpi` no enlaza | Documentado | Se mantiene `mipmap-anydpi-v26` y se ignora `ObsoleteSdkInt` en `lint.xml` |
| Lint avisa de `targetSdk 36` y de API 37 disponible | Intencionado | Se actualizará en una fase posterior con pruebas completas |
| `navigation-compose 2.10.2` exige `compileSdk 37` | Resuelto | Fijado `navigation-compose 2.9.8` (D-035) |
| El plugin de Room debe copiar el esquema a los assets de test | Resuelto | `schemaDirectory` y tarea `copyRoomSchemasToAndroidTestAssets` |
| `AuthorizationClient` no entrega refresh token | Limitación conocida | La UI debe autorizar de nuevo cuando caduque el token |
| `security-crypto` 1.1.0-alpha06 es versión alpha | Aceptado temporalmente en Fase 3 | Revisar la dependencia antes de publicar |

## 11. Registro de builds

| Fecha | Fase | Comando | Resultado |
|---|---|---|---|
| 2026-12-11 | 1 | `gradle wrapper --gradle-version 9.6.1` | Correcto |
| 2026-12-11 | 1 | `.\gradlew.bat :app:shared:test` | 42 pruebas, 0 fallos |
| 2026-12-11 | 1 | `.\gradlew.bat :app:android:testDebugUnitTest` | 2 pruebas, 0 fallos |
| 2026-12-11 | 1 | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| 2026-12-11 | 1 | `.\gradlew.bat :app:android:assembleDebug` | APK generado |
| 2026-12-11 | 1 | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 2 pruebas en AVD API 37, 0 fallos |
| 2026-12-12 | 2 | `.\gradlew.bat :app:android:checkDebugAarMetadata` | Correcto tras fijar Navigation 2.9.8 |
| 2026-12-12 | 2 | `.\gradlew.bat :app:shared:test` | 59 pruebas, 0 fallos |
| 2026-12-12 | 2 | `.\gradlew.bat :app:android:testDebugUnitTest` | 13 pruebas, 0 fallos |
| 2026-12-12 | 2 | `.\gradlew.bat :app:android:assembleDebugAndroidTest` | APK de test compilado |
| 2026-12-12 | 2 | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 20 pruebas en AVD API 37, 0 fallos |
| 2026-12-12 | 2 | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| 2026-12-12 | 2 | `.\gradlew.bat :app:android:assembleDebug` | APK generado |
| 2026-12-13 | 2b | `.\gradlew.bat :app:shared:test` | 84 pruebas, 0 fallos |
| 2026-12-13 | 2b | `.\gradlew.bat :app:android:testDebugUnitTest` | 16 pruebas, 0 fallos |
| 2026-12-13 | 2b | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | 21 pruebas en AVD API 37, 0 fallos |
| 2026-12-13 | 2b | `.\gradlew.bat :app:android:lintDebug` | 0 errores, 2 avisos intencionados |
| 2026-12-13 | 2b | `.\gradlew.bat :app:android:assembleDebug` | APK generado |
| 2026-12-15 | 3 | `.\gradlew.bat :app:android:compileDebugKotlin --console=plain --no-daemon` | **BUILD SUCCESSFUL** |
| 2026-12-15 | 3 | `.\gradlew.bat :app:shared:test --console=plain --no-daemon` | 104 pruebas, 0 fallos |
| 2026-12-15 | 3 | `.\gradlew.bat :app:android:testDebugUnitTest --tests "com.yukiteka.android.data.sync.*" --tests "com.yukiteka.android.ui.library.*" --console=plain --no-daemon` | 23 pruebas, 0 fallos |
| 2026-12-15 | 3 | `.\gradlew.bat :app:android:testDebugUnitTest --console=plain --no-daemon` | 45 pruebas, 0 fallos (tras la corrección del dispatcher de sync) |
| 2026-12-15 | 3 | `.\gradlew.bat :app:android:assembleDebug --console=plain --no-daemon` | APK generado |
| 2026-12-15 | 3 | `.\gradlew.bat :app:android:lintDebug --console=plain --no-daemon` | 0 errores, 2 avisos (`OldTargetApi`, `GradleDependency`) |
| 2026-12-15 | 3 | `.\gradlew.bat :app:android:connectedDebugAndroidTest` | No ejecutado en este slice |

## 12. Decisiones relacionadas

- ADR-0001: estructura del repositorio y módulos.
- ADR-0002: baseline Android y toolchain.
- ADR-0008: persistencia local con Room.
- ADR-0009: colecciones, volúmenes y formatos físico/digital.
- ADR-0010: motor de sincronización conservador.
- ADR-0011: WorkManager, token cifrado y reintentos de Drive.
- `docs/TESTING.md`: estrategia y resultados de pruebas.
- `docs/SECURITY_PRIVACY.md`: secretos y firma.
