# Herramientas de verificación

Scripts sin dependencias externas, escritos para Python 3.7, la versión de la
laptop vieja; en la PC de escritorio corren igual con 3.10. Se usan desde la raíz
del repo.

Existen porque las herramientas normales no sirven para esto: el manifest dentro
de un AAB va en protobuf y `aapt2` no lo lee, y `bundletool` no está instalado.

## `checkaab.py` — verificar un bundle antes de subirlo

El más útil. Comprueba de un golpe versionCode, versionName, targetSdk,
`appCategory`, si está firmado, y la alineación de 16 KB de las nativas.

```bash
python README_for_IAs/tools/checkaab.py android/release/android-release.aab
```

Salida esperada de un bundle listo para subir:

```
-- Manifest --
   package          io.moviles.IPN_Tycoon
   versionCode      5
   versionName      1.3.1
   minSdkVersion    21
   targetSdkVersion 36
   appCategory      game
-- Firma --
   firmado con META-INF/KEY0.RSA
-- Librerias nativas (paginas de 16 KB) --
   12 de 12 librerias cumplen 16 KB
```

Deja el certificado extraído en una carpeta temporal para que verifiques la
huella. Esto **no pide contraseña**: el certificado es público y viaja dentro del
propio bundle.

```bash
keytool -printcert -file <ruta que imprima el script>
```

La huella SHA-256 debe coincidir con la de
[../04-publicacion-play.md](../04-publicacion-play.md). Si no coincide, el
bundle se firmó con la llave equivocada y Play lo rechazará.

Sale con código 1 si alguna `.so` no cumple 16 KB. Los workflows le pasan además
`--firmado`, `--version-code` y `--version-name`, y entonces también falla si el
bundle no está firmado o si el manifest no trae esa versión:

```bash
python README_for_IAs/tools/checkaab.py <aab> --firmado --version-code 7 --version-name 1.5
```

## `elfalign.py` — alineación de páginas de 16 KB

Revisa cualquier carpeta con `.so`. Útil para comprobar las librerías antes de
empaquetar, o después de subir la versión de libGDX.

```bash
python README_for_IAs/tools/elfalign.py android/libs
```

Lee el `p_align` de los segmentos `PT_LOAD` de cada ELF, que debe ser ≥ 16384.
Devuelve código de salida 1 si alguna falla, así que sirve en un script.

## `mksymbols.py` — zip de símbolos para Play Console

```bash
python README_for_IAs/tools/mksymbols.py
```

Toma el `versionCode` de `version.properties` y deja el zip en
`android/release/`. Ver [../03-migracion-android-16.md](../03-migracion-android-16.md)
para por qué esto no se puede resolver desde el build.

## Las revisiones de la compuerta de PR

Estos tres los corre `.github/workflows/android-ci.yml`, pero también sirven en
local, desde la raíz del repo. Salen con código 1 si algo falla. Ver
[../08-workflow-release-pendiente.md](../08-workflow-release-pendiente.md).

### `check_assets.py` — rutas, mayúsculas, texturas y peso

```bash
python README_for_IAs/tools/check_assets.py
```

- Cada archivo que citan los `.tmx` y `.tsx` existe con las mismas mayúsculas.
  Android distingue mayúsculas y Windows no: un error así funciona en la PC y
  truena en el teléfono.
- Lo mismo con las rutas fijas del código. Si el código carga una solo cuando
  existe, va en `config/assets/rutas-opcionales.txt`.
- Ninguna textura PNG pasa de 2048 px por lado, salvo las de
  `config/assets/texturas-grandes.txt`, que ya existían.
- `assets/` avisa desde 120 MB y falla desde 160 MB.

### `check_format_locale.py` — `format()` sin `Locale`

```bash
python README_for_IAs/tools/check_format_locale.py
```

`"%.1f".format(x)` usa el idioma del teléfono: en árabe o persa salen otros
dígitos. Falla con cualquier caso que no esté en
`config/locale/format-sin-locale.txt`. El arreglo es
`"%.1f".format(Locale.ROOT, x)`. Al corregir casos viejos, `--actualizar`
reescribe esa lista.

### `check_download_size.py` — descarga máxima desde Play

```bash
python README_for_IAs/tools/check_download_size.py android/build/outputs/bundle/release/android-release.aab --bundletool <bundletool-all.jar>
```

Arma con bundletool los APK que Play entregaría a cada dispositivo y mide la
descarga más grande. Falla desde 190 MB y avisa desde 150 MB; Play topa en
200 MB. Desglosa el AAB por carpeta. El jar se baja de
https://github.com/google/bundletool/releases.
