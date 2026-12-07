# EDU Tycoon

[Español](README.md) · **English**

Build your own campus at Mexico's Instituto Politécnico Nacional. Buy and upgrade
schools, attract students, and compete against an optional AI-controlled rival
in an isometric management game. Play offline without an account.

[Get it free on Google Play](https://play.google.com/store/apps/details?id=io.moviles.IPN_Tycoon)

## Gameplay

- Explore the campus and enter the buildings you own. Assign construction crews
  to purchases and upgrades, and place decorations to improve student well-being.
- Solve building challenges to gain knowledge and unlock upgrades. Manage your
  energy, health, budget, and reputation as campus decisions arise.
- Tap a building's income bubble to collect its earnings. The HUD shows your
  balance and student count and lets you pause or speed up the school cycle.
  Buildings produce less at night unless you pay to turn on the lights.
- Enable the rival to compete for students. Once you choose a save slot, the
  game saves automatically during play and when you leave.

## Build and test

The game uses Kotlin, libGDX, KTX, VisUI, and gdx-ai. Room stores saved games and
Tiled is used to edit the campus map.

- `core` contains the shared game screens, map rendering, economy, and rival logic.
- `android` contains the Android launcher and Room database.
- `assets` contains the maps, textures, fonts, and sounds packaged with the app.

Clone the project and open it in Android Studio with JDK 17 or later and
Android SDK Platform 36. Use the Gradle wrapper from the project root.
On Windows, use `gradlew.bat` in place of `./gradlew`.

```sh
git clone https://github.com/gabrielhuav/EDU_Tycoon.git
cd EDU_Tycoon
./gradlew :core:test :android:assembleDebug
```

Run `./gradlew :android:connectedAndroidTest` with a connected device or emulator
to test Room and its migrations. See the [developer guide](README_for_IAs/06-guia-para-desarrolladores.md)
for Android Studio setup and the release workflow.

## Documentation

- [Test matrix](docs/pruebas.md) with automated and manual checks.
- [Campus rendering and camera QA](docs/entrega-3.md) with a bilingual technical note.
- [Rival institute design](docs/rival-ia.md) for the student market and AI behavior.

## Contributing and license

Changes reach `main` through pull requests reviewed by the repository maintainer.
Attach screenshots and videos to the PR discussion. Keep signing credentials,
`local.properties`, and app binaries out of the repository.

EDU Tycoon is developed by students at the Instituto Politécnico Nacional.
See the [contributors](https://github.com/gabrielhuav/EDU_Tycoon/graphs/contributors)
and the [MIT license](LICENSE).
