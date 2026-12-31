# Fase 3 — Tareas: Oleada 2 (Lógica e integraciones nativas)

## Contexto
Esta oleada implementa los contratos definidos en la Oleada 1: las versiones `actual` de acceso a galería y borrado nativo, la conexión real a SQLDelight, y los tres `ViewModel` de la aplicación. Todas las tareas dependen únicamente de artefactos de la Oleada 1 (modelos e interfaces), nunca entre sí, por lo que pueden asignarse en paralelo a distintos subagentes.

**Nota de independencia:** los `ViewModel` (W2-08 a W2-10) dependen de las *interfaces* `GalleryRepository`, `PhotoDeleter` y `PhotoStatusRepository` (Oleada 1), no de sus implementaciones concretas (W2-01 a W2-07). Por eso ambos grupos de tareas pueden ejecutarse en paralelo dentro de esta misma oleada, sin esperar unos a otros.

---

## TAREA W2-01 — GalleryRepository (Android)

**Rol:** Eres un desarrollador Android senior con experiencia en `ContentResolver` y `MediaStore`.

**Archivos a tocar:**
- `androidMain/kotlin/data/GalleryRepositoryAndroid.kt` (crear)

**Tarea:** Implementar `class GalleryRepositoryAndroid(private val context: Context) : GalleryRepository`, consultando `MediaStore.Images.Media` para construir los `MonthGroup` agrupados por mes/año en orden descendente (REQ-1.1-U1), y para devolver las fotos de un mes en orden cronológico inverso (REQ-2.1-E1). En API 30+, filtrar explícitamente `IS_TRASHED = 0` para no mostrar elementos ya enviados a la papelera del sistema.

**Restricciones:**
- No implementar la solicitud de permisos ni ninguna UI; asumir que el permiso ya fue concedido antes de invocar esta clase.
- No modificar `GalleryRepository.kt` ni ningún otro fichero de la Oleada 1.
- No usar librerías externas de acceso a galería; solo `ContentResolver`/`MediaStore`.

**Criterios de verificación:**
- Implementa completamente ambos métodos de la interfaz.
- `getMonthGroups()` devuelve los grupos ordenados del más reciente al más antiguo y excluye fotos en papelera del sistema (`IS_TRASHED = 1`).
- `getPhotosForMonth()` devuelve las fotos del mes ordenadas de la más reciente a la más antigua.

---

## TAREA W2-02 — GalleryRepository (iOS)

**Rol:** Eres un desarrollador iOS senior con experiencia en `Photos` framework (`PHPhotoLibrary`, `PHAsset`, `PHFetchOptions`).

**Archivos a tocar:**
- `iosMain/kotlin/data/GalleryRepositoryIos.kt` (crear)

**Tarea:** Implementar `class GalleryRepositoryIos : GalleryRepository`, usando `PHFetchOptions` y `PHAsset` para construir los mismos resultados que W2-01, con el mismo orden y agrupación.

**Restricciones:**
- No implementar la solicitud de autorización de `Photos`; asumir que ya fue concedida.
- No modificar `GalleryRepository.kt` ni ningún otro fichero de la Oleada 1.

**Criterios de verificación:**
- Implementa completamente ambos métodos de la interfaz.
- El orden y agrupación de resultados es equivalente al de W2-01 (mismo contrato, misma semántica).

---

## TAREA W2-03 — PhotoDeleter (Android — Papelera del sistema)

**Rol:** Eres un desarrollador Android senior con experiencia en `MediaStore.createTrashRequest()` y flujos de `IntentSender`.

**Archivos a tocar:**
- `androidMain/kotlin/data/PhotoDeleterAndroid.kt` (crear)

**Tarea:** Implementar `class PhotoDeleterAndroid(...) : PhotoDeleter`:
- En **Android 11+ (API 30+):** usar `MediaStore.createTrashRequest(contentResolver, uris, true)` para disparar **un único** diálogo nativo por lote que mueva las fotos a la papelera del sistema (recuperables por 30 días, REQ-3.3-E1).
- En **Android 10 y menores (API 24–29):** fallback seguro vía `ContentResolver.delete` (capturando `RecoverableSecurityException` en API 29).
- **Verificación post-operación:** al recibir `RESULT_OK`, re-consultar `ContentResolver` para comprobar qué IDs realmente quedaron en papelera (`IS_TRASHED = 1`) o removidos, devolviendo `Success` o `Partial(failedIds)`.

**Restricciones:**
- Debe generar exactamente un diálogo de confirmación por invocación en API 30+, nunca uno por foto.
- Si el usuario cancela, no debe moverse ni eliminarse ningún archivo (REQ-3.3-X1).
- No implementar aquí la UI que lanza el `IntentSender`; exponer el mecanismo necesario (p. ej. un callback o `ActivityResultLauncher` inyectado) para que la Oleada 3 lo conecte.

**Criterios de verificación:**
- `requestBatchDelete()` devuelve `Cancelled` si el usuario rechaza el diálogo.
- Devuelve `Partial` con la lista real de IDs que siguieron activos si alguno falla (REQ-3.3-X2).
- Devuelve `Success` solo cuando se verifica que todos los archivos salieron de la galería activa.

---

## TAREA W2-04 — PhotoDeleter (iOS)

**Rol:** Eres un desarrollador iOS senior con experiencia en `PHPhotoLibrary.performChanges` y `PHAssetChangeRequest`.

**Archivos a tocar:**
- `iosMain/kotlin/data/PhotoDeleterIos.kt` (crear)

**Tarea:** Implementar `class PhotoDeleterIos : PhotoDeleter`, usando `PHPhotoLibrary.shared().performChanges { PHAssetChangeRequest.deleteAssets(...) }` para eliminar el lote en una sola operación, traduciendo el resultado a `DeleteResult`.

**Restricciones:**
- Debe generar exactamente una solicitud de confirmación nativa por invocación.
- Si el usuario cancela, no debe eliminarse ningún archivo.

**Criterios de verificación:**
- Mismo comportamiento observable que W2-03 frente a éxito total, parcial y cancelación.

---

## TAREA W2-05 — DatabaseDriverFactory (Android)

**Rol:** Eres un desarrollador Android con experiencia en SQLDelight.

**Archivos a tocar:**
- `androidMain/kotlin/db/DatabaseDriverFactory.android.kt` (crear)

**Tarea:** Implementar el `actual` de `DatabaseDriverFactory`, creando el driver SQLite de Android (`AndroidSqliteDriver`) apuntando al esquema `photo_status.sq` de la Oleada 1.

**Restricciones:**
- No definir nuevas tablas ni queries; usar exclusivamente el esquema ya existente.
- No incluir lógica de negocio en este fichero.

**Criterios de verificación:**
- El driver se instancia correctamente y permite ejecutar las queries `selectByMonthAndYear` y `upsertStatus` definidas en W1-03.

---

## TAREA W2-06 — DatabaseDriverFactory (iOS)

**Rol:** Eres un desarrollador iOS con experiencia en SQLDelight (`NativeSqliteDriver`).

**Archivos a tocar:**
- `iosMain/kotlin/db/DatabaseDriverFactory.ios.kt` (crear)

**Tarea:** Implementar el `actual` de `DatabaseDriverFactory` para iOS, equivalente a W2-05 usando `NativeSqliteDriver`.

**Restricciones:**
- Mismas que W2-05.

**Criterios de verificación:**
- Mismas que W2-05, verificadas en el driver de iOS.

---

## TAREA W2-07 — Implementación de PhotoStatusRepository

**Rol:** Eres un desarrollador Kotlin Multiplatform con experiencia en SQLDelight.

**Archivos a tocar:**
- `commonMain/kotlin/db/PhotoStatusRepositoryImpl.kt` (crear)
- `commonTest/kotlin/db/PhotoStatusRepositoryImplTest.kt` (crear)

**Tarea:** Implementar `PhotoStatusRepositoryImpl(private val queries: PhotoStatusQueries) : PhotoStatusRepository`, usando las 5 queries generadas en W1-03 (`selectByMonthAndYear`, `selectAll`, `upsertStatus`, `deleteByMonthAndYear`, `deleteByIds`), para cumplir la lectura, escritura inmediata por foto y limpieza de estados.

**Restricciones:**
- No acceder directamente a ningún `DatabaseDriverFactory`; recibir las queries ya construidas por inyección de dependencias.
- Cada llamada de escritura debe ejecutar `upsertStatus` de forma inmediata (sin agrupar en batch), según REQ-3.5-U1.
- No incluir código específico de plataforma.

**Criterios de verificación:**
- Implementa completamente la interfaz `PhotoStatusRepository`.
- Tests unitarios pasan verificando escritura inmediata, lectura por mes/global y limpieza por mes e IDs.

---

## TAREA W2-08 — GalleryViewModel

**Rol:** Eres un desarrollador Kotlin Multiplatform especializado en `ViewModel` y `StateFlow`.

**Archivos a tocar:**
- `commonMain/kotlin/presentation/GalleryViewModel.kt` (crear)
- `commonTest/kotlin/presentation/GalleryViewModelTest.kt` (crear)

**Tarea:** Implementar `GalleryViewModel(private val galleryRepository: GalleryRepository, private val statusRepository: PhotoStatusRepository) : ViewModel`, que cruza las fotos de la galería con su estado persistido y expone un único `StateFlow<GalleryUiState>` (lista de meses con `reviewedCount`, `trashedCount`, espacio, porcentaje y estado `isCompleted`; resumen superior de fotos/espacio; indicador de carga y error) más las acciones `refresh()` y `resetMonth(month, year)` (REQ-1.1-E2).

**Restricciones:**
- Recibir `GalleryRepository` y `PhotoStatusRepository` únicamente por constructor (inyección de dependencias).
- No incluir código específico de plataforma ni referencias a Compose.
- Un único `UiState` inmutable por pantalla, sin múltiples flujos paralelos.

**Criterios de verificación:**
- Expone `StateFlow<GalleryUiState>` y ningún otro flujo público de estado.
- Tests unitarios en `commonTest` verifican cruce de progreso, `trashedCount`, `resetMonth()` y manejo de error sin excepción no controlada.

---

## TAREA W2-09 — ClassificationViewModel

**Rol:** Eres un desarrollador Kotlin Multiplatform especializado en gestión de estado complejo con `StateFlow`.

**Archivos a tocar:**
- `commonMain/kotlin/presentation/ClassificationViewModel.kt` (crear)
- `commonTest/kotlin/presentation/ClassificationViewModelTest.kt` (crear)

**Tarea:** Implementar `ClassificationViewModel(private val galleryRepository: GalleryRepository, private val statusRepository: PhotoStatusRepository, private val imageLoader: ImageLoader?)`, que gestiona la pila de tarjetas de un álbum: carga inicial filtrando fotos ya clasificadas (REQ-3.5-E1) y omitiendo borradas externamente (REQ-3.5-X1), foto activa + siguiente foto (para el peek del mazo), estado de visor fullscreen (`isFullscreenOpen`), historial de undo (HU-2.4), contador de papelera (HU-2.5), sincronización cuando el usuario recupera/limpia desde `TrashSummarySheet`, y precarga anticipada de las siguientes 2 fotos vía `imageLoader?.enqueue()` (REQ-2.1-S1). Cada decisión se persiste de inmediato mediante `statusRepository`.

**Restricciones:**
- No debe contener código de renderizado ni referencias a Compose.
- La operación de deshacer debe revertir tanto el estado en memoria como la última escritura en `statusRepository`.
- Un único `UiState` inmutable por pantalla (mes/año, índice actual y total, foto activa, siguiente foto, `canUndo`, `trashCount`, `trashBytes`, `keptCount`, `isFullscreenOpen`, `isFinished`, `isAnimating`).

**Criterios de verificación:**
- Tests unitarios en `commonTest` verifican: `onSwipeLeft`/`onDeleteButton` y `onSwipeRight`/`onKeepButton` producen el mismo efecto (REQ-2.2-E1, REQ-2.3-E1/E2); `onUndo` con historial vacío no modifica el estado (REQ-2.4-X1); contador de papelera y resumen final (`keptCount`, `trashCount`, `trashBytes`) exactos; reanudación de sesión pausada.

---

## TAREA W2-10 — TrashSummaryViewModel

**Rol:** Eres un desarrollador Kotlin Multiplatform especializado en gestión de estado con `StateFlow`.

**Archivos a tocar:**
- `commonMain/kotlin/presentation/TrashSummaryViewModel.kt` (crear)
- `commonTest/kotlin/presentation/TrashSummaryViewModelTest.kt` (crear)

**Tarea:** Implementar `TrashSummaryViewModel(private val photoDeleter: PhotoDeleter, private val statusRepository: PhotoStatusRepository)`, que gestiona la lista de fotos marcadas para papelera del mes activo, permite recuperar una foto individual (`KEPT` en `statusRepository`, HU-3.2) o todas (`Recover All`, HU-3.4), y ejecuta el envío a la papelera del sistema invocando `photoDeleter.requestBatchDelete()` (HU-3.3), limpiando de `statusRepository` los IDs confirmados y notificando el cambio al flujo de clasificación/galería.

**Restricciones:**
- Recibir `PhotoDeleter` y `PhotoStatusRepository` únicamente por constructor.
- Mientras la operación esté en curso, el estado debe reflejar `isDeleting = true` y bloquear nuevas invocaciones (REQ-3.3-S1).
- Si `DeleteResult` es parcial, solo deben permanecer en la lista los elementos no removidos (REQ-3.3-X2).

**Criterios de verificación:**
- Tests unitarios en `commonTest` verifican: `recoverPhoto()` actualiza conteo/MB y BD; `recoverAll()` vacía la lista y deshabilita `"Move to Trash"` (REQ-3.2-X1); `Success` limpia la papelera y BD; `Cancelled` mantiene la lista intacta (REQ-3.3-X1); `Partial` conserva solo los fallidos.

---

## TAREA W2-11 — Contenedor de dependencias (`AppContainer`)

**Rol:** Eres un arquitecto Kotlin Multiplatform.

**Archivos a tocar:**
- `commonMain/kotlin/di/AppContainer.kt` (crear)
- `androidMain/kotlin/di/PlatformAppContainer.android.kt` (crear)
- `iosMain/kotlin/di/PlatformAppContainer.ios.kt` (crear)

**Tarea:** Crear `AppContainer` en `commonMain` que ensambla `CleanUpDatabase`, `PhotoStatusRepositoryImpl`, `GalleryRepository`, `PhotoDeleter` e `ImageLoader`, y expone factories limpias para `GalleryViewModel`, `ClassificationViewModel` y `TrashSummaryViewModel`. Crear las funciones helper por plataforma para instanciarlo desde `MainActivity` (Android) y `MainViewController` (iOS).

**Restricciones:**
- Sin librerías externas pesadas de DI; inyección manual por constructor.

**Criterios de verificación:**
- Compila en `commonMain`, `androidMain` e `iosMain` sin acoplamiento de UI a implementaciones concretas.