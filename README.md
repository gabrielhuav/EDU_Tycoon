# IPN Tycoon (EDU_Tycoon)

> 🌐 **Bilingual Documentation:** **English (Top)** ↓ | **[Español (Abajo)](#versión-en-español--ipn-tycoon-edu_tycoon)** ↓ | [Standalone English README](README_EN.md) | [Delivery 3 Dossier](docs/entrega-3.md) | [AI Context](README_for_IAs/README.md)

---

## 🇺🇸 English — Overview & Delivery 3 (Next-Gen Update)

**IPN Tycoon (EDU_Tycoon)** is an educational campus management tycoon game set at the Instituto Politécnico Nacional (IPN). Players manage campuses, finances, students, and institutional reputation across an isometric map built with **libGDX 1.14.0**, **Kotlin 2.2.10**, **VisUI**, and **AndroidX Room**.

### 🚀 Delivery 3 Highlights (`v1.2.0` — 3 Feature Branches)

1. **`feature/interactive-building-income` — Animated Coin Flight & Interactive Top HUD Bar:**
   * Multi-stage collection sequence (`CoinCollectionAnimator`, `ProgressiveMoneyCounter`): bubble pop burst + `coin.wav` → floating `+$X` caption → conversion into 6–10 rotating coins arcing via quadratic Bézier curves into the top-left Money box → elastic scale bounce (`1.0 → 1.16 → 1.0`) and exact progressive balance count-up.
   * Compact, graphical, interactive top-left HUD bar (`TopHudBar`) with 3 separately clickable pills: **Money** (`MoneyInfoWindow` with live `CoinHistoryManager` ledger and the exact bottom-scroll message *"Si quieres más monedas, contacta al administrador, o, a HerMosso."*), **Students** (`StudentsInfoWindow` with per-building breakdown), and **Reputation** (`ReputationInfoWindow` with a reactive `0–30` Red / `31–60` Yellow / `61–100` Green progress bar).
2. **`feature/vice-city-easter-egg-theme` — Secret Vice City / GTA VI Easter Egg Theme:**
   * Zero manual settings toggle: automatically activated when entering **`Jason Duval`** or **`Lucia Caminos`** (case- and accent-insensitive via `ThemeManager`), persisting across saves without altering Room schema.
   * Full Miami sunset palette (`#0D0221`, `#3B146B`, `#7B208F`, `#C9349B`, `#F36A78`, `#F87572`, `#FF9B55`, `#FFB458`, `#00D2FF`) across menus, dialogs, modals, toasts, and HUD.
   * Replaces the HUD money icon, flying coins, and floating collectible building bubbles with **BuckMe** (`icon_buckme.png`), switches the students icon to `icon_students_vice.png`, and keeps the reputation progress bar unchanged.
3. **`next-gen-campus-rework` — 60 FPS Zoom-Out Fix, Fluid 1:1 Drag & *The Sims 3* Style Rework:**
   * Fixed severe zoom-out FPS drops by replacing brute-force 250,000-cell `IsometricTiledMapRenderer` loops with `OptimizedCampusRenderer` (1 mipmapped repeating grass quad + `CampusSpatialIndex` spatial culling of the ~2,977 actual road tiles + `SpriteBatch(4096)` + mipmapped building sprites).
   * Fixed sluggish zoom-out dragging with `MapCameraController` (instant 1:1 finger tracking, exact analytical FPS-independent `fling` inertia, pinch zoom bounds, and strict world clamping).
   * Eliminated the black background void completely via expanded textured green terrain inspired by *The Sims 3* mobile, enlarged buildings (`ESCALA = 1.42f`), white picket fences around purchased lots, soft contact shadows, standalone tree/bush PNG sprites, and **Vice City gradient textured grass** exclusively during Easter Egg sessions.

### 🎨 Standalone Flat Graphic Assets Matrix (EN)

| Preview | Asset / Path | Format | Branch / Theme | Role & Visual Behavior |
| :---: | :--- | :---: | :---: | :--- |
| <img src="assets/bubble_coin.png" width="56" alt="Golden bubble" /> | `assets/bubble_coin.png` | PNG 128×128 | Phase 1 (Default) | Floating revenue bubble above buildings (bobbing + pulse) and flying coins. |
| <img src="assets/ui/icon_coin.png" width="56" alt="HUD coin" /> | `assets/ui/icon_coin.png` | PNG 128×128 | Phase 1 (Default) | Clickable Money pill icon in top HUD (bounces on coin arrival). |
| <img src="assets/ui/icon_students.png" width="68" alt="HUD students" /> | `assets/ui/icon_students.png` | PNG 128×73 | Phase 1 (Default) | Clickable Students pill icon in top HUD. |
| <img src="assets/ui/reputation_bar_low.png" width="110" alt="Rep Low" /><br><img src="assets/ui/reputation_bar_mid.png" width="110" alt="Rep Mid" /><br><img src="assets/ui/reputation_bar_high.png" width="110" alt="Rep High" /> | `assets/ui/reputation_bar_*.png` | PNG 180×36 | Phase 1 (All) | Reactive Reputation progress bar states: Red (`0–30%`), Yellow (`31–60%`), Green (`61–100%`). |
| <img src="assets/themes/vice_city/icon_buckme.png" width="56" alt="BuckMe" /> | `assets/themes/vice_city/icon_buckme.png` | PNG 128×128 | Phase 2 (Vice City) | Replaces HUD money icon, flying coins, and building bubbles in Vice City mode. |
| <img src="assets/themes/vice_city/icon_students_vice.png" width="68" alt="Vice Students" /> | `assets/themes/vice_city/icon_students_vice.png` | PNG 128×73 | Phase 2 (Vice City) | Vice City gradient students icon (transparent PNG) for top HUD. |
| <img src="assets/themes/vice_city/bg_vice_gradient.jpg" width="76" alt="Vice Gradient" /> | `assets/themes/vice_city/bg_vice_gradient.jpg` | JPG 640×384 | Phase 2 (Vice City) | Miami sunset gradient overlay for menus and intro dialog. |
| <img src="assets/campus_rework/grass_sims3.png" width="64" alt="Sims 3 Grass" /> | `assets/campus_rework/grass_sims3.png` | PNG 256×256 | Phase 3 (Default) | Seamless mipmapped organic green grass tile eliminating the black void (1 draw call). |
| <img src="assets/campus_rework/grass_vice_city.png" width="64" alt="Vice City Grass" /> | `assets/campus_rework/grass_vice_city.png` | PNG 256×256 | Phase 3 (Vice City) | Vice City diagonal sunset gradient terrain with tactile grass texture. |
| <img src="assets/campus_rework/tree_cypress.png" width="52" alt="Cypress" /> <img src="assets/campus_rework/tree_leafy.png" width="52" alt="Leafy Tree" /> | `assets/campus_rework/tree_cypress.png`<br>`assets/campus_rework/tree_leafy.png` | PNG 128×160 | Phase 3 (Rework) | *Sims 3*-inspired green cypress and leafy campus trees with cast ground shadows. |
| <img src="assets/campus_rework/tree_autumn.png" width="52" alt="Autumn Tree" /> <img src="assets/campus_rework/bush_flowers.png" width="52" alt="Flowering Bush" /> | `assets/campus_rework/tree_autumn.png`<br>`assets/campus_rework/bush_flowers.png` | PNG 128×160 | Phase 3 (Rework) | Golden-amber autumn trees and flowering shrubs placed via spatial culling. |
| <img src="assets/campus_rework/fence_white.png" width="76" alt="White Picket Fence" /> | `assets/campus_rework/fence_white.png` | PNG 128×64 | Phase 3 (Rework) | *Sims 3*-style white picket fence framing purchased campus lots. |
| <img src="assets/menuicon.png" width="48" alt="Menu Icon" /> | `assets/menuicon.png` / `assets/coin.wav` | PNG / WAV | Base / Phase 1–2 | Pause menu trigger (tinted Coral Pink in Vice City) & coin collection audio SFX. |

### 📸 In-Game Evidence Gallery — Before vs. After (EN)

#### 1. Direct Comparisons: Before (`EDU-Tycoon Anterior`) vs. After (`EDU-Tycoon Next-Gen`)

| Before: Black Void & Tiny Building (`EDU-Tycoon Anterior`) | After: Continuous *Sims 3* Terrain, Trees & 60 FPS (`next-gen-campus-rework`) |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_elementos_pequenos_fondo_negro.jpg" width="440" alt="Before black void" /><br><sub>**Before:** Massive black void covering most of the screen, tiny building proportion, plain text HUD, and severe zoom-out FPS drops.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="440" alt="After Sims 3 terrain" /><br><sub>**After:** Zero black void, lush mipmapped *Sims 3* grass, crisp lot borders, autumn/cypress/leafy trees, flowering bushes, and locked 60 FPS navigation.</sub> |

| Before: Flat Unfriendly Terrain & Old HUD | After: Flying Coins Animation, Bouncing HUD & Enlarged Buildings |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_terreno_mala_proporcion.jpg" width="440" alt="Before poor proportion" /><br><sub>**Before:** Flat empty tiles, black corner edges, small building sprite, and non-interactive text bar.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="440" alt="After flying coins" /><br><sub>**After:** 8+ coins flying in Bézier arcs from Café Lvl 2 into the bouncing Money pill, enlarged ESCOM & Café with white picket fences, and sleek rounded HUD.</sub> |

| Before: Empty Green Diamond & Black Sidebars | After: Vice City Easter Egg (`Lucia Caminos` / `Jason Duval`) |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_terreno_verde_plano.jpg" width="440" alt="Before flat green" /><br><sub>**Before:** Plain featureless grass and exposed black borders when zooming out.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="440" alt="After Vice City BuckMe" /><br><sub>**After:** Textured Vice City gradient grass, neon **BuckMe** floating bubbles, Vice City HUD with BuckMe & gradient students icon, and Vice Blue lot borders.</sub> |

---

#### 2. Full-Size Featured Showcases

##### A. Animated Coin Collection Flight & Interactive Top HUD Bar (Phase 1)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="760" alt="Animated Coin Collection Flight" /><br>
  <sub><b>Phase 1 + Phase 3 Live Capture:</b> Tapping Café Lvl 2 pops the bubble, displays <code>+$20.0K</code>, and converts it into rotating coins flying toward the top-left Money pill (which bounces and counts up progressively) over the reworked <i>Sims 3</i> campus.</sub>
</p>

##### B. Individually Clickable Top HUD Metric Modals (Money, Students & Reputation)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_dinero.jpg" width="720" alt="Money Info Modal" /><br>
  <sub><b>Money &amp; Finances Modal (<code>MoneyInfoWindow</code>):</b> Displays exact balance, session totals, earning tips, live coin history, and the exact bottom-scroll message: <i>"Si quieres más monedas, contacta al administrador, o, a HerMosso."</i></sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_alumnos.jpg" width="720" alt="Students Info Modal" /><br>
  <sub><b>Students &amp; Enrollment Modal (<code>StudentsInfoWindow</code>):</b> Explains student growth (<code>baseAlumnos × level</code>), <code>$100</code> income per student, and live per-building breakdown.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_reputacion.jpg" width="720" alt="Reputation Info Modal" /><br>
  <sub><b>Institutional Reputation Modal (<code>ReputationInfoWindow</code>):</b> Shows the reactive color scale (<code>0–30%</code> Red, <code>31–60%</code> Yellow, <code>61–100%</code> Green), formula breakdown, and strategic advantages.</sub>
</p>

##### C. Vice City / GTA VI Secret Easter Egg Theme (`Jason Duval` / `Lucia Caminos`)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="760" alt="Vice City Floating BuckMe Bubbles" /><br>
  <sub><b>Vice City Active Gameplay:</b> Textured Vice City sunset-gradient grass, floating <b>BuckMe</b> bubbles over Palapas &amp; Café Lvl 1, themed purple HUD with <b>BuckMe</b> currency icon and Vice City gradient students icon, while preserving the reactive Reputation bar.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_vice_city_recoleccion_buckme.jpg" width="760" alt="Vice City BuckMe Collection" /><br>
  <sub><b>Vice City Collection Feedback:</b> Tapping the BuckMe bubble over Café Lvl 1 triggers the warm-gold <code>+$10.0K</code> caption before launching flying BuckMe icons into the top-left HUD.</sub>
</p>

##### D. 60 FPS Zoom-Out & *The Sims 3* Style Terrain Rework (Phase 3)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="760" alt="Sims 3 Terrain Rework Wide View" /><br>
  <sub><b>Expanded Campus Zoom-Out:</b> Seamless mipmapped grass eliminates the black void completely, surrounded by stylized cypresses, leafy trees, autumn trees, flowering shrubs, and clean isometric lots running smoothly at 60 FPS.</sub>
</p>

---

#### 3. Gameplay Video Demonstrations (Before vs. After)

| # | Video Evidence | What It Demonstrates | Access / Link |
| :---: | :--- | :--- | :--- |
| **1** | **Before — Laggy Zoom-Out & Heavy Drag** | Demonstrates severe FPS drops and sluggish panning on the original 250,000-cell map (`EDU-Tycoon Anterior`). | [▶ Watch / Download MP4 (28 MB)](docs/evidencia/entrega-3/videos/antes_movimiento_no_fluido.mp4) |
| **2** | **After — 60 FPS Rework, 1:1 Drag & Flying Coins** | Demonstrates butter-smooth zoom-out, instant 1:1 drag/fling inertia, new HUD modals, and flying coins (`Video Terreno Rework Elementos Nuevos Fluidez.mp4`, 81.7 MB). | *Attached in Pull Request / GitHub Release (exceeds recommended 50 MB Git size)* |
| **3** | **After — Vice City Easter Egg (`Lucia Caminos`)** | Demonstrates automatic Vice City activation on New Game, gradient grass, BuckMe bubbles/flying coins, and themed menus (`Video Easter Egg Lucia Caminos Tema Vice City.mp4`, 132.4 MB). | *Attached in Pull Request / GitHub Release (exceeds GitHub's 100 MB Git file limit)* |

---

# Versión en Español — IPN Tycoon (EDU_Tycoon)

IPN Tycoon es un juego de gestión estilo tycoon ambientado en el Instituto Politécnico Nacional (IPN). El jugador toma el rol de Director General y administra escuelas, presupuesto, docentes y reputación.

Este repositorio es un fork de [EmmanuelJuarez14/EDU_Tycoon](https://github.com/EmmanuelJuarez14/EDU_Tycoon).

---

## 🚀 Historial de Versiones y Lanzamientos (Google Play y Actualizaciones)

* **Versión 1.2.0 — Actualización Entrega 3 (Next-Gen HUD, Easter Egg Vice City y Rework 60 FPS):**
  - **Rama 1 (`feature/interactive-building-income`):**
    * Animación completa de recolección de monedas: ponchado luminoso de la burbuja → leyenda `+$X` → transformación en 6–10 monedas voladoras en curva Bézier hacia la esquina superior izquierda → rebote elástico del recuadro de saldo e incremento progresivo exacto (`CoinCollectionAnimator`, `ProgressiveMoneyCounter`).
    * Rediseño compacto e interactivo de la barra superior izquierda (`TopHudBar`) con 3 píldoras clickeables por separado (`MoneyInfoWindow` con historial `CoinHistoryManager` y mensaje final en scroll, `StudentsInfoWindow` con desglose por edificio, y `ReputationInfoWindow` con barra de progreso reactiva rojo `0–30` / amarillo `31–60` / verde `61–100`).
  - **Rama 2 (`feature/vice-city-easter-egg-theme`):**
    * Tema secreto Easter Egg estilo *Vice City / GTA VI* (`ThemeManager`, `ViceThemeUi`) activado automáticamente sin selector en ajustes al ingresar `"Jason Duval"` o `"Lucia Caminos"` (insensible a mayúsculas y acentos).
    * Paleta Miami (violeta profundo, púrpura neón, magenta, rosa coral, durazno, azul vice y negro océano) distribuida en menús, diálogos, ventanas y HUD; sustitución del ícono de dinero, las monedas voladoras y las burbujas recolectables sobre edificios por **BuckMe**, más el ícono temático de alumnos degradado.
  - **Rama 3 (`next-gen-campus-rework`):**
    * Solución de raíz a la caída de FPS en zoom out (sustituyendo el recorrido bruto de 250,000 celdas por `OptimizedCampusRenderer` + `CampusSpatialIndex` y `SpriteBatch(4096)` + mipmaps en edificios).
    * Navegación ultra fluida con `MapCameraController` (pan 1:1 instantáneo + inercia `fling` con integral analítica independiente de FPS + límites de cámara).
    * Eliminación total del fondo negro mediante terreno verde ampliado texturizado estilo *Los Sims 3* móvil, edificios más grandes (`ESCALA = 1.42f`), cercas blancas en lotes comprados, sombras de contacto y arboledas variadas; además de **pasto en degradado Vice City con textura orgánica** exclusivo para las partidas Easter Egg.

* **Versión 1.1.0 (versionCode 2) - Actualización Entrega 2:**
  - **Mecánica Tycoon de Recaudación Interactiva:** Cada edificio adquirido cuenta con un temporizador de ciclo de producción independiente.
  - **Burbujas Flotantes Táctiles:** Al concluir el ciclo de un edificio, aparece una burbuja interactiva oscilatoria sobre el plantel para recolectar las ganancias manualmente.
  - **Retroalimentación Multisensorial:** Integración de efecto sonoro de monedas/caja registradora (`coin.wav`), animación de texto ascendente con desvanecimiento (`+$X`) y actualización inmediata del HUD.
  - **Equilibrio Económico Progresivo:** Edificios económicos iniciales (Mac & Cheese, Cafetería) tienen ciclos más lentos (45s - 50s); escuelas universitarias y Dirección General entregan mayores ganancias en ciclos más veloces (15s - 25s).
  - **Ficha Informativa Enriquecida:** Desglose del tiempo de ciclo por plantel, segundos restantes y alerta visual de fondos disponibles para cobro.

* **Versión 1.0.0 (versionCode 1) - Lanzamiento Inicial Entrega 1:**
  - Publicación inicial en canal de Prueba Cerrada de Google Play Console.
  - Mapa isométrico interactivo del campus politécnico.
  - Sistema de compra y mejora de edificios escolares (`GameState`, `ReglaDeCompra`).
  - Música ambiental de fondo y control reactivo de audio en menú de pausa (`AudioManager`).

---

## 🎨 Matriz de Elementos Gráficos Planos Utilizados (Entrega 3 — Assets PNG / JPG / Audio)

Reporte visual separado de todos los recursos planos (íconos, monedas, logos y fondos) optimizados e integrados en `assets/` para las tres ramas de la Entrega 3. Consulta la ficha técnica individual completa en **[docs/entrega-3.md](docs/entrega-3.md)** ([English](docs/entrega-3-en.md)):

| Vista Previa | Recurso / Ruta | Formato | Rama / Tema | Uso y Comportamiento Animado |
| :---: | :--- | :---: | :---: | :--- |
| <img src="assets/bubble_coin.png" width="56" alt="Burbuja dorada" /> | **Burbuja Flotante y Moneda Voladora**<br>`assets/bubble_coin.png` | PNG 128×128 | Fase 1 (Normal) | Oscila (*bobbing* + pulso) sobre edificios con ciclo completado y vuela rotando en curva Bézier hacia el HUD al recolectarse. |
| <img src="assets/ui/icon_coin.png" width="56" alt="Ícono moneda HUD" /> | **Ícono de Dinero en HUD**<br>`assets/ui/icon_coin.png` | PNG 128×128 | Fase 1 (Normal) | Ícono en la píldora clickeable de Dinero; rebota (`1.0→1.16→1.0`) con cada moneda que aterriza. |
| <img src="assets/ui/icon_students.png" width="68" alt="Ícono alumnos HUD" /> | **Ícono de Alumnos en HUD**<br>`assets/ui/icon_students.png` | PNG 128×73 | Fase 1 (Normal) | Ícono en la píldora clickeable de Alumnos; despliega desglose por plantel adquirido. |
| <img src="assets/ui/reputation_bar_low.png" width="110" alt="Rep Baja" /><br><img src="assets/ui/reputation_bar_mid.png" width="110" alt="Rep Media" /><br><img src="assets/ui/reputation_bar_high.png" width="110" alt="Rep Alta" /> | **Barra de Reputación Reactiva**<br>`assets/ui/reputation_bar_*.png` | PNG 180×36 | Fase 1 (Todos) | Estados visuales por rango de reputación: Rojo (`0–30%`), Amarillo (`31–60%`) y Verde (`61–100%`). |
| <img src="assets/themes/vice_city/icon_buckme.png" width="56" alt="BuckMe Vice City" /> | **Logo / Moneda BuckMe**<br>`assets/themes/vice_city/icon_buckme.png` | PNG 128×128 | Fase 2 (Vice City) | Reemplaza el ícono de dinero del HUD, las **monedas voladoras** y las **burbujas sobre edificios** en el Easter Egg. |
| <img src="assets/themes/vice_city/icon_students_vice.png" width="68" alt="Alumnos Vice City" /> | **Ícono Alumnos Degradado**<br>`assets/themes/vice_city/icon_students_vice.png` | PNG 128×73 | Fase 2 (Vice City) | Reemplaza el ícono de alumnos en partidas Vice City con degradado violeta→magenta→coral→oro sin fondo. |
| <img src="assets/themes/vice_city/bg_vice_gradient.jpg" width="76" alt="Degradado Vice City" /> | **Degradado Atardecer Vice City**<br>`assets/themes/vice_city/bg_vice_gradient.jpg` | JPG 640×384 | Fase 2 (Vice City) | Superposición atmosférica en menús y fondo de diálogo introductorio en modo Vice City. |
| <img src="assets/campus_rework/grass_sims3.png" width="64" alt="Pasto Sims 3" /> | **Césped Orgánico *Sims 3***<br>`assets/campus_rework/grass_sims3.png` | PNG 256×256 | Fase 3 (Normal) | Textura orgánica repetible con mipmaps que amplía el terreno verde y elimina el fondo negro (1 draw call). |
| <img src="assets/campus_rework/grass_vice_city.png" width="64" alt="Pasto Vice City" /> | **Pasto Degradado Vice City**<br>`assets/campus_rework/grass_vice_city.png` | PNG 256×256 | Fase 3 (Vice City) | Terreno en degradado diagonal Vice City con relieve táctil de césped exclusivo del Easter Egg. |
| <img src="assets/campus_rework/tree_cypress.png" width="52" alt="Ciprés" /> <img src="assets/campus_rework/tree_leafy.png" width="52" alt="Árbol frondoso" /> | **Ciprés y Árbol Frondoso**<br>`assets/campus_rework/tree_cypress.png`<br>`assets/campus_rework/tree_leafy.png` | PNG 128×160 | Fase 3 (Rework) | Arboleda verde estilo *Los Sims 3* móvil con sombra proyectada y culling espacial por chunks. |
| <img src="assets/campus_rework/tree_autumn.png" width="52" alt="Árbol otoñal" /> <img src="assets/campus_rework/bush_flowers.png" width="52" alt="Arbusto" /> | **Árbol Otoñal y Arbusto con Flores**<br>`assets/campus_rework/tree_autumn.png`<br>`assets/campus_rework/bush_flowers.png` | PNG 128×160 | Fase 3 (Rework) | Árboles dorados otoñales y arbustos decorativos sin solapar calles ni lotes de edificios. |
| <img src="assets/campus_rework/fence_white.png" width="76" alt="Cerca blanca" /> | **Cerca Blanca de Lote Comprado**<br>`assets/campus_rework/fence_white.png` | PNG 128×64 | Fase 3 (Rework) | Valla blanca estilo *Los Sims 3* alrededor de los edificios adquiridos en el campus. |
| <img src="assets/menuicon.png" width="48" alt="Ícono Menú" /> | **Botón de Menú y Audio**<br>`assets/menuicon.png` / `assets/coin.wav` | PNG / WAV | Base / Fase 1–2 | Abre el menú de pausa (tinte *Coral Pink* en Vice City) y reproduce el sonido de monedas al cobrar. |

> **Elementos procedurales (`Pixmap`):** Barra de Reputación reactiva redondeada (`0–30` rojo, `31–60` amarillo, `61–100` verde), aro expansivo de ponchado, textura orgánica tileable de césped *Sims 3*, degradado Vice City + capa de mechones de pasto, sombras de contacto, cercas blancas y atlas de vegetación 4-en-1 (ciprés, árbol verde, árbol otoñal y arbusto).

---

## 📸 Galería Visual — Entrega 3 (Antes vs. Después en Juego)

### 1. Comparativas Directas: Antes (`EDU-Tycoon Anterior`) vs. Después (`EDU-Tycoon Next-Gen`)

| Antes: Fondo Negro y Edificios Pequeños | Después: Terreno *Sims 3* Continuo, Árboles y 60 FPS |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_elementos_pequenos_fondo_negro.jpg" width="440" alt="Antes fondo negro" /><br><sub>**Antes:** Fondo negro ocupando gran parte de la pantalla, edificio pequeño, HUD de texto plano y caída fuerte de FPS en zoom out.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="440" alt="Después terreno Sims 3" /><br><sub>**Después:** Cero fondo negro, pasto orgánico *Sims 3* con mipmaps, lotes delimitados, árboles otoñales/cipreses/frondosos, arbustos y 60 FPS fluidos.</sub> |

| Antes: Mala Proporción y HUD Estático | Después: Monedas Voladoras, Rebote en HUD y Edificios Grandes |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_terreno_mala_proporcion.jpg" width="440" alt="Antes mala proporción" /><br><sub>**Antes:** Terreno plano vacío, bordes negros en esquinas, edificios chicos y barra sin interactividad.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="440" alt="Después monedas volando" /><br><sub>**Después:** Monedas volando en arco hacia la píldora de saldo con rebote, ESCOM y Café ampliados con cercas blancas y nueva barra HUD compacta.</sub> |

| Antes: Rombo Verde Plano con Franjas Negras | Después: Easter Egg Vice City (`Lucia Caminos` / `Jason Duval`) |
| :---: | :---: |
| <img src="docs/evidencia/entrega-3/antes/antes_terreno_verde_plano.jpg" width="440" alt="Antes terreno verde" /><br><sub>**Antes:** Césped uniforme sin detalles ni decoración y bordes negros al alejar la cámara.</sub> | <img src="docs/evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="440" alt="Después Vice City BuckMe" /><br><sub>**Después:** Pasto en degradado Vice City con textura orgánica, burbujas flotantes **BuckMe**, barra HUD morada con ícono BuckMe y alumnos degradados.</sub> |

---

### 2. Vistas Completas Destacadas de Cada Implementación

#### A. Animación de Monedas Voladoras y Nueva Barra Superior Interactiva (Fase 1)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="760" alt="Animación nueva recolección de monedas" /><br>
  <sub><b>Recolección animada en vivo:</b> Al tocar la burbuja de Café Nvl 2, aparece <code>+$20.0K</code> y se transforma en monedas doradas girando en curva Bézier hacia la esquina superior izquierda, haciendo rebotar el recuadro de dinero mientras el saldo suma progresivamente.</sub>
</p>

#### B. Apartados Informativos Clickeables de la Barra Superior (Dinero, Alumnos y Reputación)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_dinero.jpg" width="720" alt="Apartado informativo dinero" /><br>
  <sub><b>Modal de Dinero y Finanzas (<code>MoneyInfoWindow</code>):</b> Muestra saldo exacto, totales de sesión, cómo conseguir y aumentar monedas, historial cronológico y, al hacer scroll hasta abajo, el mensaje exacto: <i>"Si quieres más monedas, contacta al administrador, o, a HerMosso."</i></sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_alumnos.jpg" width="720" alt="Apartado alumnos" /><br>
  <sub><b>Modal de Matrícula y Alumnos (<code>StudentsInfoWindow</code>):</b> Explica la fórmula de matrícula (<code>baseAlumnos × nivel</code>), el aporte económico de <code>$100</code> por alumno y el desglose por plantel adquirido.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_modal_reputacion.jpg" width="720" alt="Apartado reputación" /><br>
  <sub><b>Modal de Reputación Institucional (<code>ReputationInfoWindow</code>):</b> Detalla los rangos reactivos de la barra (<code>0–30%</code> Rojo, <code>31–60%</code> Amarillo, <code>61–100%</code> Verde), cómo sube/baja y sus ventajas.</sub>
</p>

#### C. Tema Easter Egg Vice City / GTA VI (`Jason Duval` / `Lucia Caminos`) (Fase 2)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="760" alt="Burbujas BuckMe Vice City" /><br>
  <sub><b>Tema Vice City en el Campus:</b> Pasto con degradado Miami y textura de césped, burbujas flotantes <b>BuckMe</b> sobre Palapas y Café Nvl 1, HUD morado con íconos <b>BuckMe</b> y alumnos degradados, manteniendo intacta la barra de reputación.</sub>
</p>

<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_vice_city_recoleccion_buckme.jpg" width="760" alt="Recolección BuckMe Vice City" /><br>
  <sub><b>Recolección en Modo Vice City:</b> Al tocar la burbuja BuckMe sobre Café Nvl 1 se dispara el texto dorado <code>+$10.0K</code> antes de convertirse en monedas BuckMe voladoras hacia el HUD.</sub>
</p>

#### D. Rework Visual Estilo *Los Sims 3* y Rendimiento 60 FPS (Fase 3)
<p align="center">
  <img src="docs/evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="760" alt="Terreno y elementos nuevos Sims 3" /><br>
  <sub><b>Zoom out amplio sin fondo negro:</b> Césped continuo con mipmaps, lotes limpios, arboledas variadas (cipreses, verdes, otoñales y arbustos), edificios grandes con cercas blancas y desplazamiento 1:1 fluido a 60 FPS.</sub>
</p>

---

### 3. Videos Demostrativos de Fluidez y Easter Egg

| # | Video | Qué demuestra | Enlace / Ubicación |
| :---: | :--- | :--- | :--- |
| **1** | **Antes — Movimiento No Fluido y Caída de FPS** | Evidencia el lag y arrastre pesado al hacer zoom out en el terreno anterior (`EDU-Tycoon Anterior`). | [▶ Ver / Descargar MP4 (28 MB)](docs/evidencia/entrega-3/videos/antes_movimiento_no_fluido.mp4) |
| **2** | **Después — Rework 60 FPS, Drag 1:1 y Elementos Nuevos** | Muestra la fluidez real en zoom out, inercia `fling`, HUD interactivo y monedas voladoras (`Video Terreno Rework Elementos Nuevos Fluidez.mp4`, 81.7 MB). | *Adjuntar en descripción del PR / GitHub Release (supera el recomendado de 50 MB en Git)* |
| **3** | **Después — Easter Egg `Lucia Caminos` (Tema Vice City)** | Muestra la activación automática del tema Vice City, pasto degradado, BuckMe y menús (`Video Easter Egg Lucia Caminos Tema Vice City.mp4`, 132.4 MB). | *Adjuntar en descripción del PR / GitHub Release (supera el límite estricto de 100 MB de GitHub)* |

---

## 📸 Galería Visual de la Actualización (Entrega 2 - Mecánica Tycoon)

A continuación se muestra la evidencia gráfica de la nueva funcionalidad implementada para la actualización de Google Play:

### 1. Comparativa de Comportamiento: Antes vs. Después

| Antes: Sin Burbujas (Generación Pasiva e Incierta) | Después: Burbujas Interactivas (Recaudación Táctil Tycoon) |
| :---: | :---: |
| ![Captura Antes de Burbujas](docs/evidencia/entrega-2/captura_antes_de_burbujas_interactivas.jpg) | ![Burbujas Interactivas Activas](docs/evidencia/entrega-2/burbujas_interactivas.jpg) |
| <sub>**Antes:** Los edificios generaban saldo automáticamente sin retroalimentación visual ni aviso de tiempo.</sub> | <sub>**Después:** Burbujas doradas flotantes oscilan sobre cada plantel al completarse su ciclo de ingresos.</sub> |

---

### 2. Flujo Completo de la Nueva Mecánica en Juego

#### A. Definición y Transparencia de Ciclos de Producción por Edificio
Al pulsar sobre cualquier plantel escolar, la ficha de gestión (`BuildingInfoWindow`) ahora transparenta la duración del ciclo de ingresos y desglosa el tiempo restante en segundos, así como la ganancia que generará cada ciclo.

| Definición de Tiempo por Ciclo | Tiempo de Ciclo de Ingresos Añadido |
| :---: | :---: |
| ![Definición de Tiempo por Ciclo](docs/evidencia/entrega-2/definicion_de_tiempo_por_ciclo_de_ingreso.jpg) | ![Tiempo de Ciclo de Ingresos Añadido](docs/evidencia/entrega-2/tiempo_de_ciclo_ingresos_anadido.jpg) |
| <sub>Visualización de estadísticas base y duración configurada del ciclo (ej. 35s en Escuela de Computación).</sub> | <sub>Desglose en tiempo real del tiempo restante para el cobro o alerta de dinero listo para recolectar.</sub> |

#### B. Generación y Notificación Emergente de Fondos
Al finalizar el ciclo de producción, el edificio deja de estar en espera pasiva y despliega la burbuja interactiva con el indicador de saldo listo para cobro sobre el tejado del inmueble.

<p align="center">
  <img src="docs/evidencia/entrega-2/burbuja_dinero_emergente.jpg" width="600" alt="Burbuja de Dinero Emergente" /><br>
  <sub><b>Burbuja emergente sobre el plantel:</b> Notificación gráfica que señala al jugador que los ingresos están listos para cobro manual.</sub>
</p>

#### C. Animación de Recolección Táctil y Actualización en el HUD
Al pulsar la burbuja con el dedo, se dispara el tintineo de monedas (`coin.wav`), una animación de texto ascendente (`+$X`) que se desvanece suavemente hacia arriba, y el saldo en el HUD superior izquierdo se incrementa al instante.

| Animación de Recolección al Tocar la Burbuja | Saldo del HUD Actualizado de Inmediato |
| :---: | :---: |
| ![Animación de Recolección](docs/evidencia/entrega-2/animacion_recoleccion_dinero.jpg) | ![Saldo Actualizado](docs/evidencia/entrega-2/saldo_actualizado_dinero_recolectado.jpg) |
| <sub>Animación flotante del monto recaudado elevándose sobre el edificio con desvanecimiento alfa.</sub> | <sub>Reflejo inmediato del dinero recolectado en el saldo general del campus escolar.</sub> |

---

## 👥 Instrucciones para Personas Probadoras (Testers)

1. **Acceso al Programa de Prueba Cerrada:**
   - Inicia sesión con la cuenta de Google registrada en la lista de evaluadores autorizados.
   - Accede al enlace de invitación de la Prueba Cerrada en Google Play Console y selecciona **"Aceptar invitación / Convertirse en evaluador"**.
2. **Descarga de la Versión Inicial (v1.0.0):**
   - Descarga e instala EduTycoon desde Google Play Store.
   - Ejecuta la aplicación, completa el tutorial con el Ing. Lázaro Cárdenas y adquiere uno de los primeros edificios accesibles (ej. Cafetería o Mac & Cheese).
3. **Validación de la Actualización OTA (v1.1.0):**
   - Abre Google Play Store sin desinstalar la app previa.
   - Presiona el botón **"Actualizar"** para recibir la versión 1.1.0.
   - Comprueba que tus datos y saldo previo se conserven intactos.
   - Observa la aparición de la burbuja interactiva dorada sobre tus edificios al concluir el ciclo y tócala para escuchar el tintineo de monedas y recolectar las ganancias.

---

## 📁 Documentación Oficial de las Entregas

* 🚀 **[docs/entrega-3.md](docs/entrega-3.md)** ([English](docs/entrega-3-en.md)): Expediente técnico completo de la Entrega 3 (3 ramas, diagnóstico FPS/drag, paleta Vice City, matriz detallada de assets planos y evidencias).
* 🌐 **[README_EN.md](README_EN.md):** Versión completa en inglés de este README.
* 📋 **[docs/entrega-2.md](docs/entrega-2.md):** Índice oficial de verificación de la Entrega 2 (tablero Scrum, PRs fusionados, comparativa técnica y justificación psicológica de diseño).
* 🧪 **[docs/pruebas.md](docs/pruebas.md):** Matriz exhaustiva de QA (Entrega 3, Entrega 2 y Entrega 1) + cobertura de las **65 pruebas unitarias automatizadas** (`./gradlew :core:test`).
* 🏷️ **Etiqueta Git Parcial 2:** `parcial-2`

---

## Tecnologías

- [libGDX](https://libgdx.com/) 1.14.0 (motor del juego), generado con [gdx-liftoff](https://github.com/libgdx/gdx-liftoff)
- Kotlin 2.2.10 con las extensiones [KTX](https://libktx.github.io/)
- AndroidX Room (base de datos SQLite local para las partidas guardadas)
- [Gradle](https://gradle.org/) con el Gradle Wrapper incluido

## Módulos

- `core`: lógica del juego compartida por todas las plataformas. Clase de entrada: `io.moviles.IPN_Tycoon.Main`.
- `android`: lanzador de Android (`AndroidLauncher`), manifiesto, recursos de Android y base de datos Room. Requiere el Android SDK.
- `assets`: recursos del juego, incluido el mapa isométrico de Tiled `Mapa/Mapa_General.tmx`, que se empaqueta en el APK.
- `docs`: documentación del proyecto.

## Arquitectura

El proyecto se divide en dos módulos de Gradle. `android` es la capa de plataforma: inicia la app, construye la base de datos Room e inyecta el sistema de guardado en el juego. `core` contiene el juego, organizado en tres capas: presentación (pantallas y ventanas), lógica (`engine/`) y datos (`data/`). Todo se ejecuta en el dispositivo; la app no usa la red.

### Vista general

![Vista general de la arquitectura de IPN Tycoon](docs/img/arquitectura-general.png)

### Arranque de la app

`AndroidLauncher.onCreate()` crea la base de datos, el repositorio y `AndroidGameSaveManager`, y se lo pasa a `Main`. Así `core` nunca depende de Android (inyección de dependencias).

![Arranque de la app](docs/img/arquitectura-arranque.png)

### Ciclo del juego

Cada 30 segundos, `GameScreen` llama a `GameCycleEngine.advanceCycle()`. El ciclo notifica a sus listeners (`EconomyEngine`, `EstudiantesEngine`, `EventEngine`, `DecisionEngine`), que actualizan `GameState` (patrón Observador).

![Ciclo del juego](docs/img/arquitectura-ciclo-juego.png)

### Sistema de guardado

Las pantallas guardan y cargan mediante la interfaz `GameSaveManager`. En Android, `AndroidGameSaveManager` usa los repositorios, DAOs y entidades para guardar los datos en una base SQLite local con Room.

![Sistema de guardado](docs/img/arquitectura-persistencia.png)

## Entorno probado

| Herramienta | Versión |
|---|---|
| Sistema operativo | Windows 11 Pro, 64 bits (x64) |
| Android Studio | Quail 3 2026.1.3 (Build #AI-261.26222.65.2613.15948027) |
| JDK de Gradle | JDK 21 (Gradle JVM criteria en Android Studio) |
| Distribución de Gradle | Gradle Wrapper (incluido en el repositorio) |
| Plataforma del Android SDK | API 35 (compileSdk / targetSdk) |
| Android Gradle Plugin | 8.9.3 |
| Kotlin | 2.2.10 |
| Dispositivo de prueba | Xiaomi 2511FPC34G (celular físico, depuración USB), Android 16 (API 36) |

## Ejecutar desde un clon limpio

### Requisitos previos

1. Instalar **Git**: https://git-scm.com/
2. Instalar **Android Studio** (una versión compatible con Android Gradle Plugin 8.9.3). Incluye un JDK, así que no hace falta instalar Java aparte. El proyecto requiere **JDK 17 o superior**.
3. En Android Studio, abrir **Tools > SDK Manager** e instalar **Android SDK Platform 35** (Android 15).

### Pasos

1. Clonar el repositorio:

   ```
   git clone https://github.com/JulioCesarCaballero/EDU_Tycoon.git
   ```

2. Abrir Android Studio, elegir **File > Open** y seleccionar la carpeta raíz `EDU_Tycoon` (no `android` ni `core`).
3. Esperar a que termine el **Gradle Sync**. La primera sincronización descarga todas las dependencias y puede tardar varios minutos. Android Studio crea `local.properties` con la ruta de tu SDK automáticamente.
4. Si la sincronización falla por el JDK, ir a **File > Settings > Build, Execution, Deployment > Build Tools > Gradle** y poner el JDK de Gradle en versión 17 o superior (el JetBrains Runtime incluido funciona).
5. Preparar un dispositivo:
    - **Emulador:** abrir **Device Manager**, crear un dispositivo virtual con API 21 o superior e iniciarlo.
    - **Celular físico:** seguir [Ejecutar en un celular físico](#ejecutar-en-un-celular-físico) y conectarlo por USB.
6. En el selector de configuración de ejecución (barra superior), elegir **`android`** y el dispositivo.
7. Presionar **Run ▶**. El juego se abre en modo horizontal.

### Alternativa por línea de comandos

Desde la raíz del repositorio (Windows):

```
gradlew.bat android:installDebug
gradlew.bat android:run
```

En macOS/Linux usar `./gradlew` en lugar de `gradlew.bat`. La tarea `run` necesita `local.properties` con `sdk.dir` o la variable de entorno `ANDROID_SDK_ROOT`, además de un dispositivo conectado o un emulador en ejecución.

Nota: `gradle.properties` pone el nivel de log de Gradle en `quiet`, así que la consola muestra muy poca información cuando la compilación sale bien.

### Ejecutar en un celular físico

Para instalar y ejecutar el juego en un celular Android físico, primero hay que activar estas opciones:

1. **Opciones de desarrollador:** ir a **Ajustes > Acerca del teléfono** y tocar siete veces **Número de compilación** (en Xiaomi: **Versión del SO**).
2. **Depuración USB:** en **Ajustes > Opciones de desarrollador**, activar **Depuración USB**.
3. **Autorizar la computadora:** conectar el celular por USB y aceptar el aviso **"¿Permitir la depuración USB?"** en el teléfono.
4. **Instalar vía USB (solo Xiaomi / HyperOS / MIUI):** en **Opciones de desarrollador**, activar **Instalar vía USB**. Sin esto, el teléfono bloquea la instalación desde Android Studio.

Después de esto, el celular aparece en el selector de dispositivos de Android Studio.

## Solución de problemas

No se encontraron errores ni complicaciones durante la primera ejecución del proyecto. El Gradle Sync y la compilación terminaron sin cambios en el código ni en la configuración.

| Problema | Causa | Solución |
|---|---|---|
| Ningún problema en la primera ejecución | No aplica | No aplica |

## Tareas útiles de Gradle

Se ejecutan con `gradlew.bat` (Windows) o `./gradlew` (macOS/Linux):

- `android:installDebug`: compila el APK de depuración y lo instala en el dispositivo conectado.
- `android:lint`: valida el proyecto de Android.
- `build`: compila el código y los archivos de todos los módulos.
- `clean`: borra las carpetas `build`, que guardan clases compiladas y archivos generados.
- `test`: ejecuta las pruebas unitarias (si las hay).
- `--offline`: usa las dependencias guardadas en caché.
- `--refresh-dependencies`: fuerza la validación de todas las dependencias.

La mayoría de las tareas se pueden limitar a un módulo con el prefijo `nombre:`. Por ejemplo, `core:clean` borra solo la carpeta `build` del módulo `core`.

## Archivos que no se versionan (.gitignore)

El archivo `.gitignore` evita subir al repositorio archivos que se generan solos o que son propios de cada computadora:

| Categoría | Ejemplos | Por qué no se versiona |
|---|---|---|
| Salidas de compilación | `.gradle/`, `build/`, `*.class` | Gradle las regenera en cada compilación. Subirlas llena el repositorio y causa conflictos. |
| Configuración local | `local.properties` | Guarda la ruta del Android SDK de cada computadora, que es distinta para cada integrante. Android Studio la crea al abrir el proyecto. |
| Archivos del IDE | `.idea/`, `*.iml` | Preferencias personales de Android Studio. |
| Librerías nativas | `android/libs/arm64-v8a/`, `x86/`, etc. | La tarea `copyAndroidNatives` las extrae de las dependencias en cada build. |
| Generados del proyecto | `assets/assets.txt`, `.kotlin/` | Los crean la tarea `generateAssetList` y el compilador de Kotlin. |
| Archivos del sistema | `.DS_Store`, `Thumbs.db` | Los genera el sistema operativo. |

Por eso, después de clonar, el primer Gradle Sync tarda unos minutos: descarga y regenera todo lo que no está en el repositorio.

## Licencia

Licencia MIT. Ver [`LICENSE`](LICENSE) y [`docs/licencias.md`](docs/licencias.md) para las dependencias de terceros y la procedencia de los recursos.
