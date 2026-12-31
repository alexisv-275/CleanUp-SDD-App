# Fase 3 — Tareas: Oleada 0 (Setup, Tema e Infraestructura)

## Contexto
Esta oleada prepara la base técnica y visual del repositorio antes de implementar la lógica de negocio y las pantallas: dependencias KMP (SQLDelight, Coil 3, Navigation Compose, Coroutines), permisos nativos en Android e iOS, el tema oscuro único **Obsidian Violet** derivado de [DESIGN.md](../Disenio/DESIGN.md), y la verificación automática en GitHub Actions.

---

## TAREA W0-01 — Dependencias KMP y plugins en Gradle

**Rol:** Eres un ingeniero Kotlin Multiplatform especializado en configuración Gradle y Version Catalogs.

**Archivos a tocar:**
- `gradle/libs.versions.toml` (editar)
- `shared/build.gradle.kts` (editar)
- `build.gradle.kts` (editar si requiere declarar plugins `apply false`)

**Tarea:** Agregar y configurar las dependencias requeridas por el diseño técnico:
- **SQLDelight** (plugin + `runtime`, `coroutines-extensions`, `android-driver`, `native-driver`, bloque `sqldelight { databases { create("CleanUpDatabase") { ... } } }`).
- **Coil 3** (`coil-compose` y soporte KMP para cargar URIs locales de galería).
- **Navigation Compose Multiplatform** (`org.jetbrains.androidx.navigation:navigation-compose`).
- **Material Icons Extended** (`compose.materialIconsExtended`) y **`kotlinx-coroutines-core` / `kotlinx-coroutines-test`** para `commonMain` y `commonTest`.

**Restricciones:**
- No cambiar los namespaces ni targets (`android`, `iosArm64`, `iosSimulatorArm64`) ya existentes.
- Mantener todas las versiones centralizadas en `gradle/libs.versions.toml`.

**Criterios de verificación:**
- `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug` sincroniza y compila sin errores.

---

## TAREA W0-02 — Permisos nativos de galería (Android e iOS)

**Rol:** Eres un desarrollador móvil multiplataforma (Android / iOS).

**Archivos a tocar:**
- `androidApp/src/main/AndroidManifest.xml` (editar)
- `iosApp/iosApp/Info.plist` (editar)

**Tarea:** Declarar los permisos necesarios para leer la galería multimedia:
- **Android:** `READ_MEDIA_IMAGES` (API 33+) y `READ_EXTERNAL_STORAGE` con `android:maxSdkVersion="32"`.
- **iOS:** `NSPhotoLibraryUsageDescription` con texto claro en inglés explicando que CleanUp organiza fotos por mes localmente en el dispositivo.

**Restricciones:**
- No agregar permisos innecesarios (no solicitar cámara, ubicación ni almacenamiento general `MANAGE_EXTERNAL_STORAGE`).

**Criterios de verificación:**
- Ambos manifiestos son válidos y `:androidApp:assembleDebug` compila sin advertencias de manifiesto.

---

## TAREA W0-03 — Sistema de diseño Obsidian Violet (`ui/theme/`)

**Rol:** Eres un desarrollador Compose Multiplatform especializado en Design Systems.

**Referencia visual:** [DESIGN.md](../Disenio/DESIGN.md) (Stitch `node_16253127193719391192`).

**Archivos a tocar:**
- `shared/src/commonMain/kotlin/ui/theme/Color.kt` (crear)
- `shared/src/commonMain/kotlin/ui/theme/Type.kt` (crear)
- `shared/src/commonMain/kotlin/ui/theme/Shape.kt` (crear)
- `shared/src/commonMain/kotlin/ui/theme/Spacing.kt` (crear)
- `shared/src/commonMain/kotlin/ui/theme/CleanUpTheme.kt` (crear)

**Tarea:** Implementar 1:1 los tokens del tema oscuro único **Obsidian Violet**:
- Colores exactos (`#0E0B16` background, `#1A1528` surfaceContainer, `#251E38` surfaceContainerHigh, `#05040A` surfaceContainerLowest, `#A78BFA`/`#8B5CF6` primary, `#34D399` keep, `#FB7185` trash, `#F5F3FF` onSurface, `#B8AECB` onSurfaceVariant, `#332A4D` outlineVariant).
- `LocalCleanUpColors` (`CompositionLocal`) para acceder a tokens semánticos (`keep`, `keepContainer`, `trash`, `trashContainer`, `surfaceLowest`, `outlineVariant`).
- Tipografía con `fontFeatureSettings = "tnum"` (`tabular-nums`) para contadores y tamaños.
- Radios (`12.dp`, `16.dp`, `24.dp`, `CircleShape`) y espaciados (`pageMargin = 20.dp`, grilla `4/8/12/16/24/32 dp`).

**Restricciones:**
- No incluir modo claro; `CleanUpTheme` siempre aplica el esquema oscuro **Obsidian Violet**.
- Cero dependencias de `android.*` o `platform.*`.

**Criterios de verificación:**
- `:shared` compila en `commonMain` y `CleanUpTheme` es consumible desde `App.kt` y previews.

---

## TAREA W0-04 — Workflow CI en GitHub Actions

**Rol:** Eres un ingeniero DevOps / CI especializado en Kotlin Multiplatform.

**Archivos a tocar:**
- `.github/workflows/ci.yml` (crear)

**Tarea:** Crear un pipeline ligero que corra en `push` y `pull_request` sobre `main`:
1. **Job `android-verify` (`ubuntu-latest`):** configura JDK 17 + caché Gradle y ejecuta `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug`.
2. **Job `ios-compile` (`macos-latest`):** configura JDK 17 + caché Gradle y ejecuta `./gradlew :shared:compileKotlinIosSimulatorArm64` para validar que `commonMain` + `iosMain` compilan sin errores en macOS.

**Restricciones:**
- Mantener el workflow mínimo, rápido y sin secretos externos requeridos.

**Criterios de verificación:**
- YAML válido y listo para ejecutarse en GitHub Actions al hacer push.
