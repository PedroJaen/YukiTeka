# YukiTeka – Prompt Maestro del Proyecto

> **Nota de archivo:** Este documento es la copia de respaldo del prompt maestro original. Se conserva como referencia histórica. Las decisiones vigentes y el estado real del proyecto están en `docs/DECISIONS.md`, `docs/ROADMAP.md` y `docs/SEGUIMIENTO.md`. Si hay discrepancia, prevalece la documentación vigente.

## 1. IDENTIDAD Y OBJETIVO DEL PROYECTO

Quiero desarrollar una aplicación llamada **YukiTeka**, destinada a gestionar una biblioteca personal de libros, cómics, mangas, revistas y otras publicaciones.

El proyecto tendrá dos aplicaciones:

1. Aplicación Android nativa.
2. Aplicación web con funcionalidades equivalentes a Android.

Ambas aplicaciones compartirán los mismos datos mediante Google Drive, utilizando la carpeta privada `appDataFolder` de la cuenta Google autenticada.

El desarrollo se realizará por fases, empezando por Android y desarrollando posteriormente la aplicación web.

El objetivo es conseguir una aplicación completa, estable, gratuita para el usuario y que pueda monetizarse mediante publicidad no intrusiva.

Quiero que el desarrollo sea mantenible, documentado, testeable y preparado para incorporar nuevas funcionalidades.

---

# 2. REGLAS GENERALES DE TRABAJO

Estas reglas son obligatorias durante todo el proyecto.

### 2.1. Trabajo por fases

- El proyecto se desarrollará siguiendo el documento `docs/ROADMAP.md`.
- No se comenzará una fase nueva hasta haber terminado los requisitos de la anterior.
- Cada fase tendrá tareas identificadas, dependencias y criterios de aceptación.
- Las funcionalidades deberán probarse antes de considerarse terminadas.
- Si una tarea depende de una decisión técnica importante, deberás explicarla antes de implementarla.
- No debes desarrollar funcionalidades futuras simplemente porque técnicamente sea posible hacerlo.
- Evita introducir complejidad innecesaria.

### 2.2. Documentación

Mantén actualizados los siguientes archivos:

- `AGENTS.md`: instrucciones permanentes para los agentes.
- `README.md`: presentación y guía general del proyecto.
- `docs/ARCHITECTURE.md`: arquitectura y decisiones técnicas.
- `docs/ROADMAP.md`: fases y planificación.
- `docs/SEGUIMIENTO.md`: estado real del desarrollo.
- `docs/DECISIONS.md`: decisiones arquitectónicas importantes.

Puedes crear documentación adicional cuando resulte conveniente.

La documentación debe reflejar siempre el estado real del código. No marques como implementada una funcionalidad que solamente esté planificada.

### 2.3. Agentes Plan y Build

Utilizo OpenCode con agentes Plan y Build.

**Agente Plan:**
- Analiza el proyecto.
- Estudia la documentación.
- Identifica problemas y dependencias.
- Propone planes de implementación.
- No modifica archivos.
- No ejecuta operaciones que alteren el proyecto.

**Agente Build:**
- Implementa las tareas aprobadas.
- Modifica los archivos necesarios.
- Ejecuta las pruebas.
- Corrige los errores.
- Actualiza la documentación.
- Prepara commits cuando corresponda.

Si una tarea requiere modificar la arquitectura o las decisiones principales, detente y presenta una propuesta antes de realizar cambios.

### 2.4. Calidad

- Prioriza código limpio y mantenible.
- Evita duplicar lógica.
- Separa interfaz, lógica de negocio y persistencia.
- Utiliza patrones apropiados sin sobredimensionar el proyecto.
- Implementa pruebas unitarias, de integración y de interfaz cuando corresponda.
- No ocultes errores mediante excepciones genéricas o resultados ficticios.
- No utilices datos simulados en producción.
- No consideres una prueba satisfactoria si no se ha ejecutado realmente.

---

# 3. ESTRUCTURA DEL PROYECTO

El proyecto tendrá una estructura organizada:

```text
YukiTeka/
│
├── app/
│   ├── android/
│   └── shared/
│
├── web/
│
├── docs/
│
├── AGENTS.md
├── README.md
├── .gitignore
└── ...
```

La estructura concreta podrá evolucionar si existe una justificación técnica.

La carpeta `app` contendrá la aplicación Android y los elementos compartidos que tengan sentido.

La carpeta `web` contendrá la aplicación web.

No es obligatorio compartir código fuente entre Kotlin y TypeScript. Lo obligatorio es compartir el modelo conceptual de datos, las reglas de negocio y los formatos de intercambio.

---

# 4. TECNOLOGÍAS

## 4.1. Android

Utilizar:

- Kotlin.
- Jetpack Compose.
- Material Design 3.
- Room para persistencia local.
- Coroutines y Flow.
- Arquitectura por capas.
- Repositorios para abstraer el acceso a los datos.
- Gradle con Kotlin DSL.

La versión de Android, SDK y dependencias deberán seleccionarse utilizando versiones estables y compatibles en el momento de implementación.

## 4.2. Web

Utilizar:

- React.
- TypeScript.
- Vite.
- Una biblioteca de componentes adecuada.
- Arquitectura modular.
- Herramientas de pruebas apropiadas.

No utilizar Angular.

## 4.3. Infraestructura

- Docker.
- Docker Compose cuando resulte útil.
- Servidor web ligero, preferiblemente Nginx.
- Git y GitHub.

No introducir servidores propios que requieran contratación de infraestructura.

---

# 5. MODELO DE DATOS Y FUNCIONALIDADES

La aplicación permitirá gestionar:

- Libros.
- Cómics.
- Mangas.
- Revistas.
- Otros tipos de publicaciones que puedan incorporarse posteriormente.

Cada publicación tendrá un modelo común con los campos que correspondan.

Como mínimo, estudiar la necesidad de los siguientes campos:

- Identificador único.
- Tipo de publicación.
- Título.
- Título original.
- Autor o autores.
- Editorial.
- ISBN.
- ISSN.
- Idioma.
- Fecha de publicación.
- Número de páginas.
- Número de volumen.
- Colección o serie.
- Descripción.
- Portada.
- Estado de lectura.
- Fecha de adquisición.
- Fecha de lectura.
- Valoración personal.
- Observaciones.
- Fecha de creación.
- Fecha de modificación.

Los campos deberán ser flexibles para permitir que determinados tipos de publicaciones tengan atributos específicos.

No todos los campos serán obligatorios.

Se deberán admitir caracteres Unicode y diferentes sistemas de escritura, incluidos:

- Español.
- Inglés.
- Japonés.
- Chino.
- Ruso.
- Otros idiomas.

No asumir que todos los títulos, nombres o autores utilizan caracteres latinos.

## 5.1. Operaciones

Implementar:

- Crear publicaciones.
- Consultar publicaciones.
- Modificar publicaciones.
- Eliminar publicaciones.
- Buscar publicaciones.
- Filtrar publicaciones.
- Ordenar resultados.
- Marcar como leído o pendiente.
- Consultar estadísticas.

## 5.2. Búsquedas

Permitir buscar por:

- Título.
- Autor.
- Editorial.
- ISBN.
- ISSN.
- Tipo de publicación.
- Estado de lectura.

Preparar búsquedas combinadas y filtros.

## 5.3. Portadas

Las portadas se obtendrán preferentemente desde Internet.

Se almacenará la URL de la imagen cuando sea posible.

Si una imagen no está disponible externamente, se estudiará la posibilidad de almacenarla localmente y sincronizarla mediante Google Drive.

La arquitectura deberá contemplar que las URLs externas puedan dejar de funcionar.

---

# 6. IDIOMAS DE LA INTERFAZ

La aplicación será multilingüe.

Idiomas iniciales:

1. Inglés, idioma predeterminado.
2. Español de España.

Preparar una arquitectura de internacionalización que permita incorporar otros idiomas posteriormente.

No confundir el idioma de la interfaz con el idioma de las publicaciones almacenadas.

---

# 7. ARQUITECTURA DE ALMACENAMIENTO Y SINCRONIZACIÓN

Esta es una de las partes más importantes del proyecto.

## 7.1. Arquitectura general

Cada cliente tendrá su propia persistencia local.

Android utilizará Room.

La web utilizará una solución de persistencia local apropiada, como IndexedDB.

Google Drive será el almacenamiento remoto compartido.

La arquitectura será:

Android (Room) ↔ Google Drive (appDataFolder) ↔ Web (IndexedDB).

Los clientes no dependerán de una conexión permanente a Internet para consultar o modificar su biblioteca.

## 7.2. Google Drive

Utilizar Google Authentication y Google Drive API.

Los datos se almacenarán en la carpeta privada `appDataFolder` de la cuenta Google autenticada.

No utilizar la carpeta pública de Drive ni solicitar permisos innecesarios sobre los archivos personales del usuario.

Estudiar los permisos OAuth mínimos necesarios para cada plataforma.

La solución deberá permitir que Android y web accedan a la misma biblioteca utilizando la misma cuenta Google.

## 7.3. Formato de intercambio

Utilizar un formato JSON estructurado y versionado como formato común de intercambio de datos.

Deberá incluir:

- Versión del esquema.
- Identificador de la biblioteca.
- Publicaciones.
- Metadatos de sincronización.
- Información necesaria para detectar cambios.
- Información de eliminación lógica cuando sea necesaria.

El formato deberá estar preparado para evolucionar sin perder compatibilidad con bibliotecas anteriores.

No utilizar directamente un archivo SQLite compartido en Drive.

## 7.4. Sincronización

Implementar una arquitectura que permita:

- Guardar cambios localmente inmediatamente.
- Sincronizar cambios con Drive.
- Detectar modificaciones remotas.
- Actualizar los dispositivos conectados.
- Recuperarse de errores de conexión.
- Reintentar sincronizaciones fallidas.
- Detectar conflictos.
- Evitar duplicados.
- Gestionar eliminaciones.

Los cambios deberán tener identificadores únicos y marcas de modificación.

Estudiar cuidadosamente el comportamiento concurrente cuando dos dispositivos modifican la biblioteca simultáneamente.

No asumir que una fecha de modificación por sí sola permite resolver correctamente todos los conflictos.

Definir una estrategia explícita de resolución de conflictos, incluyendo la posibilidad de conservar versiones anteriores cuando sea necesario.

La sincronización no deberá provocar pérdidas silenciosas de información.

## 7.5. Arquitectura de repositorios

Crear interfaces que permitan separar:

- Repositorio local.
- Repositorio remoto.
- Motor de sincronización.
- Autenticación.
- Lógica de negocio.

Durante las primeras fases se implementará la persistencia local y se prepararán las interfaces necesarias.

No conectar Google Drive hasta la fase correspondiente del ROADMAP.

---

# 8. BÚSQUEDA DE INFORMACIÓN MEDIANTE APIS EXTERNAS

Esta funcionalidad se desarrollará una vez que la aplicación principal funcione correctamente.

El objetivo es evitar que el usuario tenga que introducir manualmente todos los datos de sus publicaciones.

Se estudiarán APIs REST externas que permitan obtener información bibliográfica.

Posibles fuentes que deberán investigarse cuando llegue el momento:

- Google Books API.
- Open Library API.
- Otras APIs bibliográficas que resulten adecuadas.
- Servicios específicos para mangas y cómics.

No asumir que todas las APIs ofrecen los mismos datos ni que todas permiten consultar cualquier tipo de publicación.

La búsqueda deberá contemplar:

- ISBN.
- ISSN cuando esté disponible.
- Título.
- Autor.
- Título original.

Flujo deseado:

1. El usuario introduce un ISBN o título.
2. La aplicación consulta las fuentes disponibles.
3. Presenta los resultados encontrados.
4. El usuario selecciona el resultado correcto.
5. Se muestra una ficha previa con los datos recuperados.
6. El usuario puede corregir los datos.
7. Se incorpora la publicación a su biblioteca.

La integración deberá ser modular, permitiendo añadir o sustituir proveedores.

No depender de un único proveedor.

Respetar los límites de uso, condiciones, atribuciones y licencias de cada API.

No implementar esta funcionalidad hasta que la gestión manual de la biblioteca esté terminada y probada.

---

# 9. ESTADÍSTICAS

La aplicación tendrá una sección de estadísticas.

Como mínimo, estudiar:

- Número total de publicaciones.
- Número de libros.
- Número de cómics.
- Número de mangas.
- Número de revistas.
- Publicaciones leídas.
- Publicaciones pendientes.
- Porcentaje de lectura.
- Evolución de lecturas.
- Distribución por autores.
- Distribución por editoriales.
- Distribución por idiomas.

Las estadísticas deberán poder ampliarse posteriormente.

---

# 10. PUBLICIDAD Y MONETIZACIÓN

La aplicación será gratuita para descargar y utilizar.

Se utilizará Google AdMob para monetizar mediante publicidad discreta.

## 10.1. Formato

Utilizar exclusivamente Anchored Adaptive Banners inicialmente.

Características:

- Banner anclado en la parte inferior.
- Adaptación al tamaño y ancho de pantalla.
- Espacio reservado para el anuncio.
- No superponer botones ni contenido.
- No provocar desplazamientos inesperados.
- No interrumpir la lectura ni la navegación.

No utilizar:

- Intersticiales.
- Vídeos publicitarios obligatorios.
- Anuncios que interrumpan la navegación.
- Formatos que provoquen clics accidentales.

La publicidad nunca deberá bloquear el funcionamiento de la aplicación.

## 10.2. Arquitectura

- SDK oficial Google Mobile Ads para Android.
- Componentes independientes y reutilizables.
- Configuración para activar y desactivar publicidad.
- Identificadores de prueba durante el desarrollo.
- Identificadores reales configurados externamente.
- Gestión de carga, error y ausencia de anuncios.

La lógica publicitaria no debe mezclarse con la lógica de negocio.

## 10.3. Configuraciones

Preparar configuraciones independientes para:

- Debug.
- Release de pruebas.
- Release de producción.

La generación de APK y AAB deberá permitir seleccionar las configuraciones apropiadas.

No asumir que generar un AAB significa que debe utilizar identificadores reales.

No utilizar anuncios reales durante las pruebas de desarrollo.

## 10.4. Consentimiento

Preparar la integración con Google User Messaging Platform (UMP).

Contemplar:

- Obtención del consentimiento cuando corresponda.
- Respeto a las decisiones del usuario.
- Actualización y retirada del consentimiento cuando corresponda.
- Adaptación de las solicitudes de anuncios al estado de consentimiento.
- Requisitos de privacidad aplicables en España y la Unión Europea.

## 10.5. Monetización futura

Dejar preparada la arquitectura para una posible compra única que permita eliminar la publicidad.

No implementar todavía:

- Compras integradas.
- Suscripciones.
- Pagos externos.

---

# 11. PUBLICACIÓN EN GOOGLE PLAY

Preparar el proyecto para su futura publicación.

Requisitos:

- Generar APK de depuración.
- Generar AAB de release.
- Preparar firma de versiones.
- Documentar la gestión de claves.
- No guardar certificados privados ni contraseñas en GitHub.
- Cumplir los requisitos técnicos vigentes de Google Play.
- Mantener actualizado el nivel de API objetivo.
- Documentar el proceso de publicación y actualización.

La aplicación deberá poder instalarse manualmente mediante APK antes de su publicación.

---

# 12. APLICACIÓN WEB

La aplicación web se desarrollará después de completar y estabilizar Android.

Deberá incorporar las mismas funcionalidades principales:

- Autenticación Google.
- Acceso a la misma biblioteca.
- CRUD.
- Búsquedas y filtros.
- Estado de lectura.
- Estadísticas.
- Portadas.
- Sincronización.

La web deberá acceder a Google Drive directamente desde el cliente, utilizando los permisos OAuth adecuados.

No introducir un servidor propio para almacenar datos.

## 12.1. Importación y exportación

La aplicación web tendrá dos funcionalidades adicionales:

**Exportación:**
- Descargar la biblioteca en formato JSON.
- Incluir los datos necesarios para poder recuperarla.
- Documentar el formato.

**Importación:**
- Seleccionar un archivo JSON.
- Validar su estructura.
- Comprobar su versión.
- Detectar posibles duplicados.
- Informar de los registros que se van a incorporar.
- Evitar sobrescribir información sin autorización.
- Permitir una importación segura.

---

# 13. DOCKER

La aplicación web se distribuirá mediante Docker.

El objetivo es que un usuario pueda descargar y ejecutar el contenedor sin tener que configurar manualmente un entorno de desarrollo.

Requisitos:

- Imagen Docker preparada.
- Servidor web integrado.
- Configuración sencilla.
- Puerto configurable.
- Documentación de ejecución.
- Docker Compose cuando facilite su utilización.
- No necesitar bases de datos externas.
- No necesitar servicios de pago.
- No necesitar infraestructura adicional.

El usuario deberá poder cambiar el puerto de acceso sin modificar el código de la aplicación.

La autenticación Google y la comunicación con Drive deberán funcionar correctamente desde la web desplegada en Docker.

Documentar también las consideraciones de OAuth, orígenes autorizados y HTTPS para los diferentes entornos de despliegue.

---

# 14. GITHUB Y CONTROL DE VERSIONES

El proyecto tendrá un repositorio propio llamado YukiTeka.

OpenCode podrá preparar Git y configurar la conexión con GitHub.

## 14.1. Ramas

Utilizar una rama principal:

`main`

Cada nueva funcionalidad tendrá una rama independiente.

Nomenclatura:

`app/Descripcion-De-La-Tarea`

`web/Descripcion-De-La-Tarea`

Ejemplos:

- `app/Configuracion-Inicial`
- `app/Persistencia-Room`
- `app/Autenticacion-Google`
- `app/Sincronizacion-Drive`
- `web/Configuracion-Inicial`
- `web/Importacion-Exportacion`

Las ramas deberán crearse a partir de la versión estable correspondiente.

## 14.2. Commits

Utilizar commits descriptivos y coherentes.

Los commits locales están permitidos sin autorización previa.

## 14.3. AUTORIZACIÓN OBLIGATORIA PARA GITHUB

Esta regla tiene prioridad absoluta sobre cualquier otra instrucción de automatización.

**OpenCode NO tiene autorización permanente para subir cambios a GitHub ni para realizar merges a main.**

Puede:

- Crear el repositorio local.
- Crear ramas.
- Modificar archivos.
- Ejecutar pruebas.
- Realizar commits locales.
- Preparar cambios.
- Consultar el estado de Git.
- Preparar operaciones de subida.

Pero deberá detenerse antes de cada operación que publique cambios en GitHub.

### Antes de cada git push:

1. Detenerse.
2. Indicar que necesita realizar una subida.
3. Mostrar la rama de destino.
4. Mostrar los commits que pretende subir.
5. Resumir los archivos modificados.
6. Informar de los posibles riesgos.
7. Comprobar que no hay secretos, contraseñas, tokens, claves privadas o información personal.
8. Esperar autorización explícita.

Solamente podrá ejecutar el `git push` cuando yo autorice expresamente esa operación concreta.

### Antes de cada merge a main:

1. Detenerse.
2. Indicar qué rama quiere fusionar.
3. Mostrar los commits y cambios incluidos.
4. Informar de las pruebas realizadas y sus resultados.
5. Indicar posibles conflictos.
6. Esperar mi autorización explícita.

No realizar ningún merge a `main` sin mi aprobación.

### Restricciones adicionales

- El silencio nunca significa autorización.
- Una autorización anterior no autoriza operaciones futuras.
- Cada `git push` necesita una nueva autorización.
- Cada merge a `main` necesita una nueva autorización.
- No realizar subidas automáticas al terminar tareas.
- No utilizar scripts, automatizaciones o herramientas alternativas para eludir estas restricciones.
- No configurar acciones automáticas que publiquen cambios sin mi consentimiento.
- Si no hay autorización, dejar los cambios preparados localmente.

La creación inicial del repositorio remoto también requerirá que me informes previamente y obtengas mi autorización.

**El usuario conserva siempre el control sobre lo que se publica en GitHub.**

---

# 15. SEGURIDAD Y PRIVACIDAD

- No guardar credenciales en el código fuente.
- No subir archivos `.env` con información sensible.
- No subir claves de firma.
- No incluir tokens OAuth.
- No almacenar secretos en documentación.
- Utilizar variables de entorno y mecanismos seguros de configuración.
- Solicitar únicamente permisos Google necesarios.
- Documentar el tratamiento de datos.
- Evitar transmitir información bibliográfica a terceros sin necesidad.

Preparar un `.gitignore` adecuado para Kotlin, Android Studio, Gradle, React, TypeScript, Docker y herramientas de desarrollo.

---

# 16. ROADMAP Y FASES DE DESARROLLO

El proyecto se desarrollará siguiendo estas fases.

## FASE 0 – Análisis y planificación

Objetivo: conocer el proyecto y definir su arquitectura antes de implementar.

Tareas:

1. Analizar la carpeta del proyecto.
2. Revisar la documentación existente.
3. Comprobar si ya existe código que deba conservarse.
4. Identificar incompatibilidades y problemas.
5. Definir arquitectura Android.
6. Definir arquitectura web futura.
7. Definir modelo de datos compartido.
8. Diseñar el formato JSON.
9. Definir estrategia de persistencia y sincronización.
10. Definir estructura de carpetas.
11. Definir estrategia de pruebas.
12. Crear o actualizar la documentación.
13. Crear el ROADMAP detallado.

Resultado esperado:

Documentación completa y un plan de implementación detallado.

No modificar código funcional ni implementar aplicaciones en esta fase.

## FASE 1 – Estructura inicial y modelo de datos

Objetivo: crear una base técnica compilable.

Tareas:

1. Crear el proyecto Android Kotlin.
2. Configurar Jetpack Compose.
3. Crear una aplicación Android mínima compilable.
4. Configurar Material Design 3.
5. Crear la estructura modular.
6. Definir los modelos de datos.
7. Definir el formato JSON compartido.
8. Crear los primeros tests del modelo.
9. Preparar las interfaces de repositorios.
10. Preparar la estructura del proyecto web sin desarrollar todavía sus funcionalidades.
11. Actualizar documentación.

Resultado esperado:

Proyecto Android compilable y arquitectura inicial definida.

## FASE 2 – Persistencia local y base de Android

Objetivo: disponer de una aplicación Android funcional sin depender todavía de Google Drive.

Tareas:

1. Implementar Room.
2. Implementar DAOs.
3. Implementar repositorios.
4. Crear migraciones.
5. Implementar CRUD.
6. Implementar datos de prueba para desarrollo.
7. Implementar búsquedas.
8. Implementar filtros y ordenación.
9. Implementar estados de lectura.
10. Crear una interfaz Android funcional.
11. Implementar pruebas unitarias y de integración.

Resultado esperado:

Una aplicación que permita gestionar una biblioteca completa localmente.

## FASE 3 – Autenticación Google y sincronización Drive

Objetivo: conectar la aplicación Android con Google Drive.

Tareas:

1. Implementar autenticación Google.
2. Configurar permisos OAuth.
3. Acceder a `appDataFolder`.
4. Implementar almacenamiento remoto JSON.
5. Implementar sincronización.
6. Gestionar modificaciones concurrentes.
7. Implementar recuperación de errores.
8. Implementar sincronización incremental cuando sea viable.
9. Probar funcionamiento sin conexión.
10. Probar sincronización entre dispositivos.
11. Comprobar que no se pierden datos.

Resultado esperado:

La biblioteca se conserva localmente y se sincroniza con Google Drive.

## FASE 4 – Funcionalidades completas Android

Objetivo: terminar la aplicación Android.

Tareas:

1. Completar interfaz y navegación.
2. Implementar internacionalización.
3. Implementar estadísticas.
4. Mejorar filtros y búsquedas.
5. Implementar gestión de portadas.
6. Mejorar experiencia de usuario.
7. Revisar accesibilidad.
8. Completar pruebas.
9. Realizar pruebas manuales.
10. Corregir errores.

Resultado esperado:

Aplicación Android funcional, estable y preparada para distribución.

## FASE 5 – Preparación de publicación y AdMob

Objetivo: preparar la distribución comercial gratuita.

Tareas:

1. Configurar APK debug.
2. Configurar AAB release.
3. Preparar firma.
4. Documentar Google Play.
5. Integrar AdMob.
6. Implementar banners adaptativos.
7. Integrar UMP.
8. Configurar identificadores de prueba.
9. Preparar configuración de producción.
10. Revisar privacidad.
11. Ejecutar pruebas.

No publicar la aplicación ni activar publicidad real sin autorización.

Resultado esperado:

Aplicación Android preparada para publicación.

## FASE 6 – Desarrollo de la aplicación web

Objetivo: reproducir las funcionalidades Android en web.

Tareas:

1. Crear React + TypeScript + Vite.
2. Implementar autenticación Google.
3. Implementar persistencia local.
4. Implementar acceso a Google Drive.
5. Implementar sincronización.
6. Implementar CRUD.
7. Implementar búsquedas y filtros.
8. Implementar estados de lectura.
9. Implementar estadísticas.
10. Implementar portadas.
11. Implementar internacionalización.
12. Implementar importación JSON.
13. Implementar exportación JSON.
14. Ejecutar pruebas.

Resultado esperado:

Aplicación web equivalente a Android.

## FASE 7 – Docker y distribución web

Objetivo: facilitar el despliegue.

Tareas:

1. Crear Dockerfile.
2. Crear configuración Nginx.
3. Preparar Docker Compose.
4. Permitir configurar el puerto.
5. Documentar instalación.
6. Documentar configuración OAuth.
7. Probar despliegue desde cero.
8. Comprobar autenticación y sincronización.
9. Ejecutar pruebas finales.

Resultado esperado:

Aplicación web ejecutable mediante Docker con configuración mínima.

## FASE 8 – APIs bibliográficas externas

Objetivo: automatizar la incorporación de publicaciones.

Tareas:

1. Investigar APIs bibliográficas.
2. Comparar cobertura y condiciones.
3. Seleccionar proveedores.
4. Diseñar arquitectura de proveedores.
5. Implementar búsqueda por ISBN.
6. Implementar búsqueda por título y autor.
7. Recuperar portadas.
8. Implementar selección y revisión de resultados.
9. Permitir edición antes de guardar.
10. Implementar pruebas y gestión de errores.

Resultado esperado:

El usuario podrá recuperar automáticamente información bibliográfica sin tener que introducirla manualmente.

## FASE 9 – Estabilización y mejoras

Objetivo: revisar el producto completo.

Tareas:

1. Auditoría de código.
2. Revisión de seguridad.
3. Revisión de sincronización.
4. Pruebas de rendimiento.
5. Pruebas de compatibilidad.
6. Revisión de documentación.
7. Corrección de errores.
8. Preparación de futuras funcionalidades.

---

# 17. CRITERIOS PARA FINALIZAR UNA FASE

Una fase no se considerará terminada hasta cumplir todos estos puntos:

1. Todas las tareas previstas están implementadas.
2. El código compila.
3. Las pruebas correspondientes se han ejecutado.
4. No existen errores críticos pendientes.
5. La documentación está actualizada.
6. El ROADMAP refleja el estado real.
7. SEGUIMIENTO.md recoge los cambios.
8. Se han identificado las limitaciones conocidas.
9. Se ha preparado un resumen de lo realizado.
10. El usuario ha podido revisar y probar manualmente la funcionalidad cuando corresponda.

No avances automáticamente a la siguiente fase sin presentar primero el resultado de la fase actual y solicitar mi conformidad.

---

# 18. PRIMERA INSTRUCCIÓN AL RECIBIR ESTE PROMPT

En este momento quiero comenzar por la FASE 0.

Actúa inicialmente como agente Plan.

Debes:

1. Analizar completamente el proyecto existente.
2. Leer `AGENTS.md`, `README.md` y toda la documentación disponible.
3. Comprobar la arquitectura y el estado actual.
4. Identificar contradicciones entre la documentación y estos requisitos.
5. Preparar un plan detallado de la FASE 0 y FASE 1.
6. Indicar los archivos que habrá que crear o modificar.
7. Identificar dependencias técnicas.
8. Identificar las pruebas necesarias.
9. Identificar riesgos arquitectónicos.
10. Actualizar tu propuesta teniendo en cuenta todas las fases futuras.

IMPORTANTE:

- No modificar archivos.
- No implementar código.
- No instalar dependencias.
- No crear todavía el repositorio remoto.
- No realizar operaciones de subida a GitHub.
- No realizar merges.
- No implementar AdMob.
- No conectar Google Drive todavía.

Presenta el resultado organizado por tareas, indicando prioridades, dependencias, archivos afectados y criterios de aceptación.

Quiero que el resultado sea suficientemente detallado para poder revisar el planteamiento antes de comenzar a implementar.

**Recuerda: este documento es la referencia principal de YukiTeka. Todas las decisiones y futuras conversaciones de desarrollo deben respetar sus requisitos y las restricciones de autorización de GitHub.**