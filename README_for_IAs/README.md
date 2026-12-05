# AI Context / Contexto para IAs — EDU Tycoon (IPN Tycoon)

## 🇺🇸 English — Delivery 3 Architecture Update (Dec 2026)

In addition to the Android 16 / Play Store baseline documented below, **Delivery 3 (`v1.2.0`)** introduced three decoupled packages inside `core/src/main/kotlin/io/moviles/IPN_Tycoon/` and three standalone asset folders inside `assets/`:

* **`ui/` (`TopHudBar`, `HudMetricWindows`, `CoinCollectionAnimator`) + `engine/` (`CoinHistoryManager`, `HudMetricsHelper`, `ProgressiveMoneyCounter`):**
  - Clickable top-left HUD bar (Money, Students, Reputation with reactive `0–30` Red / `31–60` Yellow / `61–100` Green progress bar) + animated Bézier flying coins with HUD bounce.
  - Standalone PNGs in `assets/ui/` (`icon_coin.png`, `icon_students.png`, `reputation_bar_*.png`).
* **`theme/` (`ThemeManager`, `ViceThemeUi`):**
  - Secret Vice City / GTA VI Easter Egg auto-activated by player name (`Jason Duval` / `Lucia Caminos`, case- and accent-insensitive), persisting via `GameState.nombreJugador` with zero Room schema changes.
  - Standalone assets in `assets/themes/vice_city/` (`icon_buckme.png`, `icon_students_vice.png`, `bg_vice_gradient.jpg`).
* **`map/` (`OptimizedCampusRenderer`, `MapCameraController`, `CampusSpatialIndex`):**
  - Replaces slow 250,000-cell `IsometricTiledMapRenderer` passes with a 1-draw-call repeating grass quad (green *Sims 3* or Vice City gradient grass), spatially culled road tiles, 1:1 pan + analytical FPS-independent fling, mipmapped buildings (`ESCALA = 1.42f`), white picket fences, and standalone PNG sprites in `assets/campus_rework/`.
* **Verification:** `./gradlew :core:test` runs **65 pure-Kotlin/JUnit 4 unit tests** (headless-safe) and `./gradlew assembleDebug` builds the Android APK. Never commit local reference folders like `Material Nuevo/`.

---

## 🇲🇽 Español — Contexto Base del Repositorio

Esta carpeta existe para que una IA que abra este repo por primera vez pueda
trabajar sin volver a descubrir todo desde cero. Léela antes de tocar nada.

Última actualización de arquitectura (Entrega 3): **4 de diciembre de 2026** (contexto Play Store: **15 de agosto de 2026**).

## Qué es esto

Juego de simulación educativa hecho con **libGDX** en Kotlin, publicado en Google
Play como **EDU Tycoon** (paquete `io.moviles.IPN_Tycoon`). Proyecto escolar del
IPN. Actualmente en **prueba cerrada (Alpha)**, con la solicitud de acceso a
producción enviada el 15 ago 2026 y en revisión.

## Dónde está cada cosa

El código está en este repositorio. **Lo que no está en el repositorio, y sin lo
cual no se puede publicar, vive aquí:**

```
C:\Users\gabri\Downloads\EduTycoon PlayStore\
```

Ahí está la llave de subida. Sin ella la app no se puede actualizar nunca más.
Ver [01-entorno-local.md](01-entorno-local.md).

## Índice

| Archivo | Qué contiene |
|---|---|
| [01-entorno-local.md](01-entorno-local.md) | Rutas de esta laptop, herramientas instaladas, versiones, dónde está la llave |
| [02-proyecto.md](02-proyecto.md) | Estructura de módulos, versiones del build, comandos útiles |
| [03-migracion-android-16.md](03-migracion-android-16.md) | Registro completo de la migración a API 36 (agosto 2026) |
| [04-publicacion-play.md](04-publicacion-play.md) | Llave de firma, historial de versiones, cómo se hace un release |
| [05-acceso-a-produccion.md](05-acceso-a-produccion.md) | Las 9 respuestas enviadas a Google, con fecha, y qué hacer si rechazan |
| [tools/](tools/) | Scripts de verificación de AAB y de alineación de páginas de 16 KB |

## Reglas de trabajo con este repo

1. **No hagas commits sin que Gabriel lo pida explícitamente.** Deja los cambios
   en el árbol de trabajo y descríbelos.
2. **Nunca escribas contraseñas en ningún archivo**, ni siquiera en los de esta
   carpeta. La contraseña de la llave de subida existe, la tiene Gabriel, y no
   está documentada en ningún sitio del repo a propósito.
3. **Android Studio está abierto sobre este proyecto y modifica archivos por su
   cuenta.** Durante la migración de agosto 2026, el Upgrade Assistant cambió
   `build.gradle`, `gradle.properties` y `gradle-wrapper.properties` a mitad de
   la sesión. Si ves cambios que no hiciste tú, probablemente vengan de ahí:
   revisa el diff antes de atribuirlos.
4. **Verifica, no supongas.** Casi todo lo que se dio por sentado al empezar la
   migración resultó falso (ver [03](03-migracion-android-16.md)). Las
   herramientas de `tools/` existen justo para eso.

## Estado actual

`targetSdk 36`, `versionCode 5`, `versionName 1.3.1`, publicada en prueba cerrada
el 14 ago 2026, cumpliendo el requisito de nivel de API de Play cuya fecha límite
era el 31 de agosto de 2026.

Solicitud de acceso a producción enviada el **15 ago 2026, 6:04 p.m.**, en
revisión. Google responde en 7 días o menos, por correo al propietario de la
cuenta. **Producción sigue inactiva**: que aprueben la solicitud solo habilita el
permiso, no publica nada.

## Lo que quedó pendiente

Ninguna de las dos bloquea, pero conviene no perderlas de vista:

- **`useLegacyPackaging`**: el bundle sale con `extractNativeLibs="true"`. Cumple
  16 KB igualmente, pero no es la configuración que Google documenta como
  correcta. Ver [03](03-migracion-android-16.md).
- **Nunca se probó en hardware real.** Toda la verificación de la migración a
  API 36 fue análisis estático del bundle; jamás se conectó un dispositivo.
