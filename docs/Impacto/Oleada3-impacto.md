# Informe de Impacto — Oleada 3 (W3-01 a W3-09)

**1. Archivos creados / actualizados**
- **Galería y permisos (`W3-01`, `W3-02`):**
  - `shared/src/commonMain/kotlin/ui/util/Formatters.kt` (formateo multiplataforma de mes/año, singular/plural y KB/MB/GB).
  - `shared/src/commonMain/kotlin/ui/gallery/MonthCard.kt` (anillo con track visible, check jade 100%, badge `N in trash`, `@Preview`).
  - `shared/src/commonMain/kotlin/ui/gallery/GalleryScreen.kt` (resumen superior, lista de meses, diálogo de reinicio, `@Preview`).
  - `shared/src/commonMain/kotlin/ui/gallery/PermissionRequiredView.kt` (Stitch `node_8922276316097217587`, `@Preview`).
- **Clasificación, Fullscreen, Review Complete y Trash Bin (`W3-03` a `W3-07`):**
  - `shared/src/commonMain/kotlin/ui/classification/SwipeableCard.kt` (mazo con peek, rotación, badges `DELETE`/`KEEP`, umbral 30%).
  - `shared/src/commonMain/kotlin/ui/classification/FullscreenPhotoModal.kt` (modal `#05040A` full-bleed sin controles debajo).
  - `shared/src/commonMain/kotlin/ui/classification/ReviewCompleteView.kt` (estado final limpio sin botones duplicados).
  - `shared/src/commonMain/kotlin/ui/classification/ActionControls.kt` (`Undo`, `Delete`, `Keep` bloqueados durante animación).
  - `shared/src/commonMain/kotlin/ui/classification/TrashCounterBar.kt` (barra inferior arrastrable hacia arriba + `Open Trash`, contador no interactivo).
  - `shared/src/commonMain/kotlin/ui/classification/ClassificationScreen.kt`.
  - `shared/src/commonMain/kotlin/ui/trash/PhotoThumbnailGrid.kt` (grid 3 columnas con botón recuperar de alto contraste).
  - `shared/src/commonMain/kotlin/ui/trash/TrashActionButtons.kt` (`Move to Trash • X MB` + `Recover All`).
  - `shared/src/commonMain/kotlin/ui/trash/TrashSummarySheet.kt` (`ModalBottomSheet` Obsidian Violet).
- **Lanzador nativo, navegación y entry points (`W3-08`, `W3-09`):**
  - `shared/src/androidMain/kotlin/ui/DeleteRequestLauncher.android.kt` (`ActivityResultContracts.StartIntentSenderForResult` con `Mutex`).
  - `shared/src/commonMain/kotlin/navigation/AppNavGraph.kt` (`Gallery` → `Classification/{month}/{year}` + `TrashSummarySheet` + `Snackbar`).
  - `shared/src/commonMain/kotlin/com/aletsis/cleanup/App.kt`, `androidApp/src/main/kotlin/com/aletsis/cleanup/MainActivity.kt`, `shared/src/iosMain/kotlin/com/aletsis/cleanup/MainViewController.kt`.

**2. Verificación**
- `.\gradlew.bat :shared:testAndroidHostTest :androidApp:assembleDebug` → **BUILD SUCCESSFUL** (APK generado en `androidApp/build/outputs/apk/debug/androidApp-debug.apk`).
- Push a `main` verifica CI completo (`android-verify` + `ios-compile` en macOS).

**3. Siguiente paso (Revisión manual)**
- Instalar `androidApp-debug.apk` en dispositivo/emulador Android y recorrer el flujo completo: permiso → galería → swipe/fullscreen → pull-up `Trash Bin` → `Move to Trash` (papelera 30 días) → `Review Complete`.
