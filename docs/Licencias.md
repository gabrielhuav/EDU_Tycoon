# Licencias y procedencia de recursos

## Licencia del proyecto

El código de IPN Tycoon (EDU_Tycoon) se distribuye bajo la **licencia MIT**.

- Archivo: [`LICENSE`](../LICENSE), en la raíz del repositorio.
- Titular: Copyright (c) 2026 Emmanuel Juarez Palma.
- Repositorio original: https://github.com/EmmanuelJuarez14/EDU_Tycoon
- Este repositorio es un fork del original. Las modificaciones del equipo se publican bajo la misma licencia MIT y conservan el aviso de copyright original, como exige la licencia.

## Recursos del juego (`assets/`)

| Recurso | Tipo | Autor / procedencia | Licencia |
|---|---|---|---|
| Archivos de mapa | Mapas del juego | Equipo del repositorio original (EmmanuelJuarez14/EDU_Tycoon) | MIT, la del proyecto |
| `assets.txt` | Índice de recursos | Generado automáticamente por la tarea `generateAssetList` de Gradle. No se versiona (está en `.gitignore`) | No aplica |
| `fuentes/FredokaOne-Regular.ttf` | Fuente del diálogo de los personajes y de las etiquetas del mapa (#12) | The Fredoka Project Authors (https://github.com/hafontia/Fredoka-One) | SIL Open Font License 1.1; el texto completo está en `fuentes/OFL-Fredoka.txt`, que debe acompañar a la fuente |
| `ui/ic_play.png` | Flecha del indicador «Toca para continuar» (#12) | Dibujada con código (Python y PIL) en el #12; el generador quedó en el historial del PR (commit `30a8aab`) | MIT, la del proyecto |

Recursos de Android en `android/res/` (ícono `logo_app`, textos, tema): procedencia del repositorio original, licencia MIT del proyecto.

### Recursos con procedencia pendiente

Llegaron con los PRs de los alumnos sin autor ni licencia documentados. Antes de la
próxima versión en Google Play hay que confirmar su origen con quien los agregó o
reemplazarlos por recursos propios o con licencia libre.

| Recurso | Llegó en | Prioridad | Nota |
|---|---|---|---|
| `coin.wav` | Entrega 2 (#6) | Media | Efecto de monedas sin fuente. |
| `bubble_coin.png` | Entrega 2 (#6) | Media | Ícono de la burbuja de ingresos sin fuente. |
| `audio/campus.ogg` y los 18 de `audio/interiores/` | Campus estable (#7) | Media | Ambientes sin fuente. Desde la 1.4, `campus.ogg` también suena en los menús. |
| Edificios, interiores, caminantes, `Cielo/`, `Construccion/` e íconos de la interfaz | Campus estable (#7) y Entrega 2 (#6) | Media | Ilustraciones sin autor documentado. 69 de `Mapa/Edificios/` se generaron con ChatGPT (ver abajo); falta confirmar quién las generó y anotar la herramienta de las demás. |
| Los 8 dibujos de `Mapa/Decoraciones/` | Decoraciones (#11) | Media | Ilustraciones sin autor documentado; si se generaron con IA, anotar la herramienta. |

> **Nota:** el repositorio original no documenta la autoría de los recursos gráficos. Se atribuyen al autor del proyecto original salvo que se indique lo contrario. Si se identifica un recurso de terceros, se agregará a esta tabla con su autor, sitio de origen y licencia.

### Procedencia según los metadatos de las imágenes

El 7 dic 2026, antes de comprimir los PNG para la 1.4, se leyeron sus metadatos
C2PA (Content Credentials). Los traían 75 imágenes:

| Herramienta | Imágenes |
|---|---|
| ChatGPT (OpenAI, `gpt-image`) | 69 de `Mapa/Edificios/` y `Mapa/calles/puesto1.png` |
| API de OpenAI (`gpt-image`) | `back_seleccion.png`, `background.png` y `logo_app.png` |
| Una herramienta de Google, que registra una edición | `back_main.png` y `partidasguardadas.png` |

Las que se comprimieron ya no traen esos metadatos: pngquant los quita, y de todos
modos dejarían de ser válidos, porque la firma C2PA cubre los píxeles originales.
Esta tabla queda como registro, y los originales siguen en el historial de git.

### Retirados

- `Route 1 Morning Breeze.mp3`, la música de los menús (Entrega 2, #6), se retiró en
  la 1.4. Tenía prioridad alta: su título coincidía con la pista de un videojuego y
  sus etiquetas mostraban que se extrajo de un video MP4. Los menús usan
  `audio/campus.ogg`.

## Dependencias de terceros

Se descargan con Gradle; no se incluye su código en el repositorio. Versiones definidas en `gradle.properties`.

| Dependencia | Uso en el proyecto | Licencia |
|---|---|---|
| libGDX 1.14.0 (gdx, backend-android, box2d, freetype) | Motor del juego: render, entrada, física, fuentes | Apache 2.0 |
| KTX 1.13.1-rc1 | Extensiones de Kotlin para libGDX | CC0 1.0 |
| gdx-ai 1.8.2 | Inteligencia artificial del juego | Apache 2.0 |
| Ashley 1.7.4 | Sistema de entidades (ECS) | Apache 2.0 |
| Artemis-odb 2.3.0 | Sistema de entidades (ECS) | BSD 2-Clause |
| VisUI 1.5.5 | Componentes de interfaz para Scene2D | Apache 2.0 |
| Kotlin 2.2.10 y kotlinx-coroutines 1.10.2 | Lenguaje y programación asíncrona | Apache 2.0 |
| AndroidX Room 2.7.0-alpha13 | Base de datos local SQLite | Apache 2.0 |
| AndroidX Lifecycle 2.8.7 | ViewModel y LiveData | Apache 2.0 |
| desugar_jdk_libs 2.1.5 | APIs de Java modernas en Android antiguo | GPL v2 con Classpath Exception |
| JUnit 4.13.2 y AndroidX Test | Pruebas | EPL 1.0 / Apache 2.0 |

## Declaración de uso de IA

Este documento se redactó con apoyo de Claude (Anthropic) a partir de los archivos del repositorio. El equipo verificó su contenido.
