# IPN Tycoon (EDU_Tycoon)

> 🌐 **Language / Idioma:** [Versión en Español (README.md)](README.md) | **English**

IPN Tycoon is an educational campus management tycoon game set at the Instituto Politécnico Nacional (IPN). Players act as General Director managing schools, finances, students, and institutional reputation.

This repository is a fork of [EmmanuelJuarez14/EDU_Tycoon](https://github.com/EmmanuelJuarez14/EDU_Tycoon).

---

## 🚀 Version History & Releases

* **Version 1.2.0 — Delivery 3 Update (Next-Gen Interactive HUD, Vice City Easter Egg & 60 FPS Map Rework):**
  - **Branch 1 (`feature/interactive-building-income`):**
    * Full coin collection sequence: luminous bubble pop burst → floating `+$X` caption → conversion into 6–10 rotating flying coins arcing via quadratic Bézier curves toward the top-left Money box → elastic HUD scale bounce and exact progressive balance count-up (`CoinCollectionAnimator`, `ProgressiveMoneyCounter`).
    * Compact, graphical, interactive top-left HUD bar (`TopHudBar`) with 3 individually clickable metric pills:
      - **Money (`MoneyInfoWindow`):** Coin mechanics, income tips, live session coin history (`CoinHistoryManager`), and at the bottom of scroll the exact message: *"Si quieres más monedas, contacta al administrador, o, a HerMosso."*
      - **Students (`StudentsInfoWindow`):** Student growth mechanics (`baseAlumnos × level`), `$100` income per student, and live breakdown per acquired building.
      - **Reputation (`ReputationInfoWindow`):** Reactive rounded progress bar (`0–30` Red, `31–60` Yellow, `61–100` Green) plus full guide on how reputation increases, decreases, and impacts progression.
  - **Branch 2 (`feature/vice-city-easter-egg-theme`):**
    * Secret *Vice City / GTA VI* Easter Egg theme (`ThemeManager`, `ViceThemeUi`) with **no manual settings toggle**: automatically activated when creating a new game (or loading a save) with player name `"Jason Duval"` or `"Lucia Caminos"` (case- and accent-insensitive).
    * Miami sunset palette (`#0D0221`, `#3B146B`, `#7B208F`, `#C9349B`, `#F36A78`, `#F87572`, `#FF9B55`, `#FFB458`, `#00D2FF`) across menus, dialogs, modal windows, toasts, and HUD.
    * Replaces the HUD money icon, flying coins, and floating building bubbles with **BuckMe** (`icon_buckme.png`), updates the students icon to the themed Vice City gradient (`icon_students_vice.png`), and keeps the reputation progress bar intact.
  - **Branch 3 (`next-gen-campus-rework`):**
    * Eliminated severe zoom-out FPS drops by replacing brute-force 250,000-cell `IsometricTiledMapRenderer` passes with `OptimizedCampusRenderer` (1 mipmapped repeating grass quad + `CampusSpatialIndex` spatial chunk culling of the ~2,977 actual road tiles + `SpriteBatch(4096)` + mipmapped building textures).
    * Fixed sluggish dragging with `MapCameraController` (instant 1:1 finger tracking, frame-rate independent analytical `fling` inertia, pinch zoom limits, and strict boundary clamping).
    * Completely eliminated the black background void with expanded textured green terrain inspired by *The Sims 3* mobile, enlarged buildings (`ESCALA = 1.42f`), white picket fences around purchased lots, soft contact shadows, and a single-atlas tree/bush system—plus **Vice City gradient textured grass** exclusively when the Easter Egg theme is active.

* **Version 1.1.0 (versionCode 2) — Delivery 2 Update:**
  - Independent per-building revenue cycles (`BuildingIncomeManager`), tactile floating collection bubbles, cash-register audio (`coin.wav`), floating `+$X` animation, progressive cycle balancing (15s–50s), and enriched `BuildingInfoWindow`.

* **Version 1.0.0 (versionCode 1) — Initial Delivery 1 Release:**
  - Initial Closed Testing release on Google Play Console, isometric campus map, preventive purchase balance rule (`ReglaDeCompra`), and centralized audio/mute control (`AudioManager`).

---

## 🎨 Standalone Flat Graphic Assets Matrix (Delivery 3 — PNG / JPG / Audio)

Standalone visual report of every flat asset optimized and integrated into `assets/` across the three Delivery 3 branches. See the full per-asset technical specification in **[docs/entrega-3-en.md](docs/entrega-3-en.md)** ([Español](docs/entrega-3.md)):

| Preview | Asset / File Path | Format | Branch / Theme | Role & Animation Behavior |
| :---: | :--- | :---: | :---: | :--- |
| <img src="assets/bubble_coin.png" width="56" alt="Golden bubble coin" /> | **Floating Bubble & Flying Coin**<br>`assets/bubble_coin.png` | PNG 128×128 | Phase 1 (Default) | Bobs and pulses above ready buildings and spins along quadratic Bézier paths to the HUD on collection. |
| <img src="assets/ui/icon_coin.png" width="56" alt="HUD coin icon" /> | **HUD Money Icon**<br>`assets/ui/icon_coin.png` | PNG 128×128 | Phase 1 (Default) | Displayed inside the clickable Money pill; bounces (`1.0→1.16→1.0`) on every coin arrival. |
| <img src="assets/ui/icon_students.png" width="68" alt="HUD students icon" /> | **HUD Students Icon**<br>`assets/ui/icon_students.png` | PNG 128×73 | Phase 1 (Default) | Displayed inside the clickable Students pill; opens the live per-building student breakdown. |
| <img src="assets/ui/reputation_bar_low.png" width="110" alt="Rep Low" /><br><img src="assets/ui/reputation_bar_mid.png" width="110" alt="Rep Mid" /><br><img src="assets/ui/reputation_bar_high.png" width="110" alt="Rep High" /> | **Reactive Reputation Bar**<br>`assets/ui/reputation_bar_*.png` | PNG 180×36 | Phase 1 (All) | Dynamic color states: Red (`0–30%`), Yellow (`31–60%`), and Green (`61–100%`). |
| <img src="assets/themes/vice_city/icon_buckme.png" width="56" alt="BuckMe Vice City" /> | **BuckMe Currency / Logo**<br>`assets/themes/vice_city/icon_buckme.png` | PNG 128×128 | Phase 2 (Vice City) | Replaces the HUD money icon, **flying coins**, and **floating building bubbles** during the Easter Egg. |
| <img src="assets/themes/vice_city/icon_students_vice.png" width="68" alt="Vice City students icon" /> | **Vice City Gradient Students Icon**<br>`assets/themes/vice_city/icon_students_vice.png` | PNG 128×73 | Phase 2 (Vice City) | Replaces the HUD students icon in Vice City games with clean transparent alpha and sunset gradient shading. |
| <img src="assets/themes/vice_city/bg_vice_gradient.jpg" width="76" alt="Vice City sunset gradient" /> | **Vice City Sunset Gradient**<br>`assets/themes/vice_city/bg_vice_gradient.jpg` | JPG 640×384 | Phase 2 (Vice City) | Atmospheric menu overlay and intro dialog background when the Easter Egg activates. |
| <img src="assets/campus_rework/grass_sims3.png" width="64" alt="Sims 3 grass" /> | **Organic *Sims 3* Grass Tile**<br>`assets/campus_rework/grass_sims3.png` | PNG 256×256 | Phase 3 (Default) | Seamless mipmapped grass texture eliminating the black void (1 draw call). |
| <img src="assets/campus_rework/grass_vice_city.png" width="64" alt="Vice City grass" /> | **Vice City Gradient Grass**<br>`assets/campus_rework/grass_vice_city.png` | PNG 256×256 | Phase 3 (Vice City) | Diagonal Miami sunset gradient terrain with organic grass grain exclusive to the Easter Egg. |
| <img src="assets/campus_rework/tree_cypress.png" width="52" alt="Cypress tree" /> <img src="assets/campus_rework/tree_leafy.png" width="52" alt="Leafy tree" /> | **Cypress & Leafy Campus Trees**<br>`assets/campus_rework/tree_cypress.png`<br>`assets/campus_rework/tree_leafy.png` | PNG 128×160 | Phase 3 (Rework) | *Sims 3*-inspired green foliage with ground shadows rendered via spatial chunk culling. |
| <img src="assets/campus_rework/tree_autumn.png" width="52" alt="Autumn tree" /> <img src="assets/campus_rework/bush_flowers.png" width="52" alt="Flowering bush" /> | **Autumn Tree & Flowering Bush**<br>`assets/campus_rework/tree_autumn.png`<br>`assets/campus_rework/bush_flowers.png` | PNG 128×160 | Phase 3 (Rework) | Golden-amber autumn trees and flowering shrubs avoiding roads and building lots. |
| <img src="assets/campus_rework/fence_white.png" width="76" alt="White picket fence" /> | **White Picket Fence**<br>`assets/campus_rework/fence_white.png` | PNG 128×64 | Phase 3 (Rework) | *Sims 3*-style white fence framing purchased buildings. |
| <img src="assets/menuicon.png" width="48" alt="Menu Icon" /> | **Pause Menu & Coin SFX**<br>`assets/menuicon.png` / `assets/coin.wav` | PNG / WAV | Base / Phase 1–2 | Opens pause menu (tinted *Coral Pink* in Vice City) and plays collection SFX. |

> **Procedural GPU Textures (`Pixmap`):** Rounded reactive Reputation progress bar (`0–30` Red, `31–60` Yellow, `61–100` Green), bubble pop ring burst, seamless mipmapped *Sims 3* grass, Vice City diagonal gradient + organic grass-blade relief overlay, soft building contact shadows, white picket fences, and a 4-in-1 foliage spritesheet (cypress, leafy tree, autumn tree, flowering bush).

---

## 📸 Visual Gallery — Delivery 3 (Before vs. After In-Game)

### 1. Side-by-Side Comparisons: Before vs. After

| Before: Black Void & Small Building (`EDU-Tycoon Anterior`) | After: Continuous *Sims 3* Terrain, Trees & 60 FPS |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_elementos_pequenos_fondo_negro.jpg" width="440" alt="Before black void" /><br><sub>**Before:** Exposed black void, small building scale, plain HUD, severe zoom-out lag.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="440" alt="After Sims 3 terrain" /><br><sub>**After:** Zero black void, mipmapped *Sims 3* grass, trees, bushes, clean lots & 60 FPS.</sub> |

| Before: Poor Proportion & Static HUD | After: Flying Coins, Bouncing HUD & Enlarged Buildings |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_terreno_mala_proporcion.jpg" width="440" alt="Before poor proportion" /><br><sub>**Before:** Empty flat ground, black borders, static top bar.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="440" alt="After flying coins" /><br><sub>**After:** Coins arcing into the bouncing Money pill, white picket fences, larger ESCOM & Café.</sub> |

| Before: Empty Green Diamond | After: Vice City Easter Egg (`Lucia Caminos` / `Jason Duval`) |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_terreno_verde_plano.jpg" width="440" alt="Before flat green" /><br><sub>**Before:** Flat featureless grass and black sidebars on zoom-out.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="440" alt="After Vice City BuckMe" /><br><sub>**After:** Vice City gradient grass, floating **BuckMe** bubbles, BuckMe HUD & themed students icon.</sub> |

---

### 2. Full-Size Gameplay Captures

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="760" alt="Flying Coins Collection" /><br>
  <sub><b>Animated Coin Collection Flight &amp; New Top HUD:</b> Rotating coins arc into the bouncing top-left balance pill while counting up progressively.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_dinero.jpg" width="720" alt="Money Modal" /><br>
  <sub><b>Money &amp; Finances Modal:</b> Session summary, earning tips, coin history, and exact bottom-scroll message.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_alumnos.jpg" width="720" alt="Students Modal" /><br>
  <sub><b>Students &amp; Enrollment Modal:</b> Student mechanics (<code>baseAlumnos × level</code>) and per-building breakdown.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_reputacion.jpg" width="720" alt="Reputation Modal" /><br>
  <sub><b>Institutional Reputation Modal:</b> Reactive 0–30% Red / 31–60% Yellow / 61–100% Green scale and strategic role.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="760" alt="Vice City Bubbles" /><br>
  <sub><b>Vice City Easter Egg:</b> Gradient textured grass, floating <b>BuckMe</b> bubbles, Vice Blue borders, and themed HUD.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_vice_city_recoleccion_buckme.jpg" width="760" alt="Vice City Collection" /><br>
  <sub><b>Vice City BuckMe Collection:</b> Warm-gold <code>+$10.0K</code> caption popping above Café Lvl 1 before launching flying BuckMe coins.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="760" alt="Sims 3 Rework" /><br>
  <sub><b>Expanded Campus Zoom-Out (60 FPS):</b> Continuous grass terrain, autumn/green/cypress trees, flowering bushes, and zero black void.</sub>
</p>

### 3. Video Demonstrations

| # | Video | Scope | Link |
| :---: | :--- | :--- | :--- |
| **1** | **Before — Laggy Zoom-Out & Heavy Drag** | Original 250,000-cell map FPS drop & sluggish drag (`EDU-Tycoon Anterior`). | [▶ Watch / Download MP4 (28 MB)](docs/evidencia/entrega-3/videos/antes_movimiento_no_fluido.mp4) |
| **2** | **After — 60 FPS Rework & Fluid 1:1 Drag** | Full zoom-out fluidity, `fling` inertia, HUD modals & flying coins (81.7 MB). | *Attached in Pull Request / GitHub Release* |
| **3** | **After — Vice City Easter Egg (`Lucia Caminos`)** | Automatic activation, gradient grass, BuckMe coins & themed menus (132.4 MB). | *Attached in Pull Request / GitHub Release (exceeds GitHub 100 MB Git limit)* |

---

## 📸 Visual Gallery — Delivery 2 (Interactive Tycoon Revenue)

| Before: Passive Generation (No Bubbles) | After: Interactive Floating Revenue Bubbles |
| :---: | :---: |
| ![Before Bubbles](docs/evidencia/entrega-2/captura_antes_de_burbujas_interactivas.jpg) | ![Interactive Bubbles](docs/evidencia/entrega-2/burbujas_interactivas.jpg) |

---

## 📁 Official Documentation Index

* 🚀 **[docs/entrega-3-en.md](docs/entrega-3-en.md)** ([Español](docs/entrega-3.md)): Complete Delivery 3 technical dossier (3 branches, FPS/drag root-cause diagnosis, Vice City palette, detailed flat-asset report, and QA evidence slots).
* 📋 **[docs/entrega-2.md](docs/entrega-2.md):** Delivery 2 verification index (Scrum board, merged PRs, and game-design rationale).
* 🧪 **[docs/pruebas.md](docs/pruebas.md):** Full QA test matrix (Delivery 3, 2, and 1) + **65 passing automated unit tests** (`./gradlew :core:test`).

---

## Tech Stack & Modules

- [libGDX](https://libgdx.com/) 1.14.0 + Kotlin 2.2.10 + [KTX](https://libktx.github.io/) + VisUI
- AndroidX Room (local SQLite persistence for 3 save slots)
- `core`: shared platform-independent game engine (`engine/`, `ui/`, `theme/`, `map/`, `data/`). Entry point: `io.moviles.IPN_Tycoon.Main`.
- `android`: Android launcher (`AndroidLauncher`), manifest, Android resources, and Room implementation (`AndroidGameSaveManager`).
- `assets`: game resources including Tiled map `Mapa/Mapa_General.tmx`, building sprites, audio, UI icons, and Vice City assets.

### Architecture Diagrams

![Architecture Overview](docs/img/arquitectura-general.png)

---

## Running from a Clean Clone

1. Clone the repository:
   ```bash
   git clone https://github.com/JulioCesarCaballero/EDU_Tycoon.git
   ```
2. Open the root folder `EDU_Tycoon` in **Android Studio** (JDK 17+ required; Android SDK Platform 35/36).
3. Wait for **Gradle Sync** to finish (`local.properties` is generated automatically).
4. Select the **`android`** run configuration and click **Run ▶** on an emulator or physical USB device (landscape mode).
5. Run automated tests and build verification from CLI:
   ```bash
   ./gradlew :core:test
   ./gradlew assembleDebug
   ```

## License

MIT License. See [`LICENSE`](LICENSE) and [`docs/Licencias.md`](docs/Licencias.md).
