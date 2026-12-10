# Publicación en Google Play

## La app

| | |
|---|---|
| Nombre en Play | **EDU Tycoon** |
| Paquete | `io.moviles.IPN_Tycoon` |
| Estado | La 1.4 (código 6) está en producción. Se envió a revisión el 8 dic 2026, en producción y en la prueba cerrada (Alpha), y el 10 dic 2026 Play Console la mostraba activa en producción. La publicación administrada está desactivada, así que lo que Google aprueba sale solo |
| Alcance | 21 países o regiones (Play Console, 7 dic 2026) |
| Cuenta | Gabriel tiene acceso a Play Console |
| Política de privacidad | https://gabrielhuav.github.io/EDU_Tycoon/policy_en_es.html (ver [abajo](#política-de-privacidad)) |

## Política de privacidad

- **URL:** https://gabrielhuav.github.io/EDU_Tycoon/policy_en_es.html. Está en inglés y en
  español, y se publicó el 9 de diciembre de 2026.
- **Dónde vive:** GitHub Pages la sirve desde la rama `gh-pages`, igual que en
  POW. Esa rama solo tiene `policy_en_es.html`.
- **Protección:** el ruleset `protect-gh-pages` impide borrar la rama, hacerle
  force push o actualizarla directamente. Solo los admins (Gabriel) se lo
  saltan. **No la borres:** POW tuvo dos rechazos de Play porque, sin
  `gh-pages`, su política daba 404.
- **Contenido:** dice que la app no recopila datos. No pide permiso de
  internet, no tiene cuentas ni SDKs de anuncios o analítica, y solo guarda
  partidas y ajustes en el teléfono, que pueden entrar en el respaldo de
  Android (`allowBackup="true"`). Si algo de eso cambia, hay que actualizar la
  política, su fecha y el formulario de Seguridad de los datos.
- **En la ficha de Play:** hasta el 10 dic 2026 la ficha enlazaba
  `https://emmanueljuarez14.github.io/EDU_Tycoon/policy_en_es.html#espanol`.
  Esa página son los Términos y Condiciones del repo de Emmanuel Juárez, el
  mismo archivo que `policy_en_es.html` en la raíz de `main`; su URL está en
  `PS/Términos y Condiciones`. No se presenta como política de privacidad, no
  tiene correo de contacto y Gabriel no controla ese repo. Ese día, con el OK
  de Gabriel, se cambió en Play Console (Contenido de la app → Política de
  Privacidad) por la URL de arriba, y el cambio se envió a revisión. Confirma
  en «Descripción general de la publicación» que Google lo aprobó.
- **Falta el enlace dentro de la app.** Play Console pide enlazar la política
  en la ficha y también dentro de la app, aunque la app no toque datos
  personales. EDU todavía no lo tiene.

## Llave de subida

**Sin esta llave no se puede publicar una actualización. No hay alternativa.**

| | |
|---|---|
| Archivo en la PC de escritorio | **Pendiente de copiar** (sigue así al 7 dic 2026). Destino recomendado: `C:\Users\gabri\.android\keystores\edutycoon-upload.p12` |
| Archivo en la laptop vieja | `C:\Users\gabri\Downloads\Apps Google Play Store\EduTycoon PlayStore\Edu_Tycoon` (sin extensión) |
| Formato | PKCS12 |
| Alias | `KEY0` |
| Propietario | `C=55749, ST=Mexico, L=Tecamac, CN=Kevin Zarco Sosa` |
| Válido | 12 jun 2026 → 6 jun 2051 |
| SHA-256 | `C3:0C:C5:09:E8:75:69:C2:8B:04:45:3D:CA:A1:DD:B8:88:B0:DD:B0:7D:93:F6:29:A1:FE:22:B4:80:17:2B:38` |
| SHA-1 | `E7:04:FA:DE:77:FD:00:F5:CE:B6:28:4F:7F:C0:5A:34:37:A0:84:40` |

La creó **Kevin Zarco Sosa** (`kzarcos1900@alumno.ipn.mx`), colaborador del
proyecto, y se la compartió a Gabriel. La contraseña la tiene Gabriel y **no está
documentada en ningún archivo de este repo, a propósito. No la pidas ni la
escribas.**

Para confirmar que un almacén candidato es el correcto, compara su huella con la
de arriba (esto pide la contraseña, córrelo tú, no la IA):

```bash
keytool -list -v -keystore "C:\Users\gabri\.android\keystores\edutycoon-upload.p12" -alias KEY0
```

Esa es la ruta de la PC de escritorio una vez copiada la llave. En la laptop vieja
usa la ruta de la tabla de arriba.

Para verificar un AAB **ya firmado** no hace falta contraseña: el certificado
viaja dentro del bundle. Usa `tools/checkaab.py` (ver [tools/](tools/)).

## Historial de versiones

| versionName | versionCode | Fecha | targetSdk |
|---|---|---|---|
| 1.0 | 1 | 12 jun 2026 | — |
| 1.1 | 2 | 13 jun 2026 | — |
| 1.2 | 3 | 13 jun 2026 | 35 |
| 1.3 | 4 | 22 jun 2026 | 35 |
| 1.3.1 | 5 | 14 ago 2026 (Alpha), luego Producción | 36 |
| 1.4 | 6 | 8 dic 2026 (Alpha y Producción); activa en Producción al 10 dic 2026 | 36 |

**Después de la 1.4, la siguiente versión debe usar `versionCode 7` o mayor.**
Confirma siempre el último código en Play Console antes de subir.

Trampa importante: **el repo y Play se desincronizan.** La versión 1.3 (código 4)
nunca se commiteó — Kevin la construyó en local. Durante la migración, git decía
`versionCode 3 / 1.2` mientras Play ya tenía la 1.3. **Nunca deduzcas el
siguiente versionCode del repo; míralo en Play Console** (Prueba cerrada →
Historial de versiones). Si repites un código, Play rechaza el AAB al instante.

## La 1.4 (7 dic 2026)

Es la primera versión con todo lo de los alumnos (ver
[README](README.md#estado-actual)). Lo que impedía subirla quedó así:

1. **Peso.** Con el campus del #7, la descarga habría quedado en unos 260 MB, y
   Play acepta como máximo **200 MB** por dispositivo. Se comprimieron con
   pngquant 142 PNG de `assets/`: la carpeta bajó de 259 MB a 82 MB, y la
   descarga, de 161 MB en la 1.3.1 a **84 MB** en la 1.4, medida con
   `bundletool build-apks` y `bundletool get-size total`. Cuatro edificios se
   quedaron como estaban porque pngquant no alcanzaba la calidad mínima:
   `Biologicaslvl3.png`, `Arte_diseño_deporte_lvl2.png`,
   `Arte_diseño_deporte_lvl3.png` y `Matematicaslvl3.png`. Para los PNG que
   lleguen después, ver «Comprimir los PNG nuevos», abajo.
2. **Música de los menús.** Se retiró `Route 1 Morning Breeze.mp3`, que tenía
   riesgo alto en [`docs/Licencias.md`](../docs/Licencias.md). Los menús usan
   `audio/campus.ogg`, la misma pista del campus
   (`AudioManager.PISTA_MENUS`), hasta que Gabriel consiga una propia.
3. **Actualización encima de la 1.3.1.** Se probó en el emulador de 16 KB con la
   variante release, con R8: una partida creada en la 1.3.1 (Room v4) aparece y
   carga en la 1.4 (Room v9). `MigracionRivalTest` pasa sus 7 pruebas.
4. **Versión:** `versionCode 6`, `versionName "1.4"`.
5. **minSdk 24.** Al subir la 1.4, Play la rechazó: su protección automática,
   activa en la app, exige minSdk 24 o más, y el juego declaraba 21. Se subió a
   24 el 8 dic 2026, lo que deja fuera Android 5.0 a 6.0; la app tenía 3
   dispositivos activos al mes. El empaquetado de las librerías nativas quedó
   como estaba (ver [03](03-migracion-android-16.md)), y el release se volvió a
   probar en el emulador de 16 KB.
6. **Firma:** en la laptop vieja, donde está la llave, con `jarsigner` (ver
   «Cómo se hace un release».

## Cómo se hace un release

No hay `signingConfig` en el build, así que `./gradlew :android:bundleRelease`
produce un AAB **sin firmar**. La firma es manual.

1. **Subir la versión** en `android/build.gradle`: `versionCode` (mayor que el
   último de Play) y `versionName`.
2. **Sincronizar Gradle en Android Studio** (el icono del elefante). Saltarse
   esto ya causó un error real: el bundle salió con el `versionName` viejo
   porque Studio usó una sincronización obsoleta.
3. **Build → Generate Signed App Bundle**, con la llave de arriba. La salida
   suele quedar en `android/release/android-release.aab`.

   Sin Android Studio, como se firmó la 1.4: genera el AAB sin firmar con
   `./gradlew :android:bundleRelease` y fírmalo con `jarsigner`, desde la raíz
   del repo. Lo corre Gabriel, porque pide la contraseña:

   ```powershell
   & "C:\Program Files\Amazon Corretto\jdk21.0.4_7\bin\jarsigner.exe" -keystore "C:\Users\gabri\Downloads\Apps Google Play Store\EduTycoon PlayStore\Edu_Tycoon" -storetype PKCS12 -sigalg SHA256withRSA -digestalg SHA-256 -signedjar android\release\edutycoon-<versión>.aab android\build\outputs\bundle\release\android-release.aab KEY0
   ```

   Al terminar avisa que el certificado es autofirmado: es normal en una llave
   de subida.
4. **Verificar el bundle antes de subirlo** con los scripts de `tools/`:
   versionCode, versionName, targetSdk y la huella de la firma.
5. **Subir** en Play Console → Prueba cerrada → Alpha → Crear versión.

Queda pendiente automatizarlo con un workflow de GitHub Actions como el de POW,
que firme el AAB al unir un PR a `main` y lo deje como artefacto si el PR lleva
la etiqueta `manual-play-upload`. Ver [08](08-workflow-release-pendiente.md).

### Regenerar el zip de símbolos nativos (opcional)

Silencia la advertencia de Play sobre símbolos de depuración. Ver
[03-migracion-android-16.md](03-migracion-android-16.md) para por qué no se
puede automatizar en el build:

```bash
python README_for_IAs/tools/mksymbols.py
```

Se sube en Play Console → Explorador de bundles → la versión → Descargas.

### Comprimir los PNG nuevos

Los PNG que llegan en los PRs vienen sin comprimir, y un edificio pesa varios
MB. Antes de unir un PR con imágenes, comprímelas como en la 1.4:

```bash
pngquant --quality=40-95 --speed 1 --strip --skip-if-larger --force --ext .png archivo.png
```

- pngquant 2.17.0 se baja de <https://pngquant.org>. No está instalado en
  ninguna de las dos PCs.
- Reduce la imagen a una paleta de 256 colores con transparencia, y libGDX la
  lee igual. Si no alcanza la calidad 40, deja el archivo como estaba y sale con
  el código 99.
- `--strip` borra los metadatos, incluidos los C2PA que dicen con qué
  herramienta se hizo la imagen. Antes de comprimir, anota esa herramienta en
  [`docs/Licencias.md`](../docs/Licencias.md).
- Compara en el emulador que se vean igual y mide otra vez la descarga con
  bundletool.

## Cosas a vigilar

- **Tamaño.** La descarga para instalaciones nuevas va en **84 MB** con la 1.4
  (161 MB en la 1.3.1). El tope de Play es 200 MB por dispositivo, y un PR con
  PNG sin comprimir lo acerca rápido.
- **El AAB no se versiona.** `android/release/` está en `.gitignore`. El de la
  1.3.1 pesaba ~160 MB, más que el límite de 100 MB de GitHub; el de la 1.4,
  unos 87 MB.
- **Advertencia de símbolos nativos**: aparecerá en cada subida mientras no se
  suba el zip a mano. No bloquea.
- **Protección automática de Play.** Está activa en la app (Protegido con Play)
  y exige `minSdk 24` o más. Con menos, Play rechaza el AAB al subirlo.
- **Recomendaciones de Play Console** (7 dic 2026). Pide quitar las
  restricciones de orientación y de tamaño en pantallas grandes, pero el juego
  está exento por `android:appCategory="game"` (ver
  [06](06-guia-para-desarrolladores.md)). También recomienda la optimización de
  R8, que ya está activa (`minifyEnabled true`). Lo más probable es que la
  recomendación venga de las reglas `-keep` amplias de
  `android/proguard-rules.pro` (scene2d, VisUI y ktx). En la 1.4 no se tocaron.

## Acceso a producción

**Concedido el 19 de agosto de 2026.** La solicitud se envió el 15 de agosto a
las 6:04 p.m.

Las nueve respuestas enviadas, la coherencia entre ellas y qué hacer si rechazan
están en [05-acceso-a-produccion.md](05-acceso-a-produccion.md).
