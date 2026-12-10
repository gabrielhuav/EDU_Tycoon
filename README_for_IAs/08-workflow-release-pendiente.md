# CI/CD: compuerta de PR y release a Play

Estado al 10 de diciembre de 2026: los dos workflows ya están escritos, copiados
de Politécnico Open World (POW) y adaptados. **El release todavía no puede
firmar:** faltan el environment `play-release`, sus secretos y las variables del
repositorio. Solo Gabriel puede configurarlos
([abajo](#lo-que-solo-gabriel-puede-configurar)). Mientras tanto, la 1.5 se
puede seguir firmando a mano, como la 1.4 ([04](04-publicacion-play.md#cómo-se-hace-un-release)).

El diseño original está en `README_for_IAs/09-plan-refactor.md` §6 (PR #22).
Este documento describe lo que quedó y por qué difiere del plan.

## Compuerta de PR: `.github/workflows/android-ci.yml`

Corre en cada PR hacia `main` y en cada push a `main`; en `main` llena la caché
de Gradle que leen los PRs. Sustituye al CI anterior, que solo corría las
pruebas de `core` y la APK debug. El archivo conserva su nombre porque el README
enlaza su insignia.

| Job | Qué hace | ¿Bloquea? |
|---|---|---|
| `wrapper` | Valida que `gradle-wrapper.jar` sea uno publicado por Gradle | Sí |
| `test` | `./gradlew :core:test`; el reporte queda como artefacto 7 días | Sí |
| `lint` | `./gradlew :android:lintRelease` con `android/lint-baseline.xml`; HTML y SARIF como artefacto | Solo lo nuevo |
| `detekt` | CLI 1.23.8, como POW, con `config/detekt/detekt.yml` y `config/detekt/baseline.xml`; SARIF como artefacto | Solo lo nuevo |
| `assets` | Rutas y mayúsculas de assets, texturas, presupuesto de tamaño, `format()` sin `Locale` y versionCode. No compila nada | Sí |
| `release-smoke` | AAB de release sin firmar, `checkaab.py` y tamaño de la descarga con bundletool. Solo si el PR toca `android/`, `assets/` o Gradle | Sí |
| `apk` | `./gradlew :android:assembleDebug`; la APK queda como artefacto 7 días | Sí |

**Común a todos los jobs:**

- `concurrency`: un commit nuevo en el PR cancela la corrida vieja;
- permisos mínimos: `contents: read`;
- las mismas versiones de acciones que POW: `actions/checkout@v7`,
  `actions/setup-java@v5` (Temurin 21), `actions/upload-artifact@v7` y
  `gradle/actions` v6;
- las acciones de terceros fijadas por SHA, con la versión en un comentario:
  `gradle/actions`, `softprops/action-gh-release` y `r0adkll/upload-google-play`;
- las herramientas que se bajan se verifican con su SHA-256: el jar de detekt y
  el de bundletool.

**Detalles:**

- **detekt** sigue el criterio de POW: reglas de corrección activas y estilo
  relajado (sin `MagicNumber`, `MaxLineLength` ni nombres). `LargeClass` y
  `LongMethod` se quedan activas para que nada nuevo crezca como `GameScreen`.
  El baseline perdona 21 problemas que ya existían.
- **`format()` sin `Locale`.** La regla de detekt (`ImplicitDefaultLocale`)
  necesita resolución de tipos y la CLI no la tiene: se probó y no marca nada.
  La reemplaza `tools/check_format_locale.py`, que lo busca como texto. Los 25
  casos que ya existían están en `config/locale/format-sin-locale.txt`.
- **Assets** (`tools/check_assets.py`):
  - cada archivo que citan los `.tmx` y `.tsx` debe existir con las mismas
    mayúsculas, y lo mismo las rutas fijas del código. Las que el código carga
    solo si existen van en `config/assets/rutas-opcionales.txt`;
  - ninguna textura puede pasar de 2048 px por lado. Las 5 que ya pasaban están
    en `config/assets/texturas-grandes.txt`;
  - `assets/` avisa desde 120 MB y falla desde 160 MB. Hoy pesa 81.5 MB.
- **versionCode.** El job `assets` falla si un PR baja el versionCode, y si un
  PR desde una rama `release/*` no lo sube.
- **`release-smoke`.** El filtro de rutas va dentro del job, con `if:` en cada
  paso, y no en `on.pull_request.paths`. Si el workflow no arrancara, el check
  obligatorio se quedaría pendiente para siempre y el PR no se podría fusionar.
  Cuando el PR no toca esas rutas, el job termina en verde sin compilar.
- **Tamaño de la descarga** (`tools/check_download_size.py`): bundletool arma
  los APK que Play entregaría a cada dispositivo y mide la descarga más grande.
  Falla desde 190 MB y avisa desde 150 MB; Play topa en 200 MB. El resumen del
  job desglosa el AAB por carpeta.

## Release: `.github/workflows/android-release.yml`

**Disparadores:**

- Al **mergear** un PR a `main` (`pull_request_target` cerrado y mergeado), como
  en POW. Se usa `pull_request_target` porque los PRs de los alumnos vienen de
  forks y `pull_request` no recibe secretos. Compila el commit ya mergeado
  (`merge_commit_sha`), nunca el código del fork sin unir.
- **A mano** (`workflow_dispatch`), desde la pestaña Actions o con
  `gh workflow run android-release.yml --ref release/1.5`. Sirve para compilar
  desde la rama de release **antes** del merge: la regla de Gabriel es mergear
  el PR de release después de mandar el build en Play Console. La opción
  `solo_artefacto` hace lo mismo que la etiqueta `manual-play-upload`.

**Jobs:**

1. **`play-compliance`** decide si la corrida entrega algo a Play. Si entrega,
   revisa además:
   - que `POLICY_URL` responda 200, pese al menos 500 bytes y traiga
     `CONTACT_EMAIL`. Si falta una de las dos variables, falla con un mensaje
     que lo dice. `DELETION_URL` es opcional, porque EDU no tiene cuentas;
   - que el `targetSdk` llegue al mínimo de Play (36);
   - las notas en `distribution/whatsnew/`. Si faltan, solo avisa.
2. **`release`** publica la APK debug en el GitHub Release `debug-latest` y
   mueve la etiqueta a ese commit. Corre en cada merge.
3. **`playstore-closed-testing`** usa el environment `play-release`, así que
   espera la aprobación de Gabriel. Pasos:
   1. valida los secretos;
   2. decodifica la llave en `$RUNNER_TEMP/upload.p12`;
   3. la revisa con `keytool -storetype PKCS12`: contraseña, alias y, si existe
      `UPLOAD_CERT_SHA256`, la huella;
   4. corre `bundleRelease` con `-Xmx4g`;
   5. revisa el AAB con `checkaab.py`: firma, versionCode, versionName y 16 KB;
   6. revisa el tamaño de la descarga;
   7. guarda el AAB como artefacto 14 días;
   8. lo sube a la pista `alpha` (prueba cerrada) **como borrador**, con
      `r0adkll/upload-google-play`. Con `manual-play-upload` o `solo_artefacto`
      no lo sube;
   9. borra la llave con `if: always()`.
4. **`tag`** crea la etiqueta `v<versionName>+<versionCode>` (por ejemplo
   `v1.5+7`) en el commit entregado.

**Cuándo entrega a Play.** La versión vive en `version.properties` y la sube el
PR de release. No hay bot que la suba en `main`: en POW ese push falla con 403
porque `main` exige PR y aprobación. Una corrida entrega si su versionCode supera
al mayor de estos tres:

- el 6 de la 1.4, subida a mano antes de este workflow;
- las etiquetas `vX.Y+N` que dejó el propio workflow;
- el de `main` antes del cambio.

| Caso | Qué pasa |
|---|---|
| Merge de un PR que no sube la versión | Solo actualiza `debug-latest`. No toca Play y termina en verde |
| Merge de un PR de release que nadie entregó todavía | Entrega a Play |
| Merge de un PR de release ya entregado desde su rama | La etiqueta ya existe: no vuelve a subir |
| A mano, con un versionCode que no aumenta | Falla: Play rechaza un código repetido |
| A mano, con una etiqueta que ya existe | Falla. Si ese AAB nunca llegó a Play, borra la etiqueta (`git push origin :refs/tags/v1.5+7`) y vuelve a lanzar |

La etiqueta también se crea con `manual-play-upload`: significa que el AAB
firmado se entregó, no que ya está en Play.

### Un release, paso a paso (la 1.5 como ejemplo)

1. Crear la rama `release/1.5` y subir `version.properties` a `versionCode=7`
   y `versionName=1.5`. Opcional: notas en `distribution/whatsnew/` (un archivo
   por idioma, como `whatsnew-es-419`).
2. Abrir el PR hacia `main`. La compuerta revisa, entre otras cosas, que el
   versionCode suba.
3. Lanzar el release sobre la rama:
   `gh workflow run android-release.yml --ref release/1.5`.
4. Gabriel aprueba la corrida en Actions (environment `play-release`).
5. Sin la etiqueta, el AAB queda como borrador en la prueba cerrada. Se revisa
   en Play Console y se manda a revisión, como hoy. Con la etiqueta, se baja el
   artefacto y se sube a mano.
6. Se mergea el PR. Esa corrida ve la etiqueta `v1.5+7` y no vuelve a subir.

## Lo que solo Gabriel puede configurar

Nada de esto lo hace una IA: los secretos nunca pasan por un archivo del repo,
por el chat ni por una IA.

### 1. El environment `play-release`

En GitHub: *Settings → Environments → New environment*, con el nombre
`play-release`.

- **Required reviewers:** `gabrielhuav`. Cada entrega espera su aprobación, y
  hasta entonces los secretos no se liberan.
- **Deployment branches and tags:** *Selected branches and tags*, con `main` y
  `release/*`. Hace falta `main` porque la corrida del merge corre sobre `main`.

Créalo antes del primer release: si un workflow usa un environment que no
existe, GitHub lo crea solo y sin revisor.

### 2. Secretos y variables del environment

En PowerShell, desde la PC donde está la llave. Para cada secreto, `gh` pide el
valor y no lo muestra:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("<ruta a la llave .p12>")) | gh secret set RELEASE_KEYSTORE_BASE64 --env play-release --repo gabrielhuav/EDU_Tycoon
```

```powershell
gh secret set RELEASE_STORE_PASSWORD --env play-release --repo gabrielhuav/EDU_Tycoon
```

```powershell
gh secret set RELEASE_KEY_PASSWORD --env play-release --repo gabrielhuav/EDU_Tycoon
```

En un PKCS12, las dos contraseñas suelen ser la misma.

El alias y la huella no son secretos; van como variables del environment. Los
valores son los de [04](04-publicacion-play.md#llave-de-subida):

```powershell
gh variable set RELEASE_KEY_ALIAS --env play-release --repo gabrielhuav/EDU_Tycoon --body KEY0
```

```powershell
gh variable set UPLOAD_CERT_SHA256 --env play-release --repo gabrielhuav/EDU_Tycoon --body "C3:0C:C5:09:E8:75:69:C2:8B:04:45:3D:CA:A1:DD:B8:88:B0:DD:B0:7D:93:F6:29:A1:FE:22:B4:80:17:2B:38"
```

`UPLOAD_CERT_SHA256` es opcional, pero con ella el workflow se niega a firmar
con otra llave. El workflow también acepta `RELEASE_KEY_ALIAS` como secreto.

### 3. La cuenta de servicio de Play (solo para la subida automática)

Sin ella todo funciona con la etiqueta `manual-play-upload` o la opción
`solo_artefacto`.

1. En Google Cloud, crear una cuenta de servicio solo para esto y bajar su
   llave JSON.
2. En Play Console → *Usuarios y permisos*, invitar el correo de la cuenta de
   servicio con permiso solo sobre EDU Tycoon y solo para publicar en pistas
   de prueba.
3. Cargar el JSON y borrar la copia local:

```powershell
Get-Content -Raw "<ruta al .json>" | gh secret set PLAY_SERVICE_ACCOUNT_JSON --env play-release --repo gabrielhuav/EDU_Tycoon
```

### 4. Variables del repositorio, para `play-compliance`

Van en el repositorio y no en el environment, porque `play-compliance` no espera
aprobación:

```powershell
gh variable set POLICY_URL --repo gabrielhuav/EDU_Tycoon --body "https://gabrielhuav.github.io/EDU_Tycoon/policy_en_es.html"
```

```powershell
gh variable set CONTACT_EMAIL --repo gabrielhuav/EDU_Tycoon --body "<el correo de contacto que trae la política>"
```

La política la sirve la rama `gh-pages`, protegida por el ruleset
`protect-gh-pages`. Ningún workflow escribe en ella.

### 5. Los checks obligatorios en `main`, al fusionar este CI

Lo decidió Gabriel el 10 dic 2026: se agregan **al fusionar** el PR que trae
estos workflows, con sus nombres finales, y no antes.

En *Settings → Branches →* la regla de `main` → *Require status checks to pass
before merging*, agregar los siete:

```text
wrapper  test  lint  detekt  assets  release-smoke  apk
```

Lo demás de la protección se queda como está: PR con aprobación del code owner,
descartar aprobaciones viejas, resolver comentarios y sin force push.

### 6. La primera prueba

1. Lanzar el release sobre la rama de la 1.5 con `solo_artefacto`:
   `gh workflow run android-release.yml --ref release/1.5 -f solo_artefacto=true`.
   Debe terminar en verde y dejar el AAB como artefacto.
2. Bajar el artefacto y revisar la firma contra la huella de
   [04](04-publicacion-play.md#llave-de-subida):
   `keytool -printcert -jarfile <aab>`. Luego, `checkaab.py`.
3. Subirlo a mano en Play Console. Solo después, probar la subida automática
   en el release siguiente.
