# YukiTeka

**YukiTeka** es una aplicación para gestionar una biblioteca personal de libros, cómics, mangas, revistas y otras publicaciones.

El proyecto se compone de dos clientes que compartirán la misma biblioteca mediante Google Drive:

- Aplicación Android nativa.
- Aplicación web con funcionalidades equivalentes.

La aplicación será gratuita para el usuario y podrá monetizarse mediante publicidad discreta, sin interrumpir la navegación ni la lectura.

> **Estado actual:** Fases 0, 1, 2 y 3 aprobadas (incluida la ampliación 2b de colecciones). Existe estructura Gradle, dominio compartido, contrato JSON v2 con pruebas, persistencia local Room y CRUD de publicaciones con búsqueda, filtros, ordenación, colecciones, alta masiva y ordenación de volúmenes. La Fase 3 (autenticación Google y sincronización con Drive) quedó integrada en `main`: motor de fusión + orquestador en `:app:shared`, store local de metadatos/snapshot y backups, gateway Drive `appDataFolder` con `If-Match`, reintentos/backoff y manejo de 401/403/409/412/429/5xx, flujo de autorización Google Identity, token cifrado para WorkManager, sincronización manual y periódica fuera del hilo principal, y UI con detalle de conflictos y errores copiables. La conexión y autorización con una cuenta Google real funcionan en dispositivo Android; el smoke test D-043 completo y la validación real en dos dispositivos siguen documentados como pendientes; la simulación con dos coordinadores y remoto falso está cubierta por pruebas automáticas.

---

## Desarrollo con IA

YukiTeka se está construyendo con **OpenCode** y un flujo de trabajo basado en agentes especializados:

- **Agente Plan:** analiza el proyecto, revisa la documentación, detecta riesgos y propone planes de implementación sin modificar archivos.
- **Agente Build:** implementa las tareas aprobadas, ejecuta pruebas, actualiza la documentación y prepara commits locales.

El proceso mantiene **puertas de aprobación humana**: las decisiones arquitectónicas, los merges a `main` y cada publicación en GitHub requieren autorización explícita. Las reglas completas están en [`AGENTS.md`](AGENTS.md).

Además de ser una aplicación real, YukiTeka sirve como **demostración práctica del uso de IA para crear soluciones**: arquitectura, documentación, implementación, pruebas, revisión y control de versiones. El objetivo es mostrar un proceso verificable y mantenible, no solo código generado.

---

## Objetivos

- Gestionar publicaciones de distintos tipos con un modelo común y flexible.
- Gestionar colecciones y revistas con volúmenes, faltantes y formatos físico/digital por volumen.
- Permitir crear, consultar, modificar, eliminar, buscar, filtrar y ordenar publicaciones.
- Registrar el estado de lectura y la valoración personal.
- Mantener la biblioteca disponible sin conexión en cada dispositivo.
- Sincronizar Android y web mediante la carpeta privada `appDataFolder` de Google Drive.
- Soportar Unicode y distintos sistemas de escritura: español, inglés, japonés, chino, ruso y otros.
- Internacionalizar la interfaz, inicialmente en inglés y español de España.
- Preparar una futura integración con APIs bibliográficas externas.
- Preparar la publicación en Google Play y una distribución web mediante Docker.

---

## Estado por fases

| Fase | Descripción | Estado |
|---|---|---|
| 0 | Análisis, arquitectura y documentación | Aprobada |
| 1 | Estructura Android, dominio y contrato JSON | Aprobada |
| 2 | Persistencia local Room y CRUD | Aprobada |
| 2b | Colecciones, volúmenes y formatos físico/digital | Aprobada |
| 3 | Autenticación Google y sincronización Drive | Aprobada el 2026-12-16 e integrada en `main`; pendientes documentados: smoke test D-043 y dos dispositivos |
| 4 | Funcionalidades completas Android | Planificada |
| 5 | Publicación y AdMob | Planificada |
| 6 | Aplicación web | Planificada |
| 7 | Docker y distribución web | Planificada |
| 8 | APIs bibliográficas externas | Planificada |
| 9 | Estabilización y mejoras | Planificada |

El detalle está en [`docs/ROADMAP.md`](docs/ROADMAP.md).

---

## Estructura

```text
YukiTeka/
├── mobile/               # Cliente Android (raíz Gradle)
│   ├── app/
│   │   ├── android/      # Aplicación Android (Compose y Room)
│   │   │   └── schemas/  # Esquemas Room exportados
│   │   └── shared/       # Dominio, consultas y contrato JSON en Kotlin/JVM
│   ├── gradle/           # Catálogo de versiones y wrapper
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── gradlew
│   └── gradlew.bat
├── web/                  # Marcador documental; React + TypeScript en Fase 6
├── docs/                 # Documentación del proyecto
├── schemas/              # JSON Schema del formato de biblioteca
├── AGENTS.md
├── README.md
└── ...
```

La web no se crea hasta la Fase 6. `web/` solo contiene documentación.

---

## Tecnologías

### Android

- Kotlin.
- Jetpack Compose.
- Material Design 3.
- Coroutines y Flow.
- Arquitectura por capas.
- Navigation Compose.
- Gradle con Kotlin DSL.
- Room 2.8.5 con KSP y esquema exportado (Fase 2), versión 2 con migración `1 → 2` en la ampliación de colecciones.
- Colecciones con volúmenes, formatos físico/digital y estado derivado (rama `app/Modelo-Colecciones`).
- Persistencia local-first; sincronización Drive `appDataFolder` en la rama de Fase 3, con WorkManager y reintentos acotados.

### Web

Previstas para la Fase 6:

- React.
- TypeScript.
- Vite.
- IndexedDB.
- Docker y Nginx para la distribución.

### Sincronización

En implementación en la Fase 3 (rama `app/Fase-3-Sincronizacion-Drive`):

- Google Identity con scope `drive.appdata`.
- Google Drive API sobre `appDataFolder` (listado con `fields=files(...)` y lectura de ETag desde cabeceras).
- Formato JSON versionado con checksum.
- Sincronización local-first con fusión conservadora y copias de conflicto.
- Control de concurrencia con ETag/`If-Match`.
- Reintentos con retroceso exponencial acotado para 408/429/5xx.
- WorkManager: sincronización periódica y tras autorización.
- Detalle de conflictos y errores en la interfaz; el detalle HTTP es seleccionable y copiable.
- Procedimiento guiado D-043 para smoke test real con dos instalaciones Android en `docs/SYNC.md`.

La conexión con una cuenta Google real está verificada en Android. La fase fue aprobada con estos límites documentados: todavía no se ha validado el ciclo completo de sincronización ni el uso entre dos dispositivos reales. La compatibilidad Android/web de `appDataFolder` sigue siendo un supuesto pendiente de prueba.

---

## Documentación

- [`AGENTS.md`](AGENTS.md) — reglas permanentes para agentes.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — arquitectura y decisiones técnicas.
- [`docs/DATA_MODEL.md`](docs/DATA_MODEL.md) — modelo de datos.
- [`docs/JSON_FORMAT.md`](docs/JSON_FORMAT.md) — formato de intercambio.
- [`docs/SYNC.md`](docs/SYNC.md) — estrategia de sincronización.
- [`docs/SECURITY_PRIVACY.md`](docs/SECURITY_PRIVACY.md) — seguridad y privacidad.
- [`docs/I18N.md`](docs/I18N.md) — internacionalización.
- [`docs/TESTING.md`](docs/TESTING.md) — estrategia de pruebas.
- [`docs/BUILD.md`](docs/BUILD.md) — compilación y requisitos.
- [`docs/ROADMAP.md`](docs/ROADMAP.md) — fases y planificación.
- [`docs/SEGUIMIENTO.md`](docs/SEGUIMIENTO.md) — estado real del desarrollo.
- [`docs/DECISIONS.md`](docs/DECISIONS.md) — decisiones arquitectónicas.
- [`schemas/library.schema.json`](schemas/library.schema.json) — contrato JSON.

---

## Requisitos de desarrollo

- JDK 17.
- Android Studio.
- Android SDK Platform 36.
- Android SDK Build Tools compatible, seleccionada por AGP.
- Gradle 9.6.1 mediante wrapper.
- Un emulador o dispositivo Android.

Los detalles y las versiones aprobadas están en [`docs/BUILD.md`](docs/BUILD.md).

---

## Contacto

Correo oficial del proyecto: **nagasiaes@gmail.com**

Este correo se utilizará también en la futura ficha de Google Play y en la política de privacidad.

---

## Propiedad

YukiTeka es un proyecto **propietario**. Todos los derechos reservados.

No se concede licencia de reutilización, modificación ni distribución del código fuente. No se incluye ningún archivo `LICENSE` porque no se autoriza su uso bajo una licencia abierta.

Las dependencias de terceros conservan sus propias licencias.
