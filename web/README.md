# Cliente web de YukiTeka

> **Estado:** marcador de documentación de la Fase 1. `web/` no contiene código y no es un proyecto React/Vite. El cliente web se implementará en la Fase 6.

## 1. Propósito

El cliente web ofrecerá funcionalidades equivalentes a la aplicación Android y compartirá la misma biblioteca mediante la carpeta privada `appDataFolder` de Google Drive.

No habrá servidor de datos propio. La web leerá y escribirá el mismo documento JSON que la aplicación Android.

## 2. Contrato compartido

La fuente de verdad del intercambio de datos es común a ambos clientes:

- [`../schemas/library.schema.json`](../schemas/library.schema.json): JSON Schema 2020-12.
- [`../schemas/examples/library.example.json`](../schemas/examples/library.example.json): ejemplo válido.
- [`../docs/JSON_FORMAT.md`](../docs/JSON_FORMAT.md): reglas de serialización, checksum y versionado.
- [`../docs/DATA_MODEL.md`](../docs/DATA_MODEL.md): modelo de datos y validaciones.

La web no comparte código Kotlin. Debe respetar el contrato y las mismas reglas de validación, checksum y conflictos.

## 3. Alcance previsto para la Fase 6

- Proyecto React + TypeScript + Vite.
- Persistencia local con IndexedDB.
- Autenticación Google para web.
- Lectura y escritura del documento JSON en `appDataFolder`.
- Interfaz equivalente a la de Android.
- Importación y exportación.
- Pruebas unitarias, de integración y E2E.
- Interoperabilidad verificada con Android.

La distribución con Docker y Nginx corresponde a la Fase 7.

## 4. Reglas

- No se crea el proyecto React/Vite antes de la Fase 6.
- No se duplica lógica de negocio que pueda resolverse desde el contrato.
- Los textos visibles se internacionalizan; el idioma base es inglés y el español se añade como traducción.
- No se almacenan tokens ni credenciales en el repositorio.
- No se añaden dependencias sin revisar su licencia.

## 5. Referencias

- [`../docs/ROADMAP.md`](../docs/ROADMAP.md)
- [`../docs/ARCHITECTURE.md`](../docs/ARCHITECTURE.md)
- [`../docs/SYNC.md`](../docs/SYNC.md)
- [`../docs/SECURITY_PRIVACY.md`](../docs/SECURITY_PRIVACY.md)
- [`../docs/I18N.md`](../docs/I18N.md)
