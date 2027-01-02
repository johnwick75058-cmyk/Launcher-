# Kumkum Home — Design System (`DESIGN.md`)

**Target device:** Samsung Galaxy A33 (6.4 inch, `1080×2400`, `90Hz`), Android 8.0 (API 26)+, portrait only.
**Language:** English (India) — normal system English. No Hindi UI text.
**Aesthetic:** Classic, calm **iOS 18** home screen — minimal pink, flat soft translucent surfaces, hairline borders, soft shadows. **No heavy blur, no rim light, no refraction, and no glowing edges.**

---

## 1. Colour Palette

- **Background sky gradient:** Deep rose `#7A1E42` (top) → blush `#F9D3E0` (bottom), drawn across the 6 built-in minimal pink live wallpapers (default: **Blush Gradient**) or an optional gallery photo with a subtle veil for contrast.
- **Surfaces (flat translucent):** Soft translucent white-pink over wallpaper (`~25%` white for dock and App Library folders), hairline borders (`0.75–1dp` `#FFFFFF38`), gentle elevation shadows.
- **Accent heart pink:** `#E91E63` (~10% of screen max) — reserved for small actions, primary pill buttons, the Study pill dot, liquid hearts, and selected indicators.
- **Text hierarchy:**
  - White `#FFFFFF` on dark/gradient backgrounds and translucent surfaces over dark sky.
  - Deep rose `#5C1533` on light surfaces (never pink text on pink background).
  - Soft text shadow beneath icon labels and header numerals for legibility over every wallpaper.

---

## 2. Concentric Corners Rule

Every nested rounded container obeys both invariants strictly:

```text
inner radius = outer radius - padding - border width
inner radius >= outer radius / 2
```

Shared tokens in `ConcentricShape.kt`:
- **Floating dock pill:** `36dp` outer, `12dp` padding, `0.75–1dp` hairline border → `23dp` inner (`>= 18dp`).
- **App Library category folders:** `32dp` outer, `12dp` padding, `0.75dp` border → `19dp` inner (`>= 16dp`). Bottom-right `2×2` mini cluster: `16dp` outer, `4dp` padding → `11dp` mini icon radius.
- **Menus, sheets, cards (To Do, Reminders, From Vansh, Study, Add Apps, Settings):** `28dp` outer, `12–16dp` padding, `0.75–1dp` border → `14–15dp` inner (`>= 14dp`).
- **iOS pill buttons & search pills:** Height `50dp`, radius `25dp`.
- **App icon tiles:** Equal squircle size across home pages, dock, and App Library; corner radius `~22%` of tile size; flat (no box/tile behind icons).

---

## 3. Spacing, Grid & Touch Targets

- **Spacing scale:** `4dp` grid (`4 / 8 / 12 / 16 / 20 / 24 / 32dp`).
- **Screen side margin:** `20dp`.
- **Home grid:** `4` columns, rows computed dynamically from available height on `1080×2400` above the reserved dock area so no icon row ever clips or underlaps.
- **Menu rows:** `52dp` height with hairline `#FFFFFF33` separators.
- **Minimum touch target:** `48dp × 48dp` across buttons, `+`, close controls, and actions.

---

## 4. Typography

- **Family:** Single clean sans-serif family throughout.
- **Clock:** Large, thin numerals with **tabular figures** (`tnum`) so digits never jump when rolling.
- **Body / controls:** `14–16sp` (`16sp` medium on pill buttons and menu rows).
- **Icon labels:** `12sp` white, single line with soft shadow.
- **Category labels:** `14sp` white centred below every App Library folder including the last row.
- **Big message from Vansh:** `~34sp` inside a soft pink `28dp` card.

---

## 5. Components & Built-in Features

- **Buttons:** iOS pill (`50dp` height, `25dp` radius), flat fill, hairline border, `16sp` medium label. Primary: solid `#E91E63`, white text. Press scale `0.96` in `90ms` ease-out, critically-damped spring back. Disabled at `40%` opacity.
- **Dock:** Floating `4`-slot pill (`Phone`, `Messages`, `Camera`, `WhatsApp`), hides with slide down + fade (`250ms` ease-out) in App Library and category/modal sheets; returns on home pages.
- **Add Apps & first-run page:** First-run home pre-filled with `Phone`, `Messages`, `Camera`, `WhatsApp` (dock) and `Instagram`, `YouTube`, `Spotify`, `Gallery` (page 0); all other apps live in App Library. Edit Mode menu offers **Add Apps**, **Add Widget**, **Customise**, **Edit Wallpaper**, **Edit Pages**, and **Done**.
- **App Library (separate full screen):** Reached by swiping left past the last home page; scrolls vertically all the way to the bottom (dock hidden throughout). Pinned top `"App Library"` `25dp` search pill; `Suggestions` always filled to `3` large + `2×2` mini (`7` apps), followed by `Recently Added`, `Social`, `Utilities`, `Productivity & Finance`, `Photo & Video`, `Music`, `Study`, `Shopping`, `Games`, and `Other`. Swipe right or Back exits via reverse paging.
- **To-Do widget:** Four sizes — Small (`2×2`), Medium (`4×2`), Large (`4×4`), Extra Large (`4×5`) — resizable on the grid. Vertically scrollable inside the widget with a soft bottom-edge fade (no `"see more"` cut-off). `+` to add, liquid heart tick + single bounce + strikethrough, swipe to delete, drag handle to reorder. Large sizes show today's date and remaining count.
- **6 built-in minimal pink live wallpapers** (no image files, paused when screen off, backgrounded, or during page swipe): `Blush Gradient` (default), `Rose Petals`, `Shooting Stars`, `Pink Clouds`, `Heart Bubbles`, `Minimal Lines`, plus static **Gallery photo**.

---

## 6. Motion Tokens (90Hz-ready, zero linear animations)

Every animation is interruptible and uses ease-out or critically-damped spring curves — **no linear easing, no repeated wobbling**.

| Interaction | Spec |
|---|---|
| Page swipe | `1:1` finger tracking + subtle background parallax, critically-damped spring `~350ms` (no overshoot); dots crossfade `220ms` |
| Swipe up on home | Soft rubber-band vertical bounce only (no swipe-up search) |
| Dock hide / show | Slide down/up + fade `250ms` ease-out |
| App open / close | Icon scales up & fades into app (`300ms` ease-out); resume returns to icon (`280ms` ease-out) |
| Long-press menu | Scale `0.9 → 1.0` + fade `220ms` ease-out anchored at lifted icon (`1.08×` + shadow) |
| Folder / category sheet | Scale up (`280ms` ease-out), behind screen scales to `0.92` + dim; inner icons stagger `20ms` (`fade + scale 0.95 → 1.0`) |
| Icon press | Scale `0.92` in `90ms` ease-out, spring back |
| Edit mode jiggle | Calm `1.2°` slow rotation (`380ms` half-cycle ease-in-out) |
| Number roll | Only changed digits roll, `250ms` |
| Icon pack switch | Crossfade `200ms` |
| Skeleton placeholder | Exact card shape, crossfade `200ms` |
| To-Do tick & Study finish | Liquid rising heart fill + single soft bounce |
| Important-day border pulse | Slow `2s` hairline cycle (`1000ms` up/down) |
| Study timer end early | Hold-to-confirm `1s` (releasing early cancels) |
| Shooting stars | `900ms` streak every `6–10s` (`18–26s` in Study mode) |
| Study icon fade | `35%` opacity + slight desaturation; fades back in `400ms` |
