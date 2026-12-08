<p align="center"><b>Español</b> · <a href="README_EN.md">English</a></p>

<p align="center">
  <img src="assets/back_main.png" alt="Portada de EDU Tycoon en pixel art: un campus politécnico con fuentes, jardines y alumnos, bajo el lema «Construye tu imperio educativo»" width="100%">
</p>

<p align="center">
  <b>Un juego tycoon isométrico para Android: construye tu propio Politécnico, escuela por escuela.</b><br>
  Compra y mejora edificios, supera retos, decora el campus y gánale los alumnos al Instituto Rival. Se juega sin conexión y sin cuentas.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=io.moviles.IPN_Tycoon"><img alt="Disponible en Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/es-419_badge_web_generic.png" height="72"></a>
</p>

<p align="center">
  <img alt="Versión 1.4" src="https://img.shields.io/badge/versi%C3%B3n-1.4-6C1D45?style=for-the-badge">
  <img alt="Kotlin 2.2" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="libGDX 1.14" src="https://img.shields.io/badge/libGDX-1.14-E74A45?style=for-the-badge">
  <img alt="Android 7.0 a 16 (API 24 a 36)" src="https://img.shields.io/badge/Android-API_24%E2%80%9336-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <a href="LICENSE"><img alt="Licencia MIT" src="https://img.shields.io/badge/licencia-MIT-lightgrey?style=for-the-badge"></a>
  <a href="https://github.com/gabrielhuav/EDU_Tycoon/actions/workflows/android-ci.yml"><img alt="Estado de Android CI" src="https://github.com/gabrielhuav/EDU_Tycoon/actions/workflows/android-ci.yml/badge.svg?branch=main"></a>
</p>

<p align="center">
  <a href="#-el-campus">El campus</a> ·
  <a href="#-cómo-se-juega">Cómo se juega</a> ·
  <a href="#-controles">Controles</a> ·
  <a href="#-compilar-y-probar">Compilar</a> ·
  <a href="#-arquitectura">Arquitectura</a> ·
  <a href="#-cómo-contribuir">Contribuir</a> ·
  <a href="#-créditos">Créditos</a>
</p>

---

## ✨ Lo más destacado

- **El Politécnico en tu teléfono**: un campus isométrico con 18 edificios, de la Escuela de Computación y Arquitectura a la Biblioteca Central, el Museo Tezozómoc o la Cafetería.
- **Compra, construye y mejora**: una cuadrilla levanta cada obra, y cada mejora cambia el aspecto del edificio y atrae más alumnos.
- **Retos en cada edificio**: 90 preguntas de opción múltiple, cinco por edificio, que dan conocimiento y dinero.
- **Un rival con IA, si lo quieres**: el Instituto Rival compra y mejora en el mismo mapa. Elige Fácil, Normal o Difícil, y revisa sus decisiones en «Inteligencia del rival».
- **Un campus vivo**: día y noche, decisiones que mueven tu dinero y tu reputación, decoraciones politécnicas y paros si creces sin áreas comunes.
- **El Ing. Cárdenas te guía**: un recorrido al empezar cada partida nueva y consejos cuando el campus los necesita.
- **Sin conexión**: sin cuentas ni internet, con autoguardado en tres ranuras.
- El juego está en **español**.

## 🏫 El campus

Las imágenes de esta sección son arte del juego, tal como está en [`assets/`](assets/).

<table>
  <tr>
    <td width="33%" align="center"><img src="assets/Mapa/Edificios/Arquitecturalvl1.png" alt="Arquitectura en nivel 1: un edificio de concreto y vidrio con un compás en la fachada" width="100%"><br><sub><b>Nivel 1</b></sub></td>
    <td width="33%" align="center"><img src="assets/Mapa/Edificios/Arquitecturalvl2.png" alt="Arquitectura en nivel 2: una torre de vidrio con escalera en espiral y un compás gigante en la plaza" width="100%"><br><sub><b>Nivel 2</b></sub></td>
    <td width="33%" align="center"><img src="assets/Mapa/Edificios/Arquitecturalvl3.png" alt="Arquitectura en nivel 3: un edificio triangular con fuentes, jardines y una esfera armilar en la azotea" width="100%"><br><sub><b>Nivel 3</b></sub></td>
  </tr>
  <tr>
    <td colspan="3" align="center"><sub><b>Cada mejora cambia el edificio</b>: Arquitectura en sus tres niveles</sub></td>
  </tr>
</table>

<table>
  <tr>
    <td width="50%" align="center">
      <img src="assets/Mapa/Edificios/computointeriorlvl2.png" alt="Interior de la Escuela de Computación: salas con computadoras, un cuarto de servidores y una zona de descanso con pufs" width="100%"><br>
      <sub><b>Interiores</b>: entra a los edificios que compraste, como la Escuela de Computación en nivel 2</sub>
    </td>
    <td width="50%" align="center">
      <img src="assets/Mapa/Decoraciones/estatua_cardenas.png" alt="Plaza con la estatua de Lázaro Cárdenas, bancas, jardines y alumnos" width="100%"><br>
      <sub><b>Estatua de Lázaro Cárdenas</b>: la decoración que más popularidad da</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="assets/Mapa/Decoraciones/establo_burritos.png" alt="Establo con tres burros blancos, pacas de paja y una cerca de madera" width="100%"><br>
      <sub><b>Establo de Burritos Blancos</b>: la primera decoración del catálogo</sub>
    </td>
    <td width="50%" align="center">
      <img src="assets/Mapa/Decoraciones/jardin_guinda.png" alt="Jardín con mesas y sombrillas guinda y blanco donde estudian los alumnos" width="100%"><br>
      <sub><b>Jardín y Mesas El Queso</b>: áreas comunes para que el alumnado no se inconforme</sub>
    </td>
  </tr>
</table>

<details>
<summary><b>Los 18 edificios y las 8 decoraciones</b></summary>
<br>

**Edificios**: Escuela de Computación · Dirección General · Mac and Cheese · Cafetería · Auditorio Alejo Peralta · Arquitectura · Biológicas · Bioquímica · Matemáticas · Escuela de Medicina · Consultorio Universitario · Museo Tezozómoc · Escuela de Turismo · Palapas · Biblioteca Central · Arte, Diseño y Deporte · Dormitorios Universitarios · Escuela de Gastronomía

| Decoración | Precio | Popularidad |
|---|---:|---:|
| Establo de Burritos Blancos | $500K | +5 % |
| Plaza de Banderas Politécnicas | $1.2M | +6 % |
| Jardín y Mesas El Queso | $2.5M | +7 % |
| Parque de Calistenia IPN | $4.8M | +8 % |
| Estacionamiento y Ciclopuerto | $8.5M | +9 % |
| Fuente del Engrane Politécnico | $14M | +11 % |
| Campo de Fútbol Burros Blancos | $21M | +13 % |
| Estatua de Lázaro Cárdenas | $30M | +16 % |

Con las ocho, la popularidad sube 75 %. El diseño completo está en [`docs/decoraciones-ipn.md`](docs/decoraciones-ipn.md).

</details>

## 🎮 Cómo se juega

<table>
  <tr>
    <td width="120" align="center"><img src="assets/sprite_saludando.png" alt="Retrato en pixel art del Ing. Cárdenas saludando" width="104"></td>
    <td>
      <b>Ing. Cárdenas</b><br>
      <i>«¡Bienvenido, Director! Vamos a darte un recorrido rápido por las herramientas de gestión.»</i><br>
      <sub>Así empieza cada partida nueva: tu asesor te muestra el dinero, las burbujas de monedas, los alumnos y los retos, y te señala dónde comprar tu primer edificio.</sub>
    </td>
  </tr>
</table>

Eres el director. Empiezas con un presupuesto y haces crecer la escuela ciclo tras ciclo:

```mermaid
flowchart LR
    A["💰 Cobra las burbujas<br/>de monedas"] --> B["🏗️ Compra o mejora<br/>un edificio"]
    B --> C["👷 Una cuadrilla<br/>levanta la obra"]
    C --> D["🎓 Llegan más alumnos<br/>y más ingresos"]
    D --> A
    E["📚 Supera los retos<br/>de cada edificio"] -->|conocimiento| B
    F["🌳 Decora el campus"] -->|popularidad| D
```

| | |
|---|---|
| 🏫 **Campus isométrico** | 18 edificios del Politécnico en un mapa que recorres con el dedo |
| 🏗️ **Compra y mejora** | Cada edificio sube de nivel, cambia de aspecto y recibe más alumnos |
| 👷 **Cuadrillas de obra** | Las compras y mejoras tardan: una cuadrilla las construye, las demás esperan en cola y puedes contratar más |
| 💰 **Burbujas de ingresos** | Cada edificio produce a su ritmo; toca la burbuja y las monedas vuelan a tu contador |
| 📚 **Conocimiento, energía y salud** | Los retos dan conocimiento. Sin energía, descansa en los Dormitorios; sin comer, baja la salud y se recupera comprando alimentos. Si la salud llega a 0, la partida se reinicia |
| 🌙 **Día y noche** | De noche los edificios producen a la mitad, salvo que pagues las luces; cada amanecer trae el resumen del día |
| 🫏 **Decoraciones politécnicas** | Ocho decoraciones suben la popularidad; si creces sin áreas comunes, el alumnado se inconforma y hay paros |
| 🚪 **Interiores** | Entra a los edificios que compraste para ver su interior en cada nivel |
| ⚖️ **Decisiones** | Donaciones dudosas, patrocinios o una visita de la SEP: cada elección mueve tu dinero y tu reputación |
| 🤖 **Instituto Rival** | Una IA hecha con gdx-ai que ahorra, compra y compite por los mismos alumnos. Se elige al crear la partida (Sin rival, Fácil, Normal o Difícil) y se enciende o se apaga en Pausa |
| 🏆 **Victoria o derrota** | Con el rival activo, dominar el mercado tres ciclos seguidos te da la victoria, y quedarte sin cuota, la derrota (en Normal, a partir del ciclo 10) |
| ⏩ **Control del tiempo** | Juega a 1x, acelera a 2x o pausa el ciclo escolar desde el HUD |
| 🎨 **Tema secreto** | Con el nombre correcto, el campus cambia a la paleta Atardecer Guinda, con sus propios colores e íconos |
| 💾 **Autoguardado** | Tres ranuras; la partida se guarda sola cada ciclo, al salir y al cambiar de app |
| 🎵 **Música y sonido** | Música de fondo, ambiente propio en el campus y en los interiores, y el sonido de las monedas; se apaga desde Pausa |

## 👆 Controles

| Acción | Cómo |
|---|---|
| Mover la cámara | Arrastra con un dedo |
| Acercar o alejar | Pellizca con dos dedos |
| Comprar, mejorar, resolver retos o entrar al interior | Toca el edificio para abrir su ficha |
| Cobrar | Toca la burbuja de monedas sobre un edificio |
| Decorar | Toca una zona de decoración o usa **DECORAR** |
| Pausar o acelerar | **PAUSA**, **1x** y **2x** en el HUD |
| Guardar, ver estadísticas, encender el rival o apagar el sonido | **MENÚ** |

## 🚀 Compilar y probar

Necesitas **Android Studio**, el **JDK 17** o uno más nuevo (el CI usa el 21) y el SDK de Android con la **plataforma 36**.

1. Clona el repositorio:
   ```bash
   git clone https://github.com/gabrielhuav/EDU_Tycoon.git
   ```
2. Ábrelo en Android Studio y espera a que Gradle sincronice. Android Studio crea `local.properties` con la ruta de tu SDK; ese archivo no se sube.
3. Ejecuta la configuración **android** en un emulador o en tu teléfono.

Desde la terminal, con el wrapper de Gradle (`gradlew.bat` en Windows):

| Tarea | Qué hace |
|---|---|
| `./gradlew :core:test` | Pruebas unitarias del juego |
| `./gradlew :android:assembleDebug` | APK de depuración |
| `./gradlew :android:installDebug` | Instala el APK en el dispositivo o emulador conectado |
| `./gradlew :android:connectedAndroidTest` | Pruebas instrumentadas (Room y sus migraciones) en un dispositivo |
| `./gradlew :android:lint` | Revisión de Android lint |

Cada PR y cada push a `main` pasan por [Android CI](https://github.com/gabrielhuav/EDU_Tycoon/actions/workflows/android-ci.yml), que corre las pruebas unitarias y arma el APK de depuración. El entorno completo, las versiones del build y cómo se publica en Google Play están en [`README_for_IAs/`](README_for_IAs/README.md).

## 🧩 Arquitectura

EDU Tycoon está escrito en **Kotlin** sobre [libGDX](https://libgdx.com/), con [KTX](https://libktx.github.io/) y VisUI para la interfaz, gdx-ai para el rival y Room para las partidas guardadas. El mapa del campus se edita en [Tiled](https://www.mapeditor.org/).

```mermaid
flowchart LR
    B["Bienvenida<br/>Bienvenida.kt"] --> S["Menú de partidas<br/>SeleccionPartida.kt"]
    S -->|Nueva partida| D["Dificultad del rival<br/>DificultadRivalWindow.kt"]
    D --> G["Campus<br/>GameScreen.kt"]
    S -->|Cargar partida| P["Tres ranuras<br/>PartidasGuardadas.kt"]
    P --> G
    G --> I["Interiores"]
    G <-->|GameSaveManager| R[("Room · esquema v9<br/>android/")]
```

| Pieza | Qué hace |
|---|---|
| [`Main.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/Main.kt) | Arranca libGDX y VisUI y registra las cuatro pantallas |
| [`GameScreen.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/GameScreen.kt) | El campus: dibuja el mapa isométrico y atiende la cámara, los toques y las ventanas |
| [`HUDTematico.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/HUDTematico.kt) | La barra de dinero, alumnos, conocimiento, energía y salud |
| [`engine/`](core/src/main/kotlin/io/moviles/IPN_Tycoon/engine/) | El ciclo de juego, la economía, las cuadrillas, el día y la noche, las decisiones y el audio |
| [`rival/`](core/src/main/kotlin/io/moviles/IPN_Tycoon/rival/) | El Instituto Rival: el mercado de alumnos y la máquina de estados de gdx-ai |
| [`Decoracion.kt`](core/src/main/kotlin/io/moviles/IPN_Tycoon/Decoracion.kt) | El catálogo de decoraciones y su bono de popularidad |
| [`theme/`](core/src/main/kotlin/io/moviles/IPN_Tycoon/theme/) | El tema normal y el secreto |
| [`AppDatabase.kt`](android/src/main/kotlin/io/moviles/IPN_Tycoon/android/database/AppDatabase.kt) | La base de datos Room; el juego la usa a través de `GameSaveManager` |

```text
.
├── core/                  # el juego: pantallas, mapa, economía y rival
│   └── src/test/          # pruebas unitarias (JUnit)
├── android/               # lanzador de Android, base de datos Room y pruebas instrumentadas
├── assets/                # mapas de Tiled, texturas, audio y fuentes que van dentro de la app
├── docs/                  # diseño, matrices de pruebas y entregas del curso
├── README_for_IAs/        # entorno, publicación en Google Play y guía para desarrolladores
├── herramientas/          # scripts de Python para los niveles de Tiled y el mapa de Android
├── PS/                    # material para la ficha de Google Play
├── .github/workflows/     # Android CI: pruebas unitarias y APK de depuración
├── *_NIVELES_TILED.bat    # atajos de Windows para los scripts de herramientas/
├── policy_en_es.html      # términos y condiciones, en español e inglés
└── LICENSE                # MIT
```

## 🤝 Cómo contribuir

- Todo cambio entra a `main` por PR, y el PR necesita la aprobación del responsable del repositorio.
- Corre `./gradlew :core:test` antes de abrir el PR; el CI lo vuelve a correr.
- **No subas capturas de pantalla ni otras imágenes que no sean parte del juego.** La evidencia de QA (capturas, videos) se adjunta en la descripción o en un comentario del PR, arrastrándola al cuadro de texto de GitHub. En el repositorio solo van los registros de texto y las imágenes de `assets/` que usa la app.
- No subas llaves de firma, contraseñas, `local.properties` ni archivos `.aab` o `.apk`: el `.gitignore` ya los excluye.

Si eres nuevo en el proyecto, empieza por la [guía para desarrolladores](README_for_IAs/06-guia-para-desarrolladores.md).

### Etiquetas de los PRs

| Etiqueta | Significado |
|---|---|
| `Android` | El cambio afecta la versión de Android |
| `qa-pending` | Está en control de calidad |
| `manual-play-upload` | Requiere generar el AAB firmado y subirlo a mano a Play Console (el workflow que lo genera está [pendiente](README_for_IAs/08-workflow-release-pendiente.md)) |
| `Android-Release` | Listo para publicarse en Google Play |

## 📚 Documentación

| Documento | Qué contiene |
|---|---|
| [`README_for_IAs/`](README_for_IAs/README.md) | Entorno, estructura del proyecto, publicación en Google Play y reglas para asistentes de IA |
| [`README_for_IAs/06-guia-para-desarrolladores.md`](README_for_IAs/06-guia-para-desarrolladores.md) | Guía para desarrolladores: el código, las pantallas y dónde tocar cada cosa |
| [`docs/rival-ia.md`](docs/rival-ia.md) | Diseño del Instituto Rival y del mercado de alumnos |
| [`docs/decoraciones-ipn.md`](docs/decoraciones-ipn.md) | Decoraciones politécnicas, popularidad y paros |
| [`docs/pruebas.md`](docs/pruebas.md) | Matriz de pruebas automáticas y manuales |
| [`docs/entrega-2.md`](docs/entrega-2.md) · [`docs/entrega-3.md`](docs/entrega-3.md) | Expedientes de las entregas del curso |
| [`docs/Licencias.md`](docs/Licencias.md) | Origen y licencia de los recursos de terceros |
| [`docs/evidencia/`](docs/evidencia/) | Registros de texto de las pruebas |

## 📅 Historial de versiones

| Versión | Código | Fecha | Novedades |
|---|---|---|---|
| **1.4** | 6 | 8 dic 2026 ([#19](https://github.com/gabrielhuav/EDU_Tycoon/pull/19)) | Lo que se integró entre noviembre y diciembre de 2026: burbujas de ingresos, decisiones, autoguardado y audio; el Instituto Rival y sus dificultades; decoraciones, popularidad y paros con el Ing. Cárdenas; cuadrillas de obra y día y noche; monedas animadas y el HUD nuevo; un campus más estable y fluido; el tema secreto; el diálogo y las etiquetas nuevas del mapa. Además, la descarga baja a unos 84 MB, los menús estrenan música, se corrige un cierre al entrar que dependía del idioma del teléfono y el juego pasa a pedir Android 7.0 o posterior |
| 1.3.1 | 5 | 14 ago 2026 | Apunta a Android 16 (API 36), como pide Google Play |
| 1.0 a 1.3 | 1 a 4 | 12 al 22 jun 2026 | Primeras versiones en Google Play |

## 📍 Estado del proyecto

- **La 1.4 se envió a Google Play el 8 dic 2026**, a producción y a prueba cerrada ([#19](https://github.com/gabrielhuav/EDU_Tycoon/pull/19)). Trae todo lo nuevo de `main` y comprime los PNG para que la descarga quede en unos 84 MB, por debajo del tope de 200 MB de Google Play.
- **Pide Android 7.0 o posterior.** La protección automática de Google Play exige como mínimo la API 24. Con la 1.4, los teléfonos con Android 5 o 6 ya no pueden instalar el juego, y quien ya lo tenía se queda con la 1.3.1.
- Solo hay versión para Android, y el juego está en español.

## 👥 Créditos

EDU Tycoon nació en marzo de 2026 en la unidad de aprendizaje *Desarrollo de aplicaciones móviles nativas* de la Escuela Superior de Cómputo (ESCOM) del IPN. Lo inició [Emmanuel Juarez Palma](https://github.com/EmmanuelJuarez14) y crece con los PRs de alumnos de la ESCOM. Gracias a todos los que han aportado:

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

La lista completa está en la [gráfica de contribuidores](https://github.com/gabrielhuav/EDU_Tycoon/graphs/contributors) y en los [PRs unidos](https://github.com/gabrielhuav/EDU_Tycoon/pulls?q=is%3Apr+is%3Amerged).

## 📄 Licencia

El código está bajo la [licencia MIT](LICENSE), © 2026 Emmanuel Juarez Palma. El origen y la licencia de los recursos de terceros están en [`docs/Licencias.md`](docs/Licencias.md).

Google Play y el logotipo de Google Play son marcas de Google LLC.

## 🔁 Mantener este README al día

- Este README tiene un gemelo en inglés, [`README_EN.md`](README_EN.md). Si cambias uno, cambia el otro en el mismo PR: un dato que no coincide entre los dos es un error.
- Las imágenes salen de `assets/`, porque en el repositorio no se suben capturas. Si una de ellas cambia de nombre o de formato, actualiza su ruta aquí y en el gemelo.
- Al publicar una versión, cambia la insignia de versión, quita «En preparación» de su fila en el historial y actualiza el estado del proyecto.
- La próxima versión necesita `versionCode 7` o más, porque Google Play rechaza los códigos que ya usó. El `minSdk` no puede bajar de 24: la protección automática de Google Play rechaza el AAB.
- Los detalles técnicos van en [`README_for_IAs/`](README_for_IAs/README.md); desde aquí solo se enlazan.
