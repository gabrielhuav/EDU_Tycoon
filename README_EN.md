<p align="center"><a href="README.md">Español</a> · <b>English</b></p>

<p align="center">
  <img src="assets/back_main.png" alt="EDU Tycoon pixel-art title art: a polytechnic campus with fountains, gardens and students under the motto «Construye tu imperio educativo» (Build your educational empire)" width="100%">
</p>

<p align="center">
  <b>An isometric tycoon game for Android: build your own Polytechnic, school by school.</b><br>
  Buy and upgrade buildings, pass challenges, decorate the campus and win students over from the Rival Institute. It plays offline, with no account.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=io.moviles.IPN_Tycoon"><img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="72"></a>
</p>

<p align="center">
  <img alt="Version 1.4" src="https://img.shields.io/badge/version-1.4-6C1D45?style=for-the-badge">
  <img alt="Kotlin 2.2" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="libGDX 1.14" src="https://img.shields.io/badge/libGDX-1.14-E74A45?style=for-the-badge">
  <img alt="Android 7.0 to 16 (API 24 to 36)" src="https://img.shields.io/badge/Android-API_24%E2%80%9336-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/badge/license-MIT-lightgrey?style=for-the-badge"></a>
  <a href="https://github.com/gabrielhuav/EDU_Tycoon/actions/workflows/android-ci.yml"><img alt="Android CI status" src="https://github.com/gabrielhuav/EDU_Tycoon/actions/workflows/android-ci.yml/badge.svg?branch=main"></a>
</p>

<p align="center">
  <a href="#-the-campus">The campus</a> ·
  <a href="#-how-to-play">How to play</a> ·
  <a href="#-controls">Controls</a> ·
  <a href="#-build-and-test">Build</a> ·
  <a href="#-architecture">Architecture</a> ·
  <a href="#-contributing">Contributing</a> ·
  <a href="#-credits">Credits</a>
</p>

---

## ✨ Highlights

- **The Polytechnic on your phone**: an isometric campus with 18 buildings, from the School of Computing and Architecture to the Central Library, the Tezozómoc Museum and the Cafeteria.
- **Buy, build and upgrade**: a construction crew builds each project, and every upgrade changes how the building looks and brings in more students.
- **Challenges in every building**: 90 multiple-choice questions, five per building, that earn knowledge and money.
- **An AI rival, if you want one**: the Rival Institute buys and upgrades on the same map. Pick Easy, Normal or Hard, and review its decisions in «Inteligencia del rival».
- **A living campus**: day and night, decisions that move your money and your reputation, Polytechnic decorations, and strikes if you grow without common areas.
- **Ing. Cárdenas guides you**: a tour at the start of every new game, and advice when the campus needs it.
- **Offline**: no accounts and no internet, with autosave in three slots.
- The in-game text is in **Spanish**.

## 🏫 The campus

The images in this section are game art, exactly as it ships in [`assets/`](assets/).

<table>
  <tr>
    <td width="33%" align="center"><img src="assets/Mapa/Edificios/Arquitecturalvl1.png" alt="Architecture at level 1: a concrete and glass building with a compass on its front" width="100%"><br><sub><b>Level 1</b></sub></td>
    <td width="33%" align="center"><img src="assets/Mapa/Edificios/Arquitecturalvl2.png" alt="Architecture at level 2: a glass tower with a spiral staircase and a giant compass in the plaza" width="100%"><br><sub><b>Level 2</b></sub></td>
    <td width="33%" align="center"><img src="assets/Mapa/Edificios/Arquitecturalvl3.png" alt="Architecture at level 3: a triangular building with fountains, gardens and an armillary sphere on the roof" width="100%"><br><sub><b>Level 3</b></sub></td>
  </tr>
  <tr>
    <td colspan="3" align="center"><sub><b>Every upgrade changes the building</b>: Architecture (Arquitectura) at its three levels</sub></td>
  </tr>
</table>

<table>
  <tr>
    <td width="50%" align="center">
      <img src="assets/Mapa/Edificios/computointeriorlvl2.png" alt="Inside the School of Computing: computer rooms, a server room and a lounge with beanbags" width="100%"><br>
      <sub><b>Interiors</b>: step inside the buildings you own, like the School of Computing at level 2</sub>
    </td>
    <td width="50%" align="center">
      <img src="assets/Mapa/Decoraciones/estatua_cardenas.png" alt="A plaza with a statue of Lázaro Cárdenas, benches, gardens and students" width="100%"><br>
      <sub><b>Lázaro Cárdenas Statue</b>: the decoration with the biggest popularity bonus</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="assets/Mapa/Decoraciones/establo_burritos.png" alt="A stable with three white donkeys, hay bales and a wooden fence" width="100%"><br>
      <sub><b>White Donkeys Stable</b>: the first decoration in the catalog</sub>
    </td>
    <td width="50%" align="center">
      <img src="assets/Mapa/Decoraciones/jardin_guinda.png" alt="A garden with tables and maroon-and-white umbrellas where students study" width="100%"><br>
      <sub><b>El Queso Garden and Tables</b>: common areas keep students from getting restless</sub>
    </td>
  </tr>
</table>

<details>
<summary><b>The 18 buildings and 8 decorations</b> (names as they appear in the game)</summary>
<br>

**Buildings**: Escuela de Computación · Dirección General · Mac and Cheese · Cafetería · Auditorio Alejo Peralta · Arquitectura · Biológicas · Bioquímica · Matemáticas · Escuela de Medicina · Consultorio Universitario · Museo Tezozómoc · Escuela de Turismo · Palapas · Biblioteca Central · Arte, Diseño y Deporte · Dormitorios Universitarios · Escuela de Gastronomía

| Decoration | Price | Popularity |
|---|---:|---:|
| Establo de Burritos Blancos | $500K | +5% |
| Plaza de Banderas Politécnicas | $1.2M | +6% |
| Jardín y Mesas El Queso | $2.5M | +7% |
| Parque de Calistenia IPN | $4.8M | +8% |
| Estacionamiento y Ciclopuerto | $8.5M | +9% |
| Fuente del Engrane Politécnico | $14M | +11% |
| Campo de Fútbol Burros Blancos | $21M | +13% |
| Estatua de Lázaro Cárdenas | $30M | +16% |

With all eight, popularity rises 75%. The full design is in [`docs/decoraciones-ipn.md`](docs/decoraciones-ipn.md), in Spanish.

</details>

## 🎮 How to play

<table>
  <tr>
    <td width="120" align="center"><img src="assets/sprite_saludando.png" alt="Pixel-art portrait of Ing. Cárdenas waving" width="104"></td>
    <td>
      <b>Ing. Cárdenas</b><br>
      <i>«¡Bienvenido, Director! Vamos a darte un recorrido rápido por las herramientas de gestión.»</i><br>
      <sub>"Welcome, Director! Let's give you a quick tour of the management tools." That's how every new game begins: your advisor shows you your money, the coin bubbles, your students and the challenges, and points out where to buy your first building.</sub>
    </td>
  </tr>
</table>

You are the director. You start with a budget and grow the school one cycle at a time:

```mermaid
flowchart LR
    A["💰 Collect the<br/>coin bubbles"] --> B["🏗️ Buy or upgrade<br/>a building"]
    B --> C["👷 A crew<br/>builds it"]
    C --> D["🎓 More students<br/>and more income"]
    D --> A
    E["📚 Pass each<br/>building's challenges"] -->|knowledge| B
    F["🌳 Decorate the campus"] -->|popularity| D
```

| | |
|---|---|
| 🏫 **Isometric campus** | 18 Polytechnic buildings on a map you explore with your finger |
| 🏗️ **Buy and upgrade** | Each building levels up, changes its look and takes in more students |
| 👷 **Construction crews** | Purchases and upgrades take time: a crew builds them, the rest wait in a queue, and you can hire more crews |
| 💰 **Income bubbles** | Each building earns at its own pace; tap its bubble and the coins fly to your counter |
| 📚 **Knowledge, energy and health** | Challenges earn knowledge. Out of energy? Rest in the Dormitories. Skip meals and your health drops; buying food restores it. If your health reaches 0, the game restarts |
| 🌙 **Day and night** | At night buildings earn half, unless you pay for the lights; every sunrise brings a summary of the day |
| 🫏 **Polytechnic decorations** | Eight decorations raise popularity; grow without common areas and students get restless and go on strike |
| 🚪 **Interiors** | Step inside the buildings you own to see their interior at every level |
| ⚖️ **Decisions** | Shady donations, sponsorships or a visit from the Ministry of Education (SEP): every choice moves your money and your reputation |
| 🤖 **Rival Institute** | An AI built with gdx-ai that saves, buys and competes for the same students. You choose it when you create a game (No rival, Easy, Normal or Hard) and switch it on or off from Pause |
| 🏆 **Victory or defeat** | With the rival on, dominate the market for three cycles in a row to win; lose your share and you lose (on Normal, from cycle 10) |
| ⏩ **Time control** | Play at 1x, speed up to 2x or pause the school cycle from the HUD |
| 🎨 **Secret theme** | Enter the right name and the campus switches to the Atardecer Guinda palette, with its own colors and icons |
| 💾 **Autosave** | Three slots; the game saves itself every cycle, when you quit and when you switch apps |
| 🎵 **Music and sound** | Background music, ambient sound for the campus and the interiors, and the coin sound; turn it off from Pause |

## 👆 Controls

The buttons keep their in-game Spanish labels.

| Action | How |
|---|---|
| Move the camera | Drag with one finger |
| Zoom in or out | Pinch with two fingers |
| Buy, upgrade, take challenges or step inside | Tap a building to open its card |
| Collect | Tap the coin bubble above a building |
| Decorate | Tap a decoration spot or use **DECORAR** |
| Pause or speed up | **PAUSA**, **1x** and **2x** on the HUD |
| Save, see statistics, turn the rival on or the sound off | **MENÚ** |

## 🚀 Build and test

You need **Android Studio**, **JDK 17** or newer (CI uses 21) and the Android SDK with **platform 36**.

1. Clone the repository:
   ```bash
   git clone https://github.com/gabrielhuav/EDU_Tycoon.git
   ```
2. Open it in Android Studio and wait for the Gradle sync. Android Studio creates `local.properties` with the path to your SDK; that file is not committed.
3. Run the **android** configuration on an emulator or your phone.

From the command line, with the Gradle wrapper (`gradlew.bat` on Windows):

| Task | What it does |
|---|---|
| `./gradlew :core:test` | Game unit tests |
| `./gradlew :android:assembleDebug` | Debug APK |
| `./gradlew :android:installDebug` | Installs the APK on the connected device or emulator |
| `./gradlew :android:connectedAndroidTest` | Instrumented tests (Room and its migrations) on a device |
| `./gradlew :android:lint` | Android lint checks |

Every PR and every push to `main` goes through [Android CI](https://github.com/gabrielhuav/EDU_Tycoon/actions/workflows/android-ci.yml), which runs the unit tests and builds the debug APK. The full setup, the build versions and the Google Play release process are in [`README_for_IAs/`](README_for_IAs/README.md), in Spanish.

## 🧩 Architecture

EDU Tycoon is written in **Kotlin** on [libGDX](https://libgdx.com/), with [KTX](https://libktx.github.io/) and VisUI for the interface, gdx-ai for the rival and Room for saved games. The campus map is edited in [Tiled](https://www.mapeditor.org/).

```mermaid
flowchart LR
    B["Welcome<br/>Bienvenida.kt"] --> S["Game menu<br/>SeleccionPartida.kt"]
    S -->|New game| D["Rival difficulty<br/>DificultadRivalWindow.kt"]
    D --> G["Campus<br/>GameScreen.kt"]
    S -->|Load game| P["Three slots<br/>PartidasGuardadas.kt"]
    P --> G
    G --> I["Interiors"]
    G <-->|GameSaveManager| R[("Room · schema v9<br/>android/")]
```

| Piece | What it does |
|---|---|
| [`Main.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/Main.kt) | Starts libGDX and VisUI and registers the four screens |
| [`GameScreen.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/GameScreen.kt) | The campus: draws the isometric map and handles the camera, touch input and windows |
| [`HUDTematico.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/HUDTematico.kt) | The bar with money, students, knowledge, energy and health |
| [`engine/`](core/src/main/kotlin/io/moviles/IPN_Tycoon/engine/) | The game cycle, economy, crews, day and night, decisions and audio |
| [`rival/`](core/src/main/kotlin/io/moviles/IPN_Tycoon/rival/) | The Rival Institute: the student market and the gdx-ai state machine |
| [`Decoracion.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/Decoracion.kt) | The decoration catalog and its popularity bonus |
| [`theme/`](core/src/main/kotlin/io/moviles/IPN_Tycoon/theme/) | The default theme and the secret one |
| [`AppDatabase.kt`](android/src/main/kotlin/io/moviles/IPN_Tycoon/android/database/AppDatabase.kt) | The Room database; the game uses it through `GameSaveManager` |

```text
.
├── core/                  # the game: screens, map, economy and rival
│   └── src/test/          # unit tests (JUnit)
├── android/               # Android launcher, Room database and instrumented tests
├── assets/                # Tiled maps, textures, audio and fonts packaged with the app
├── docs/                  # design notes, test matrices and course deliverables (Spanish)
├── README_for_IAs/        # setup, Google Play releases and developer guide (Spanish)
├── herramientas/          # Python scripts for the Tiled levels and the Android map
├── PS/                    # material for the Google Play listing
├── .github/workflows/     # Android CI: unit tests and debug APK
├── *_NIVELES_TILED.bat    # Windows shortcuts for the scripts in herramientas/
├── policy_en_es.html      # terms and conditions, in Spanish and English
└── LICENSE                # MIT
```

## 🤝 Contributing

- Every change reaches `main` through a pull request, and the PR needs the repository maintainer's approval.
- Run `./gradlew :core:test` before you open the PR; CI runs it again.
- **Don't commit screenshots or any other images that aren't part of the game.** Attach QA evidence (screenshots, videos) to the PR description or a PR comment by dragging it into GitHub's text box. The repository only holds text logs and the `assets/` images the app uses.
- Don't commit signing keys, passwords, `local.properties`, or `.aab` and `.apk` files: `.gitignore` already excludes them.

New to the project? Start with the [developer guide](README_for_IAs/06-guia-para-desarrolladores.md), in Spanish.

### PR labels

| Label | Meaning |
|---|---|
| `Android` | The change affects the Android version |
| `qa-pending` | It is in quality control |
| `manual-play-upload` | Needs a signed AAB uploaded to Play Console by hand (the workflow that would build it is [pending](README_for_IAs/08-workflow-release-pendiente.md)) |
| `Android-Release` | Ready to be published on Google Play |

## 📚 Documentation

All of these documents are in Spanish.

| Document | What it covers |
|---|---|
| [`README_for_IAs/`](README_for_IAs/README.md) | Setup, project structure, Google Play releases and rules for AI assistants |
| [`README_for_IAs/06-guia-para-desarrolladores.md`](README_for_IAs/06-guia-para-desarrolladores.md) | Developer guide: the code, the screens and where to change each thing |
| [`docs/rival-ia.md`](docs/rival-ia.md) | Design of the Rival Institute and the student market |
| [`docs/decoraciones-ipn.md`](docs/decoraciones-ipn.md) | Polytechnic decorations, popularity and strikes |
| [`docs/pruebas.md`](docs/pruebas.md) | Matrix of automated and manual tests |
| [`docs/entrega-2.md`](docs/entrega-2.md) · [`docs/entrega-3.md`](docs/entrega-3.md) | Records of the course deliverables |
| [`docs/Licencias.md`](docs/Licencias.md) | Origin and license of third-party resources |
| [`docs/evidencia/`](docs/evidencia/) | Text logs from the tests |

## 📅 Release history

| Version | Code | Date | Highlights |
|---|---|---|---|
| **1.4** | 6 | 2026-12-08 ([#19](https://github.com/gabrielhuav/EDU_Tycoon/pull/19)) | Everything merged in November and December 2026: income bubbles, decisions, autosave and audio; the Rival Institute and its difficulty levels; decorations, popularity and strikes with Ing. Cárdenas; construction crews and day and night; animated coins and the new HUD; a more stable, smoother campus; the secret theme; the new dialogue box and map labels. The download also drops to about 84 MB, the menus get new music, a crash on launch that depended on the phone's language is fixed, and the game now needs Android 7.0 or later |
| 1.3.1 | 5 | 2026-08-14 | Targets Android 16 (API 36), as Google Play requires |
| 1.0 to 1.3 | 1 to 4 | 2026-06-12 to 06-22 | First Google Play releases |

## 📍 Project status

- **1.4 was sent to Google Play on 2026-12-08**, to production and closed testing ([#19](https://github.com/gabrielhuav/EDU_Tycoon/pull/19)). It brings everything new in `main` and compresses the PNGs so the download stays at about 84 MB, under Google Play's 200 MB cap.
- **It needs Android 7.0 or later.** Google Play's automatic protection requires API 24 at least. With 1.4, phones on Android 5 or 6 can no longer install the game, and those that already had it keep 1.3.1.
- The game is Android only, and its text is in Spanish.

## 👥 Credits

EDU Tycoon was born in March 2026 in the *Desarrollo de aplicaciones móviles nativas* (native mobile app development) course at the Escuela Superior de Cómputo (ESCOM) of Mexico's Instituto Politécnico Nacional (IPN). [Emmanuel Juarez Palma](https://github.com/EmmanuelJuarez14) started it, and it keeps growing through pull requests from ESCOM students. Thanks to everyone who has contributed:

<table>
  <tr>
    <td align="center" width="20%"><a href="https://github.com/EmmanuelJuarez14"><img src="https://github.com/EmmanuelJuarez14.png?size=120" width="72" alt="EmmanuelJuarez14"><br><sub><b>EmmanuelJuarez14</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/BrandonVel47"><img src="https://github.com/BrandonVel47.png?size=120" width="72" alt="BrandonVel47"><br><sub><b>BrandonVel47</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/gabrielhuav"><img src="https://github.com/gabrielhuav.png?size=120" width="72" alt="gabrielhuav"><br><sub><b>gabrielhuav</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/hernandezalvirdemariaguadalupe-cyber"><img src="https://github.com/hernandezalvirdemariaguadalupe-cyber.png?size=120" width="72" alt="hernandezalvirdemariaguadalupe-cyber"><br><sub><b>hernandezalvirdemariaguadalupe-cyber</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/jesusGoliat"><img src="https://github.com/jesusGoliat.png?size=120" width="72" alt="jesusGoliat"><br><sub><b>jesusGoliat</b></sub></a></td>
  </tr>
  <tr>
    <td align="center" width="20%"><a href="https://github.com/JulioCesarCaballero"><img src="https://github.com/JulioCesarCaballero.png?size=120" width="72" alt="JulioCesarCaballero"><br><sub><b>JulioCesarCaballero</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/KZarcoSosa"><img src="https://github.com/KZarcoSosa.png?size=120" width="72" alt="KZarcoSosa"><br><sub><b>KZarcoSosa</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/ManuelAAM"><img src="https://github.com/ManuelAAM.png?size=120" width="72" alt="ManuelAAM"><br><sub><b>ManuelAAM</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/MiguelCruz10"><img src="https://github.com/MiguelCruz10.png?size=120" width="72" alt="MiguelCruz10"><br><sub><b>MiguelCruz10</b></sub></a></td>
    <td align="center" width="20%"><a href="https://github.com/Oziel29"><img src="https://github.com/Oziel29.png?size=120" width="72" alt="Oziel29"><br><sub><b>Oziel29</b></sub></a></td>
  </tr>
</table>

The full list is in the [contributors graph](https://github.com/gabrielhuav/EDU_Tycoon/graphs/contributors) and the [merged pull requests](https://github.com/gabrielhuav/EDU_Tycoon/pulls?q=is%3Apr+is%3Amerged).

## 📄 License

The code is under the [MIT license](LICENSE), © 2026 Emmanuel Juarez Palma. The origin and license of third-party resources are in [`docs/Licencias.md`](docs/Licencias.md).

Google Play and the Google Play logo are trademarks of Google LLC.

## 🔁 Keeping this README current

- This README has a Spanish twin, [`README.md`](README.md). If you change one, change the other in the same pull request: a fact that differs between them is a bug.
- The images come from `assets/`, because screenshots don't go in the repository. If one of them changes name or format, update its path here and in the twin.
- When a version ships, update the version badge, remove «In preparation» from its row in the release history and update the project status.
- The next version needs `versionCode 7` or higher, because Google Play rejects codes it has already used. `minSdk` can't go below 24: Google Play's automatic protection rejects the AAB.
- Technical details belong in [`README_for_IAs/`](README_for_IAs/README.md); this README only links to them.
