# Fase 3 — Tareas: Oleada 4 (Global Trash Bin y Borrado Definitivo)

## Contexto
Esta oleada extiende el MVP (Oleadas 0–3) añadiendo una **papelera global dentro de la app** accesible desde el encabezado de `GalleryScreen`, donde el usuario ve todas las fotografías marcadas para eliminar agrupadas por mes, puede inspeccionarlas en pantalla completa, recuperarlas o confirmar su **borrado definitivo** (`MediaStore.createDeleteRequest` en Android 11+). También corrige el estado `isCompleted` de los meses con fotos pendientes en papelera.

---

## TAREA W4-01 — Borrado definitivo en `PhotoDeleter` (Android + iOS)

**Archivos a tocar:**
- `shared/src/commonMain/kotlin/data/PhotoDeleter.kt` (editar)
- `shared/src/androidMain/kotlin/data/PhotoDeleterAndroid.kt` (editar)
- `shared/src/iosMain/kotlin/data/PhotoDeleterIos.kt` (editar)

**Tarea:** Agregar `suspend fun requestPermanentDelete(photoIds: List<String>): DeleteResult` a `PhotoDeleter`. En Android API 30+, usar `MediaStore.createDeleteRequest(contentResolver, uris)` + verificación en `ContentResolver`; en API 24–29 usar `deleteLegacyApi24To29`; en iOS delegar en `PHAssetChangeRequest.deleteAssets`.

**Criterios de verificación:**
- Compila en Android e iOS y devuelve `Success` / `PartialSuccess` / `Cancelled` con verificación real.

---

## TAREA W4-02 — `GlobalTrashViewModel` + tests unitarios + `AppContainer`

**Archivos a tocar:**
- `shared/src/commonMain/kotlin/presentation/GlobalTrashViewModel.kt` (crear)
- `shared/src/commonTest/kotlin/presentation/GlobalTrashViewModelTest.kt` (crear)
- `shared/src/commonMain/kotlin/di/AppContainer.kt` (editar)

**Tarea:** Crear `GlobalTrashViewModel(galleryRepository, photoDeleter, statusRepository)` que expone `StateFlow<GlobalTrashUiState>` con secciones agrupadas por `(year, month)` descendente (`TrashMonthSection`), totales globales (`totalCount`, `totalBytes`), `isDeleting`, `recoverPhoto()`, `recoverAll()` y `confirmPermanentDelete()`.

**Criterios de verificación:**
- Tests unitarios en `commonTest` verifican agrupación por mes, recuperación individual/masiva y borrado definitivo (`Success`, `PartialSuccess`, `Cancelled`).

---

## TAREA W4-03 — Icono de Global Trash Bin con badge en `GalleryScreen`

**Referencia visual:** Stitch `node_11442320227341849802` (*Gallery — Monthly Overview*).

**Archivos a tocar:**
- `shared/src/commonMain/kotlin/ui/gallery/GalleryScreen.kt` (editar)

**Tarea:** Colocar el botón de icono de papelera a la derecha de `Refresh` en el encabezado de `"CleanUp"`, mostrando un badge coral-red con `uiState.totalTrashedCount` cuando es mayor a cero.

**Criterios de verificación:**
- Al pulsar el icono se dispara `onOpenGlobalTrash()`.

---

## TAREA W4-04 — Pantalla `GlobalTrashScreen` (Poblada + Estado vacío)

**Referencia visual:** Stitch `node_10710742497497424459` (*Global Trash Bin — Populated*) y `node_16125815173247992202` (*Global Trash Bin — Empty State*).

**Archivos a tocar:**
- `shared/src/commonMain/kotlin/ui/trash/GlobalTrashScreen.kt` (crear)

**Tarea:** Implementar la pantalla completa bajo `CleanUpTheme` con encabezado `"Trash Bin"` + `"N photos • X MB"`, secciones agrupadas por mes con cuadrícula de 3 columnas (tap para `FullscreenPhotoModal`, botón `↻` para recuperar), barra inferior fija `"Delete Permanently • X MB"` (con `AlertDialog` de confirmación previa) + `"Recover All"`, y estado vacío `"Trash is empty"` + `"Back to Gallery"`.

**Criterios de verificación:**
- Incluye `@Preview` de estado poblado y vacío; respeta `statusBarsPadding()` y `navigationBarsPadding()`.

---

## TAREA W4-05 — Ruta `global_trash` en `AppNavGraph`

**Archivos a tocar:**
- `shared/src/commonMain/kotlin/navigation/AppNavGraph.kt` (editar)

**Tarea:** Conectar la ruta `global_trash` desde `GalleryScreen`, sincronizar `GalleryViewModel.refresh()` al recuperar o borrar, y mostrar `Snackbar` con el espacio liberado tras el borrado definitivo.

**Criterios de verificación:**
- `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug` y CI (Android + iOS) en verde.
