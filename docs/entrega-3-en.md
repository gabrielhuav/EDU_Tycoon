# Technical Dossier & Verification Index — Delivery 3 (Next-Gen Update)

> 🌐 **Language / Idioma:** [Versión en Español (entrega-3.md)](entrega-3.md) | **English**  
> **Institution:** Instituto Politécnico Nacional (IPN)  
> **Academic Unit:** Escuela Superior de Cómputo (ESCOM)  
> **Program:** B.S. in Computer Systems Engineering (Plan 2020)  
> **Course:** Native Mobile Application Development  
> **Project:** EduTycoon — Polytechnic Campus Management  
> **Team Fork Repository:** https://github.com/JulioCesarCaballero/EDU_Tycoon  
> **Delivery 3 Branches:**  
> 1. `feature/interactive-building-income` (Advanced coin collection flight + Interactive top HUD bar)  
> 2. `feature/vice-city-easter-egg-theme` (Vice City / GTA VI Easter Egg theme + BuckMe currency)  
> 3. `next-gen-campus-rework` (60 FPS rendering fix, 1:1 drag/fling physics & *The Sims 3* mobile-inspired map rework)

---

## 1. Executive Summary & Branch Registry

This delivery upgrades **EduTycoon** across three clean, purpose-driven branches following the course's official workflow (one branch per feature, granular English Conventional Commits, headless JUnit 4 unit tests, and green `assembleDebug` Android builds):

| Phase | Branch | Local Commits | Core Scope | CI Status (`:core:test` + `assembleDebug`) |
| :---: | :--- | :--- | :--- | :---: |
| **Phase 1** | `feature/interactive-building-income` | `cb2a986`, `8ad6cc3` | Bubble pop effect + flying coins arcing into the top-left HUD balance with bounce impact, progressive counter, and clickable Money / Students / Reputation HUD bar. | ✅ 100% Pass |
| **Phase 2** | `feature/vice-city-easter-egg-theme` | `f68d596`, `be79325`, `12b249b` | Secret *Vice City / GTA VI* Easter Egg theme automatically triggered by player name (`Jason Duval` / `Lucia Caminos`), Miami sunset palette across the UI, **BuckMe** icon/coins/bubbles, and themed students icon. | ✅ 100% Pass |
| **Phase 3** | `next-gen-campus-rework` | `1b30a8c`, `87d65ef`, `506256c` | Root-cause fix for zoom-out FPS drops and sluggish dragging, elimination of black background void with expanded green terrain, *Sims 3* mobile-inspired campus rework, and Vice City gradient grass exclusive to the Easter Egg. | ✅ 100% Pass |

---

## 2. Detailed Technical Breakdown by Branch

### 🔹 Branch 1: `feature/interactive-building-income` — Animated Coin Flight & Interactive Top HUD

#### A. Multi-Stage Coin Collection Animation (`CoinCollectionAnimator.kt` + `ProgressiveMoneyCounter`)
1. **Bubble Pop Burst:** Tapping a ready revenue bubble triggers `coin.wav` audio feedback and renders an expanding luminous ring in world space (`0.28s`).
2. **Floating Revenue Caption (`+$X`):** Displays the collected amount rising directly above the building.
3. **Caption-to-Coins Flight (World → Stage):** At `0.42s` (before the caption finishes fading), the world coordinates are projected into Scene2D `Stage` coordinates (`camera.project()` → `stage.viewport.unproject()`), spawning **6–10 rotating coin sprites** that travel along quadratic Bézier curves straight into the center of the top-left **Money** box.
4. **Bounce Impact & Exact Progressive Count-Up:** `GameState.dinero` is credited atomically on tap (protecting saves and immediate purchases), while `ProgressiveMoneyCounter` holds the in-flight visual delta and increments the HUD display as each coin lands, firing an elastic bounce (`scale 1.0 → 1.16 → 0.95 → 1.0`) until it lands on the exact final total.

#### B. Redesigned Interactive Top-Left HUD Bar (`TopHudBar.kt` + `HudMetricWindows.kt`)
The top-left HUD is reorganized into sleek rounded metric pills alongside the existing school cycle bar and speed toggle (`1x / 2x / PAUSA`). Each metric pill is **individually clickable**:
* **Money (`MoneyInfoWindow`):** Coin icon + animated balance. Opens a scrollable breakdown covering current balance, how coins work and are earned in EduTycoon, tips to maximize income, a live **session coin history** (`CoinHistoryManager` tracking collections, purchases, upgrades, events, and decisions), and at the very bottom after scrolling down, the exact required message:
  > *"Si quieres más monedas, contacta al administrador, o, a HerMosso."*
* **Students (`StudentsInfoWindow`):** People icon + active student count. Explains student mechanics (`baseAlumnos × level`), income generation per student (`$100` per building cycle), and a live per-building breakdown.
* **Reputation (`ReputationInfoWindow`):** Reactive rounded progress bar with dynamic range coloring:
  * **0% – 30%:** Red (`#E53935`) — Low Reputation.
  * **31% – 60%:** Yellow (`#FBC02D`) — Fair / Medium Reputation.
  * **61% – 100%:** Green (`#43A047`) — High / Good Reputation.  
  Clicking opens a scrollable guide explaining its formula (`building progress + decision bonus`), how it rises and drops, its goal, and strategic benefits.

---

### 🔹 Branch 2: `feature/vice-city-easter-egg-theme` — Vice City / GTA VI Easter Egg Theme

* **Secret Auto-Activation (No Manual Settings Toggle):** There is no theme selector anywhere in menus or settings. `ThemeManager.esNombreEasterEgg()` strips accents/diacritics (`Normalizer.Form.NFD`), normalizes casing and extra whitespace, and activates automatically when entering **`Jason Duval`** or **`Lucia Caminos`** as the player name on New Game (and persists automatically when loading saved slots via `GameState.nombreJugador` without altering the Room database schema). Starting a new game with any other name resets cleanly to the default IPN theme.
* **Official Miami / Vice City Palette (`ThemeManager.VICE_CITY_PALETTE`):**

| Color Token | Hex Code | UI Role |
| :--- | :---: | :--- |
| **Ocean Black** | `#0D0221` | Deep modal window surfaces, pixel button borders, and building shadows |
| **Deep Violet** | `#3B146B` | Top HUD panel base, gradient start, and sky/terrain clear color |
| **Neon Purple** | `#7B208F` | HUD metric pills, pressed button tint, and sunset transition |
| **Magenta** | `#C9349B` | `VisWindow` neon borders, `DialogoActor` frame, and upper button gradient |
| **Coral Pink** | `#F36A78` | Interactive button accents, menu icon tint, and bubble pop burst |
| **Coral** | `#F87572` | Warm transition bridging pink and orange in sunset gradients |
| **Miami Peach** | `#FF9B55` | Button hover state and warm coastal glow |
| **Warm Yellow** | `#FFB458` | Window titles, money balance text, `+$X` captions, and map labels |
| **Vice Blue** | `#00D2FF` | High-contrast highlights, bubble income labels, and unpurchased lot borders |

* **Scope & HUD Integration:**
  * Styles `Bienvenida`, `SeleccionPartida`, `PartidasGuardadas`, `DialogoActor`, `PauseMenuWindow`, `StatsWindow`, `BuildingInfoWindow`, `DecisionEventWindow`, `SaveSelectionWindow`, `HudMetricWindows`, and `GameScreen` toasts.
  * In the HUD and gameplay world: the **top-bar money icon**, the **flying coins**, and the **floating collectible building bubbles** all switch to **BuckMe** (`icon_buckme.png`); the **students icon** switches to the themed Vice City gradient icon (`icon_students_vice.png`); and the **reputation progress bar** remains identical to Phase 1.

---

### 🔹 Branch 3: `next-gen-campus-rework` — 60 FPS Fix, Fluid Drag & *The Sims 3* Style Rework

#### Root-Cause Diagnosis vs. Implemented Engineering Fix

| Observed Issue (Before) | Root Technical Cause | Implemented Solution (After) |
| :--- | :--- | :--- |
| **Severe FPS drop on zoom-out** | `Mapa_General.tmx` is a **500×500 = 250,000-cell grid** (98.8% flat grass) backed by a `columns="0"` tileset of 100 individual PNG textures. At max zoom-out, `IsometricTiledMapRenderer` iterated ~40,000–65,000 tiles/frame causing massive OpenGL texture switches and flushes. | `OptimizedCampusRenderer` replaces brute-force rendering with **1 repeating mipmapped grass quad** + a spatial chunk grid (`CampusSpatialIndex`) rendering only the **~2,977 visible road tiles** sorted by texture inside a `SpriteBatch(4096)`. |
| **Sluggish, heavy dragging** | `camera.position.lerp(targetCameraPos, 0.2f)` was frame-rate dependent (6× slower at 10 FPS than at 60 FPS), lacked 1:1 finger tracking, and had no `fling` inertia. | `MapCameraController` applies **instant 1:1 finger panning** calibrated to `(viewport * zoom) / screenPx` plus **exact analytical fling inertia** (`(1 - e^{-k·Δt}) / k`), identical at any frame rate. |
| **Black void around campus** | Solid black `clearScreen(0,0,0,1)`, off-map initial camera `(-436, 1360)`, and zero boundary clamping. | Expanded green terrain far beyond playable bounds, terrain-matched `clearScreen`, centered campus spawn `(15320, 4200)`, and strict camera clamping. |
| **Small, flat-looking buildings** | `ESCALA = 1.1f`, zoom-out downscale `0.72f`, and 2048×2048 PNGs loaded without mipmaps (GPU cache thrashing & aliasing). | `ESCALA = 1.42f`, removed zoom-out shrinking, **enabled mipmaps** (`MipMapLinearLinear`), soft contact shadows, *Sims 3*-style white picket fences around purchased lots, and single-atlas varied trees/bushes (cypresses, leafy trees, autumn trees, shrubs). |
| **Vice City exclusive terrain** | Grass remained standard green during the Easter Egg. | When `ThemeManager.isViceCity` is active, renders a continuous **Vice City diagonal gradient** layered with a tileable semi-transparent **organic grass-blade overlay**, keeping all buildings, roads, fences, and trees intact. |

---

## 3. Visual Flat-Asset Matrix & Detailed Report (Standalone PNG / JPG / Audio / Procedural Assets)

Every standalone flat graphic and audio asset integrated into these three branches is cataloged below with individual previews and technical specifications:

### 3.1 Summary Matrix of Integrated Flat Assets

| Preview | Asset / File Path | Format & Resolution | Branch / Theme | Role & Applied Animation |
| :---: | :--- | :---: | :---: | :--- |
| <img src="../assets/bubble_coin.png" width="64" alt="Golden coin bubble" /> | **Floating Bubble & Flying Coin (Default)**<br>`assets/bubble_coin.png` | Transparent PNG<br>128×128 px | Phase 1<br>(Default Theme) | Interactive floating bubble above buildings (sinusoidal bobbing + scale pulse) and rotating flying coins traveling along Bézier arcs to the HUD. |
| <img src="../assets/ui/icon_coin.png" width="64" alt="HUD coin icon" /> | **Top HUD Money Icon (Default)**<br>`assets/ui/icon_coin.png` | Transparent PNG<br>128×128 px | Phase 1<br>(Default Theme) | Clean currency icon inside the clickable top-left Money pill; bounces (`1.0→1.16→1.0`) as each flying coin lands. |
| <img src="../assets/ui/icon_students.png" width="76" alt="HUD students icon" /> | **Top HUD Students Icon (Default)**<br>`assets/ui/icon_students.png` | Transparent PNG<br>128×73 px | Phase 1<br>(Default Theme) | Visual student indicator inside the clickable Students pill (soft cyan Scene2D tint). |
| <img src="../assets/ui/reputation_bar_low.png" width="110" alt="Rep Low" /><br><img src="../assets/ui/reputation_bar_mid.png" width="110" alt="Rep Mid" /><br><img src="../assets/ui/reputation_bar_high.png" width="110" alt="Rep High" /> | **Reactive Reputation Bar States**<br>`assets/ui/reputation_bar_*.png` | Transparent PNG<br>180×36 px | Phase 1<br>(All Themes) | Reactive Reputation progress bar states: Red (`0–30%`), Yellow (`31–60%`), and Green (`61–100%`). |
| <img src="../assets/themes/vice_city/icon_buckme.png" width="64" alt="BuckMe Vice City icon" /> | **BuckMe Currency / Logo (Vice City)**<br>`assets/themes/vice_city/icon_buckme.png` | Transparent PNG<br>128×128 px | Phase 2<br>(Easter Egg) | Replaces the top-bar Money icon, **flying coins**, and **floating building revenue bubbles** when the Vice City theme is active. |
| <img src="../assets/themes/vice_city/icon_students_vice.png" width="76" alt="Vice City students icon" /> | **Vice City Gradient Students Icon**<br>`assets/themes/vice_city/icon_students_vice.png` | Transparent PNG<br>128×73 px | Phase 2<br>(Easter Egg) | Replaces the HUD Students icon in Vice City games with clean transparent edges and violet→magenta→coral→gold shading. |
| <img src="../assets/themes/vice_city/bg_vice_gradient.jpg" width="84" alt="Vice City sunset gradient" /> | **Vice City Sunset Gradient**<br>`assets/themes/vice_city/bg_vice_gradient.jpg` | Optimized JPG<br>640×384 px | Phase 2<br>(Easter Egg) | Atmospheric menu overlay (`Bienvenida`, `SeleccionPartida`, `PartidasGuardadas`) and intro dialog backdrop once the Easter Egg triggers. |
| <img src="../assets/campus_rework/grass_sims3.png" width="64" alt="Sims 3 Grass" /> | **Organic *Sims 3* Grass Tile**<br>`assets/campus_rework/grass_sims3.png` | Seamless PNG<br>256×256 px | Phase 3<br>(Default Theme) | Mipmapped repeating grass texture loaded by `OptimizedCampusRenderer` (1 draw call covering the entire expanded terrain). |
| <img src="../assets/campus_rework/grass_vice_city.png" width="64" alt="Vice City Grass" /> | **Vice City Gradient Grass**<br>`assets/campus_rework/grass_vice_city.png` | PNG<br>256×256 px | Phase 3<br>(Vice City) | Diagonal Miami sunset gradient terrain with organic grass grain loaded exclusively during Easter Egg sessions. |
| <img src="../assets/campus_rework/tree_cypress.png" width="52" alt="Cypress" /> <img src="../assets/campus_rework/tree_leafy.png" width="52" alt="Leafy Tree" /> | **Cypress & Leafy Campus Trees**<br>`assets/campus_rework/tree_cypress.png`<br>`assets/campus_rework/tree_leafy.png` | Transparent PNG<br>128×160 px | Phase 3<br>(*Sims 3* Rework) | Standalone mipmapped green foliage sprites with ground shadows rendered via chunk culling. |
| <img src="../assets/campus_rework/tree_autumn.png" width="52" alt="Autumn Tree" /> <img src="../assets/campus_rework/bush_flowers.png" width="52" alt="Flowering Bush" /> | **Autumn Tree & Flowering Bush**<br>`assets/campus_rework/tree_autumn.png`<br>`assets/campus_rework/bush_flowers.png` | Transparent PNG<br>128×160 px | Phase 3<br>(*Sims 3* Rework) | Golden-amber autumn trees and flowering bushes placed outside roads and building lots. |
| <img src="../assets/campus_rework/fence_white.png" width="76" alt="White Picket Fence" /> | **White Picket Fence**<br>`assets/campus_rework/fence_white.png` | Transparent PNG<br>128×64 px | Phase 3<br>(*Sims 3* Rework) | *Sims 3*-style white picket fence framing purchased campus lots. |
| <img src="../assets/menuicon.png" width="56" alt="IPN Menu icon" /> | **Pause Menu Button**<br>`assets/menuicon.png` | Transparent PNG | Base / Phase 1–2 | Top-right pause menu trigger; automatically tinted *Coral Pink* (`#F36A78`) in Vice City mode. |
| 🔊 *WAV Audio* | **Coin Collection SFX**<br>`assets/coin.wav` | 16-bit PCM WAV<br>44.1 kHz | Phase 1 & 2 | Played via `AudioManager.reproducirSonidoDinero()` on bubble pop, respecting mute state. |

---

### 3.2 Individual Breakdown of Standalone Assets & Procedural Textures

#### 1. `assets/bubble_coin.png` — Floating Revenue Bubble & Flying Coin (Default Theme)
* **Optimization:** Alpha-transparent PNG with `TextureFilter.Linear`.
* **Runtime usage:** Drawn above ready buildings with bobbing (`sin(t * 4.5) * 20f`) and pulsing (`1.0 ± 0.08`) animations in `GameScreen`, and spawned as 6–10 rotating (`0° → 360°`) flying coins along quadratic Bézier paths in `CoinCollectionAnimator`.
* **Consuming classes:** `GameScreen.kt`, `CoinCollectionAnimator.kt`.

#### 2. `assets/ui/icon_coin.png` — Top HUD Money Icon (Default Theme)
* **Optimization:** Bicubic downscale to `128×128 px` transparent PNG for crisp HiDPI rendering with minimal VRAM footprint.
* **Runtime usage:** Anchored inside the left-hand Money pill in `TopHudBar`, scaling cleanly during `triggerMoneyBounce()`.
* **Consuming classes:** `TopHudBar.kt`.

#### 3. `assets/ui/icon_students.png` — Top HUD Students Icon (Default Theme)
* **Optimization:** Downscaled from `2752×1566 px` (944 KB) to `128×73 px` (~15 KB), cutting GPU texture memory by ~98%.
* **Runtime usage:** Placed next to the student counter in `TopHudBar` with a cyan accent tint; opens `StudentsInfoWindow` on tap.
* **Consuming classes:** `TopHudBar.kt`, `StudentsInfoWindow`.

#### 4. `assets/themes/vice_city/icon_buckme.png` — BuckMe Currency Asset (Vice City Theme)
* **Optimization:** Downscaled from `buckme-gta6_nobg_png.png` to a clean `128×128 px` transparent PNG.
* **Runtime usage (3 roles during Jason Duval / Lucia Caminos sessions):**
  1. Top-bar Money pill icon (`TopHudBar.setCoinIconDrawable`).
  2. Animated flying coins (`CoinCollectionAnimator.setCoinTexture`).
  3. Floating collectible bubbles above campus buildings (`GameScreen.renderizarMundo`).
* **Consuming classes:** `ViceThemeUi.kt`, `TopHudBar.kt`, `CoinCollectionAnimator.kt`, `GameScreen.kt`.

#### 5. `assets/themes/vice_city/icon_students_vice.png` — Vice City Students Icon
* **Optimization:** Composited by transferring the anti-aliased alpha channel from `icono_alumnos_png.png` onto `alumnos_tema_gta.jpg` (`128×73 px` transparent PNG with zero checkerboard background).
* **Runtime usage:** Replaces the HUD Students icon in Vice City sessions at full natural color (`Color.WHITE`).
* **Consuming classes:** `ViceThemeUi.kt`, `TopHudBar.kt`.

#### 6. `assets/themes/vice_city/bg_vice_gradient.jpg` — Vice City Sunset Gradient Backdrop
* **Optimization:** Resized from `1792×2400 px` (2.18 MB) to `640×384 px` for fast load times and lean APK size.
* **Runtime usage:** Translucent overlay on menu screens and full intro dialog background when the Vice City theme activates.
* **Consuming classes:** `ViceThemeUi.kt`, `Bienvenida.kt`, `SeleccionPartida.kt`, `PartidasGuardadas.kt`, `GameScreen.kt`.

#### 7. Runtime Procedural Textures (`Pixmap` — Crisp at Any Resolution & Fully Disposed)
* **Reactive Reputation Progress Bar (`TopHudBar.kt`):** Rounded track and fill generated via `Pixmap` + `NinePatchDrawable`, shifting dynamically across `0–30` Red (`#E53935`), `31–60` Yellow (`#FBC02D`), and `61–100` Green (`#43A047`).
* **Bubble Pop Ring (`CoinCollectionAnimator.kt`):** `128×128 px` expanding ring burst (gold in default mode, *Coral Pink* in Vice City mode).
* **Organic *Sims 3* Grass & Vice City Gradient Terrain (`OptimizedCampusRenderer.kt`):** Seamless `256×256 px` mipmapped grass (`grassTexture`), continuous diagonal Vice City gradient (`viceGrassGradientTexture`), and tileable semi-transparent grass-blade relief overlay (`grassDetailOverlayTexture`).
* ***Sims 3* Foliage Spritesheet (`OptimizedCampusRenderer.kt`):** Single `512×160 px` mipmapped atlas packing 4 stylized props (tall cypress, lush leafy tree, golden autumn tree, flowering bush) rendered in 1 draw call.
* **Contact Shadows, Lots & White Picket Fences (`OptimizedCampusRenderer.kt`):** Soft radial ground shadow under buildings, isometric lot turf highlights, and white picket fences framing purchased buildings.

---

## 4. Full In-Game Before vs. After Evidence Gallery

> 📁 **Organized media directory:** [`docs/evidencia/entrega-3/`](evidencia/entrega-3/README.md)

### 4.1 Phase 1 — Flying Coins Animation & Interactive Top HUD

| Before (Static Text HUD & Poor Proportion) | After (Flying Coins, Bounce & Interactive Pill HUD) |
| :---: | :---: |
| <img src="evidencia/entrega-3/antes/antes_terreno_mala_proporcion.jpg" width="440" /><br><sub>**Before:** Static text HUD, small building scale, and exposed black corners.</sub> | <img src="evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="440" /><br><sub>**After:** Coins arcing into the bouncing Money pill with enlarged ESCOM & Café and white picket fences.</sub> |

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_modal_dinero.jpg" width="720" alt="Money Modal" /><br>
  <sub><b>Money &amp; Finances Modal (<code>MoneyInfoWindow</code>):</b> Exact balance, earning tips, session history, and exact bottom-scroll message.</sub>
</p>

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_modal_alumnos.jpg" width="720" alt="Students Modal" /><br>
  <sub><b>Students &amp; Enrollment Modal (<code>StudentsInfoWindow</code>):</b> Student formula and live per-building breakdown.</sub>
</p>

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_modal_reputacion.jpg" width="720" alt="Reputation Modal" /><br>
  <sub><b>Institutional Reputation Modal (<code>ReputationInfoWindow</code>):</b> Reactive Red (0–30%) / Yellow (31–60%) / Green (61–100%) color scale.</sub>
</p>

### 4.2 Phase 2 — Vice City / GTA VI Easter Egg Theme (`Jason Duval` / `Lucia Caminos`)

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="760" alt="Vice City BuckMe Bubbles" /><br>
  <sub><b>Vice City Active Campus:</b> Textured Vice City gradient grass, floating <b>BuckMe</b> bubbles over Palapas &amp; Café Lvl 1, purple HUD with BuckMe and gradient students icon.</sub>
</p>

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_vice_city_recoleccion_buckme.jpg" width="760" alt="Vice City BuckMe Collection" /><br>
  <sub><b>BuckMe Collection Feedback:</b> Warm-gold <code>+$10.0K</code> popup over Café Lvl 1 launching flying BuckMe coins into the HUD.</sub>
</p>

### 4.3 Phase 3 — 60 FPS Zoom-Out Performance & *The Sims 3* Style Rework

| Before (Zoom-Out Black Void & Small Buildings) | After (Expanded *Sims 3* Terrain, Trees, Fences & Fluid 60 FPS) |
| :---: | :---: |
| <img src="evidencia/entrega-3/antes/antes_elementos_pequenos_fondo_negro.jpg" width="440" /><br><sub>**Before:** Massive black void borders, heavy FPS drops, and sluggish panning.</sub> | <img src="evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="440" /><br><sub>**After:** Continuous textured grass with zero black void, varied trees/bushes, larger buildings, and fluid 60 FPS drag.</sub> |

### 4.4 Video Demonstrations

* **Before (Laggy movement & zoom-out FPS drop):** [▶ antes_movimiento_no_fluido.mp4 (28 MB)](evidencia/entrega-3/videos/antes_movimiento_no_fluido.mp4)
* **After (60 FPS Rework, 1:1 drag & new elements — 81.7 MB):** *Attached in Pull Request / GitHub Release.*
* **After (Easter Egg `Lucia Caminos` Vice City Demo — 132.4 MB):** *Attached in Pull Request / GitHub Release (exceeds GitHub's 100 MB file limit).*

---

## 5. Automated Unit Test Coverage (65/65 JUnit Tests Passing)

All new core logic is decoupled from OpenGL/libGDX and verified via `./gradlew :core:test`:
* `CoinHistoryManagerTest` (3 tests): initial balance entry, reverse chronological ordering, totals, and max capacity capping.
* `HudMetricsHelperTest` (4 tests): exact reputation ranges (`0..30`, `31..60`, `61..100`), literal bottom-scroll message verification, and exact `ProgressiveMoneyCounter` convergence including concurrent expenses.
* `ThemeManagerTest` (4 tests): case-, accent-, and whitespace-insensitive detection for `Jason Duval` and `Lucia Caminos`, rejection of non-matching names, and reset on `GameState.reset()`.
* `MapCameraControllerTest` (4 tests): exact 1:1 panning across zoom levels, frame-rate independent fling consistency (15 FPS vs 60 FPS), world clamping, and zoom limits.
* `CampusSpatialIndexTest` (2 tests): visible-chunk spatial queries and lot/scenery non-overlap checks.
* Existing Delivery 1 & 2 test suites (`AutoGuardadoTest`, `AudioManagerTest`, `BuildingIncomeManagerTest`, `CycleTimeControllerTest`, `DecisionEngineTest`, `GameStateTest`, `ReglaDeCompraTest`): **100% passing with zero regressions**.
