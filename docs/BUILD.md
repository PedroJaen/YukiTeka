# Compilación y entorno

> **Estado:** documentación de Fase 0. No existe proyecto Gradle ni código compilable. Los comandos de este documento son los previstos para la Fase 1 y no se han ejecutado todavía.

## 1. Requisitos

| Requisito | Versión | Estado local |
|---|---|---|
| JDK | 17 | Instalado (17.0.8) |
| Android Studio | 2026.2.2 o compatible | Instalado |
| Android SDK Platform | 36 | **No instalado** (solo `android-37.0`) |
| Android SDK Build Tools | Compatible con AGP | `36.0.0` instalado |
| Android SDK Command-line Tools | Necesarias para `sdkmanager` | Directorio vacío |
| Gradle | 9.6.1 (wrapper) | Pendiente de crear en Fase 1 |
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
| Compose BOM | 2026.12.00 |
| Build Tools | Seleccionada por AGP; se documentará la utilizada |

### 2.1. API 37

- El usuario ha decidido usar API 36 por estabilidad.
- AGP 9.5.3 soporta oficialmente hasta API 37.
- La actualización a API 37 se hará cuando se confirme estable y se pruebe el build completo.
- La actualización implicará revisar dependencias y volver a ejecutar pruebas.

### 2.2. Build Tools

- No se fija `buildToolsVersion` en Gradle.
- AGP 9.5.3 elige una versión compatible.
- La versión finalmente usada se documentará tras el primer build de la Fase 1.
- Si AGP requiere una versión no instalada, se instalará con el SDK Manager.

## 3. SDK Platform 36

Actualmente solo está instalada `android-37.0`. Para compilar con `compileSdk 36` se necesita `platforms;android-36`.

Opciones:

1. Abrir Android Studio → SDK Manager → instalar **Android 16 (API 36)**.
2. Instalar las command-line tools y ejecutar:

```powershell
sdkmanager "platforms;android-36" "build-tools;36.0.0"
```

El directorio `cmdline-tools` está vacío, por lo que la opción 1 es la más directa. No se instala nada en la Fase 0.

## 4. Estructura Gradle prevista

```text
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
    src/main/kotlin/com/yukiteka/shared/...
    src/test/kotlin/com/yukiteka/shared/...
  android/
    build.gradle.kts
    src/main/AndroidManifest.xml
    src/main/kotlin/com/yukiteka/android/...
    src/main/res/...
    src/test/...
    src/androidTest/...
```

## 5. Kotlin y AGP 9

- AGP 9 integra Kotlin en el plugin de Android.
- `:app:android` no aplicará `org.jetbrains.kotlin.android`.
- Se aplicará `org.jetbrains.kotlin.plugin.compose` con la versión de Kotlin.
- `:app:shared` usará `org.jetbrains.kotlin.jvm`.
- La versión de Kotlin se declara una sola vez en `gradle/libs.versions.toml`.
- No se duplican plugins ni versiones.
- La combinación se valida con un build mínimo antes de continuar.

## 6. Dependencias previstas

| Dependencia | Versión | Fase |
|---|---|---|
| Compose BOM | 2026.12.00 | 1 |
| Activity Compose | 1.13.0 | 1 |
| Lifecycle | 2.11.1 | 1 |
| Navigation Compose | 2.10.2 | 2 |
| kotlinx.serialization | 1.13.0 | 1 |
| kotlinx.coroutines | 1.11.0 | 1 |
| Room | 2.8.5 | 2 |
| JUnit | 4.13.2 | 1 |
| AndroidX Test | Última estable compatible | 2 |
| JSON Schema Validator | 3.0.9 (solo test) | 1 |

Las versiones se revisarán antes de fijarlas y se documentarán en el catálogo de versiones.

## 7. Comandos

Cuando exista el wrapper:

```powershell
# Compilar y probar el dominio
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

Estos comandos no se han ejecutado en la Fase 0.

## 8. Variantes

| Variante | Uso | Publicidad | Firma |
|---|---|---|---|
| `debug` | Desarrollo y pruebas | IDs de prueba | Debug |
| `releaseStaging` | Pruebas de release | IDs de prueba | Pendiente de Fase 5 |
| `release` | Producción | IDs reales | Pendiente de Fase 5 |

- Las variantes se configurarán en la Fase 5.
- No se crean claves de firma ahora.
- Los secretos se gestionan fuera del repositorio.

## 9. Notas de Windows

- Usar `.\gradlew.bat` y `npm.cmd`.
- `npm.ps1` puede estar bloqueado por la política de ejecución.
- Evitar rutas con caracteres problemáticos.
- Los finales de línea se normalizan con `.gitattributes`.
- El wrapper de Gradle debe conservar LF en `gradlew`.

## 10. Problemas conocidos

| Problema | Estado | Solución |
|---|---|---|
| SDK Platform 36 no instalada | Bloquea el build de Fase 1 | Instalar con SDK Manager |
| `cmdline-tools` vacío | Impide `sdkmanager` directo | Instalar command-line tools o usar Android Studio |
| Sin proyecto Gradle | Esperado en Fase 0 | Crear en Fase 1 |
| Sin repositorio remoto | Decisión del usuario | No configurar sin autorización |

## 11. Registro de builds

| Fecha | Fase | Comando | Resultado |
|---|---|---|---|
| 2026-12-11 | 0 | — | No se ejecutó ningún build; no existe proyecto Gradle |

Las filas se añadirán con resultados reales en fases posteriores.

## 12. Decisiones relacionadas

- ADR-0002: baseline Android.
- `docs/TESTING.md`: pruebas.
- `docs/SECURITY_PRIVACY.md`: secretos y firma.
