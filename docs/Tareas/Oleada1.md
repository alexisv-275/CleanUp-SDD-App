# Fase 3 — Tareas: Oleada 1 (Fundacional)

## Contexto
Esta oleada cubre las piezas sin dependencias externas: modelos de dominio, esquema de persistencia y contratos (`interface`) que consumirán las implementaciones nativas de la Oleada 2. Ninguna tarea de esta oleada importa código `android.*` ni `platform.*`, ni depende de un `ViewModel` o de una pantalla.

**Nota de secuencia interna:** las tareas W1-01 y W1-02 (modelos puros) no dependen de nada y pueden ejecutarse en paralelo entre sí. Las tareas W1-03 a W1-06 (esquema y contratos) referencian esos modelos por nombre, por lo que se recomienda completarlas después de W1-01/W1-02, aunque todas siguen perteneciendo a la Oleada 1 porque ninguna requiere código de plataforma ni lógica de negocio implementada.

---

## TAREA W1-01 — Modelos de fotografía y agrupación mensual

**Rol:** Eres un desarrollador Kotlin Multiplatform especializado en modelado de dominio.

**Archivos a tocar:**
- `commonMain/kotlin/model/Photo.kt` (crear)
- `commonMain/kotlin/model/MonthGroup.kt` (crear)

**Tarea:** Crear dos `data class` inmutables:
- `Photo(id: String, uri: String, dateTaken: Long, sizeBytes: Long)`
- `MonthGroup(month: Int, year: Int, photos: List<Photo>, reviewedCount: Int)`

**Restricciones:**
- No incluir lógica de negocio, validaciones ni funciones más allá de las propias de una `data class`.
- No añadir anotaciones de persistencia (SQLDelight) ni de serialización.
- No importar nada de `android.*` ni `platform.*`.

**Criterios de verificación:**
- El módulo `commonMain` compila sin advertencias de dependencias de plataforma.
- `Photo` y `MonthGroup` exponen exactamente los campos indicados, con los tipos indicados.
- Ningún otro fichero del proyecto es modificado.

---

## TAREA W1-02 — Modelos de decisión de clasificación y resultado de borrado

**Rol:** Eres un desarrollador Kotlin Multiplatform especializado en modelado de dominio.

**Archivos a tocar:**
- `commonMain/kotlin/model/ClassificationDecision.kt` (crear)
- `commonMain/kotlin/model/DeleteResult.kt` (crear)

**Tarea:** Crear:
- `enum class ClassificationDecision { KEEP, DELETE }`
- Una clase sellada `DeleteResult` con al menos tres variantes: éxito total, éxito parcial (con la lista de identificadores que no pudieron eliminarse) y cancelado por el usuario.

**Restricciones:**
- No incluir lógica de negocio ni funciones de mapeo hacia otras capas.
- No depender de `Photo` ni `MonthGroup` (este modelo es independiente).
- No importar nada de `android.*` ni `platform.*`.

**Criterios de verificación:**
- `ClassificationDecision` tiene exactamente los valores `KEEP` y `DELETE`.
- `DeleteResult` cubre los tres escenarios de REQ-3.3-E2, REQ-3.3-X1 y REQ-3.3-X2 (éxito total, parcial con IDs fallidos, cancelado).
- El módulo `commonMain` compila sin advertencias de dependencias de plataforma.

---

## TAREA W1-03 — Esquema de persistencia SQLDelight

**Rol:** Eres un desarrollador backend con experiencia en SQLDelight para proyectos Kotlin Multiplatform.

**Archivos a tocar:**
- `commonMain/kotlin/db/photo_status.sq` (crear)

**Tarea:** Definir la tabla `photo_status` según el diseño técnico (columnas `photo_id TEXT PRIMARY KEY`, `month INTEGER`, `year INTEGER`, `status TEXT`, `updated_at INTEGER`) y añadir las cinco queries con nombre requeridas por los flujos:
- `selectByMonthAndYear(month, year)` — devuelve todas las filas del mes.
- `selectAll` — devuelve todas las filas (para calcular progreso y papelera en `GalleryViewModel`).
- `upsertStatus(photo_id, month, year, status, updated_at)` — inserta o reemplaza el estado de una foto.
- `deleteByMonthAndYear(month, year)` — limpia un mes al reiniciar un álbum completado (REQ-1.1-E2).
- `deleteByIds(photo_ids)` — elimina registros tras mover fotos a la papelera del sistema o detectar archivos borrados fuera de la app (REQ-3.3-E2, REQ-3.5-X1).

**Restricciones:**
- Usar exclusivamente sintaxis SQL soportada por SQLDelight; no incluir lógica Kotlin en este fichero.
- Mantener nombres de tabla y columnas exactamente como se definieron en el documento de diseño (sección 6).

**Criterios de verificación:**
- El plugin de SQLDelight genera las clases y queries sin errores de compilación.
- Las 5 queries existen y son invocables desde `commonMain`.

---

## TAREA W1-04 — Contrato de repositorio de galería

**Rol:** Eres un arquitecto Kotlin Multiplatform responsable de definir contratos entre capas.

**Archivos a tocar:**
- `commonMain/kotlin/data/GalleryRepository.kt` (crear)

**Tarea:** Definir la interfaz `GalleryRepository` con dos funciones `suspend`: `getMonthGroups(): List<MonthGroup>` y `getPhotosForMonth(month: Int, year: Int): List<Photo>`, usando los modelos creados en W1-01.

**Restricciones:**
- Definir únicamente la interfaz, sin ninguna implementación ni cuerpo de función.
- No importar `android.*` ni `platform.*` (las implementaciones `actual` se crean en la Oleada 2).
- No añadir métodos adicionales no contemplados en el diseño.

**Criterios de verificación:**
- La interfaz compila en `commonMain` y no contiene código ejecutable.
- Las firmas coinciden exactamente con las especificadas en el documento de diseño (sección 4.1).

---

## TAREA W1-05 — Contrato de borrado nativo por lote

**Rol:** Eres un arquitecto Kotlin Multiplatform responsable de definir contratos entre capas.

**Archivos a tocar:**
- `commonMain/kotlin/data/PhotoDeleter.kt` (crear)

**Tarea:** Definir la interfaz `PhotoDeleter` con una función `suspend requestBatchDelete(photoIds: List<String>): DeleteResult`, usando el modelo `DeleteResult` creado en W1-02.

**Restricciones:**
- Definir únicamente la interfaz, sin lógica condicional ni implementación.
- No hacer referencia a `MediaStore` ni `PHPhotoLibrary` (eso corresponde a la Oleada 2).
- No añadir métodos adicionales no contemplados en el diseño.

**Criterios de verificación:**
- La interfaz compila en `commonMain` y no contiene código de plataforma.
- La firma coincide exactamente con la especificada en el documento de diseño (sección 4.2).

---

## TAREA W1-06 — Contrato de persistencia de estado de clasificación

**Rol:** Eres un arquitecto Kotlin Multiplatform responsable de definir contratos entre capas.

**Archivos a tocar:**
- `commonMain/kotlin/db/PhotoStatusRepository.kt` (crear)

**Tarea:** Definir la interfaz `PhotoStatusRepository` con funciones `suspend` coherentes con la tabla `photo_status` (W1-03):
- `getStatusesForMonth(month: Int, year: Int): Map<String, ClassificationDecision>`
- `getAllStatuses(): Map<String, ClassificationDecision>`
- `saveStatus(photoId: String, month: Int, year: Int, decision: ClassificationDecision)`
- `clearStatus(photoId: String)` (o `clearStatuses(photoIds: List<String>)` para undo, limpieza post-papelera y REQ-3.5-X1)
- `clearMonth(month: Int, year: Int)` (para reiniciar álbum completado, REQ-1.1-E2)

**Restricciones:**
- Definir únicamente la interfaz; la implementación concreta sobre el driver de SQLDelight generado se hace en la Oleada 2.
- Los nombres de campos y tipos deben ser consistentes con la tabla `photo_status` (W1-03) y con `ClassificationDecision` (W1-02).
- No incluir lógica de negocio (por ejemplo, cálculo de contadores); eso vive en los ViewModels de la Oleada 2.

**Criterios de verificación:**
- La interfaz compila en `commonMain`.
- Cubre lectura por mes/global, escritura inmediata por foto, deshacer y limpieza por mes/IDs (REQ-3.5-U1, REQ-3.5-S1, REQ-1.1-E2).

---

## TAREA W1-07 — Declaración `expect` de `DatabaseDriverFactory`

**Rol:** Eres un arquitecto Kotlin Multiplatform.

**Archivos a tocar:**
- `commonMain/kotlin/db/DatabaseDriverFactory.kt` (crear)

**Tarea:** Declarar `expect class DatabaseDriverFactory { fun createDriver(): SqlDriver }` para que W2-05 (Android) y W2-06 (iOS) implementen su respectivo `actual`.

**Restricciones:**
- Sin imports de `android.*` ni `platform.*`.

**Criterios de verificación:**
- Compila en `commonMain` y queda listo para los `actual` de Oleada 2.