# Fase 3 — Tareas: Oleada 3 (UI y navegación)

## Contexto
Esta oleada construye las pantallas Compose Multiplatform que consumen los `StateFlow` expuestos por los `ViewModel` de la Oleada 2, siguiendo fielmente el tema oscuro único **Obsidian Violet** ([DESIGN.md](../Disenio/DESIGN.md), proyecto Stitch `6792801010623017812`). Todos los textos visibles están en **inglés**, todas las pantallas respetan `statusBarsPadding()` y `navigationBarsPadding()`, y cada componente incluye `@Preview` con estados clave. Ninguna tarea de esta oleada contiene lógica de negocio.

**Nota de secuencia interna:** las tareas W3-01 a W3-08 son independientes entre sí y pueden ejecutarse en paralelo. La tarea W3-09 (grafo de navegación y `App.kt`) se ejecuta al final de esta oleada.

---

## TAREA W3-01 — Pantalla de galería

**Rol:** Eres un desarrollador Compose Multiplatform especializado en listas y estado reactivo.

**Referencia visual:** Stitch `node_11442320227341849802` (*Gallery — Monthly Overview*) + tokens `CleanUpTheme` (`#0E0B16`, tarjetas `#1A1528`, borde `#332A4D`, anillo `#A78BFA`, check `#34D399`, badge `#FB7185`).

**Archivos a tocar:**
- `commonMain/kotlin/ui/gallery/GalleryScreen.kt` (crear)
- `commonMain/kotlin/ui/gallery/MonthCard.kt` (crear)

**Tarea:** Implementar la pantalla principal que observa `GalleryViewModel.uiState`:
- Header `"CleanUp"` con franja de resumen superior (fotos revisadas / espacio en papelera listo para liberar).
- Lista de `MonthCard`: miniatura redondeada (`12.dp`) a la izquierda; mes/año (`"Dec, 2026"`), métricas tabulares (`"152/186 photos • 173.1 MB"`) y pill discreto `"6 in trash"` cuando `trashedCount > 0`; anillo circular de progreso con track de fondo siempre visible (`0%`, `2%`, `81%`) y badge de check verde (`#34D399`) al `100%`.
- Al pulsar un mes activo navega a `Classification`; al pulsar un mes al `100%` muestra `AlertDialog` para confirmar reinicio (REQ-1.1-E2).

**Restricciones:**
- No debe contener lógica de agrupación ni cálculo de porcentajes; todo viene en `GalleryUiState`.
- Usar tokens de `CleanUpTheme`, sin colores hardcodeados fuera del tema.
- Incluir `@Preview` con estados: cargando, lista poblada (con 0%, parcial, con trash pill, 100%) y vacío.

**Criterios de verificación:**
- La pantalla renderiza correctamente con 0, 1 y múltiples meses.
- El anillo tiene track visible en `0%` y `2%`, y check verde en `100%`.
- Pulsar un mes activo dispara la navegación; pulsar uno completado dispara el diálogo de confirmación.

---

## TAREA W3-02 — Vista de permiso de galería requerido

**Rol:** Eres un desarrollador Compose Multiplatform especializado en estados vacíos y de error.

**Referencia visual:** Stitch `node_8922276316097217587` (*Permission Required*) + `CleanUpTheme`.

**Archivos a tocar:**
- `commonMain/kotlin/ui/gallery/PermissionRequiredView.kt` (crear)

**Tarea:** Implementar la vista de estado sin permiso de galería (REQ-1.1-X1): icono de galería sobre contenedor tonal `#2E2252`, título `"Access your photos"`, explicación concisa de que CleanUp organiza fotos localmente por mes, y botón principal `"Open Settings"` que dispara `onOpenSettingsClick`.

**Restricciones:**
- No solicitar el permiso directamente; solo exponer `onOpenSettingsClick: () -> Unit`.
- Incluir `@Preview` bajo `CleanUpTheme`.

**Criterios de verificación:**
- Compila en `commonMain` sin referencias a `android.*` ni `platform.*`.
- El botón invoca `onOpenSettingsClick` al pulsarse.

---

## TAREA W3-03 — Pantalla de clasificación, tarjeta deslizable, visor fullscreen y Review Complete

**Rol:** Eres un desarrollador Compose Multiplatform especializado en gestos táctiles y animaciones.

**Referencia visual:**
- Stitch `node_8936648180774512534` (*Photo Classification — Active Swipe*)
- Stitch `node_8052151170252256574` (*Fullscreen Photo Preview*)
- Stitch `node_7949046912209831140` (*Review Complete*)

**Archivos a tocar:**
- `commonMain/kotlin/ui/classification/ClassificationScreen.kt` (crear)
- `commonMain/kotlin/ui/classification/SwipeableCard.kt` (crear)
- `commonMain/kotlin/ui/classification/FullscreenPhotoModal.kt` (crear)
- `commonMain/kotlin/ui/classification/ReviewCompleteView.kt` (crear)

**Tarea:**
- Header limpio con flecha atrás nativa, título del mes (`"Dec, 2026"`) y contador tabular (`"10 / 250"`).
- Pila de tarjetas (`SwipeableCard`) con peek sutil de la siguiente tarjeta detrás; arrastre horizontal con rotación sutil, sello rojo `"DELETE"` (`#FB7185`) a la izquierda y sello verde `"KEEP"` (`#34D399`) a la derecha; umbral 30% compartido con `ClassificationViewModel` (REQ-2.2-E1/X1); foto con `ContentScale.Fit` / relación de aspecto preservada y esquinas `24.dp`.
- Al tocar la tarjeta activa, abre `FullscreenPhotoModal` (fondo `#05040A` full-bleed, fecha/tamaño arriba a la izquierda, botón `X` arriba a la derecha, pill `"Tap anywhere to close"` abajo, sin controles filtrándose).
- Cuando `uiState.isFinished == true`, renderizar `ReviewCompleteView` ocultando los botones `Undo/Delete/Keep` y la barra inferior duplicada: icono de completado, `"All photos reviewed!"`, resumen `"244 kept • 6 in trash • 4.5 MB"`, CTA `"Review Trash (6 • 4.5 MB)"` (si `trashCount > 0`, o mensaje de álbum limpio si es 0) y botón secundario `"Review again"`.

**Restricciones:**
- No escribir en `PhotoStatusRepository`; solo invocar callbacks de `ClassificationViewModel`.
- Respetar `statusBarsPadding()` y `navigationBarsPadding()`.
- Incluir `@Preview` de estado normal, mid-swipe, fullscreen y Review Complete.

**Criterios de verificación:**
- Arrastre < 30% rebota al centro; > 30% anima salida y avanza.
- Tocar la foto abre el visor fullscreen sin botones debajo.
- En Review Complete no aparecen botones inactivos ni barra de papelera duplicada.

---

## TAREA W3-04 — Botones de acción y control de deshacer

**Rol:** Eres un desarrollador Compose Multiplatform especializado en componentes de interacción.

**Referencia visual:** Stitch `node_8936648180774512534` (fila de acciones) + `CleanUpTheme`.

**Archivos a tocar:**
- `commonMain/kotlin/ui/classification/ActionControls.kt` (crear)

**Tarea:** Implementar la fila de botones circulares: `Undo` (izquierda, habilitado según `canUndo`), `Delete` (`X` con acento `#FB7185`, centro) y `Keep` (check con acento `#34D399`, derecha), con feedback visual rápido (`100ms`) y buen espaciado respecto a la barra inferior.

**Restricciones:**
- Deshabilitar los botones cuando `isAnimating == true` desde `UiState` (REQ-2.3-S1, REQ-2.3-X1).
- Incluir `@Preview` con `canUndo = false` y `canUndo = true`.

**Criterios de verificación:**
- Pulsaciones rápidas durante transición no disparan múltiples eventos.
- `Undo` refleja visualmente su estado habilitado/deshabilitado.

---

## TAREA W3-05 — Barra arrastrable de contador y acceso a papelera

**Rol:** Eres un desarrollador Compose Multiplatform especializado en gestos y barras de estado.

**Referencia visual:** Stitch `node_8936648180774512534` (barra inferior pull-up) + `CleanUpTheme`.

**Archivos a tocar:**
- `commonMain/kotlin/ui/classification/TrashCounterBar.kt` (crear)

**Tarea:** Implementar la barra/pill inferior con indicador de arrastre (handle superior), contador numérico estrictamente no interactivo (`"6"`), etiqueta `"Items in Trash"` y botón `"Open Trash"`. Cuando `trashCount > 0`, **arrastrar hacia arriba** sobre la barra o pulsar `"Open Trash"` dispara `onOpenTrash()` (REQ-2.5-E3). Respetar `navigationBarsPadding()`.

**Restricciones:**
- El contador numérico no tiene `clickable` ni ripple (REQ-2.5-S3).
- Cuando `trashCount == 0`, tanto `"Open Trash"` como el gesto pull-up quedan deshabilitados (REQ-2.5-S1).
- Incluir `@Preview` con `trashCount = 0` y `trashCount = 6`.

**Criterios de verificación:**
- Pull-up hacia arriba y tap en `"Open Trash"` abren la hoja solo cuando `trashCount > 0`.
- Tocar el número del contador no produce ninguna acción.

---

## TAREA W3-06 — Hoja de resumen de papelera

**Rol:** Eres un desarrollador Compose Multiplatform especializado en cuadrículas y hojas inferiores modales.

**Referencia visual:** Stitch `node_7479322813323795890` (*Trash Bin — Expanded Bottom Sheet*) + `CleanUpTheme`.

**Archivos a tocar:**
- `commonMain/kotlin/ui/trash/TrashSummarySheet.kt` (crear)
- `commonMain/kotlin/ui/trash/PhotoThumbnailGrid.kt` (crear)

**Tarea:** Implementar `ModalBottomSheet` (`#1A1528`, esquinas superiores `24.dp`, handle superior):
- Encabezado `"Trash Bin"` y subtítulo con pluralización correcta (`"1 photo • 130.5 KB"` / `"6 photos • 4.5 MB"`).
- Cuadrícula de 3 columnas con desplazamiento vertical (`REQ-3.1-O1`) y miniaturas `12.dp`; cada miniatura tiene un botón circular de recuperación (`↻`) en la esquina superior derecha con fondo oscuro translúcido + borde fino para garantizar contraste sobre fotos claras y oscuras (HU-3.2).

**Restricciones:**
- Observar `TrashSummaryViewModel.uiState`; no duplicar estado local.
- Descartar la hoja sin confirmar mantiene intacta la sesión de clasificación (REQ-2.5-X1).
- No incluir aquí los botones `"Move to Trash"` ni `"Recover All"` (tarea W3-07).
- Incluir `@Preview` con 1 foto y 6+ fotos.

**Criterios de verificación:**
- Recuperar una miniatura actualiza inmediatamente el encabezado y la cuadrícula.
- La pluralización `1 photo` vs `N photos` es correcta.

---

## TAREA W3-07 — Botones de confirmación y recuperación masiva

**Rol:** Eres un desarrollador Compose Multiplatform especializado en componentes de acción crítica.

**Referencia visual:** Stitch `node_7479322813323795890` (zona inferior de acciones) + `CleanUpTheme`.

**Archivos a tocar:**
- `commonMain/kotlin/ui/trash/TrashActionButtons.kt` (crear)

**Tarea:** Implementar el botón principal destructivo `"Move to Trash • X MB"` (`#FB7185` / `#2D060E` o `#4C0519` con alto contraste según `DESIGN.md`) y el botón secundario `"Recover All"` directamente debajo (HU-3.3, HU-3.4), leyendo su estado habilitado/cargando desde `TrashSummaryViewModel.uiState`.

**Restricciones:**
- No invocar `PhotoDeleter` directamente; solo `onConfirmTrash()` y `onRecoverAll()`.
- Mientras `isDeleting == true`, ambos botones se deshabilitan y se muestra indicador de carga.
- Incluir `@Preview` en estado normal, vacío y `isDeleting = true`.

**Criterios de verificación:**
- `"Move to Trash • X MB"` y `"Recover All"` se deshabilitan cuando la papelera está vacía o durante `isDeleting = true`.

---

## TAREA W3-08 — Conexión del lanzador de confirmación nativa (Android)

**Rol:** Eres un desarrollador Android senior con experiencia en `ActivityResultContracts` y flujos de `IntentSender`.

**Archivos a tocar:**
- `androidMain/kotlin/ui/DeleteRequestLauncher.android.kt` (crear)

**Tarea:** Conectar el mecanismo expuesto por `PhotoDeleterAndroid` (Oleada 2, tarea W2-03) con un `ActivityResultLauncher` real de la actividad Compose, de modo que al invocar `requestBatchDelete()` se lance el diálogo nativo de confirmación y el resultado se propague de vuelta como `DeleteResult`.

**Restricciones:**
- No modificar la interfaz `PhotoDeleter` ni la lógica interna de `PhotoDeleterAndroid`; solo proveer el punto de conexión con la actividad.
- No debe generar más de un lanzamiento de diálogo por invocación.

**Criterios de verificación:**
- Al confirmar el usuario, `PhotoDeleterAndroid.requestBatchDelete()` recibe el resultado correcto y lo traduce a `DeleteResult`.
- Al cancelar el usuario, no se produce ninguna eliminación de archivos.

---

## TAREA W3-09 — Grafo de navegación y punto de entrada (`App.kt`)

**Rol:** Eres un desarrollador Compose Multiplatform especializado en `androidx.navigation` para Kotlin Multiplatform.

**Archivos a tocar:**
- `commonMain/kotlin/navigation/AppNavGraph.kt` (crear)
- `commonMain/kotlin/com/aletsis/cleanup/App.kt` (editar)
- `androidApp/src/main/kotlin/com/aletsis/cleanup/MainActivity.kt` (editar para inyectar `AppContainer`, permisos y `DeleteRequestLauncher`)

**Tarea:** Definir las rutas `Gallery` y `Classification/{month}/{year}` conectando `TrashSummarySheet` como hoja inferior superpuesta y `FullscreenPhotoModal` como overlay modal, envolver la app en `CleanUpTheme`, y conectar `MainActivity` con solicitud de permiso de galería y `DeleteRequestLauncher`.

**Restricciones:**
- No crear una ruta de navegación separada para la papelera ni para el visor fullscreen.
- No contener lógica de negocio; solo declaración de rutas, paso de argumentos (`month`, `year`) y cableado de `AppContainer`.

**Criterios de verificación:**
- Navegar desde `Gallery` a `Classification` pasa `month` y `year` correctamente.
- Abrir y cerrar la papelera no provoca recomposición completa de `Gallery` ni pérdida del estado de `Classification`.
- `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug` pasa en verde.