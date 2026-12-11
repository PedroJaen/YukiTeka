# Seguridad y privacidad

> **Estado:** documentación de Fase 0. No hay autenticación ni sincronización implementadas. Este documento fija los requisitos que se aplicarán en las fases 3, 5, 6 y 7.

## 1. Principios

- La biblioteca es un dato personal del usuario.
- Se solicitan solo los permisos estrictamente necesarios.
- No se almacenan secretos en el repositorio.
- No se registran tokens ni contenido de la biblioteca en logs.
- La sincronización usa la carpeta privada `appDataFolder`.
- La publicidad se aísla y respeta el consentimiento.
- El proyecto es propietario; las dependencias conservan sus licencias.

## 2. Alcance de los datos

YukiTeka puede almacenar:

- Títulos, autores, editoriales, fechas, ISBN/ISSN, descripciones.
- Estado de lectura, valoración personal, notas, etiquetas y campos personalizados.
- Portadas.
- Metadatos técnicos de sincronización.

No se recopilan de forma deliberada:

- Nombre, dirección o teléfono del usuario.
- Contactos, ubicación o calendario.
- Datos de salud o financieros.
- Historial de navegación.
- Identificadores publicitarios más allá de lo que requiera AdMob en la Fase 5.

La cuenta de Google se usa para autenticación y acceso a Drive. YukiTeka no mantiene un servidor propio que reciba la biblioteca.

## 3. Secretos

Nunca se versionan:

- Tokens de acceso o refresco.
- Secretos de cliente OAuth.
- Claves de firma, `.jks`, `.keystore` o `keystore.properties`.
- Archivos `.env` con valores sensibles.
- Identificadores reales de publicidad de producción.
- Contraseñas o frases de recuperación.

Se usa:

- `local.properties` para rutas locales, excluido por `.gitignore`.
- Variables de entorno o almacenamiento seguro del sistema para secretos de build.
- Configuración externa para IDs de producción.
- Revisión de `.gitignore` antes de cada commit con archivos nuevos.

Los secretos de cliente OAuth de Android no se consideran secretos de la misma forma que los de un servidor, pero tampoco se publican innecesariamente. Los clientes OAuth web que no puedan proteger un secreto no deben usar un secreto de cliente.

## 4. Autenticación

### 4.1. Android

- Google Identity / Credential Manager.
- Cuenta Google del usuario.
- Sin contraseña propia.
- Tokens gestionados por las bibliotecas oficiales.
- Renovación automática cuando sea posible.
- Cierre de sesión que revoca el acceso local y elimina tokens.

### 4.2. Web

- Google Identity Services.
- Orígenes autorizados exactos.
- HTTPS obligatorio fuera de `localhost`.
- Sin servidor propio que reciba tokens.
- Almacenamiento de tokens en memoria cuando sea posible; si se persiste, usar el mecanismo del navegador y valorar riesgos.

### 4.3. Proyecto de Google Cloud

- Un proyecto para Android y web.
- Clientes OAuth separados por plataforma.
- Android vinculado a `com.yukiteka.app` y a las huellas SHA-1 de desarrollo y release.
- Web vinculado a los orígenes exactos permitidos.
- Pantalla de consentimiento configurada.
- Verificación de Google cuando se soliciten scopes sensibles.

## 5. Permisos de Google

Scope previsto:

```text
https://www.googleapis.com/auth/drive.appdata
```

Motivos:

- Acceso limitado a la carpeta privada de la aplicación.
- No permite leer el resto de Drive.
- Es el permiso mínimo para el diseño actual.

No se solicitan:

- Acceso completo a Drive.
- Gmail.
- Contactos.
- Calendario.
- Perfil más allá de lo necesario para mostrar la cuenta.

Si la prueba de concepto de `appDataFolder` obliga a cambiar de scope, se consultará al usuario antes de aplicarlo.

## 6. Tokens

- No se incluyen en logs, informes de error ni telemetría.
- No se comparten entre dispositivos.
- Se almacenan con las bibliotecas oficiales o el almacenamiento seguro de la plataforma.
- Se revocan al cerrar sesión.
- Se renuevan sin intervención cuando sea posible.
- Un token caducado no debe provocar pérdida de cambios locales.

## 7. `appDataFolder`

- Es privado de la aplicación y de la cuenta.
- No se comparte entre cuentas distintas.
- No se indexa ni se muestra en la interfaz normal de Drive.
- El usuario puede revocar el acceso desde su cuenta de Google.
- La eliminación de datos de la aplicación en Drive debe ser posible desde YukiTeka y desde la configuración de la cuenta.
- Antes de la Fase 3 se validará el acceso desde Android y web con la misma cuenta.

## 8. Transporte y almacenamiento

- Todo el tráfico usa HTTPS.
- No se aceptan certificados inválidos.
- Los datos locales se guardan en el almacenamiento privado de la aplicación.
- La web usa IndexedDB del origen correspondiente.
- No se escribe la biblioteca en almacenamiento externo compartido sin acción del usuario.
- Las exportaciones se generan solo a petición.
- Las copias de seguridad en Drive viven en `appDataFolder`.

## 9. Registros y diagnóstico

- No se registran títulos, autores, notas ni contenido de la biblioteca.
- No se registran tokens ni cabeceras de autorización.
- Los errores se registran con códigos y contexto técnico no sensible.
- Los informes de fallos, si se añaden, deben ser opcionales y respetar la privacidad.
- En desarrollo se pueden usar datos de prueba, nunca datos reales del usuario.

## 10. Publicidad y consentimiento (Fase 5)

- Google AdMob con banners adaptativos.
- UMP para el consentimiento en el Espacio Económico Europeo, Reino Unido y Suiza.
- Sin anuncios personalizados si el usuario no consiente.
- Sin intersticiales, vídeos obligatorios ni anuncios que interrumpan.
- IDs de prueba en desarrollo.
- IDs reales solo en producción y fuera del repositorio.
- La publicidad no accede a la biblioteca.
- La política de privacidad explicará la publicidad y el consentimiento.

## 11. Privacidad y Google Play

Antes de publicar se preparará:

- Política de privacidad con el correo de contacto `nagasiaes@gmail.com`.
- Formulario de seguridad de datos de Google Play.
- Declaración de cifrado en tránsito.
- Declaración de eliminación de datos.
- Explicación del uso de Google Drive y de la cuenta.
- Explicación de la publicidad y del consentimiento.
- Enlaces a la política desde la ficha y desde la aplicación.

La política debe describir el comportamiento real de la aplicación, no intenciones futuras.

## 12. Contacto

Correo oficial del proyecto:

```text
nagasiaes@gmail.com
```

- Es un dato de contacto público.
- No es una contraseña ni un secreto.
- Se usa en documentación, ficha de Google Play y política de privacidad.
- No se introduce en código o configuraciones que no lo necesiten.

## 13. Dependencias y licencias

- YukiTeka es propietario y no incluye `LICENSE`.
- Las dependencias de terceros conservan sus licencias.
- Antes de publicar se revisará la compatibilidad de licencias.
- No se añaden dependencias con licencias incompatibles con la distribución prevista.
- Se documentarán las licencias y avisos necesarios.

## 14. Respuesta ante incidentes

Si se detecta una exposición de datos o de credenciales:

1. Revocar tokens o claves afectados.
2. Retirar el secreto del repositorio y del historial cuando corresponda.
3. Evaluar el alcance.
4. Corregir la causa.
5. Documentar el incidente en `docs/SEGUIMIENTO.md` sin incluir secretos.
6. Informar al usuario.

## 15. Comprobaciones antes de publicar

- No hay secretos en el historial de Git.
- `.gitignore` cubre claves, entornos y artefactos.
- Los permisos OAuth son mínimos.
- HTTPS está configurado en la web.
- La política de privacidad refleja el comportamiento real.
- El formulario de seguridad de datos es coherente.
- Los IDs de producción no están en el repositorio.
- Las dependencias tienen licencias revisadas.
- Los logs no contienen datos personales.

## 16. Decisiones relacionadas

- `docs/SYNC.md`: uso de Drive.
- `docs/I18N.md`: idioma de la política.
- ADR-0007: propiedad y web.
