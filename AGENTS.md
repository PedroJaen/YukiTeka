# AGENTS.md — Instrucciones permanentes para agentes

## 1. Identidad del proyecto

**YukiTeka** es una aplicación para gestionar una biblioteca personal de libros, cómics, mangas, revistas y otras publicaciones.

El proyecto tendrá dos clientes:

1. Aplicación Android nativa.
2. Aplicación web con funcionalidades equivalentes.

Ambos compartirán datos mediante Google Drive, utilizando la carpeta privada `appDataFolder` de la cuenta Google autenticada. La web se desarrollará después de estabilizar Android.

## 2. Fuente de verdad y estado real

- La documentación de `docs/` es la referencia operativa del proyecto. El prompt maestro del usuario sigue siendo la referencia funcional principal.
- La documentación debe reflejar siempre el estado real del código.
- No se debe marcar como implementada una funcionalidad que solo esté planificada.
- Si el código y la documentación discrepan, se debe corregir la documentación o el código antes de continuar.
- Las decisiones arquitectónicas importantes se registran en `docs/DECISIONS.md` y en `docs/adr/`.

## 3. Fases y puertas de aprobación

- El desarrollo sigue `docs/ROADMAP.md`.
- No se comienza una fase nueva hasta completar los requisitos de la anterior.
- No se avanza automáticamente: al terminar una fase se presenta un informe y se espera la aprobación del usuario.
- Cada fase debe tener tareas identificadas, dependencias y criterios de aceptación.
- Si una tarea necesita una decisión arquitectónica no cubierta, se debe consultar al usuario antes de implementarla.
- No se implementan funcionalidades futuras solo porque sean técnicamente posibles.

## 4. Roles Plan y Build

### Agente Plan

- Analiza el proyecto y la documentación.
- Identifica problemas, dependencias y riesgos.
- Propone planes de implementación.
- No modifica archivos ni ejecuta operaciones que alteren el proyecto.

### Agente Build

- Implementa las tareas aprobadas.
- Modifica únicamente los archivos necesarios.
- Ejecuta las pruebas y corrige errores.
- Actualiza la documentación.
- Prepara commits locales cuando corresponda.
- Se detiene antes de cualquier operación que requiera autorización del usuario.

## 5. Documentación obligatoria

Mantener actualizados, como mínimo:

- `AGENTS.md`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/ROADMAP.md`
- `docs/SEGUIMIENTO.md`
- `docs/DECISIONS.md`

Además, según la fase:

- `docs/DATA_MODEL.md`
- `docs/JSON_FORMAT.md`
- `docs/SYNC.md`
- `docs/SECURITY_PRIVACY.md`
- `docs/I18N.md`
- `docs/TESTING.md`
- `docs/BUILD.md`

Cada cambio relevante debe dejar constancia en `docs/SEGUIMIENTO.md` con fecha, fase, archivos, pruebas ejecutadas y pendientes.

Regla permanente de documentación:

- Cada vez que se realice un cambio (código, configuración, dependencias, pruebas o estructura), se debe actualizar en el mismo trabajo toda la documentación afectada.
- Como mínimo, revisar y actualizar `README.md` y `docs/SEGUIMIENTO.md` en cada cambio, aunque el cambio parezca menor.
- Si el cambio altera versiones, comandos, arquitectura, modelo de datos, formato, pruebas o estado de una fase, actualizar también el documento correspondiente (`docs/BUILD.md`, `docs/ARCHITECTURE.md`, `docs/DATA_MODEL.md`, `docs/JSON_FORMAT.md`, `docs/TESTING.md`, `docs/ROADMAP.md`, `docs/DECISIONS.md` o los ADR).
- La documentación debe describir el estado real y verificable, nunca una intención futura presentada como implementada.
- No se considera terminado un cambio hasta que su documentación esté actualizada.

## 6. Calidad del código

- Priorizar código limpio, legible y mantenible.
- Separar interfaz, lógica de negocio y persistencia.
- Evitar duplicación de lógica.
- Usar patrones adecuados sin sobredimensionar el proyecto.
- No ocultar errores con excepciones genéricas ni resultados ficticios.
- No usar datos simulados en producción.
- No considerar una prueba satisfactoria si no se ha ejecutado realmente.
- Mantener el modelo de dominio independiente de Android cuando sea posible.
- El módulo `:app:shared` no debe depender de Android.

## 7. Pruebas

- Implementar pruebas unitarias, de integración y de interfaz cuando corresponda.
- Ejecutar las pruebas antes de dar una tarea por terminada.
- Documentar los comandos y los resultados reales.
- Los datos de prueba deben estar limitados a `debug` o a fixtures de test.
- Las pruebas de sincronización deben cubrir conflictos, borrados, reintentos y funcionamiento sin conexión.
- Las pruebas no deben depender de cuentas reales ni de servicios externos de pago.

## 8. Git y GitHub

### 8.1. Ramas

- Rama principal: `main`.
- Cada nueva funcionalidad tendrá una rama independiente.
- Nomenclatura:
  - `app/Descripcion-De-La-Tarea`
  - `web/Descripcion-De-La-Tarea`
- Las ramas se crean a partir de la versión estable correspondiente.

### 8.2. Commits

- Los commits deben ser descriptivos y coherentes.
- Los commits locales están permitidos sin autorización previa.
- No se deben mezclar cambios no relacionados en un mismo commit.

### 8.3. Autorización obligatoria para publicar

Esta regla tiene prioridad sobre cualquier automatización:

- No existe autorización permanente para subir cambios a GitHub.
- No se puede crear un repositorio remoto sin autorización previa.
- Cada `git push` requiere autorización individual y explícita.
- Cada merge a `main` requiere autorización individual y explícita.
- El silencio nunca significa autorización.
- Una autorización anterior no autoriza operaciones futuras.
- No se deben usar scripts, automatizaciones ni herramientas alternativas para eludir estas restricciones.
- No se deben configurar acciones automáticas que publiquen cambios.

Antes de un `git push` o un merge a `main`, hay que:

1. Detenerse.
2. Indicar la operación que se pretende realizar.
3. Mostrar la rama de destino, los commits y los archivos afectados.
4. Resumir las pruebas realizadas y sus resultados.
5. Informar de posibles conflictos y riesgos.
6. Comprobar que no hay secretos, contraseñas, tokens, claves privadas ni información personal innecesaria.
7. Esperar autorización explícita.

Si no hay autorización, los cambios se dejan preparados localmente.

## 9. Seguridad y secretos

- No guardar credenciales, tokens ni claves en el código fuente.
- No subir archivos `.env` con información sensible.
- No subir claves de firma ni `keystore.properties`.
- No incluir secretos en documentación, ejemplos ni fixtures.
- Usar variables de entorno o mecanismos seguros cuando corresponda.
- Solicitar únicamente los permisos Google necesarios.
- No registrar tokens ni contenido de la biblioteca en logs.
- Revisar `.gitignore` antes de cada commit que añada archivos nuevos.

## 10. Idiomas

- La documentación se escribe en español.
- Los identificadores, nombres de clases, funciones y comentarios de código se escriben en inglés.
- Los textos visibles de la interfaz se gestionan con recursos de internacionalización.
- El idioma de la interfaz es independiente del idioma de las publicaciones almacenadas.
- Idioma base de la interfaz: inglés.
- Español inicial: `values-es`.

## 11. Propiedad intelectual

- YukiTeka es un proyecto propietario.
- No se crea ningún archivo `LICENSE` ni se concede licencia de reutilización o distribución.
- No se debe añadir una licencia de código abierto sin autorización expresa del usuario.
- Las dependencias de terceros conservan sus propias licencias; se revisarán y documentarán antes de publicar.

## 12. Contacto

- Correo oficial de contacto: `nagasiaes@gmail.com`.
- Es un dato de contacto público, no un secreto.
- Se usará en la documentación, en la futura ficha de Google Play y en la política de privacidad cuando corresponda.
- No se debe introducir en código fuente o configuraciones técnicas que no lo necesiten.

## 13. Prohibiciones temporales por fase

- No conectar Google Drive antes de la Fase 3.
- No implementar AdMob, UMP ni firmas de producción antes de la Fase 5.
- No crear el proyecto React/Vite antes de la Fase 6.
- No implementar APIs bibliográficas externas antes de la Fase 8.
- No publicar en Google Play ni activar publicidad real sin autorización expresa.
- No crear el repositorio remoto de GitHub sin autorización previa.

## 14. Comandos de referencia

Los comandos definitivos se documentan en `docs/BUILD.md`. El proyecto Android vive en `mobile/`; en Windows se ejecutan sus wrappers desde esa carpeta:

```powershell
cd mobile
.\gradlew.bat :app:shared:test
.\gradlew.bat :app:android:testDebugUnitTest
.\gradlew.bat :app:android:lintDebug
.\gradlew.bat :app:android:assembleDebug
.\gradlew.bat :app:android:connectedDebugAndroidTest
```

No se debe afirmar que un comando se ha ejecutado si no es cierto.

## 15. Definición de terminado

Una tarea no está terminada hasta que:

1. El código compila o la documentación está completa, según corresponda.
2. Las pruebas aplicables se han ejecutado.
3. No hay errores críticos pendientes.
4. La documentación refleja el estado real.
5. `docs/SEGUIMIENTO.md` recoge el cambio.
6. Se han identificado las limitaciones conocidas.
7. Se ha preparado un resumen para revisión.
