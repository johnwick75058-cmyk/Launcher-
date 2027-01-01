# Kumkum Home — Design System (`DESIGN.md`)

A warm, calm, pink shooting-stars home screen designed for one person's Android phone. Every screen, menu, card, pill, and widget in Kumkum Home follows these rules exactly.

---

## 1. Colours

| Token | Hex | Role |
|---|---|---|
| Deep Rose | `#8E2A4E` | Sky zenith, rich warm backdrop, dark glass base |
| Blush Pink | `#F7C8D8` | Sky horizon, soft translucent glass warmth |
| Soft White | `#FFF7FA` | Primary text, borders, top rim highlights, light pills |
| Accent Heart Pink | `#E91E63` | Small actions only (~5% of screen): heart fill, study progress accent, tiny active markers |

- Warm gradient background from Deep Rose (`#8E2A4E`) at the top to Blush Pink (`#F7C8D8`) at the bottom.
- Accent Heart Pink (`#E91E63`) is reserved strictly for small focal elements so the screen stays soft and restful.

---

## 2. Concentric Corners

Every nested rounded container obeys both rules:

```text
inner radius = outer radius − padding − border width
inner radius >= outer radius / 2
```

Mismatched edges are treated as a bug. Shared metrics live in `ui/theme/ConcentricShape.kt` and are verified by `ConcentricShapeTest`:

| Surface | Outer | Padding | Border | Inner |
|---|---|---|---|---|
| Floating Dock | `28dp` | `12dp` | `1dp` | `15dp` (`>= 14dp`) |
| App Drawer → Search Pill | `40dp` | `16dp` | `1dp` | `23dp` (`>= 20dp`) |
| Search Pill → Clear Chip | `23dp` | `4dp` | `1dp` | `18dp` (`>= 11.5dp`) |
| Setup Card | `32dp` | `12dp` | `1dp` | `19dp` (`>= 16dp`) |
| Setup Button Inner Rim | `19dp` | `4dp` | `1dp` | `14dp` (`>= 9.5dp`) |
| Icon Context Menu | `24dp` | `8dp` | `1dp` | `15dp` (`>= 12dp`) |
| Edit Mode Menu | `28dp` | `8dp` | `1dp` | `19dp` (`>= 14dp`) |
| Modal Sheets (Settings, Pickers, Music, Pages) | `32dp` | `12dp` | `1dp` | `19dp` (`>= 16dp`) |
| Modal Sheet Inner Badge | `19dp` | `4dp` | `1dp` | `14dp` (`>= 9.5dp`) |
| Widget Cards & To Do Rows | `24dp` | `8dp` | `1dp` | `15dp` (`>= 12dp`) |
| Reminder / Vansh / Celebration Card | `28dp` | `12dp` | `1dp` | `15dp` (`>= 14dp`) |

---

## 3. Spacing, Grid & Touch Targets

- **4dp spacing grid**: `4dp`, `8dp`, `12dp`, `16dp`, `20dp`, `24dp`, `32dp` (defined in `Spacing`).
- **4-column icon grid**: Equal icon tile sizes per screen width, strictly **one-line** labels with soft shadow.
- **Touch targets**: Every interactive button, pill, close icon, tab, and badge has at least a **`48dp`** hit target.

---

## 4. Typography

- **One font family**: `FontFamily.SansSerif` across the entire app (clean system rendering, zero bundled font bloat).
- **Clock**: Thin (`FontWeight.Thin`), large (`76sp` normal / `52sp` compact).
- **Body text**: At least **`14sp`** everywhere.
- **Big message from Vansh**: **`34sp`** (`lineHeight 40sp`).
- **Tabular numbers**: All clocks, countdown rings, music minutes, and study totals use `fontFeatureSettings = "tnum"` so digits never jump horizontally.

---

## 5. Motion (Named With Numbers — Nothing Else)

Every transition is interruptible (grabbing mid-animation follows the finger). No animation runs longer than **`400ms`** except shooting stars (`900ms`) and the Important Day rim pulse (`2000ms`).

| Interaction | Spec |
|---|---|
| **Icon press** | Scale to `0.92` in `90ms`, spring back on release |
| **App drawer** | Spring `~300ms` (`damping 0.85, stiffness 420`), home scales to `0.96` and dims |
| **Page swipe** | Finger-tracked spring `~300ms`, sliding-pill page dots |
| **Skeleton placeholder** | Exact card/tile shape, crossfade `200ms` while icons/widgets load |
| **Number roll** | Only changed digits roll vertically, `250ms` |
| **Liquid heart fill** | Bottom-to-top rising wave fill (`280ms`) + one soft bounce (`120ms`) |
| **Sheet open** | Behind-screen scales to **`0.92`** with soft dim (`250ms`) |
| **Setup button** | Morphs into its own loader, then draws checkmark (`360ms`) |
| **Hold-to-confirm** | `1000ms` (`1 second`) continuous hold (Study pill early end); releasing early cancels |
| **Study fade** | Icons/widgets/dock fade to `0.35` alpha & muted saturation (`400ms`) and back (`400ms`) |
| **Shooting stars** | `900ms` diagonal streak every `6–10s` (`18–26s` during Study Mode), paused when screen off or backgrounded |
| **Reminder rim pulse** | Slow `2000ms` (`1000ms` reverse) gentle glow on active Important Day banner |

---

## 6. Frosted Pink Glass

- Frosted pink tint layered with **`1dp` light border** and a **soft top rim highlight**.
- **`RenderEffect` blur** (`API 31+`) is applied strictly to the **backdrop layer behind** dock, menus, pills, and cards — **never over text**.
- Below Android 12 (`API 26–30`), glass degrades gracefully to a warm translucent Soft White / Blush Pink sheen.
