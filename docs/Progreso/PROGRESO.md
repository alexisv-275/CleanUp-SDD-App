# Progreso de implementación — CleanUp KMP

Marca `[x]` solo después de: (1) aceptar el código, (2) que el módulo compile y pasen los tests unitarios de la tarea (`./gradlew :shared:testAndroidHostTest`), y (3) verificar los "Criterios de verificación" (incluyendo `@Preview` en Oleada 3).

## Oleada 0 — Setup, Tema e Infraestructura
- [x] W0-01 — Dependencias KMP en Gradle (SQLDelight, Coil 3, Navigation, Coroutines, Icons)
- [x] W0-02 — Permisos nativos de galería (`AndroidManifest.xml`, `Info.plist`)
- [x] W0-03 — Sistema de diseño **Obsidian Violet** (`ui/theme/` basado en `docs/Disenio/DESIGN.md`)
- [x] W0-04 — Workflow CI en GitHub Actions (`.github/workflows/ci.yml`: Android tests/build + iOS compile)

**Checkpoint:** `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug` en verde antes de continuar con Oleada 1.

## Oleada 1 — Fundacional
- [x] W1-01 — Modelos de fotografía y agrupación mensual (`Photo.kt`, `MonthGroup.kt`)
- [x] W1-02 — Modelos de decisión y resultado de borrado (`ClassificationDecision.kt`, `DeleteResult.kt`)
- [x] W1-03 — Esquema de persistencia SQLDelight (`photo_status.sq` con 5 queries)
- [x] W1-04 — Contrato `GalleryRepository`
- [x] W1-05 — Contrato `PhotoDeleter`
- [x] W1-06 — Contrato `PhotoStatusRepository`
- [x] W1-07 — Contrato `DatabaseDriverFactory`

**Checkpoint:** compilar `:shared` completo con generación de código SQLDelight antes de iniciar Oleada 2.

## Oleada 2 — Lógica, tests e integraciones nativas
- [x] W2-01 — `GalleryRepositoryAndroid` (excluyendo `IS_TRASHED = 1`)
- [x] W2-02 — `GalleryRepositoryIos`
- [x] W2-03 — `PhotoDeleterAndroid` (`createTrashRequest` API 30+ + verificación `ContentResolver`)
- [x] W2-04 — `PhotoDeleterIos`
- [x] W2-05 — `DatabaseDriverFactory` (Android)
- [x] W2-06 — `DatabaseDriverFactory` (iOS)
- [x] W2-07 — `PhotoStatusRepositoryImpl` + tests unitarios (`androidHostTest` SQLite en memoria)
- [x] W2-08 — `GalleryViewModel` + tests unitarios (`commonTest`)
- [x] W2-09 — `ClassificationViewModel` + tests unitarios (`commonTest`)
- [x] W2-10 — `TrashSummaryViewModel` + tests unitarios (`commonTest`)
- [x] W2-11 — `AppContainer` y factories por plataforma (`androidMain` / `iosMain`)

**Checkpoint:** todos los tests de `commonTest` en verde (`:shared:testAndroidHostTest`) y compilación Android + iOS (CI) antes de iniciar Oleada 3.

## Oleada 3 — UI (Obsidian Violet) y navegación
- [x] W3-01 — Pantalla de galería (`GalleryScreen.kt`, `MonthCard.kt`) — Stitch `node_11442320227341849802`
- [x] W3-02 — Vista de permiso requerido (`PermissionRequiredView.kt`) — Stitch `node_8922276316097217587`
- [x] W3-03 — Pantalla de clasificación, tarjeta deslizable, visor fullscreen y Review Complete — Stitch `node_8936648180774512534`, `node_8052151170252256574`, `node_7949046912209831140`
- [x] W3-04 — Botones de acción y deshacer (`ActionControls.kt`) — Stitch `node_8936648180774512534`
- [x] W3-05 — Barra arrastrable de contador y papelera (`TrashCounterBar.kt`) — Stitch `node_8936648180774512534`
- [x] W3-06 — Hoja de resumen de papelera (`TrashSummarySheet.kt`, `PhotoThumbnailGrid.kt`) — Stitch `node_7479322813323795890`
- [x] W3-07 — Botones `Move to Trash • X MB` y `Recover All` (`TrashActionButtons.kt`) — Stitch `node_7479322813323795890`
- [x] W3-08 — Conexión del lanzador nativo (`DeleteRequestLauncher.android.kt`)
- [x] W3-09 — Grafo de navegación, `App.kt` y `MainActivity.kt`

**Checkpoint final MVP:** CI en verde (Android + iOS) y flujo completo verificado en dispositivo/emulador Android.

## Oleada 4 — Global Trash Bin y Borrado Definitivo
- [x] W4-01 — `PhotoDeleter.requestPermanentDelete` (`createDeleteRequest` Android / iOS)
- [x] W4-02 — `GlobalTrashViewModel` + tests unitarios (`commonTest`) + `AppContainer`
- [x] W4-03 — Icono de Global Trash Bin con badge en `GalleryScreen` — Stitch `node_11442320227341849802`
- [x] W4-04 — Pantalla `GlobalTrashScreen` (poblada + estado vacío) — Stitch `node_10710742497497424459`, `node_16125815173247992202`
- [x] W4-05 — Ruta `global_trash` en `AppNavGraph` + verificación CI (Android + iOS)
