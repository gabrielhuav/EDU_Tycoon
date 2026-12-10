# Contexto para IAs — EDU Tycoon (IPN Tycoon)

Esta carpeta existe para que una IA que abra este repo por primera vez pueda
trabajar sin volver a descubrir todo desde cero. Léela antes de tocar nada.

Última actualización: **7 de diciembre de 2026** (cola de PRs de los alumnos terminada).

## Qué es esto

Juego de simulación educativa hecho con **libGDX** en Kotlin, publicado en Google
Play como **EDU Tycoon** (paquete `io.moviles.IPN_Tycoon`). Proyecto escolar del
IPN. **Acceso a producción concedido el 19 ago 2026.**

## Dónde está cada cosa

El código está en este repositorio. **Lo que no está en el repositorio, y sin lo
cual no se puede publicar, es la llave de subida.** Sin ella la app no se puede
actualizar nunca más.

Desde el 21 nov 2026 se trabaja en una PC de escritorio, donde la llave **aún no
está copiada** (al 7 dic 2026); su destino recomendado es
`C:\Users\gabri\.android\keystores\edutycoon-upload.p12`. Mientras tanto sigue en
la laptop vieja, que también tiene un clon del proyecto y el entorno con el que se
firmaron las versiones anteriores, en:

```
C:\Users\gabri\Downloads\Apps Google Play Store\EduTycoon PlayStore\
```

Ver [01-entorno-local.md](01-entorno-local.md).

## Índice

| Archivo | Qué contiene |
|---|---|
| [01-entorno-local.md](01-entorno-local.md) | Rutas de la PC de escritorio y de la laptop vieja, herramientas instaladas, versiones, dónde está la llave |
| [02-proyecto.md](02-proyecto.md) | Estructura de módulos, versiones del build, comandos útiles |
| [03-migracion-android-16.md](03-migracion-android-16.md) | Registro completo de la migración a API 36 (agosto 2026) |
| [04-publicacion-play.md](04-publicacion-play.md) | Llave de firma, historial de versiones, cómo se hace un release |
| [05-acceso-a-produccion.md](05-acceso-a-produccion.md) | Las 9 respuestas enviadas a Google, con fecha, y qué hacer si rechazan |
| [06-guia-para-desarrolladores.md](06-guia-para-desarrolladores.md) | **Empieza aquí si eres nuevo.** Arquitectura, dónde tocar cada cosa, trampas |
| [07-migracion-a-otra-pc.md](07-migracion-a-otra-pc.md) | **Si estás en una PC nueva, empieza aquí.** Qué copiar, qué instalar, cómo verificar |
| [08-workflow-release-pendiente.md](08-workflow-release-pendiente.md) | **Pendiente.** Workflow de release con la etiqueta `manual-play-upload`, como en POW |
| [09-plan-refactor.md](09-plan-refactor.md) | **Plan, sin implementar.** Rendimiento medido en el emulador, calidad del código, recomendación sobre KMP, fases del refactor y diseño del CI/CD |
| [tools/](tools/) | Scripts de verificación de AAB y de alineación de páginas de 16 KB |

## Reglas de trabajo con este repo

1. **No hagas commits, push, merges ni cierres de PRs sin que Gabriel lo pida
   explícitamente.** Cada push necesita su propio sí. Mientras tanto, deja los
   cambios en el árbol de trabajo y descríbelos.
2. **Nunca escribas contraseñas en ningún archivo**, ni siquiera en los de esta
   carpeta. La contraseña de la llave de subida existe, la tiene Gabriel, y no
   está documentada en ningún sitio del repo a propósito. Tampoco abras archivos
   de credenciales ni pidas contraseñas: cuando un comando las necesita, lo corre
   Gabriel.
3. **Android Studio está abierto sobre este proyecto y modifica archivos por su
   cuenta.** Durante la migración de agosto 2026, el Upgrade Assistant cambió
   `build.gradle`, `gradle.properties` y `gradle-wrapper.properties` a mitad de
   la sesión. Si ves cambios que no hiciste tú, probablemente vengan de ahí:
   revisa el diff antes de atribuirlos.
4. **Verifica, no supongas.** Casi todo lo que se dio por sentado al empezar la
   migración resultó falso (ver [03](03-migracion-android-16.md)). Las
   herramientas de `tools/` existen justo para eso.
5. **Los PRs de los alumnos se unen uno por uno.** Desde el 5 dic 2026, Gabriel
   une cada uno desde su página con **Squash and merge**: el commit queda a nombre
   de quien abrió el PR, y los demás autores van como `Co-authored-by`. La IA lo
   deja listo antes: hace merge de `main` en la rama del alumno (si permite
   edición por maintainers), resuelve los conflictos, lo prueba y le pasa a
   Gabriel el título y la descripción del squash. Si el fork no permite
   ediciones, va en un PR propio de Gabriel que acredita a los autores: así entró
   el #7, por el #17. No reescribas sus commits con rebase o cherry-pick.
   **Antes de confirmar el squash hay que cambiar el título y la descripción**:
   GitHub propone el título del PR y los mensajes de todos sus commits, y así
   llegaron a `main` descripciones de partes que no entraron y nombres de marcas
   en los squash del #15 y el #16. Ojo: este repo es fork de
   `EmmanuelJuarez14/EDU_Tycoon`, y GitHub no cuenta en el perfil de nadie los
   commits ni los PRs de un fork mientras siga en esa red de forks.
6. **En el repo no van capturas ni imágenes que no use el juego.** La evidencia
   de QA se adjunta en el PR; en `docs/evidencia/` solo quedan registros de
   texto. El `.gitignore` ignora las imágenes de `docs/`. Las capturas del PR #8
   se retiraron y siguen visibles en el commit `f41e313`.
7. **Nada de marcas registradas** en el juego ni en los textos del repo: ni
   nombres de otros videojuegos ni sus personajes, monedas o música. Si un PR las
   trae, se quitan al integrarlo. La procedencia y la licencia de cada recurso
   están en [`docs/Licencias.md`](../docs/Licencias.md).
8. **Los assets nuevos los genera Gabriel.** La IA le pasa los prompts; no
   genera ni descarga imágenes ni audio por su cuenta.
9. **Los PRs van en inglés**: el título, la descripción y el mensaje del squash,
   con el prefijo de tipo de siempre (`feat:`, `fix:`, `docs:`…). Lo pidió
   Gabriel el 8 dic 2026.
10. **El README principal va en inglés.** `README.md` es la versión en inglés y
    `README_ES.md` su gemelo en español. Si cambias uno, cambia el otro en el
    mismo PR. Lo pidió Gabriel el 9 dic 2026. El resto de la documentación,
    esta guía incluida, sigue en español.

## Estado actual

**En Play:** `versionCode 5`, `versionName 1.3.1`, `targetSdk 36`. Se publicó en
prueba cerrada el 14 ago 2026 y luego pasó a producción, cumpliendo el requisito
de nivel de API de Play cuya fecha límite era el 31 de agosto de 2026. Esa
versión guarda las partidas en Room **v4**. Confírmalo en Play Console.

**Acceso a producción concedido el 19 ago 2026.** Aprobado sin observaciones,
cuatro días después de enviar la solicitud.

**En `main` (7 dic 2026)** está todo lo de los alumnos. Se unieron el #8
(rival), el #6 (Entrega 2, por el #9), el #13 (cuadrillas y día y noche), el #10
(dificultad del rival), el #17 (el campus del #7), el #11 (decoraciones), el #14
(monedas e historial), el #16 (tema Atardecer Guinda), el #15 (documentación de
la Entrega 3) y el #12 (diálogo y etiquetas del mapa). **No queda ningún PR de
alumnos abierto.** Room va en la **v9**, con migraciones desde la 4. El CI
(`.github/workflows/android-ci.yml`) corre las pruebas de `core` y compila la APK
debug en cada PR y en cada push a `main`.

## La 1.4

Es la primera versión con todo lo anterior: `versionCode 6`, `versionName 1.4`.
Se envió a revisión el 8 dic 2026, en producción y en la prueba cerrada (Alpha);
confirma en Play Console que Google la aprobó. Detalles en [04](04-publicacion-play.md):

- **Peso.** Se comprimieron los PNG y la descarga quedó en **84 MB**. Play acepta
  como máximo 200 MB, y sin comprimir habría quedado en unos 260 MB.
- **Música.** Se retiró `Route 1 Morning Breeze.mp3`, que tenía riesgo alto en
  [`docs/Licencias.md`](../docs/Licencias.md). Los menús usan `audio/campus.ogg`.
- **minSdk 24.** Lo exige la protección automática de Play, que rechazó el
  primer AAB, con minSdk 21.
- **Llave.** Sigue solo en la laptop vieja, y la 1.4 se firmó ahí con
  `jarsigner`.

## Lo que quedó pendiente

Ninguna bloquea, pero conviene no perderlas de vista:

- **Workflow de release**: la etiqueta `manual-play-upload` existe, pero todavía
  no hay workflow que genere el AAB firmado como en POW. Ver
  [08](08-workflow-release-pendiente.md).

- **`useLegacyPackaging`**: el bundle sale con `extractNativeLibs="true"`. Cumple
  16 KB igualmente, pero no es la configuración que Google documenta como
  correcta. Ver [03](03-migracion-android-16.md).
- **Nunca se probó en hardware real.** Toda la verificación de la migración a
  API 36 fue análisis estático del bundle, y las pruebas de los PRs de los
  alumnos se hicieron en emuladores.
- **Procedencia de recursos.** Varios assets tienen riesgo medio en
  [`docs/Licencias.md`](../docs/Licencias.md) porque no tienen fuente
  documentada. Si se hicieron con IA, conviene anotar la herramienta. Los
  metadatos C2PA de 75 imágenes ya dijeron cuál; están en la tabla de ese
  archivo.
- **PNG nuevos sin comprimir.** Cualquier PR que traiga imágenes vuelve a
  acercar la descarga al tope de 200 MB. Comprímelas antes de unirlo; ver
  [04](04-publicacion-play.md).
