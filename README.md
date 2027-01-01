# CleanUp — Photo Cleaner (KMP + SDD)

[![CI](https://github.com/alexisv-275/CleanUp-SDD-App/actions/workflows/ci.yml/badge.svg)](https://github.com/alexisv-275/CleanUp-SDD-App/actions/workflows/ci.yml)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.4-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-Android_%7C_iOS-4285F4?logo=jetpackcompose&logoColor=white)
![Methodology](https://img.shields.io/badge/Workflow-Spec--Driven_Development-A78BFA)

A fast, photo-first mobile gallery cleaner built with **Kotlin Multiplatform**, **Compose Multiplatform**, and **Spec-Driven Development (SDD)**. Review your camera roll month by month with velocity-aware swipe gestures, stage unwanted photos in an in-app trash bin, and reclaim storage safely.

> **Try it on Android:** Download the latest APK directly from [**GitHub Releases**](https://github.com/alexisv-275/CleanUp-SDD-App/releases/latest).

---

## Key Features

- **Monthly Gallery Overview:** Automatically groups local photos chronologically by month/year with progress rings, reviewed counts, storage size, and pending trash badges.
- **Tactile Swipe Classification:** Velocity-aware horizontal swipe (`VelocityTracker` + haptic feedback), subtle card-stack peek, `Undo` history, and alternative action buttons.
- **Fullscreen Photo Inspection:** Tap any photo (in the card stack or inside the Trash Bin) for an uncropped full-bleed preview on `#05040A`.
- **Two-Stage Safety Trash Flow (`KEEP → PENDING_DELETE → IN_TRASH`):**
  - **Per-Month Pull-Up Review Sheet:** Swiping left stages photos inside the active month (`PENDING_DELETE`); tapping **Send to Trash Bin** moves them into CleanUp's internal Trash Bin (`IN_TRASH`) and completes the month.
  - **Global Trash Bin:** Dedicated screen from the main header showing all `IN_TRASH` photos across months, with per-photo recovery, `Recover All`, and permanent deletion (`MediaStore.createDeleteRequest` / `PHPhotoLibrary`).
- **Offline Progress Persistence:** Every decision is persisted immediately with **SQLDelight** so you can pause and resume any month anytime.
- **Obsidian Violet Design System:** Unified dark-only visual identity prototyped in Google Stitch and mapped 1:1 to Compose theme tokens.

---

## Screenshots

<!-- Reemplaza los placeholders con tus capturas reales (ej. docs/Disenio/screenshots/...) -->
| Gallery Overview | Swipe Classification | Global Trash Bin |
| :---: | :---: | :---: |
| *(Add screenshot)* | *(Add screenshot)* | *(Add screenshot)* |

---

## Discovery & Story Mapping

Before writing code, the MVP scope was mapped using **User Story Mapping** to break down the core user journey (*Explore Gallery → Classify Photos → Review & Empty Trash → Manage Global Trash*) into prioritized user stories.

<!-- Agrega aquí las capturas de tu Story Mapping (ej. ![Story Mapping](docs/Requisitos/story-mapping.png)) -->
> _[Space reserved for Story Mapping captures]_

---

## How This Project Uses Spec-Driven Development (SDD)

Instead of ad-hoc prompting or unstructured coding, every feature in this repository follows a traceable **SDD pipeline** verified by automated unit tests and CI:

```mermaid
flowchart LR
    A["Story Mapping"] --> B["Requirements (EARS)"]
    B --> C["Tech Design + Stitch DESIGN.md"]
    C --> D["Waves 0–4 Tasks"]
    D --> E["Implementation + Unit Tests"]
    E --> F["Impact Report + CI (Android & iOS)"]
```

### SDD Documentation Map

| Phase | Artifact | What it covers |
| :--- | :--- | :--- |
| **1. Requirements** | [RequisitosReviewed.md](docs/Requisitos/RequisitosReviewed.md) | 4 Activities & User Stories written in **EARS** syntax (`REQ-*` IDs). |
| **2. Architecture** | [Disenio.md](docs/Disenio/Disenio.md) | KMP layers, `MediaStore` / `PHPhotoLibrary` contracts, memory/Coil strategy, SQLDelight schema, DI, and CI. |
| **2b. Visual System** | [DESIGN.md](docs/Disenio/DESIGN.md) | **Obsidian Violet** tokens exported from Stitch + 1:1 traceability (`Stitch Node → SDD Task`). |
| **3. Execution Waves** | [Oleada 0](docs/Tareas/Oleada0.md) · [Oleada 1](docs/Tareas/Oleada1.md) · [Oleada 2](docs/Tareas/Oleada2.md) · [Oleada 3](docs/Tareas/Oleada3.md) · [Oleada 4](docs/Tareas/Oleada4.md) | Scoped, parallelizable task specs with explicit file ownership, constraints, and verification criteria. |
| **4. Traceability** | [PROGRESO.md](docs/Progreso/PROGRESO.md) · [Impact Reports](docs/Impacto/) | Wave-level progress checklist and impact summaries (`Oleada1`–`Oleada4`). |

---

## Architecture & Tech Stack

About **85–90% of the codebase lives in `shared/src/commonMain`** (UI, navigation, ViewModels, domain models, SQLDelight queries, and unit tests), with thin platform adapters in `androidMain` and `iosMain`.

```text
Compose Multiplatform UI (commonMain, Obsidian Violet theme)
        │  StateFlow<UiState> (UDF)
   ViewModels (Gallery, Classification, TrashSummary, GlobalTrash)
        │  Constructor DI (AppContainer)
   Repositories & Contracts (GalleryRepository, PhotoDeleter, PhotoStatusRepository)
        ├── androidMain → MediaStore (createTrashRequest / createDeleteRequest) + AndroidSqliteDriver
        └── iosMain     → PHPhotoLibrary / PHAsset + NativeSqliteDriver
```

- **UI & Navigation:** Compose Multiplatform, Material 3, Navigation Compose, Coil 3.
- **Persistence:** SQLDelight 2 (`photo_status.sq` with in-memory SQLite host tests).
- **Quality & CI:** `commonTest` + `androidHostTest` unit tests for all ViewModels and SQLDelight queries; GitHub Actions verifies **Android unit tests + debug APK** (`ubuntu-latest`) and **iOS Simulator KMP compilation** (`macos-latest`) on every push.

---

## Running Locally

### Android
```bash
# Run shared unit tests (ViewModels + SQLDelight in-memory DB)
./gradlew :shared:testAndroidHostTest

# Assemble debug APK
./gradlew :androidApp:assembleDebug
```
The generated APK is located at `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

### iOS (macOS + Xcode)
Open [`iosApp/iosApp.xcodeproj`](iosApp/iosApp.xcodeproj) in Xcode and run on a simulator or device.
