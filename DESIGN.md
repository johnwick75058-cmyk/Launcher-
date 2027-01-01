# Kumkum Home — Design System (`DESIGN.md`)

An iPhone-inspired, calm, pink shooting-stars home screen designed for one person's Android phone. Every button, menu, card, pill, sheet, and icon tile in Kumkum Home follows these rules exactly.

---

## 1. Colour System (60 – 30 – 10)

| Share | Token | Value | Role |
|---|---|---|---|
| **60%** | Sky Gradient | Deep Rose `#7A1E42` (top) → Blush `#F9D3E0` (bottom) | Full-screen warm shooting-stars backdrop |
| **30%** | Glass Surfaces | `#FFF0F5` at `22%` opacity + `1dp` `#FFFFFF55` border | Dock, cards, pills, menus, sheets, App Library cards |
| **10%** | Accent Heart Pink | `#E91E63` | Small focal actions, primary CTA buttons, liquid heart fill, Study pill dot |

- **Text on dark / gradient / solid accent**: White `#FFFFFF` (with subtle shadow over sky).
- **Text on light glass / white pills**: Deep Rose `#5C1533`.
- **Contrast rule**: Never place pink text on a pink background.

---

## 2. Concentric Corners

Every nested rounded container obeys both invariants (verified by `ConcentricShapeTest`):

```text
inner radius = outer radius − padding − border width
inner radius >= outer radius / 2
```

Mismatched inner/outer corners are treated as a bug. Shared constants live in `ui/theme/ConcentricShape.kt`:

| Surface | Outer | Padding | Border | Inner |
|---|---|---|---|---|
| Floating Dock | `36dp` | `12dp` | `1dp` | `23dp` (`>= 18dp`) |
| Menus & Sheets | `28dp` | `8dp` / `12dp` | `1dp` | `19dp` / `15dp` (`>= 14dp`) |
| Cards (To Do, Reminders, Big Message, Study) | `28dp` | `16dp` | `1dp` | `14dp` (floored to `>= 14dp`) |
| App Library Category Card | `32dp` | `12dp` | `1dp` | `19dp` (`>= 16dp`) |
| App Library Mini Cluster → Mini Tile | `16dp` | `4dp` | `1dp` | `11dp` (`>= 8dp`) |
| Pill Buttons & Search Pills | `25dp` (`50dp` h) | `4dp` | `1dp` | `20dp` (`>= 12.5dp`) |
| Setup Card | `28dp` | `12dp` | `1dp` | `15dp` (`>= 14dp`) |
| Edit Mode Menu | `28dp` | `8dp` | `1dp` | `19dp` (`>= 14dp`) |

---

## 3. Buttons, Menus, Sheets & Cards

- **iOS Pill Buttons**: Height `50dp`, radius `25dp`, soft shadow, centred `16sp` Medium label.
  - Primary: solid Accent Heart Pink `#E91E63`, White `#FFFFFF` text.
  - Glass: `#FFF0F5` at `22%` opacity, `1dp` `#FFFFFF55` border, White `#FFFFFF` text (or Deep Rose `#5C1533` on solid light pills).
  - Press state: scale `0.96` in `90ms`, spring back. Disabled: `40%` opacity.
- **Menus & Sheets**: Radius `28dp`, glass fill, concentric corners. Menu rows `52dp` tall, `22dp` icons, `16sp` labels, hairline separators `#FFFFFF33`.
- **Cards (To Do, Reminders, Big Message)**: Radius `28dp`, padding `16dp`, height wraps content — no tall empty cards. To Do shows at most **3 tasks** plus an `"and X more"` line.
- **Spacing & Margins**: `4dp` spacing grid (`4`, `8`, `12`, `16`, `20`, `24`, `32`), screen side margin **`20dp`**, touch targets at least **`48dp`**.

---

## 4. Icon Tiles & Typography

- **Icon tiles**: Uniform equal size across home pages, dock, App Library, and Spotlight search. iOS squircle corner `~22%` of tile size (`iconCornerRadius(tileSize)`). Home/sheet labels: `12sp` White, one line, soft shadow.
- **Dock**: Pill radius `36dp`, padding `12dp`, concentric inner corners; dock icons match home icon tile size.
- **Font**: One family (`FontFamily.SansSerif`). Large thin clock (`76sp` normal / `54sp` compact) with **tabular numerals** (`fontFeatureSettings = "tnum"`). Category card labels `14sp` White centred. Big message from Vansh `34sp`. Body copy `>= 14sp`.

---

## 5. Motion (Named With Numbers — Nothing Else)

Everything is interruptible (grabbing mid-animation follows the finger). No animation exceeds `400ms` except shooting stars (`900ms`) and the Important Day rim pulse (`2000ms`).

| Interaction | Spec |
|---|---|
| **Page swipe** | Spring settle `~300ms`, sliding-pill page dots |
| **Icon press** | Scale `0.92` in `90ms`, spring back on release |
| **Button press** | Scale `0.96` in `90ms`, spring back on release |
| **Sheet / Spotlight open** | Behind-screen scale `0.92` + dim (`300ms` spring) |
| **Number roll** | Only changed digits roll vertically (`250ms`) |
| **Skeleton placeholder** | Exact card/tile shape, crossfade `200ms` |
| **Liquid heart fill** | Rising fill + one soft bounce (`280ms` + `120ms`) |
| **Hold-to-confirm** | `1000ms` (`1 second`) continuous hold; early release cancels |
| **Shooting stars** | `900ms` every `6–10s` (`18–26s` in Study Mode); paused on screen off, background, or page swipe |

---

## 6. Performance & Static Frosted Glass

- **Single sky Canvas**: Pre-baked static gradient + star field `ImageBitmap` blitted once per frame; shooting star streak draws only when active and idle.
- **Static blurred backdrop snapshot**: Downscaled sky snapshot blurred once on size/theme change and sampled behind dock, cards, menus, and sheets — **never recalculating GPU blur per frame**, and **never blurring over text**.
- **Pre-warmed icon cache**: Icon bitmaps decoded once off the UI thread into an LRU memory cache (`36 MB`), never decoded during paging.
