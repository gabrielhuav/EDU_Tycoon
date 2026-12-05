# Technical Dossier & Verification Index — Delivery 3 / Expediente Técnico — Entrega 3

> 🌐 **Bilingual Document:** **English (Top)** ↓ | **[Español (Abajo)](#versión-en-español--expediente-técnico-entrega-3)** ↓ | [Standalone English Version](entrega-3-en.md)

---

## 🇺🇸 English — Delivery 3 Executive Summary & Flat Assets Matrix

* **Branches Delivered:**
  1. `feature/interactive-building-income` — Animated coin collection flight (`CoinCollectionAnimator`, `ProgressiveMoneyCounter`), session ledger (`CoinHistoryManager`), and clickable top HUD bar (`TopHudBar`, `HudMetricWindows`) with exact bottom-scroll message: *"Si quieres más monedas, contacta al administrador, o, a HerMosso."*
  2. `feature/vice-city-easter-egg-theme` — Secret Vice City / GTA VI theme (`ThemeManager`, `ViceThemeUi`) auto-triggered by `"Jason Duval"` / `"Lucia Caminos"` (case- & accent-insensitive), Miami palette across UI, **BuckMe** currency icon/flying coins/bubbles, and themed students icon.
  3. `next-gen-campus-rework` — 60 FPS zoom-out optimization (`OptimizedCampusRenderer`, `CampusSpatialIndex`, `SpriteBatch(4096)`, mipmapped buildings), instant 1:1 drag + analytical FPS-independent `fling` (`MapCameraController`), zero black void with expanded *Sims 3*-inspired terrain/trees/fences, and **Vice City gradient textured grass** exclusively during Easter Egg games.
* **CI Verification:** **65/65 JUnit 4 unit tests passing** (`./gradlew :core:test`) and **`./gradlew assembleDebug` Exit 0**.

### Standalone Flat Graphic Assets Matrix (EN)

| Preview | Asset Path | Format | Branch / Theme | Role & Runtime Usage |
| :---: | :--- | :---: | :---: | :--- |
| <img src="../assets/bubble_coin.png" width="56" alt="Golden bubble" /> | `assets/bubble_coin.png` | PNG 128×128 | Phase 1 (Default) | Floating revenue bubble above buildings + rotating flying coins. |
| <img src="../assets/ui/icon_coin.png" width="56" alt="HUD coin" /> | `assets/ui/icon_coin.png` | PNG 128×128 | Phase 1 (Default) | Clickable Money pill icon in `TopHudBar` (bounces on coin arrival). |
| <img src="../assets/ui/icon_students.png" width="68" alt="HUD students" /> | `assets/ui/icon_students.png` | PNG 128×73 | Phase 1 (Default) | Clickable Students pill icon in `TopHudBar`. |
| <img src="../assets/ui/reputation_bar_low.png" width="110" alt="Rep Low" /><br><img src="../assets/ui/reputation_bar_mid.png" width="110" alt="Rep Mid" /><br><img src="../assets/ui/reputation_bar_high.png" width="110" alt="Rep High" /> | `assets/ui/reputation_bar_*.png` | PNG 180×36 | Phase 1 (All) | Reputation bar states: Red (`0–30%`), Yellow (`31–60%`), Green (`61–100%`). |
| <img src="../assets/themes/vice_city/icon_buckme.png" width="56" alt="BuckMe" /> | `assets/themes/vice_city/icon_buckme.png` | PNG 128×128 | Phase 2 (Vice City) | Replaces HUD money icon, flying coins, and floating building bubbles. |
| <img src="../assets/themes/vice_city/icon_students_vice.png" width="68" alt="Vice Students" /> | `assets/themes/vice_city/icon_students_vice.png` | PNG 128×73 | Phase 2 (Vice City) | Gradient Vice City students icon (clean transparent PNG) for top HUD. |
| <img src="../assets/themes/vice_city/bg_vice_gradient.jpg" width="76" alt="Vice Gradient" /> | `assets/themes/vice_city/bg_vice_gradient.jpg` | JPG 640×384 | Phase 2 (Vice City) | Miami sunset gradient backdrop for menus & intro dialog. |
| <img src="../assets/campus_rework/grass_sims3.png" width="64" alt="Sims 3 grass" /> | `assets/campus_rework/grass_sims3.png` | PNG 256×256 | Phase 3 (Default) | Mipmapped repeating organic green grass eliminating the black void. |
| <img src="../assets/campus_rework/grass_vice_city.png" width="64" alt="Vice City grass" /> | `assets/campus_rework/grass_vice_city.png` | PNG 256×256 | Phase 3 (Vice City) | Vice City diagonal sunset gradient terrain with grass texture. |
| <img src="../assets/campus_rework/tree_cypress.png" width="52" alt="Cypress" /> <img src="../assets/campus_rework/tree_leafy.png" width="52" alt="Leafy" /> | `assets/campus_rework/tree_cypress.png`<br>`assets/campus_rework/tree_leafy.png` | PNG 128×160 | Phase 3 (Rework) | *Sims 3*-style cypress & leafy campus trees loaded with mipmaps. |
| <img src="../assets/campus_rework/tree_autumn.png" width="52" alt="Autumn" /> <img src="../assets/campus_rework/bush_flowers.png" width="52" alt="Bush" /> | `assets/campus_rework/tree_autumn.png`<br>`assets/campus_rework/bush_flowers.png` | PNG 128×160 | Phase 3 (Rework) | Golden autumn trees and flowering shrubs with spatial chunk culling. |
| <img src="../assets/campus_rework/fence_white.png" width="76" alt="White fence" /> | `assets/campus_rework/fence_white.png` | PNG 128×64 | Phase 3 (Rework) | White picket fence framing purchased campus lots. |
| <img src="../assets/menuicon.png" width="48" alt="Menu" /> | `assets/menuicon.png` / `assets/coin.wav` | PNG / WAV | Base / Phase 1–2 | Pause menu icon (Coral Pink in Vice City) & coin collection audio SFX. |

> For the full English section-by-section narrative, see **[docs/entrega-3-en.md](entrega-3-en.md)**.

---

# Versión en Español — Expediente Técnico Entrega 3

> **Institución:** Instituto Politécnico Nacional (IPN)  
> **Unidad Académica:** Escuela Superior de Cómputo (ESCOM)  
> **Programa Académico:** Ingeniería en Sistemas Computacionales (Plan 2020)  
> **Unidad de Aprendizaje:** Desarrollo de aplicaciones móviles nativas  
> **Proyecto:** EduTycoon — Gestión e Infraestructura Politécnica  
> **Repositorio Fork (Equipo):** https://github.com/JulioCesarCaballero/EDU_Tycoon  
> **Ramas de Entrega 3:**  
> 1. `feature/interactive-building-income` (Animación avanzada de monedas + Barra HUD interactiva)  
> 2. `feature/vice-city-easter-egg-theme` (Tema Easter Egg Vice City / GTA VI + BuckMe)  
> 3. `next-gen-campus-rework` (Optimización 60 FPS, arrastre 1:1 y rework visual estilo *Los Sims 3* móvil)

---

## 1. Resumen Ejecutivo y Registro de Ramas

Esta entrega evoluciona **EduTycoon** a través de tres ramas independientes y ordenadas siguiendo la metodología oficial del curso (una rama por propósito, commits granulares en inglés bajo *Conventional Commits*, pruebas unitarias headless en JUnit 4 y compilación móvil `assembleDebug` en verde):

| Fase | Rama | Commits Locales | Enfoque Principal | Estado CI (`:core:test` + `assembleDebug`) |
| :---: | :--- | :--- | :--- | :---: |
| **Fase 1** | `feature/interactive-building-income` | `cb2a986`, `8ad6cc3` | Animación de ponchado + monedas voladoras hacia el HUD con rebote, contador progresivo de saldo y barra superior interactiva (Dinero, Alumnos, Reputación). | ✅ 100% Verde |
| **Fase 2** | `feature/vice-city-easter-egg-theme` | `f68d596`, `be79325`, `12b249b` | Tema secreto Easter Egg estilo *Vice City / GTA VI* activado automáticamente por nombre (`Jason Duval` / `Lucia Caminos`), paleta Miami en toda la UI, ícono/monedas/burbujas **BuckMe** e ícono temático de alumnos. | ✅ 100% Verde |
| **Fase 3** | `next-gen-campus-rework` | `1b30a8c`, `87d65ef`, `506256c` | Corrección de raíz de caída de FPS y arrastre lento en zoom out, eliminación del fondo negro con terreno verde ampliado, rework visual estilo *Los Sims 3* móvil y pasto en degradado Vice City exclusivo para el Easter Egg. | ✅ 100% Verde |

---

## 2. Desglose Técnico Detallado por Rama

### 🔹 Rama 1: `feature/interactive-building-income` — Recolección Animada y Barra HUD Interactiva

#### A. Secuencia Avanzada de Recolección de Monedas (`CoinCollectionAnimator.kt` + `ProgressiveMoneyCounter`)
1. **Fase de Ponchado (*Pop Burst*):** Al tocar una burbuja de ingresos sobre un edificio, se reproduce el sonido de monedas (`coin.wav`) y se dibuja un aro expansivo luminoso que desaparece en `0.28s`.
2. **Leyenda Flotante (`+$X`):** Emerge el monto recaudado sobre el inmueble con desplazamiento ascendente.
3. **Transformación a Monedas Voladoras (Mundo → Stage):** A los `0.42s` (antes de que la leyenda se desvanezca), el sistema proyecta las coordenadas del mundo isométrico al `Stage` (`camera.project()` → `stage.viewport.unproject()`) y genera entre **6 y 10 monedas** que vuelan en curva Bézier cuadrática con rotación hacia el centro exacto del recuadro de **Dinero** en la esquina superior izquierda.
4. **Rebote del Saldo e Incremento Progresivo Exacto:** Aunque `GameState.dinero` se acredita de inmediato (garantizando integridad si el jugador guarda o compra al instante), `ProgressiveMoneyCounter` retiene visualmente el monto en vuelo y lo acredita fracción a fracción al aterrizar cada moneda, disparando un rebote elástico (`scale 1.0 → 1.16 → 0.95 → 1.0`) en el recuadro del HUD hasta llegar con exactitud matemática al saldo final.

#### B. Rediseño Gráfico e Interactivo de la Barra Superior Izquierda (`TopHudBar.kt` + `HudMetricWindows.kt`)
La barra superior izquierda ahora presenta píldoras compactas con esquinas redondeadas e íconos dedicados, preservando a un costado la barra de ciclo escolar y el control de velocidad (`1x / 2x / PAUSA`). Cada métrica es **clickeable por separado**:
* **Dinero (`MoneyInfoWindow`):** Ícono de moneda + saldo animado. Al tocarla abre un panel scrolleable con resumen financiero, cómo conseguir monedas en EduTycoon, cómo incrementar ingresos, **historial cronológico de movimientos** (`CoinHistoryManager`: recolecciones, compras, mejoras, eventos y decisiones) y, al final haciendo scroll hacia abajo, el mensaje exacto:
  > *"Si quieres más monedas, contacta al administrador, o, a HerMosso."*
* **Alumnos (`StudentsInfoWindow`):** Ícono de personas + matrícula activa. Explica la fórmula (`baseAlumnos × nivel`), el aporte económico por alumno (`$100` por ciclo) y un desglose en vivo por cada edificio adquirido.
* **Reputación (`ReputationInfoWindow`):** Barra de progreso vectorial redondeada y reactiva según rango de color:
  * **0% – 30%:** Rojo (`#E53935`) — Reputación Baja.
  * **31% – 60%:** Amarillo (`#FBC02D`) — Reputación Media.
  * **61% – 100%:** Verde (`#43A047`) — Reputación Alta / Buena.  
  Al tocarla explica cómo se calcula (`progreso de edificios + bonus de decisiones`), cómo sube, cómo baja, su finalidad y sus ventajas estratégicas.

---

### 🔹 Rama 2: `feature/vice-city-easter-egg-theme` — Tema Easter Egg Vice City / GTA VI

* **Activación Secreta sin Selector Manual:** No existe ningún botón en ajustes ni menú de pausa. `ThemeManager.esNombreEasterEgg()` normaliza tildes/diacríticos (`Normalizer.Form.NFD`), mayúsculas/minúsculas y espacios extra para activar el tema automáticamente al ingresar **`Jason Duval`** o **`Lucia Caminos`** al crear una nueva partida (y al cargar partidas guardadas en Room con ese nombre, sin modificar el esquema de base de datos). Al iniciar otra partida con un nombre distinto, el juego vuelve automáticamente al tema normal IPN.
* **Paleta Oficial Miami / Vice City (`ThemeManager.VICE_CITY_PALETTE`):**

| Token de Color | Hexadecimal | Uso en la Interfaz |
| :--- | :---: | :--- |
| **Ocean Black** | `#0D0221` | Fondos profundos de ventanas modales, bordes de botones y sombras de edificios |
| **Deep Violet** | `#3B146B` | Panel principal del HUD, base de degradado y fondo limpio del cielo/terreno |
| **Neon Purple** | `#7B208F` | Píldoras del HUD, estados presionados de botones y transición de atardecer |
| **Magenta** | `#C9349B` | Bordes de ventanas `VisWindow`, marco de `DialogoActor` y relleno superior de botones |
| **Coral Pink** | `#F36A78` | Botones interactivos, tintes del ícono de menú y ondas de ponchado de burbujas |
| **Coral** | `#F87572` | Transición cálida entre rosa y naranja en degradados |
| **Miami Peach** | `#FF9B55` | Hover de botones y atardecer cálido del degradado |
| **Warm Yellow** | `#FFB458` | Títulos de ventanas, textos de saldo, leyendas `+$X` y etiquetas del mapa |
| **Vice Blue** | `#00D2FF` | Acentos luminosos, texto de ingresos sobre burbujas y bordes de lotes disponibles |

* **Alcance y Excepciones del HUD:**
  * Aplica la paleta y degradados en `Bienvenida`, `SeleccionPartida`, `PartidasGuardadas`, `DialogoActor`, `PauseMenuWindow`, `StatsWindow`, `BuildingInfoWindow`, `DecisionEventWindow`, `SaveSelectionWindow`, `HudMetricWindows` y toasts de `GameScreen`.
  * En la barra superior y en el mapa: el **ícono de dinero**, las **monedas voladoras** y las **burbujas recolectables sobre edificios** pasan a ser **BuckMe** (`icon_buckme.png`), el **ícono de alumnos** adopta el degradado temático (`icon_students_vice.png`) y la **barra de progreso de reputación** conserva intacta su lógica rojo/amarillo/verde del Cambio 1.

---

### 🔹 Rama 3: `next-gen-campus-rework` — Corrección de FPS, Drag Fluido y Rework Estilo *Los Sims 3*

#### Diagnóstico de Causa Raíz vs. Solución Implementada

| Problema Detectado (Antes) | Causa Raíz Técnica Encontrada | Solución Implementada (Después) |
| :--- | :--- | :--- |
| **Caída drástica de FPS al hacer zoom out** | `Mapa_General.tmx` tiene **500×500 = 250,000 celdas** (98.8% pasto plano) usando un tileset `columns="0"` de 100 PNGs sueltos. Al alejar la cámara, `IsometricTiledMapRenderer` iteraba ~40,000–65,000 tiles por frame con cientos de cambios de textura OpenGL. | `OptimizedCampusRenderer` reemplaza el dibujado bruto por **1 único quad repetido de césped con mipmaps** + un índice espacial por chunks (`CampusSpatialIndex`) que dibuja únicamente los **~2,977 tiles de calle reales** visibles ordenados por textura, sobre un `SpriteBatch(4096)`. |
| **Arrastre (drag) lento y trabado** | `camera.position.lerp(targetCameraPos, 0.2f)` dependía de los FPS (a 10 FPS avanzaba 6 veces más lento que a 60 FPS), sin seguimiento 1:1 del dedo y sin inercia `fling`. | `MapCameraController` aplica **pan 1:1 instantáneo** calibrado a `(viewport * zoom) / screenPx` e inercia `fling` con **integral analítica exacta** (`(1 - e^{-k·Δt}) / k`), idéntica sin importar los FPS. |
| **Fondo negro rodeando el campus** | `clearScreen(0f, 0f, 0f, 1f)` en negro puro, posición inicial errónea `(-436, 1360)` en el vértice vacío y ausencia de límites de cámara. | Terreno verde expandido mucho más allá del área jugable, `clearScreen` al tono del terreno activo, centro inicial en `(15320, 4200)` (corazón del campus) y clamping estricto de cámara. |
| **Edificios pequeños y aspecto plano** | `ESCALA = 1.1f`, encogimiento `0.72f` en zoom out y texturas 2048×2048 sin mipmaps (aliasing y *cache thrashing* en GPU). | `ESCALA = 1.42f`, eliminación del encogimiento en zoom out, **mipmaps habilitados** (`MipMapLinearLinear`), sombras de contacto suaves, cercas blancas estilo *Los Sims 3* en lotes comprados y arboledas variadas (cipreses, árboles frondosos, árboles otoñales y arbustos) en un solo atlas. |
| **Terreno Vice City exclusivo** | En el Easter Egg el césped seguía verde estándar. | Cuando `ThemeManager.isViceCity` está activo, el terreno renderiza un **degradado diagonal Vice City** continuo + una capa tileable semitransparente de **textura orgánica de pasto**, manteniendo intactos edificios, calles, cercas blancas y árboles. |

---

## 3. Matriz Visual y Reporte Detallado de Elementos Gráficos Planos (Assets)

A continuación se documentan **por separado todos los elementos gráficos planos (PNG, JPG, audio y texturas procedurales)** utilizados en estas implementaciones, con su vista previa individual y especificación técnica completa:

### 3.1 Tabla Resumen de Assets Planos Integrados

| Vista Previa | Elemento / Archivo | Formato y Resolución | Rama / Tema | Rol y Animación Aplicada |
| :---: | :--- | :---: | :---: | :--- |
| <img src="../assets/bubble_coin.png" width="64" alt="Burbuja de moneda dorada" /> | **Burbuja Flotante y Moneda Voladora (Normal)**<br>`assets/bubble_coin.png` | PNG transparente<br>128×128 px | Fase 1<br>(Tema Normal) | Burbuja interactiva sobre edificios (oscilación senoidal *bobbing* + pulso) y sprite de monedas voladoras rotando en curva Bézier hacia el HUD. |
| <img src="../assets/ui/icon_coin.png" width="64" alt="Ícono de moneda HUD" /> | **Ícono de Dinero en Barra HUD (Normal)**<br>`assets/ui/icon_coin.png` | PNG transparente<br>128×128 px | Fase 1<br>(Tema Normal) | Ícono limpio en la píldora de Dinero superior izquierda; participa en la animación de rebote (`scale 1.0→1.16→1.0`) al impactar las monedas. |
| <img src="../assets/ui/icon_students.png" width="76" alt="Ícono de alumnos HUD" /> | **Ícono de Alumnos en Barra HUD (Normal)**<br>`assets/ui/icon_students.png` | PNG transparente<br>128×73 px | Fase 1<br>(Tema Normal) | Representación gráfica de matrícula estudiantil en la píldora clickeable de Alumnos (teñido cian suave en Scene2D). |
| <img src="../assets/ui/reputation_bar_low.png" width="110" alt="Rep Baja" /><br><img src="../assets/ui/reputation_bar_mid.png" width="110" alt="Rep Media" /><br><img src="../assets/ui/reputation_bar_high.png" width="110" alt="Rep Alta" /> | **Barra de Reputación Reactiva**<br>`assets/ui/reputation_bar_*.png` | PNG transparente<br>180×36 px | Fase 1<br>(Todos los temas) | Representa los 3 rangos dinámicos de reputación: Rojo (`0–30%`), Amarillo (`31–60%`) y Verde (`61–100%`). |
| <img src="../assets/themes/vice_city/icon_buckme.png" width="64" alt="Ícono BuckMe Vice City" /> | **Moneda / Logo BuckMe (Vice City)**<br>`assets/themes/vice_city/icon_buckme.png` | PNG transparente<br>128×128 px | Fase 2<br>(Easter Egg) | Reemplaza el ícono de dinero en la barra HUD, las **monedas voladoras** y las **burbujas recolectables sobre edificios** cuando el tema Vice City está activo. |
| <img src="../assets/themes/vice_city/icon_students_vice.png" width="76" alt="Ícono Alumnos Vice City" /> | **Ícono de Alumnos Degradado (Vice City)**<br>`assets/themes/vice_city/icon_students_vice.png` | PNG transparente<br>128×73 px | Fase 2<br>(Easter Egg) | Sustituye el ícono de alumnos en el HUD durante partidas Vice City conservando silueta limpia sin fondo y degradado violeta→magenta→coral→oro. |
| <img src="../assets/themes/vice_city/bg_vice_gradient.jpg" width="84" alt="Fondo degradado Vice City" /> | **Degradado Atardecer Vice City**<br>`assets/themes/vice_city/bg_vice_gradient.jpg` | JPG optimizado<br>640×384 px | Fase 2<br>(Easter Egg) | Overlay atmosférico en menús (`Bienvenida`, `SeleccionPartida`, `PartidasGuardadas`) y fondo del diálogo inicial tras detectar el Easter Egg. |
| <img src="../assets/campus_rework/grass_sims3.png" width="64" alt="Pasto Sims 3" /> | **Césped Orgánico *Sims 3***<br>`assets/campus_rework/grass_sims3.png` | PNG tileable<br>256×256 px | Fase 3<br>(Tema Normal) | Textura de césped orgánico cargada con mipmaps en `OptimizedCampusRenderer` (1 draw call para todo el terreno verde). |
| <img src="../assets/campus_rework/grass_vice_city.png" width="64" alt="Pasto Vice City" /> | **Terreno Degradado Vice City**<br>`assets/campus_rework/grass_vice_city.png` | PNG<br>256×256 px | Fase 3<br>(Vice City) | Degradado diagonal Miami con grano de pasto cargado en `OptimizedCampusRenderer` exclusivamente para el Easter Egg. |
| <img src="../assets/campus_rework/tree_cypress.png" width="52" alt="Ciprés" /> <img src="../assets/campus_rework/tree_leafy.png" width="52" alt="Árbol frondoso" /> | **Ciprés y Árbol Frondoso**<br>`assets/campus_rework/tree_cypress.png`<br>`assets/campus_rework/tree_leafy.png` | PNG transparente<br>128×160 px | Fase 3<br>(Rework *Sims 3*) | Sprites con sombra propia cargados con mipmaps para poblar las áreas verdes del campus con culling por chunks. |
| <img src="../assets/campus_rework/tree_autumn.png" width="52" alt="Árbol otoñal" /> <img src="../assets/campus_rework/bush_flowers.png" width="52" alt="Arbusto" /> | **Árbol Otoñal y Arbusto con Flores**<br>`assets/campus_rework/tree_autumn.png`<br>`assets/campus_rework/bush_flowers.png` | PNG transparente<br>128×160 px | Fase 3<br>(Rework *Sims 3*) | Variedad cromática estilo *Los Sims 3* móvil sin solapar avenidas ni lotes comprables. |
| <img src="../assets/campus_rework/fence_white.png" width="76" alt="Cerca blanca" /> | **Cerca Blanca de Lote Comprado**<br>`assets/campus_rework/fence_white.png` | PNG transparente<br>128×64 px | Fase 3<br>(Rework *Sims 3*) | Representación visual de las cercas blancas que delimitan los planteles adquiridos en el campus. |
| <img src="../assets/menuicon.png" width="56" alt="Ícono Menú IPN" /> | **Botón de Menú / Pausa**<br>`assets/menuicon.png` | PNG transparente | Base / Fase 1 y 2 | Acceso superior derecho al menú de pausa; adopta tinte *Coral Pink* (`#F36A78`) automáticamente en modo Vice City. |
| 🔊 *Audio WAV* | **Efecto Sonoro de Recolección**<br>`assets/coin.wav` | WAV PCM 16-bit<br>44.1 kHz | Fase 1 y 2 | Se reproduce mediante `AudioManager.reproducirSonidoDinero()` al ponchar la burbuja de ingresos respetando el estado de silencio. |

---

### 3.2 Ficha Detallada por Elemento Plano y Texturas Procedurales

#### 1. `assets/bubble_coin.png` — Burbuja Interactiva y Moneda Voladora (Tema Estándar)
* **Origen y optimización:** Recurso PNG con canal alfa optimizado para filtrado lineal (`TextureFilter.Linear`).
* **Uso en juego:**
  * Sobre cada edificio adquirido en `GameScreen.renderizarMundo()` con oscilación vertical (`sin(t * 4.5) * 20f`) y pulso de escala (`1.0 ± 0.08`).
  * Como sprite base en `CoinCollectionAnimator` para las 6–10 monedas que se desprenden de la leyenda `+$X` y vuelan girando (`0° → 360°`) por curva Bézier cuadrática hasta la píldora de saldo.
* **Clases vinculadas:** `GameScreen.kt`, `CoinCollectionAnimator.kt`.

#### 2. `assets/ui/icon_coin.png` — Ícono de Moneda en Barra HUD (Tema Estándar)
* **Origen y optimización:** Redimensionado con interpolación bicúbica de alta calidad a `128×128 px` (PNG transparente) para mantener nitidez en pantallas de alta densidad sin desperdiciar VRAM.
* **Uso en juego:** Ubicado a la izquierda del monto de dinero en `TopHudBar`. Al recibir impactos de monedas voladoras, escala junto con la píldora completa (`isTransform = true`) generando el rebote táctil.
* **Clases vinculadas:** `TopHudBar.kt`.

#### 3. `assets/ui/icon_students.png` — Ícono de Alumnos en Barra HUD (Tema Estándar)
* **Origen y optimización:** Optimizado desde recurso de alta resolución (`2752×1566 px`, 944 KB) a `128×73 px` (~15 KB), reduciendo ~98% el consumo de memoria gráfica en dispositivos móviles.
* **Uso en juego:** Acompaña al contador de matrícula en `TopHudBar` con un tinte cian suave (`#8CEBFF`) que armoniza con la tipografía de alumnos y responde al toque abriendo `StudentsInfoWindow`.
* **Clases vinculadas:** `TopHudBar.kt`, `StudentsInfoWindow`.

#### 4. `assets/themes/vice_city/icon_buckme.png` — Moneda Oficial BuckMe (Tema Vice City)
* **Origen y optimización:** Procesado desde el PNG sin fondo `buckme-gta6_nobg_png.png` a `128×128 px` con transparencia limpia y filtrado lineal.
* **Uso en juego (triple rol en partidas de Jason Duval / Lucia Caminos):**
  1. Reemplaza el ícono de moneda en la píldora de **Dinero** del HUD superior (`TopHudBar.setCoinIconDrawable`).
  2. Reemplaza las **monedas voladoras** en curva Bézier (`CoinCollectionAnimator.setCoinTexture`).
  3. Reemplaza las **burbujas recolectables flotantes** sobre los edificios del campus (`GameScreen.renderizarMundo`).
* **Clases vinculadas:** `ViceThemeUi.kt`, `TopHudBar.kt`, `CoinCollectionAnimator.kt`, `GameScreen.kt`.

#### 5. `assets/themes/vice_city/icon_students_vice.png` — Ícono de Alumnos Degradado (Tema Vice City)
* **Origen y optimización:** Extraído combinando la paleta degradada de `alumnos_tema_gta.jpg` con la máscara alfa anti-aliased de `icono_alumnos_png.png` (`128×73 px`, PNG 100% transparente sin fondo de cuadrícula).
* **Uso en juego:** Sustituye al ícono de alumnos en `TopHudBar` exclusivamente cuando el tema Vice City está activo, mostrando su degradado original violeta → magenta → coral → amarillo cálido sin tintes adicionales (`Color.WHITE`).
* **Clases vinculadas:** `ViceThemeUi.kt`, `TopHudBar.kt`.

#### 6. `assets/themes/vice_city/bg_vice_gradient.jpg` — Fondo Degradado Atardecer Vice City
* **Origen y optimización:** Reducido desde `1792×2400 px` (2.18 MB) a `640×384 px` para carga instantánea y bajo impacto en el tamaño del APK.
* **Uso en juego:** Superposición translúcida sobre `Bienvenida`, `SeleccionPartida` y `PartidasGuardadas`, así como fondo completo del diálogo introductorio en `GameScreen` en cuanto se confirma el nombre Easter Egg.
* **Clases vinculadas:** `ViceThemeUi.kt`, `Bienvenida.kt`, `SeleccionPartida.kt`, `PartidasGuardadas.kt`, `GameScreen.kt`.

#### 7. Elementos Vectoriales y Texturas Procedurales Generadas en Tiempo de Ejecución (`Pixmap`)
Además de los PNG/JPG anteriores, el motor genera texturas vectoriales limpias en memoria (con `dispose()` garantizado) para nitidez perfecta en cualquier resolución y máximo rendimiento en GPU:
* **Barra de Reputación Reactiva (`TopHudBar.kt`):** Pista y relleno con esquinas redondeadas generados vía `Pixmap` + `NinePatchDrawable`, cambiando dinámicamente de color según rango (`0–30` rojo `#E53935`, `31–60` amarillo `#FBC02D`, `61–100` verde `#43A047`).
* **Aro de Ponchado de Burbuja (`CoinCollectionAnimator.kt`):** Textura circular de `128×128 px` que se expande y desvanece al tocar cada burbuja (dorado en tema normal, *Coral Pink* en Vice City).
* **Césped Orgánico *Sims 3* y Degradado Vice City (`OptimizedCampusRenderer.kt`):** Textura tileable de `256×256 px` con mipmaps (`grassTexture`), degradado diagonal Vice City (`viceGrassGradientTexture`) y capa semitransparente de relieve de mechones de pasto (`grassDetailOverlayTexture`).
* **Atlas de Vegetación *Sims 3* (`OptimizedCampusRenderer.kt`):** Spritesheet único de `512×160 px` con mipmaps que empaqueta 4 elementos (ciprés verde alto, árbol frondoso verde, árbol otoñal dorado/naranja y arbusto con flores) dibujados en 1 solo draw call.
* **Sombras de Contacto, Lotes y Cercas Blancas (`OptimizedCampusRenderer.kt`):** Textura radial suave de sombra bajo edificios, rombo de jardín por lote y barandales/postes blancos alrededor de cada edificio comprado.

---

## 4. Galería Completa de Evidencias en Juego — Antes vs. Después

> 📁 **Carpeta de evidencias:** [`docs/evidencia/entrega-3/`](evidencia/entrega-3/README.md)

### 4.1 Fase 1 — Animación de Monedas Voladoras y Barra HUD Interactiva

| Antes (Barra Estática y Mala Proporción) | Después (Monedas Voladoras, Rebote y Barra en Píldoras) |
| :---: | :---: |
| <img src="evidencia/entrega-3/antes/antes_terreno_mala_proporcion.jpg" width="440" /><br><sub>**Antes:** Barra superior de texto plano sin interactividad y edificios chicos.</sub> | <img src="evidencia/entrega-3/despues/despues_animacion_monedas_volando.jpg" width="440" /><br><sub>**Después:** Monedas doradas volando en curva Bézier hacia la píldora de dinero con rebote y suma progresiva.</sub> |

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_modal_dinero.jpg" width="720" alt="Modal Dinero" /><br>
  <sub><b>Apartado Informativo de Dinero (<code>MoneyInfoWindow</code>):</b> Saldo exacto, guía de ingresos, historial y mensaje final al fondo del scroll.</sub>
</p>

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_modal_alumnos.jpg" width="720" alt="Modal Alumnos" /><br>
  <sub><b>Apartado de Matrícula y Alumnos (<code>StudentsInfoWindow</code>):</b> Dinámica de matrícula y desglose económico por plantel adquirido.</sub>
</p>

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_modal_reputacion.jpg" width="720" alt="Modal Reputación" /><br>
  <sub><b>Apartado de Reputación Institucional (<code>ReputationInfoWindow</code>):</b> Escala reactiva Rojo (0–30%) / Amarillo (31–60%) / Verde (61–100%) y explicación completa.</sub>
</p>

### 4.2 Fase 2 — Tema Easter Egg Vice City / GTA VI (`Jason Duval` / `Lucia Caminos`)

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_vice_city_buckme_burbujas.jpg" width="760" alt="Vice City Burbujas BuckMe" /><br>
  <sub><b>Campus Vice City Activo:</b> Pasto en degradado Vice City con textura orgánica, burbujas flotantes <b>BuckMe</b> sobre Palapas y Café Nvl 1, HUD morado con ícono <b>BuckMe</b> e ícono degradado de alumnos.</sub>
</p>

<p align="center">
  <img src="evidencia/entrega-3/despues/despues_vice_city_recoleccion_buckme.jpg" width="760" alt="Recolección BuckMe" /><br>
  <sub><b>Recolección con BuckMe:</b> Leyenda cálida <code>+$10.0K</code> al tocar la burbuja BuckMe antes de disparar las monedas voladoras hacia el HUD.</sub>
</p>

### 4.3 Fase 3 — Rendimiento 60 FPS en Zoom Out y Rework Estilo *Los Sims 3*

| Antes (Zoom Out con Fondo Negro y Edificios Pequeños) | Después (Terreno Verde *Sims 3*, Arboledas, Cercas y 60 FPS) |
| :---: | :---: |
| <img src="evidencia/entrega-3/antes/antes_elementos_pequenos_fondo_negro.jpg" width="440" /><br><sub>**Antes:** Fondo negro masivo alrededor del mapa, edificios pequeños y caída de FPS.</sub> | <img src="evidencia/entrega-3/despues/despues_terreno_rework_sims3.jpg" width="440" /><br><sub>**Después:** Terreno continuo sin vacío negro, arboledas variadas, lotes nítidos y navegación fluida a 60 FPS.</sub> |

<p align="center">
  <img src="evidencia/entrega-3/antes/antes_terreno_verde_plano.jpg" width="680" alt="Antes terreno verde plano" /><br>
  <sub><b>Referencia adicional (Antes):</b> Terreno plano sin textura ni vegetación con barras laterales negras.</sub>
</p>

### 4.4 Videos Demostrativos

* **Antes (lag y arrastre lento en zoom out):** [▶ antes_movimiento_no_fluido.mp4 (28 MB)](evidencia/entrega-3/videos/antes_movimiento_no_fluido.mp4)
* **Después (Rework 60 FPS, fluidez y nuevos elementos — 81.7 MB):** *Adjuntado en Pull Request / GitHub Release.*
* **Después (Easter Egg `Lucia Caminos` — Tema Vice City — 132.4 MB):** *Adjuntado en Pull Request / GitHub Release (supera el límite estricto de 100 MB por archivo de GitHub).*

---

## 5. Cobertura de Pruebas Automatizadas (65/65 JUnit Tests en Verde)

Todas las nuevas lógicas fueron diseñadas sin dependencia directa de OpenGL/libGDX para ejecutarse en CI con `./gradlew :core:test`:
* `CoinHistoryManagerTest` (3 pruebas): saldo inicial, orden cronológico, totales y límite de registros.
* `HudMetricsHelperTest` (4 pruebas): rangos exactos de reputación (`0..30`, `31..60`, `61..100`), verificación literal del mensaje final de monedas y convergencia exacta de `ProgressiveMoneyCounter` (incluso ante gastos concurrentes).
* `ThemeManagerTest` (4 pruebas): detección insensible a mayúsculas/minúsculas/acentos/espacios para `Jason Duval` y `Lucia Caminos`, rechazo de otros nombres y restauración en `GameState.reset()`.
* `MapCameraControllerTest` (4 pruebas): arrastre 1:1 exacto en cualquier zoom, consistencia de inercia `fling` entre 15 FPS y 60 FPS, clamping de bordes y límites de zoom.
* `CampusSpatialIndexTest` (2 pruebas): consultas por chunks visibles y prevención de solapamiento de árboles sobre lotes comprables.
* Pruebas heredadas de Entrega 1 y 2 (`AutoGuardadoTest`, `AudioManagerTest`, `BuildingIncomeManagerTest`, `CycleTimeControllerTest`, `DecisionEngineTest`, `GameStateTest`, `ReglaDeCompraTest`): **100% sin regresiones**.
