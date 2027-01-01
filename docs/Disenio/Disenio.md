# Diseño Técnico — MVP CleanUp KMP

## Objetivo
Traducir los requisitos funcionales (Fase 1) en una arquitectura Kotlin Multiplatform (Compose Multiplatform, Android/iOS) que separe claramente la lógica común de las integraciones nativas, controle el consumo de memoria al trabajar con imágenes, y sea ejecutable por un agente de IA sin ambigüedad.

## 1. Decisiones arquitectónicas base

| Área | Decisión | Justificación breve |
|---|---|---|
| Estado de UI | ViewModel + `StateFlow` (UDF simple) | Ligero, sin dependencias extra, estándar Android/KMP |
| Identidad visual | Tema oscuro único **Obsidian Violet** (`DESIGN.md` + `ui/theme/`) | Fotos como protagonistas, alto contraste y tokens 1:1 con Stitch |
| Acceso a galería | `GalleryRepository` (`androidMain` / `iosMain`) | Único punto de contacto con `MediaStore` (excluyendo `IS_TRASHED = 1`) / `PHPhotoLibrary` |
| Carga de imágenes | Coil 3 (multiplataforma) | Maneja caché y decodificación evitando OOM manual |
| Persistencia | SQLDelight | Estándar KMP maduro, tipado, tabla `photo_status` |
| Papelera nativa | APIs por lote (`MediaStore.createTrashRequest` API 30+, `PHAssetChangeRequest.deleteAssets`) | Único diálogo de confirmación, recuperable 30 días en ambas plataformas (HU-3.3) |
| Navegación | Compose Multiplatform Navigation (`androidx.navigation`) | Oficial, estable, menor riesgo de mantenimiento |
| Inyección de dependencias | `AppContainer` manual en `commonMain` + factories por plataforma | Cero magia de runtime, fácil de testear con fakes en `commonTest` |
| Modularización | `:shared` + `:androidApp` + `iosApp` | Estructura actual del repositorio, suficiente para el MVP |
| Verificación | Tests unitarios (`commonTest`) + GitHub Actions CI | Garantiza lógica sin regresiones y compilación Android + iOS en cada push |

## 2. Estructura de capas
UI (Compose) → ViewModel (commonMain) → Repository (interfaz, commonMain)
│
expect/actual (androidMain / iosMain)
│
MediaStore (Android) | PHPhotoLibrary (iOS)

La UI nunca llama directo a código de plataforma. Todo pasa por el repositorio común.

## 3. Modelos de datos comunes (`commonMain`)

Ficheros nuevos:

- `commonMain/kotlin/model/Photo.kt` — clase `Photo(id, uri, dateTaken, sizeBytes)`.
- `commonMain/kotlin/model/MonthGroup.kt` — clase `MonthGroup(month, year, photos, reviewedCount)`.
- `commonMain/kotlin/model/ClassificationDecision.kt` — enum `KEEP`, `DELETE`.
- `commonMain/kotlin/model/DeleteResult.kt` — clase sellada con resultado del borrado nativo (éxito total, parcial, cancelado).

## 4. Contratos `expect/actual`

### 4.1 Acceso a galería (cubre HU-1.1, HU-2.1)

`commonMain/kotlin/data/GalleryRepository.kt`
```kotlin
interface GalleryRepository {
    suspend fun getMonthGroups(): List<MonthGroup>
    suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo>
}
```

- `androidMain/kotlin/data/GalleryRepositoryAndroid.kt` → implementación con `ContentResolver` sobre `MediaStore.Images.Media`.
- `iosMain/kotlin/data/GalleryRepositoryIos.kt` → implementación con `PHFetchOptions` / `PHAsset` sobre `PHPhotoLibrary`.

### 4.2 Envío a papelera nativa por lote (cubre HU-3.3)

`commonMain/kotlin/data/PhotoDeleter.kt`
```kotlin
interface PhotoDeleter {
    suspend fun requestBatchDelete(photoIds: List<String>): DeleteResult
    suspend fun requestPermanentDelete(photoIds: List<String>): DeleteResult
}
```

- `androidMain/kotlin/data/PhotoDeleterAndroid.kt`:
  - `requestBatchDelete()` (papelera por mes, recuperable 30 días): usa `MediaStore.createTrashRequest(contentResolver, uris, true)` en API 30+.
  - `requestPermanentDelete()` (Global Trash Bin, borrado definitivo): usa `MediaStore.createDeleteRequest(contentResolver, uris)` en API 30+ (fallback `ContentResolver.delete` en API 24–29) y verifica post-operación en `ContentResolver`.
  - En **Android 10 y menores (API 24–29)** si se mantiene `minSdk = 24`: fallback controlado vía `ContentResolver.delete` (manejando `RecoverableSecurityException` en API 29).
  - **Verificación post-operación:** tras recibir `RESULT_OK`, re-consulta `ContentResolver` para comprobar qué IDs realmente salieron de la galería activa (marcados `IS_TRASHED = 1` o eliminados) y devolver `Success` o `Partial(failedIds)` sin borrados fantasma.
- `iosMain/kotlin/data/PhotoDeleterIos.kt` → usa `PHPhotoLibrary.shared().performChanges { PHAssetChangeRequest.deleteAssets(...) }`, que en iOS mueve el lote a *Recently Deleted* por 30 días en un único diálogo nativo.

**Restricción en `GalleryRepositoryAndroid`:** todas las consultas a `MediaStore.Images.Media` deben excluir explícitamente elementos en papelera (`IS_TRASHED = 0` en API 30+) para evitar que fotos movidas a la papelera del sistema reaparezcan en CleanUp.

**Restricción explícita para el agente:** ninguna otra clase de `commonMain` puede importar tipos de Android (`android.*`) o iOS (`platform.*`). Toda referencia nativa vive únicamente en los ficheros de `androidMain` / `iosMain`.

## 5. Gestión de memoria y rendimiento

Esto responde directamente a HU-2.1-S1 (precarga) y al riesgo de OOM al recorrer galerías grandes.

- **Miniaturas, no originales:** las tarjetas de clasificación y la cuadrícula de la papelera se renderizan siempre con una versión reducida de la imagen (thumbnail), nunca con el archivo a resolución completa. Configuración vía `Coil` con un tamaño objetivo fijo (por ejemplo 1080px de lado mayor) para la tarjeta activa, y uno menor (por ejemplo 300px) para miniaturas de cuadrícula.
- **Precarga controlada:** el `ClassificationViewModel` debe pre-solicitar a Coil las siguientes 2 imágenes (según REQ-2.1-S1), nunca todo el álbum de una vez.
- **Caché en dos niveles:** memoria (`ImageLoader` con `MemoryCache` limitado a un porcentaje fijo de la RAM disponible, ej. 25%) y disco (`DiskCache` para evitar redecodificar en reaperturas).
- **Carga por páginas:** `getPhotosForMonth()` no debe devolver miles de elementos en una sola lista sin paginar internamente si el mes supera cierto umbral (ej. 500 fotos); se recomienda carga incremental (paging simple) en la capa de repositorio, no en la UI.
- **Liberación de recursos:** al salir de la pantalla de clasificación, el ViewModel debe limpiar referencias a bitmaps/imágenes cargadas para permitir su recolección por el recolector de basura.

## 6. Persistencia local (cubre HU-3.5)

`commonMain/kotlin/db/photo_status.sq` (SQLDelight)
```sql
CREATE TABLE photo_status (
    photo_id TEXT NOT NULL PRIMARY KEY,
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    status TEXT NOT NULL, -- "PENDING" | "KEPT" | "TRASHED"
    updated_at INTEGER NOT NULL
);
```

Queries requeridas en `photo_status.sq`:
- `selectByMonthAndYear(month, year)` — devuelve el estado guardado de las fotos de un mes.
- `selectAll` — devuelve todos los estados para que `GalleryViewModel` calcule progreso y conteo de papelera por mes.
- `upsertStatus(photo_id, month, year, status, updated_at)` — guarda/actualiza de forma inmediata el estado de una foto.
- `deleteByMonthAndYear(month, year)` — reinicia un álbum completado (REQ-1.1-E2).
- `deleteByIds(photo_ids)` — limpia registros tras mover a papelera del sistema o cuando una foto fue borrada fuera de la app (REQ-3.3-E2, REQ-3.5-X1).

Ficheros nuevos:

- `commonMain/kotlin/db/PhotoStatusRepository.kt` — interfaz para leer, escribir y limpiar estado por foto y por mes.
- `commonMain/kotlin/db/DatabaseDriverFactory.kt` — `expect class DatabaseDriverFactory`.
- `androidMain/kotlin/db/DatabaseDriverFactory.android.kt` — `actual` que crea el driver SQLite de Android.
- `iosMain/kotlin/db/DatabaseDriverFactory.ios.kt` — `actual` que crea el driver SQLite nativo de iOS.

**Regla de escritura:** cada decisión de clasificación (swipe, botón, undo) dispara una escritura inmediata a `photo_status` (REQ-3.5-U1), no solo al cerrar la app.

## 7. ViewModels, ensamblaje (DI) y estado de UI (`commonMain`)

- `commonMain/kotlin/di/AppContainer.kt` — contenedor manual ligero que recibe `GalleryRepository`, `PhotoDeleter`, `DatabaseDriverFactory` e `ImageLoader` desde la capa de plataforma y provee `PhotoStatusRepository` y factories de los 3 ViewModels.
- `commonMain/kotlin/presentation/GalleryViewModel.kt` — recibe `GalleryRepository` y `PhotoStatusRepository`; cruza las fotos del dispositivo con su estado persistido y expone `StateFlow<GalleryUiState>` (meses con `reviewedCount`, `trashedCount`, espacio y resumen global) + acción `resetMonth(month, year)`.
- `commonMain/kotlin/presentation/ClassificationViewModel.kt` — recibe `GalleryRepository`, `PhotoStatusRepository` e `ImageLoader`; maneja pila de tarjetas, historial de undo, precarga de las siguientes 2 fotos, visor fullscreen y sincronización reactiva con la papelera del mes.
- `commonMain/kotlin/presentation/TrashSummaryViewModel.kt` — recibe `PhotoDeleter` y `PhotoStatusRepository`; maneja cuadrícula de resumen, recuperación individual (`KEPT`) y masiva (`Recover All`), y disparo de `requestBatchDelete()` actualizando `photo_status` y notificando el cambio al mes activo.
- `commonMain/kotlin/presentation/GlobalTrashViewModel.kt` — recibe `GalleryRepository`, `PhotoDeleter` y `PhotoStatusRepository`; agrupa todas las fotos en estado `DELETE` por `(year, month)` descendente, permite recuperación individual/masiva y dispara `requestPermanentDelete()` desde `GlobalTrashScreen`.

Cada ViewModel expone un único `UiState` inmutable por pantalla; las pantallas Compose solo leen ese estado y envían eventos, sin lógica de negocio embebida en la UI.

## 8. Sistema de diseño y trazabilidad visual (`Obsidian Violet`)

El sistema visual oficial vive en [DESIGN.md](./DESIGN.md) (generado desde el prototipo en Stitch: `projects/6792801010623017812`) y se implementa en `commonMain/kotlin/ui/theme/`:
- `Color.kt` — paleta oscura única Obsidian Violet (`#0E0B16`, `#1A1528`, `#251E38`, `#05040A`, acento `#A78BFA`/`#8B5CF6`, Keep `#34D399`, Trash `#FB7185`, borde `#332A4D`).
- `Type.kt` — escala tipográfica con `fontFeatureSettings = "tnum"` (`tabular-nums`) para contadores y tamaños.
- `Shape.kt` y `Spacing.kt` — radios (`12.dp`, `16.dp`, `24.dp`, `CircleShape`) y grilla de 4/8 dp (`pageMargin = 20.dp`).
- `CleanUpTheme.kt` — wrapper Material 3 oscuro que provee los tokens semánticos (`keep`, `trash`, superficies).

Todas las tareas de la Oleada 3 referencian explícitamente su pantalla en Stitch y sus tokens de `CleanUpTheme`, y deben incluir `@Preview` con estados clave antes de marcarse completadas.

## 9. Navegación

`commonMain/kotlin/navigation/AppNavGraph.kt` — define las rutas principales: `Gallery`, `Classification/{month}/{year}` y `GlobalTrash`, con `TrashSummarySheet` como hoja inferior arrastrable superpuesta a `Classification` (conservando el contexto por debajo, según REQ-2.5-X1) y `FullscreenPhotoViewer` como overlay modal full-bleed sobre `#05040A`.

## 10. Verificación, tests y CI

- **Tests unitarios (`commonTest`):** obligatorios para `PhotoStatusRepositoryImpl`, `GalleryViewModel`, `ClassificationViewModel` y `TrashSummaryViewModel` usando repositorios/deleters falsos (*fakes*) en memoria.
- **GitHub Actions (`.github/workflows/ci.yml`):** en cada push y PR ejecuta:
  1. Job Android (`ubuntu-latest`): `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug`.
  2. Job iOS (`macos-latest`): `./gradlew :shared:compileKotlinIosSimulatorArm64` para garantizar que la capa KMP + `iosMain` nunca se rompa al desarrollar desde Windows.

## 11. Mapeo de trazabilidad (resumen)

| Historia de usuario | Componente técnico principal | Pantalla Stitch |
|---|---|---|
| HU-1.1 | `GalleryRepository`, `PhotoStatusRepository`, `GalleryViewModel` | `node_11442320227341849802`, `node_8922276316097217587` |
| HU-2.1 a HU-2.5 | `ClassificationViewModel`, precarga Coil, `PhotoStatusRepository` | `node_8936648180774512534`, `node_8052151170252256574` |
| HU-3.1, HU-3.2, HU-3.4 | `TrashSummaryViewModel`, `PhotoStatusRepository` | `node_7479322813323795890`, `node_7949046912209831140` |
| HU-3.3 | `PhotoDeleter` (`createTrashRequest` / `PHPhotoLibrary`) | `node_7479322813323795890` |
| HU-3.5 | `photo_status.sq`, `PhotoStatusRepository` | Todas |

## 12. Fuera de alcance en este diseño

- Edición de fotos, filtros o efectos.
- Soporte multi-cuenta o sincronización directa con la nube (ej. API de Google Photos).
- Modo claro (la app adopta identidad oscura única **Obsidian Violet**).
- Modularización por feature (se revalúa post-MVP si el proyecto crece).