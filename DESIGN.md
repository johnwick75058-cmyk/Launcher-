# Kumkum Home — Design System (`DESIGN.md`)

A calm, classic **iOS 18**-inspired pink home-screen launcher designed for one person's Android phone. Surfaces are flat, soft, and translucent with thin hairline borders and gentle shadows.

---

## 1. Colours

| Role | Value | Usage |
|---|---|---|
| Sky Gradient | Deep Rose `#7A1E42` (top) → Blush `#F9D3E0` (bottom) | Default backdrop & minimal live wallpapers |
| Translucent Dock & Folders | `#FFFFFF` at `~25%` opacity (`#40FFFFFF`) | Flat translucent dock, folders, cards, App Library tiles |
| Modal Menus & Sheets | Deep Rose `#E63C1124` (flat translucent) | High-contrast context menus, Settings, pickers, category sheets |
| Hairline Borders | `#FFFFFF` at `22%` opacity (`#38FFFFFF`) | Thin `0.75–1dp` outlines, menu separators (`#33FFFFFF`) |
| Accent Heart Pink | `#E91E63` | Small use only: primary buttons, liquid heart fill, Study dot |
| Text | White `#FFFFFF` on dark/sky/accent; Deep Rose `#5C1533` on white pills | Never place pink text on a pink background |

---

## 2. Concentric Corners

Every nested rounded container obeys both invariants (verified by `ConcentricShapeTest`):

```text
inner radius = outer radius − padding − border width
inner radius >= outer radius / 2
```

| Surface | Outer | Padding | Border | Inner |
|---|---|---|---|---|
| Floating Dock | `36dp` | `12dp` | `1dp` | `23dp` (`>= 18dp`) |
| Menus & Sheets | `28dp` | `8dp` / `12dp` | `1dp` | `19dp` / `15dp` (`>= 14dp`) |
| Cards (To Do, Reminders, Big Message, Study) | `28dp` | `16dp` | `1dp` | `14dp` (floored to `>= 14dp`) |
| App Library Category Card | `32dp` | `12dp` | `1dp` | `19dp` (`>= 16dp`) |
| App Library Mini Cluster → Mini Tile | `16dp` | `4dp` | `1dp` | `11dp` (`>= 8dp`) |
| Setup Card | `28dp` | `12dp` | `1dp` | `15dp` (`>= 14dp`) |
| Edit Mode Menu | `28dp` | `8dp` | `1dp` | `19dp` (`>= 14dp`) |

---

## 3. Surfaces, Buttons, Menus & Icons

- **Flat iOS 18 surfaces**: Soft translucent fills, hairline borders, and gentle elevation shadows. No blur passes, no rim lighting, no specular shine, and no glowing edges.
- **Icons**: Classic iOS squircle (`~22%` corner radius), **flat** with **no tile or frame behind them**. Labels are `12sp` White, one line, soft drop shadow. Dock icons match home grid tile size.
- **Buttons**: Simple iOS 18 rounded rectangles (`14dp` radius, `50dp` height), flat fills, `16sp` Medium centred label. Primary button is solid `#E91E63` with `#FFFFFF` text. Press scale `0.96` in `90ms` (ease-out), spring back. Disabled at `40%` opacity.
- **Menus & Sheets**: Flat translucent `28dp` rounded containers. Menu rows are `52dp` tall with `22dp` icons, `16sp` labels, and `#FFFFFF33` hairline separators.
- **Cards**: `28dp` radius, `16dp` padding, wrap-content height. To Do displays at most **3 tasks** plus an `"and X more"` line.
- **Spacing**: `4dp` grid (`4`, `8`, `12`, `16`, `20`, `24`, `32`), `20dp` screen side margin, minimum `48dp` touch targets.
- **Typography**: One family (`FontFamily.SansSerif`). Thin large clock with tabular numerals (`tnum`). Category labels `14sp` White. Body copy `>= 14sp`. Big message `34sp`.

---

## 4. Motion (iOS 18 Curves — No Linear Easing)

Every animation is interruptible and follows the finger. Curves use critically-damped springs or ease-out — never linear, and never more than one gentle settle.

| Interaction | Spec |
|---|---|
| **Page swipe** | 1:1 finger tracking + subtle wallpaper parallax (`~0.12x`); critically-damped spring settle (`damping 1.0, stiffness 380`, `~350ms`, zero wobble). Page dots **crossfade** (`220ms`, ease-out). |
| **Dock show / hide** | Slides down and fades out (`250ms`, ease-out) when entering App Library, menus, or sheets; slides up + fades back on home pages. |
| **App open / close** | Shared-element zoom: icon scales up and fades out (`300ms`, ease-out); resuming zooms gently back to the icon position (`280ms`, ease-out). |
| **Long-press menu** | Scales `0.9 → 1.0` with fade (`220ms`, ease-out), anchored near the icon. Background dims softly while the icon lifts (`1.08×`) with soft shadow. |
| **Edit mode jiggle** | Slow, subtle `1.2°` rotation (`~380ms` ease-in-out half-cycle). |
| **Folder / category open** | Scales smoothly up to sheet area (`280ms`, ease-out); icons stagger in with `20ms` delay each (`fade + scale 0.95 → 1.0`). |
| **Button / icon press** | Button `0.96` (`90ms`), icon `0.92` (`90ms`), spring back. |
| **Number roll** | Only changed digits roll vertically (`250ms`, ease-out). |
| **Heart fill / Hold-to-end** | Rising fill + one soft bounce; `1000ms` ease-out hold-to-end (Study pill). |

---

## 5. Built-in Minimal Pink Live Wallpapers

Six lightweight vector/gradient wallpapers plus **Gallery Photo** (default: **Blush Gradient**):

1. **Blush Gradient** — soft pink gradient breathing very slowly.
2. **Rose Petals** — a few soft petals drifting down gently.
3. **Shooting Stars** — deep rose sky, tiny stars, occasional shooting star.
4. **Pink Clouds** — soft pink cloud shapes drifting sideways very slowly.
5. **Heart Bubbles** — tiny translucent hearts rising slowly, sparse.
6. **Minimal Lines** — clean light pink with thin white curved lines, almost still.

All live motion pauses automatically when the screen is off or another app is open, and shifts softly with horizontal parallax during page swipes.
