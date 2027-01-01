---
name: "CleanUp Design System"
description: "Refined, photo-first dark-only mobile design system with Obsidian Violet tokens for CleanUp on Kotlin/Compose Multiplatform."
---

## Overview

CleanUp is a fast, modern photo-cleaning app for Android and iOS where users review their photo library month by month via tactile swipe cards and move unwanted shots to the system trash (recoverable for 30 days). The visual direction is **Obsidian Violet**: a signature dark-only gallery aesthetic where deep obsidian-violet canvases (`#0E0B16`) and charcoal-plum cards (`#1A1528`, `#251E38`) let photography pop without glare, paired with luminous violet accents (`#A78BFA` / `#8B5CF6`) and crisp semantic **Keep** (jade green `#34D399`) and **Trash** (coral-red `#FB7185`) signals.

## Stitch Prototype Reference

- **Stitch Project:** https://stitch.google.com/projects/6792801010623017812
- **Design System Node:** `node_16253127193719391192`

| Screen | Stitch Node ID | SDD Task(s) |
|---|---|---|
| Gallery — Monthly Overview | `node_11442320227341849802` | `W3-01`, `W4-03` |
| Photo Classification — Active Swipe | `node_8936648180774512534` | `W3-03`, `W3-04`, `W3-05` |
| Fullscreen Photo Preview | `node_8052151170252256574` | `W3-03`, `W4-04` |
| Trash Bin — Expanded Bottom Sheet | `node_7479322813323795890` | `W3-06`, `W3-07` |
| Review Complete | `node_7949046912209831140` | `W3-03`, `W3-06` |
| Permission Required | `node_8922276316097217587` | `W3-02` |
| Global Trash Bin — Populated | `node_10710742497497424459` | `W4-04` |
| Global Trash Bin — Empty State | `node_16125815173247992202` | `W4-04` |

## Colors

CleanUp uses a unified **dark-only** palette anchored by **Obsidian Violet**:

- **Canvas & Surfaces:** Deep obsidian (`#0E0B16`) for the base canvas, charcoal-plum (`#1A1528`) for primary cards and bottom sheets, secondary plum (`#251E38`) for nested strips and interactive pills, and pure dark (`#05040A`) for fullscreen photo inspection.
- **Primary (`primary` / `primary-accent`):** Luminous violet (`#A78BFA` / `#8B5CF6`) for progress rings, primary CTAs, and active indicators, paired with `#0E0B16` ink on filled violet surfaces for high WCAG AA contrast.
- **Keep (`keep` / `keep-container`):** Jade green (`#34D399`) used exclusively for keep swipe overlays, keep action buttons, and 100% completion checkmarks.
- **Trash (`trash` / `trash-container`):** Coral-red (`#FB7185`) used exclusively for delete swipe overlays, trash badges, and destructive trash actions.

```yaml
colors:
  primary: "#A78BFA"
  on-primary: "#0E0B16"
  primary-accent: "#8B5CF6"
  primary-container: "#2E2252"
  on-primary-container: "#EDE9FE"
  secondary: "#C4B5FD"
  on-secondary: "#1A1528"
  secondary-container: "#251E38"
  on-secondary-container: "#EDE9FE"
  keep: "#34D399"
  on-keep: "#052E16"
  keep-container: "#064E3B"
  on-keep-container: "#A7F3D0"
  trash: "#FB7185"
  on-trash: "#2D060E"
  trash-container: "#4C0519"
  on-trash-container: "#FECDD3"
  error: "#FB7185"
  on-error: "#2D060E"
  error-container: "#4C0519"
  on-error-container: "#FECDD3"
  background: "#0E0B16"
  on-background: "#F5F3FF"
  surface: "#0E0B16"
  surface-container-lowest: "#05040A"
  surface-container-low: "#141020"
  surface-container: "#1A1528"
  surface-container-high: "#251E38"
  on-surface: "#F5F3FF"
  on-surface-variant: "#B8AECB"
  outline: "#9B8FB8"
  outline-variant: "#332A4D"
  scrim: "#05040A"
```

## Typography

CleanUp pairs **Instrument Sans** for crisp, modern headings and UI titles with **Alata** for calm, highly legible body copy and metadata, and **Source Code Pro** for tabular photo counters and storage metrics. Every numeric counter, percentage, and file size uses `tabular-nums` so values never jitter during swipes.

```yaml
typography:
  display-lg:
    fontFamily: "Instrument Sans"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Instrument Sans"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.4px
  headline-lg:
    fontFamily: "Instrument Sans"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Instrument Sans"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: -0.15px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Alata"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Alata"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-sm:
    fontFamily: "Source Code Pro"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile screens target a `390x844` viewport with a single-column fluid layout, `20px` horizontal page margins, and a strict `4px` / `8px` spacing grid. Vertical rhythm separates the top navigation bar, the primary focal area (monthly list or active photo card), and bottom safe-area controls cleanly without cramped edges.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
  page-margin: 20px
```

## Elevation & Depth

CleanUp uses **tonal surface layering** and subtle `1px` hairline borders (`outline-variant` `#332A4D`) rather than heavy drop shadows. Primary cards and bottom sheets sit on charcoal-plum `surface-container` (`#1A1528`) over the deep obsidian `surface` (`#0E0B16`), while summary strips and secondary controls step up to `surface-container-high` (`#251E38`) and fullscreen photo inspection drops to `surface-container-lowest` (`#05040A`).

## Shapes

Corner radii are generous and approachable, echoing rounded photo prints and tactile hardware controls. Photo thumbnails use `md` (`12px`), monthly list cards and primary action buttons use `lg` (`16px`), active swipe photo cards and modal bottom sheets use `xl` (`24px`), and circular action buttons, badges, and progress rings use `full` (`9999px`).

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp, tactile, and physics-informed. Swipe cards track finger velocity directly and snap or dismiss within `220ms`, while action buttons give immediate `100ms` scale/opacity feedback and the Trash Bin bottom sheet rises with a smooth decelerating curve (`260ms`).

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  card-dismiss:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  sheet-enter:
    duration: 260ms
    delay: 0ms
    timingFunction: cubic-bezier(0.16, 1, 0.3, 1)
  sheet-exit:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Language:** All user-facing UI copy is in **English**.
- **Tone of voice:** Calm, clear, and reassuring. Never alarmist about deleting photos—always remind users implicitly or explicitly that trashed items remain recoverable for 30 days.
- **Capitalisation:** Sentence case for explanations and subtitles; Title Case for screen titles (`Trash Bin`), month abbreviations (`Dec, 2026`), and action buttons (`Open Trash`, `Move to Trash`, `Recover All`, `Open Settings`).
- **Numbers & units:** Use `tabular-nums` for all counts and storage sizes (`6/249 photos • 367.5 MB`, `10 / 250`, `4.5 MB`, singular/plural aware: `1 photo` vs `6 photos`).
