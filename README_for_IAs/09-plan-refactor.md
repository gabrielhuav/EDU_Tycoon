# Plan de refactor: rendimiento, código, KMP y CI/CD

Estado al 8 de diciembre de 2026, sobre `main` en `a7a0a52` (versión 1.4,
versionCode 6, ya en producción en Play). **Es solo un plan: no hay nada
implementado.** Las mediciones se hicieron en un clon local con un arnés que no
se subió al repo ([§1](#1-cómo-se-midió)). Los números de línea, como
`GameScreen.kt:776`, son de ese commit.

## Resumen

1. **En el emulador el juego va a 58–60 fps estables, pero eso no prueba que
   vaya bien en un teléfono.** El emulador usa la GPU de la laptop (RTX 4060) y
   una CPU de escritorio. El hilo de render gasta **4–11 ms de CPU por frame**;
   en un teléfono de gama media o baja eso puede ser de 2 a 6 veces más, y el
   presupuesto a 60 fps es de 16.7 ms.
2. **La memoria de texturas solo crece.** Una partida nueva ocupa 55 MB en GPU;
   con los 18 edificios al máximo, 159 MB. Tres fugas la hacen crecer:
   - nunca se libera un nivel viejo de un edificio, y en una partida completa
     se acumulan hasta ~378 MB solo de fachadas;
   - cada línea de diálogo crea una textura nueva de 4 MB que nadie libera
     (~80 MB entre intro y tutorial);
   - los fondos de los menús se quedan cargados mientras se juega.

   Comprimir los PNG con pngquant no ayuda aquí: en GPU cada píxel ocupa 4
   bytes sin importar cómo esté comprimido el archivo.
3. **Hay congelones por carga síncrona.** `computolvl1.png` mide 4096×4096 y se
   carga en el hilo de render. La primera vez tras instalar tarda 3.4 s; con el
   disco en caché, 0.3–0.36 s. Un edificio normal de 1254 px tarda 20–110 ms.
4. **El HUD cuesta tanto como el mapa.** `stage.draw` (scene2d) se lleva
   2.1–4.1 ms por frame, entre el 30 % y el 55 % del total. El mapa hace 33–90
   draw calls por frame porque no hay atlas y cada cambio de textura vacía el
   batch.
5. **El calentamiento del JIT se nota.** Con JIT, los primeros ~10 s tienen 37
   frames de más de 25 ms; compilado AOT, solo 3, y en estado estable gasta
   3–12 % menos CPU. Un perfil base (*baseline profile*) se acerca a eso con
   poco trabajo.
6. **Estado del código.**
   - `GameScreen.kt` tiene 2,672 líneas.
   - Hay 13 singletons globales mutables.
   - ~17 % de `core` es código muerto.
   - La lógica pura (27 %) está revuelta con el render.
   - Hay 263 pruebas unitarias, pero las 11 instrumentadas (migraciones de Room)
     no corren en CI.
7. **KMP: la recomendación es la opción A.** Seguir con libGDX y sacar la lógica
   a un módulo KMP `:game-logic` con target JVM (2–3 semanas). KorGE o Compose
   Multiplatform obligan a reescribir el render (10–16 semanas) sin una
   necesidad actual que lo pague.
8. **CI/CD.**
   - **PR:** pruebas, lint, detekt, revisión de assets y un build de release
     sin firmar.
   - **Release:** se lanza a mano desde `release/x.y` *antes* del merge, para
     respetar la regla de mergear el PR de release después de mandar el build en
     Play. Firma con secretos de un GitHub Environment que Gabriel aprueba en
     cada corrida. La etiqueta `manual-play-upload` evita la subida automática.
   - **Versión:** el versionCode vive en `version.properties` y lo sube el PR
     de release, así ningún bot empuja a `main`.

## Contenido

1. [Cómo se midió](#1-cómo-se-midió)
2. [Diagnóstico de rendimiento](#2-diagnóstico-de-rendimiento)
3. [Calidad del código](#3-calidad-del-código)
4. [KMP: opciones y recomendación](#4-kmp-opciones-y-recomendación)
5. [Plan por fases](#5-plan-por-fases)
6. [CI/CD](#6-cicd)
7. [Preguntas abiertas para Gabriel](#7-preguntas-abiertas-para-gabriel)

## 1. Cómo se midió

El repo no se tocó. Se trabajó en un clon local (`git clone --local` de
`a7a0a52`) con estos cambios:

- **`PerfHarness.kt`** (nuevo, en `core`). Envuelve cada sección de
  `GameScreen.render` y `renderizarMundo` con un cronómetro y mueve la cámara
  sola por fases:
  - calentamiento de 10 s en zoom 5;
  - luego 12 s por fase: `z5_quieto`, `z7_quieto`, `z7_paneo`, `z3_paneo`,
    `z1.5_paneo` y `z5_paneo` (en las de paneo la cámara recorre un círculo de
    radio 2500–3000).

  Por cada fase escribe una línea `EDU_PERF` en logcat con:
  - FPS y percentiles del intervalo entre frames;
  - ms de CPU por sección;
  - contadores de `GLProfiler`: draw calls, cambios de textura, shaders y
    vértices;
  - GC y bytes asignados (`Debug.getRuntimeStat`);
  - memoria de texturas. Se suma ancho × alto × bytes por píxel de
    `Texture.managedTextures`, porque en el emulador `dumpsys meminfo` reporta
    `Graphics: 0`.
- **Escenarios**, elegidos con el extra `perfScenario` del intent:
  - `early`: partida nueva sin compras;
  - `late`: 18 propiedades al nivel máximo y 8 decoraciones;
  - `late1`: las 18 propiedades en nivel 1.
- **Build.** `release` con R8, sufijo `.perf`, firmado con la llave debug y con
  `<profileable android:shell="true">`. Corre junto a la app normal sin
  tocarla.
- **Dispositivo.** Solo el emulador `emulator-5554` (AVD `EduTycoon_API36_16KB`:
  2340×1080, API 36, x86_64, páginas de 16 KB, GPU del host). Nunca el teléfono
  físico.

Cuidados al leer los números:

- La GPU del host esconde el costo de *fill-rate*, overdraw y ancho de banda,
  que en un teléfono pesa. Al revés, el emulador encarece cada llamada GL
  (gfxstream).
- La CPU es de laptop: los ms no se trasladan directo a un teléfono.
- **La primera corrida tras arrancar el emulador sale peor.** `early` dio 49 fps
  en `z5_quieto` recién arrancado y 59.8 fps en la segunda corrida. Las tablas
  usan la segunda.
- **La fase de calentamiento no siempre vale.** El arnés avanza las fases con el
  `delta` de libGDX, y el primer `delta` después de una carga larga la incluye
  completa: en `late1` la fase se cerró en 2 frames. Por eso las tablas la
  excluyen.
- **No hay desglose dentro de `stage.draw`.** simpleperf con `--app` muere con
  SIGBUS en este AVD de 16 KB, y por PID no tiene permiso. Queda como tarea de
  F0 ([§5](#5-plan-por-fases)).

## 2. Diagnóstico de rendimiento

### 2.1 Resultados

Las fases van de la cámara quieta al paneo y del zoom 1.5 al 7. La tabla da el
rango entre fases, sin el calentamiento.

| | `early` | `late` | `late1` |
|---|---|---|---|
| Qué es | Partida nueva | 18 edificios al máximo + 8 decoraciones | 18 edificios en nivel 1 |
| Texturas vivas | 76 · 55.5 MB | 102 · 158.9 MB | 102 · 213.8 MB |
| FPS | 59.7–60.0 | 58.3–59.1 | 56.9–58.8 |
| p95 / p99 del frame | 18.3–18.8 / 19.3–20.5 ms | 18.9–20.7 / 24.9–29.6 ms | 19.8–22.8 / 25.0–31.7 ms |
| **CPU del hilo GL por frame** | **4.4–7.1 ms** | **7.3–11.3 ms** | **6.8–10.7 ms** |
| de eso, `stage.draw` (HUD) | 2.3–2.6 ms | 3.3–4.1 ms | 3.1–4.0 ms |
| de eso, objetos del mapa | 0.4–2.9 ms | 0.9–4.3 ms | 1.0–4.6 ms |
| de eso, etiquetas de edificios | 0.03–0.3 ms | 0.1–0.9 ms | 0.1–0.8 ms |
| Draw calls por frame (máx.) | 33–60 (71) | 35–75 (90) | 35–73 (86) |
| Asignación de memoria | 150–170 KB/s · 2.5–2.9 KB/frame | 170–370 KB/s · 2.9–6.4 KB/frame | 210–290 KB/s · 3.7–5.1 KB/frame |

En `late1` también queda fuera `z5_quieto`, que empezó justo después de las
cargas: dio 53.2 fps, un p95 de 28.1 ms y 12.4 ms de CPU. `late` y `late1` se
midieron con JIT.

Qué se lee en la tabla:

- **Lo más caro es el mapa visto de lejos.** Con el zoom 7 y el campus lleno, el
  frame sube a 11.3 ms y el mapa a 90 draw calls.
- **El HUD pesa más que el mapa salvo en zoom 7.** `hud`, que actualiza los
  textos, cuesta 0.1–0.2 ms. El costo está en *dibujar* la escena 2D: 2–4 ms.
- **GC no es el problema.** En el emulador fue raro y corto. Las asignaciones
  (hasta 6.4 KB por frame) igual se pueden quitar casi gratis
  ([§2.5](#25-hallazgos-puntuales)).
- **Los draw calls son iguales a los cambios de textura.** Confirma que el batch
  se vacía en cada cambio.

### 2.2 JIT contra AOT

Se corrió `early` dos veces con el sistema ya asentado: una con el código como
queda al instalar (`verify`, o sea JIT) y otra tras `cmd package compile -m
speed`.

| Fase | JIT: FPS · frames de más de 25 ms · CPU | AOT: FPS · frames de más de 25 ms · CPU |
|---|---|---|
| Calentamiento (primeros ~9 s) | 55.0 · 37 de 482 · 10.0 ms | 59.5 · 3 de 549 · 5.3 ms |
| `z5_quieto` | 59.8 · 1 · 5.7 ms | 60.0 · 0 · 5.6 ms |
| `z7_paneo` | 59.7 · 2 · 7.1 ms | 59.9 · 2 · 6.3 ms |
| `z1.5_paneo` | 60.0 · 0 · 4.4 ms | 60.0 · 0 · 4.2 ms |

- **Con JIT, los primeros ~10 s de partida dan tirones.** Después queda un 3–12 %
  más de CPU por frame. En un teléfono el JIT es más lento y el efecto dura más.
- **El perfil base cuesta poco.** La app ya trae `androidx.profileinstaller`
  (aparece en `dumpsys package`), así que basta un `baseline-prof.txt`. Play lo
  aplica al instalar; instalando a mano, `profileinstaller` lo deja listo para
  la siguiente compilación en segundo plano. Con pocos usuarios, Play no genera
  perfiles en la nube por su cuenta.

### 2.3 Memoria de texturas

Al cargar un PNG, libGDX lo descomprime a RGBA8888, o sea 4 bytes por píxel. El
tamaño del archivo no importa: pngquant bajó la descarga a 84 MB, pero la GPU
ocupa lo mismo.

| Grupo | Archivos | En GPU si se carga todo | Qué pasa hoy |
|---|---|---|---|
| Fachadas de edificios (todos los niveles) | 56 | 378 MB | **Nunca se liberan** (`buildingTextureCache`, `GameScreen.kt:248`). Recortando el margen transparente bajarían a 280 MB (−26 %). |
| `computolvl1.png`, `computolvl2.png` | 2 | 64 MB cada una | 4096×4096; el contenido útil mide ~3153×2509 y ~3440×2630. Las demás fachadas son de 1254×1254 (6 MB). |
| Interiores | 52 | 208 MB | Se cargan de uno en uno y se liberan al cerrar: bien. |
| Tileset del mapa (`calles_runtime.tsx`) | 41 PNG únicos (59 tiles) | 22.9 MB | Una textura por PNG, sin atlas. |
| Fondos de menú (`back_main`, `background`, `back_seleccion`) | 3 | 28 MB | Se quedan cargados hasta cerrar la app. |
| `menuicon` | 1 | 12 MB | No se usa. `GameScreen.dispose()` la carga solo para liberarla (`GameScreen.kt:546`, `:2464`). |
| Retratos del diálogo | 1024×1024 c/u | 4 MB por línea | Fuga: ver [§2.5](#25-hallazgos-puntuales). |
| **Todo `assets/`** | **454 PNG** | **743 MB** | 73.8 MB en disco. |

**Peor caso de una partida real:** 55 MB de base, hasta 378 MB de fachadas, ~80
MB de diálogos por cada partida nueva y 28 MB de menús, más de 500 MB en total.
Las pantallas se crean una sola vez al abrir la app, así que la caché de
fachadas sobrevive de una partida a otra.

En un teléfono de 3–4 GB, la GPU comparte esa memoria con el sistema. El riesgo
es que Android cierre otras apps, que mate al juego al mandarlo a segundo plano
y que las subidas de textura se vuelvan lentas. No está medido en un teléfono;
es la razón para medirlo ([§2.6](#26-lo-que-falta-medir)).

¿Conviene bajar de resolución todas las fachadas? **No.** Con el viewport de 480
unidades de alto en una pantalla de 1080 px, cada unidad mide `2.25 / zoom` px.
Un edificio de ~4100 unidades de ancho ocupa ~1318 px en zoom 7 y ~1845 px en
zoom 5. Las fachadas de 1254 px ya se ven *ampliadas*, así que bajarlas se
notaría. La única desproporcionada es la de 4096 px de la ESCOM.

### 2.4 Cargas síncronas y arranque

`getBuildingTexture` (`GameScreen.kt:271`) crea la `Texture` en el hilo de
render la primera vez que se pide: al entrar a la partida, una por cada edificio
comprado, y cada vez que termina una obra y aparece un nivel nuevo.

| Medición | Tiempo |
|---|---|
| `computolvl1` (4096²), primera carga tras instalar | **3,429 ms** |
| `computolvl1`, con el disco en caché (dos corridas) | 298–361 ms |
| Otras fachadas (1254²) | 19–113 ms cada una |
| Las 18 fachadas al entrar (`late`) | 0.95 s en total |
| Arranque: del proceso al mapa, primera vez tras instalar | 9.4 s, de los que 1.66 s son del TMX |
| Arranque: del proceso al mapa, siguientes veces | ~3 s |

`Main.create()` crea todas las pantallas al inicio, y cada pantalla genera sus
propias fuentes con FreeType (18 llamadas en total). En un teléfono, decodificar
4096² puede pasar de un segundo. Eso es un congelón visible justo cuando termina
la obra de la ESCOM o al cargar una partida que la tiene.

### 2.5 Hallazgos puntuales

1. **Fuga en el diálogo.** `GameScreen.kt:776` crea
   `DialogoActor { path -> TextureRegion(Texture(path.toInternalFile())) }`, y
   `DialogoActor.kt:217` la llama en cada línea. Ni el actor ni la pantalla
   liberan esas texturas. La intro tiene 9 líneas y el tutorial 11: ~80 MB por
   partida nueva.
2. **Caché de fachadas sin desalojo** (`GameScreen.kt:248`). Guarda todos los
   niveles que se hayan visto y vive tanto como la app.
3. **`menuIconTexture` sin uso** (`GameScreen.kt:546`). Solo `dispose()` la
   toca (`:2464`), y al tocarla la carga: 12 MB para nada.
4. **Fondos de menú residentes.** `Bienvenida`, `SeleccionPartida` y
   `PartidasGuardadas` cargan sus fondos de forma perezosa y no los liberan al
   entrar a la partida.
5. **Textos armados en cada frame:**
   - `relojLabel.setText(...)` (`GameScreen.kt:2294`) llama a
     `CicloDiaNoche.textoHora`, que hace `"%02d:%02d".format(...)`
     (`engine/CicloDiaNoche.kt:39`);
   - `"Encender luces $…"` con `formatMoney` (`GameScreen.kt:2298`);
   - el texto de cada burbuja de dinero;
   - `"En obra …"` por cada obra (`GameScreen.kt:2061`);
   - `"OBRAS x/y"` en `actualizarIndicadoresHUD`.

   `Label.setText` no vuelve a calcular el layout si el texto es el mismo, pero
   el `String` y el `Formatter` ya se crearon.
6. **Otras asignaciones por frame:**
   - `geometriaEdificio` (`GameScreen.kt:1297`) arma la clave `"$id|$nivel"` en
     cada llamada;
   - las lambdas de `coinAnimator.update(...)` (`GameScreen.kt:1841`);
   - `batch.color.cpy()` en `CaminantesCampus` y `AnimacionesCampus`;
   - un `Vector2` por moneda en `CoinCollectionAnimator`.
7. **`.format()` sin `Locale`.** Hay 28 en 13 archivos. Además del costo, es la
   misma clase de error que el cierre por idioma que corrigió
   [#19](https://github.com/gabrielhuav/EDU_Tycoon/pull/19) en
   `BuildingAnimationRegistry`. Ese cierre nunca llegó a una versión publicada,
   porque nada en `main` usa esa clase.
8. **Draw calls por cambio de textura.** En el orden de dibujo, la capa `Camino`
   cambia de textura 330 veces en 664 sprites. Con un atlas, todo el mapa
   cabría en 1–3 páginas.
9. **La noche se pinta encima.** `dibujarNoche` (`GameScreen.kt:2365`) pinta dos
   rectángulos semitransparentes de pantalla completa, más un brillo aditivo
   por edificio. En el emulador no se nota; en una GPU de teléfono son dos
   pasadas completas de *fill-rate* por frame.
10. **Lógica dentro del dibujo.** Los caminantes avanzan dentro de su método de
    dibujo, y el HUD arma sus textos en `render`.
11. **Pendiente de revisar.** La capa `Logica_Clics` del TMX tiene 280 objetos
    con textura que el renderer dibuja (`IsometricObjectLayerRenderer.kt:290`).
    Si solo son zonas de clic, sobran.

### 2.6 Lo que falta medir

- **La GPU en un teléfono real:** fill-rate, overdraw de noche y ancho de banda.
  Opciones: Android GPU Inspector, un trace de Perfetto con contadores de GPU
  (en teléfonos que los exponen), el informe previo al lanzamiento de Play o
  Firebase Test Lab. **Lo corre Gabriel**; la IA nunca instala en el teléfono
  físico.
- **El desglose de `stage.draw`.** Se puede sacar con simpleperf en un AVD de
  páginas de 4 KB o en un teléfono, o con el arnés midiendo actor por actor. La
  hipótesis, sin confirmar, tiene tres partes:
  - scene2d recalcula layouts dentro de `draw()`;
  - cada fuente FreeType tiene su propia textura, y alternar fuentes vacía el
    batch;
  - hay demasiados actores y tablas.

### 2.7 Arreglos ordenados por impacto y esfuerzo

| # | Arreglo | Impacto (medido o estimado) | Esfuerzo | Fase |
|---|---|---|---|---|
| P1 | Retratos del diálogo: caché por ruta y liberarlos al terminar el diálogo | −80 MB por partida nueva | 1–2 h | F1 |
| P2 | Fachadas: liberar el nivel anterior al subir de nivel (conteo de referencias o `AssetManager.unload`) y precargar el siguiente al iniciar la obra | El techo de fachadas baja de ~378 MB a ~100 MB y deja de crecer | 0.5–1 día | F1 |
| P3 | `computolvl1/2`: recortar el margen y bajar a ≤2048 px, con el visto bueno de Gabriel (los assets son suyos) | −50 MB por textura; la carga pasa de 0.3–3.4 s a <0.1 s | 2 h, más revisar anclajes | F1 |
| P4 | Liberar los fondos de menú al entrar a la partida y borrar `menuIconTexture` | −28 MB jugando y −12 MB al salir | 2–4 h | F1 |
| P5 | Quitar asignaciones por frame: textos en caché que se rehacen solo al cambiar el valor, `StringBuilder` reutilizable, `Locale.ROOT`, claves sin `String`, lambdas fuera del bucle | De 2.5–6.4 KB a <0.5 KB por frame; −0.3–0.8 ms | 1–2 días | F1 |
| P6 | Perfil base (`baseline-prof.txt`) | Sin tirones al empezar (con AOT, los frames lentos bajaron de 37 a 3); −3–12 % de CPU estable | 0.5 día | F1 |
| P7 | Noche: teñir los sprites con `batch.color` en vez de dos rectángulos de pantalla completa | Dos pasadas de pantalla completa menos por frame de noche (GPU) | 0.5 día | F1 |
| P8 | Atlas con TexturePacker para el tileset, las decoraciones y el HUD, con recorte de márgenes y mipmaps solo en props chicos | Draw calls de 33–90 a ~10–20; fachadas −26 % | 3–5 días | F2 |
| P9 | Carga asíncrona con `AssetManager` (decodificar fuera del hilo GL, subir en él) y pantalla de carga con progreso | Sin congelones al terminar obras ni al cargar partida | 3–4 días | F2 |
| P10 | HUD: aplicar lo que diga el desglose de `stage.draw` (fuentes en un atlas, menos actores y tablas, nada que invalide el layout en cada frame) | −1.5–2.5 ms por frame (estimado) | 2–4 días | F2 |
| P11 | Arranque: pantallas perezosas y fuentes compartidas en lugar de 18 generadores | −0.5–1.5 s al abrir (estimado) | 1–2 días | F2 |
| P12 | Quitar dependencias y assets sin uso ([§3.2](#32-lo-que-estorba)) | AAB más chico y build más rápido | 0.5–1 día | F0 |
| P13 | libGDX 1.14.0 → 1.14.2 | Correcciones del motor | 2 h | F1 |
| P14 | Texturas comprimidas en GPU (ETC2 o ASTC vía KTX2) | ~4× menos memoria y subidas más rápidas; pide GLES 3 y probar la calidad del alfa | 1–2 semanas, con riesgo | F6 |

## 3. Calidad del código

### 3.1 Números

| | Líneas |
|---|---|
| `core/src/main` | 14,087 |
| `GameScreen.kt` | 2,672 (19 %) |
| Código muerto | ~2,350 (17 %) |
| Lógica pura viva (`engine/`, `rival/`, reglas) | ~3,776 (27 %) |
| Presentación | ~7,960 (56 %) |
| Pruebas de `core` | 263 `@Test` en 42 archivos (3,832 líneas) |
| Pruebas instrumentadas (`android/src/androidTest`) | 11 en 2 archivos; CI no las corre |

### 3.2 Lo que estorba

Va ordenado de lo que más estorba a lo que menos.

1. **`GameScreen` hace todo:**
   - input y cámara;
   - render del mapa, etiquetas, burbujas y noche;
   - el HUD armado a mano y cinco bloques de toast copiados y pegados;
   - tutorial y diálogos;
   - ciclo día/noche y autoguardado;
   - llamadas a la economía y carga síncrona de assets;
   - ajustes de geometría por edificio.

   Cualquier cambio toca este archivo, y nada de eso se puede probar sin GL.
2. **13 singletons globales mutables:** `GameState`, `RivalState`,
   `ProgresoAdministrador`, `BuildingIncomeManager`, `GestorCuadrillas`,
   `PropiedadRepository`, `DecoracionRepository`, `Configuracion`,
   `CoinHistoryManager`, `CardenasDecoracionAdvisor`, `ThemeManager`,
   `AudioManager` e `InteriorAssets`. Además, `Propiedad` es un `data class` con
   `var nivel` y `var comprada` que todos modifican. El resultado:
   - acoplamiento escondido;
   - pruebas que tienen que resetear estado global;
   - estado que se cuela de una partida a otra.
3. **Código muerto (~2,350 líneas):**
   - **El sistema viejo de obras.** `ObraRenderer` (919 líneas), más
     `GestorObras`/`ObraEnCurso`, `PlanoObra`, `PlanosDeObra`, `PlanosDeMejora`
     y `PlanoMejora` (945). Producción solo llama a `GestorObras.enConstruccion`,
     que siempre es `false`, y a `reiniciar()`. Lo demás solo lo usan
     `ObraRenderer` y las pruebas `ConstruccionTest` y `MejorasTest`.
   - **Otras clases sin uso:** `MapaLejano`, `RoomTester` y la cadena
     `RecursoRepository`/`RecursoDao`/`RecursoEntity`/`BaseRepository`.
   - **Solo las usan las pruebas:** `VistaMapa` y `FantasmasEncimados`.
   - **No tocar aquí:** las 4 clases de animación de `rendering/`
     (`BuildingRenderer`, `BuildingAnimationRegistry`, `BuildingAnimation`,
     `AnimatedElement`) entran en la cuenta, pero **ya hay otra tarea para
     rescatarlas o borrarlas**.
4. **Parches que esconden problemas de datos:**
   - `puntosAPropiedad` (`GameScreen.kt:713`): 45 alias entre los nombres del
     TMX y las propiedades;
   - `clavePNG` (`GameScreen.kt:255`): normaliza mayúsculas porque los nombres
     de los assets no coinciden con el código. Windows no distingue mayúsculas y
     los assets de Android sí;
   - ajustes de geometría por edificio en `geometriaEdificio`: Dirección,
     Biblioteca y el respaldo táctil del Consultorio;
   - 12 marcadores `EDU_*_Vn` sueltos.

   La salida es poner anclajes y desfases como propiedades del TMX o en un JSON
   por edificio y nivel, renombrar los assets y dejar que una prueba falle si
   algo no coincide.
5. **Duplicación:**
   - `formatMoney` existe tres veces: en `GameScreen`, en `HudMetricsHelper` y
     como `BitacoraRival.formatoDinero`;
   - hay cinco bloques de toast casi iguales;
   - cada pantalla genera sus propias fuentes.
6. **Nadie es dueño de los assets.** No hay `AssetManager`, hay `Texture(...)`
   por todos lados y no está claro quién libera qué. De ahí salen las fugas de
   [§2.5](#25-hallazgos-puntuales).
7. **Build:**
   - `core/build.gradle` expone ~30 dependencias como `api`, muchas sin uso:
     Ashley, Artemis, Box2D (con nativos para 4 ABIs) y varios módulos de ktx;
   - Room va en `2.7.0-alpha13` con kapt. Conviene pasar a una versión estable
     con KSP;
   - `gradle.properties` tiene 8 banderas `android.*` obsoletas
     (`android.newDsl=false`, `android.builtInKotlin=false`, …) que AGP va a
     quitar;
   - no hay catálogo de versiones;
   - `proguard-rules.pro` conserva paquetes enteros (`scene2d.**`,
     `com.kotcrab.vis.ui.**`, `ktx.**`), así que R8 casi no los reduce.
8. **Assets que se empaquetan sin usarse:**
   - 257 de los 298 PNG de `Mapa/calles` (4.1 MB) no están en el tileset que se
     usa;
   - además, `partidasguardadas.png`, `logo.png`, `logo_app.png`, `Escuela.tsx`,
     `Mapa_Tiled_Compras_Corregidas.tmx` y `Mundo.tiled-session`.

   Las fuentes de Tiled se mueven a una carpeta fuera de `assets/`, no se
   borran: Gabriel las sigue editando.

### 3.3 Arquitectura objetivo

```
:game-logic   KMP (commonMain, target jvm)    reglas puras, sin libGDX
     ▲
:core         libGDX                          pantallas, render, HUD, input, audio
     ▲
:android      launcher, Room, Play            (+ :desktop opcional con LWJGL3)

:tools        arnés de rendimiento, revisión de assets, empaquetado de atlas
```

**Dentro de `:game-logic`:**

- **`GameSession` es el único dueño del estado de una partida.** Sustituye a
  `GameState`, `RivalState`, los repositorios de propiedades y decoraciones,
  `GestorCuadrillas`, `BuildingIncomeManager`, `ProgresoAdministrador` y
  `CoinHistoryManager`. `Propiedad` deja de tener `var`.
- **`Simulation.tick(dt)` avanza con paso fijo** (por ejemplo 0.1 s) y usa
  `Random` con semilla. Es determinista y se prueba sin GL.
- **Comandos y eventos.** La UI manda comandos (`Comprar(id)`, `Mejorar(id)`,
  `PagarObra(id)`) y escucha eventos (`ObraTerminada`, `CicloCompletado`,
  `EventoAleatorio`).
- **Puertos** (interfaces): `Reloj`, `Almacen` (partidas guardadas) y
  `Preferencias`. Las implementaciones viven en `:core` y `:android`.
- **Partidas guardadas como DTO** con kotlinx-serialization. Room mapea esos
  DTO, así que sus anotaciones salen de `core`.

**Dentro de `:core`:**

- `GameScreen` en menos de 300 líneas: solo conecta piezas y delega.
- `MapRenderer` por capas (`PastoLayer`, `ObjetosLayer`, `EtiquetasLayer`,
  `NocheLayer`), más `CameraController` y `HitTester` (toque → edificio).
- `HudPresenter`, que arma los textos solo cuando cambia la sesión, y
  `HudView`, con la escena 2D.
- `ToastService`: una sola implementación, con cola.
- `TutorialDirector`, con los pasos en datos (JSON).
- `AssetService`: `AssetManager`, conteo de referencias, carga asíncrona y
  atlas.
- `CampusFx` (caminantes, animaciones y monedas), con la lógica en
  `update(dt)` y el dibujo en `draw(batch)`.

### 3.4 Pruebas

- **`:game-logic:jvmTest` con kotlin.test.** Cubre economía, obras, rival y
  eventos. Incluye simulación determinista: N minutos de juego con una semilla
  fija siempre dan el mismo estado final.
- **Instantáneas de partidas guardadas.** Se serializa una `GameSession` y se
  compara con archivos JSON de referencia, así un cambio de formato tiene que
  ser a propósito.
- **Migraciones de Room.** Las 11 pruebas instrumentadas, en el CI nocturno con
  emulador.
- **Assets en Linux,** que distingue mayúsculas. Cada nombre que citan el TMX,
  los TSX o el código tiene que existir tal cual. Esto jubila `clavePNG`.
- **Presupuestos de rendimiento** en el CI nocturno, con los contadores del
  arnés en el emulador del CI: MB de texturas, draw calls, KB por frame y ms de
  carga. Nunca FPS, porque el emulador del CI dibuja por software.

## 4. KMP: opciones y recomendación

libGDX corre sobre la JVM: ART en Android, LWJGL3 en escritorio, MobiVM en iOS
(compila bytecode por adelantado) y GWT o TeaVM en web. **No corre en Kotlin/Native.**
Con libGDX, entonces, KMP significa compartir la lógica, no el motor.

| | A. libGDX + `:game-logic` KMP | B. KorGE | C. Compose Multiplatform | D. Dejar como está |
|---|---|---|---|---|
| Qué se reescribe | Nada del render; se *mueve* la lógica (~3,800 líneas) | Render, UI, input y audio (~8,000 líneas de presentación) | El mapa entero en `Canvas` y toda la UI en Compose | Nada |
| Esfuerzo | 2–3 semanas | 10–14 semanas | 10–16 semanas | 0 |
| Plataformas | Android; escritorio casi gratis con LWJGL3; iOS solo vía MobiVM (libGDX) | Android, iOS, escritorio y web | Android, iOS y escritorio estables; web en beta | Android |
| Riesgo | Bajo: es incremental y cada PR deja el juego andando | Alto: motor en transición (6.0 estable, 7.0 en alpha, namespace movido a `org.korge` en mayo de 2026) y comunidad chica | Medio-alto: no es motor de juego; ~1,100 sprites con culling y orden isométrico a mano; rendimiento de Skia por validar | La deuda sigue creciendo |
| Qué se gana | Lógica probada sin GL, arquitectura limpia y una base para cualquier plataforma | Un solo código para todas las plataformas | UI declarativa excelente, sobre todo para menús | Nada |

**Recomendación: A, en dos pasos.**

1. **Crear `:game-logic` con el plugin `kotlin("multiplatform")` y solo
   `jvm()`.** `:core` es un módulo JVM y lo consume sin cambios. El compilador
   prohíbe `java.*` en `commonMain`, así que la lógica queda pura sin tener que
   vigilarla. Cuesta casi lo mismo que un módulo JVM normal y deja la puerta
   abierta.
2. **Agregar más targets solo si aparece una meta real,** como iOS o web.
   Mientras tanto no hacen falta.

**Lo que hay que cambiar para mover la lógica:**

- `String.format` y `"%…".format` pasan a funciones de formato propias en
  `commonMain`; de paso desaparece el problema del `Locale`.
- `java.text.Normalizer` pasa a una tabla propia.
- `System.currentTimeMillis` pasa al puerto `Reloj`.
- `RivalAgent` y `RivalEstado` usan la máquina de estados de gdx-ai; se cambia
  por un `when` simple.
- `AudioManager` (12 referencias a libGDX) se queda en `:core`. La lógica emite
  eventos y `:core` toca los sonidos.
- `Configuracion` usa `Preferences`; pasa a la interfaz `Preferencias`.
- `EscuelaEntity` lleva anotaciones de Room: queda como DTO en `:game-logic` y
  la entidad pasa a `:android`.
- Los singletons pasan a `GameSession`. Es el cambio más grande; se hace
  subsistema por subsistema.

**Cuándo replantear B o C:** si la meta pasa a ser iOS con UI nativa o una
versión web prioritaria. Compose podría servir solo para los menús en un híbrido
Android, pero dos ciclos de render en una app complican más de lo que dan.

## 5. Plan por fases

Reglas para todas las fases:

- Cada fase son varios PRs chicos, uno por punto, en inglés.
- Cada PR deja el juego funcionando.
- Se mide antes y después con el arnés.

| Fase | Objetivo | Duración | Depende de |
|---|---|---|---|
| F0 | Red de seguridad | ~1 semana | — |
| F1 | Arreglos rápidos de rendimiento | ~1 semana | F0 |
| F2 | Atlas y carga asíncrona | 2–3 semanas | F1 |
| F3 | Lógica a `:game-logic` | 2–3 semanas | F0 |
| F4 | Desarmar `GameScreen` | 2–3 semanas | F3 |
| F5 | Release automatizado | ~1 semana | F0 y las decisiones de [§7](#7-preguntas-abiertas-para-gabriel) |
| F6 | Opcionales | — | — |

En total son 9–12 semanas de trabajo efectivo. F1 y F2 dan lo que nota el
jugador; F3 y F4, lo que nota quien programa. F1 puede salir como 1.5
(versionCode 7) cuando Google apruebe 1.4.

### F0 · Red de seguridad

- **CI:** `pr.yml` ([§6.2](#62-compuerta-de-pr-pryml)), con *baselines* para no
  bloquear la deuda que ya existe.
- **Arnés al repo:**
  - `PerfHarness` en `core`, apagado por defecto (`inline` con una bandera, así
    que apagado casi no cuesta);
  - un build type `benchmark` en `:android`: profileable, sufijo `.perf` y llave
    debug;
  - un script que corre los escenarios en `emulator-5554` y resume las líneas
    `EDU_PERF`.
- **Limpieza:**
  - borrar el código muerto de [§3.2](#32-lo-que-estorba) con sus pruebas
    (`ConstruccionTest`, `MejorasTest`), **sin tocar las 4 clases de animación**;
  - quitar las dependencias sin uso;
  - mover las fuentes de Tiled fuera de `assets/`.
- **Medición:** sacar el desglose de `stage.draw`.
- **Terminado cuando:** el CI está en verde, el arnés corre con un comando, el
  AAB es más chico y el juego se ve igual.

### F1 · Arreglos rápidos de rendimiento

- **Qué incluye:** P1–P7 y P13.
- **Terminado cuando**, en `late`:
  - los MB de texturas no suben al comprar, mejorar ni empezar partidas nuevas;
  - `late` cabe en ≤130 MB;
  - las asignaciones son ≤0.5 KB por frame;
  - la ESCOM carga en ≤100 ms con el disco en caché;
  - los primeros 10 s no tienen frames de más de 33 ms en el emulador.

### F2 · Atlas y carga asíncrona

- **Qué incluye:** P8–P11.
- **Primero, un *spike* de 1–2 días.** El tileset es una colección de imágenes
  y `AtlasTmxMapLoader` no está pensado para eso. Como el renderer ya dibuja los
  objetos a mano, lo más simple es que, al cargar, traduzca el nombre de imagen
  de cada tile a una `AtlasRegion`. Cuidado con los desfases de las regiones
  recortadas (`offsetX`, `offsetY`, `originalWidth`).
- **Terminado cuando:**
  - `late` en zoom 7 hace ≤20 draw calls;
  - ningún frame pasa de 100 ms al terminar una obra;
  - del proceso al mapa son ≤3 s con el disco en caché, con barra de progreso.

### F3 · Lógica a `:game-logic`

- **Qué incluye:** el módulo, los puertos, `GameSession`, los DTO, las pruebas
  de instantánea y la simulación determinista
  ([§3.3](#33-arquitectura-objetivo), [§4](#4-kmp-opciones-y-recomendación)).
- **Terminado cuando:**
  - `:game-logic:jvmTest` cubre economía, obras y rival;
  - `core` ya no lee singletons de lógica;
  - una partida guardada antes del cambio carga igual.

### F4 · Desarmar `GameScreen`

- **Qué incluye:**
  - las piezas de [§3.3](#33-arquitectura-objetivo);
  - los parches de datos convertidos en datos: anclajes en el TMX, assets
    renombrados y tutorial en JSON.
- **Terminado cuando:**
  - `GameScreen` tiene menos de 300 líneas;
  - no quedan `puntosAPropiedad`, `clavePNG` ni ajustes de geometría por
    edificio;
  - detekt no tiene *baseline* para archivos nuevos.

### F5 · Release automatizado

- **Qué incluye:** `release.yml`
  ([§6.3](#63-release-releaseyml)), la firma por variables de entorno, el
  archivo `version.properties`, la cuenta de servicio de Play y el environment
  `play-release`.
- **Cuándo:** puede ir en paralelo después de F0, porque solo toca `.github/` y
  `android/build.gradle`. Necesita antes las decisiones de Gabriel
  ([§7](#7-preguntas-abiertas-para-gabriel)).
- **Terminado cuando** una corrida desde `release/x.y`:
  - produce el AAB firmado con todas las revisiones;
  - lo sube a la pista de pruebas, o solo lo deja como artefacto con
    `manual-play-upload`;
  - nunca escribe la llave fuera de `$RUNNER_TEMP`.

### F6 · Opcionales

- Texturas comprimidas (P14).
- Módulo `:desktop` para iterar rápido.
- Rendimiento en teléfonos reales con Firebase Test Lab.
- Macrobenchmark para generar el perfil base en vez de escribirlo a mano.

## 6. CI/CD

### 6.1 Hoy

`.github/workflows/android-ci.yml` tiene un solo job:

- usa `actions/checkout@v4`, `actions/setup-java@v4` (Temurin 21) y
  `gradle/actions/setup-gradle@v4`;
- corre `./gradlew core:test` y `android:assembleDebug`;
- sube el reporte de pruebas.

No hay lint ni análisis estático, no hay release y nada se firma. La etiqueta
`manual-play-upload` existe pero no hace nada
([08](08-workflow-release-pendiente.md)).

### 6.2 Compuerta de PR (`pr.yml`)

Sustituye a `android-ci.yml`.

| Job | Qué hace | ¿Bloquea? |
|---|---|---|
| `wrapper` | `gradle/actions/wrapper-validation` | Sí |
| `test` | `:core:test` (y `:game-logic:jvmTest` desde F3); reporte de Kover como artefacto y resumen en el PR | Sí |
| `lint` | `:android:lintRelease` con `lint-baseline.xml`; SARIF a *Code scanning* | Solo lo nuevo |
| `detekt` | detekt 1.23.8, como POW, con *baseline* y SARIF. Reglas: nada de `format` sin `Locale`; `LargeClass` y `LongMethod`, para que nada nuevo crezca como `GameScreen` | Solo lo nuevo |
| `assets` | Script nuevo en `tools/`. Revisa que cada nombre citado por el TMX, los TSX o el código exista con las mismas mayúsculas, que ninguna textura pase de 2048 px fuera de una lista permitida, y el presupuesto de tamaño | Sí |
| `release-smoke` | `bundleRelease` sin firmar, `checkaab.py` (manifest y alineación de 16 KB) y `bundletool` (`build-apks` y `get-size total`). Falla si la descarga pasa de 190 MB y avisa desde 150 MB. Corre solo si cambian `android/`, `assets/` o Gradle | Sí |
| `apk` | `assembleDebug`, como artefacto por 7 días | Sí |

**Común a todos los jobs:**

- `concurrency` por PR con `cancel-in-progress`;
- `permissions: contents: read`, más `security-events: write` solo en los jobs
  que suben SARIF;
- acciones alineadas con POW: `actions/checkout@v7`, `actions/setup-java@v5`
  (Temurin 21), `gradle/actions/setup-gradle@v6` y `actions/upload-artifact@v7`;
- acciones de terceros fijadas por SHA;
- `setup-gradle` con `cache-read-only` fuera de `main`.

**Sobre la regla de `Locale`:** si la resolución de tipos de detekt 1.23 falla
con Kotlin 2.2, se reemplaza por una búsqueda de texto en el job `assets`.

**Protección de `main`:**

- **Hoy** tiene protección clásica de rama. Exige PR con aprobación del code
  owner (`CODEOWNERS` dice `* @gabrielhuav`), descarta las aprobaciones viejas
  si llegan commits, exige resolver los comentarios y no deja borrarla ni
  hacerle force push. Gabriel se la salta como admin. No exige ningún check:
  «Unit tests and debug build» corre en cada PR, pero no bloquea.
- **Al fusionar el PR que crea `pr.yml`,** exigir `wrapper`, `test`, `lint`,
  `detekt`, `assets`, `release-smoke` y `apk` con sus nombres finales. Lo
  decidió Gabriel el 10 dic 2026. Si se exigen antes, los PRs se quedan
  esperando checks que todavía no existen o que cambian de nombre.
- **`release-smoke` solo corre si cambian ciertas rutas.** Para poder
  exigirlo, ese filtro va dentro del job, con `if:`, y no en
  `on.pull_request.paths`. GitHub cuenta un job saltado como aprobado, pero
  si el workflow ni siquiera arranca, el check queda pendiente para siempre y
  el PR no se puede fusionar.
- Lo demás se queda como está.

**Dependabot:** `.github/dependabot.yml` para Gradle y GitHub Actions, semanal y
agrupado. Migrar a `gradle/libs.versions.toml` hace esos PRs legibles.

### 6.3 Release (`release.yml`)

**Por qué no copiar POW tal cual:**

- POW compila *después* del merge (`pull_request_target` cerrado y mergeado) y
  un bot empuja el cambio de versión a `main`. Ese empujón falla con 403 porque
  `main` exige PR y aprobación.
- En EDU la regla es mergear el PR de release *después* de mandar el build en
  Play. Un build post-merge la invierte.

**Flujo propuesto:**

1. Se abre el PR de release desde `release/1.5`. Sube `version.properties`
   (versionCode 7, versionName 1.5) y trae las notas en
   `distribution/whatsnew/` (`whatsnew-es-419` o el idioma de la ficha).
2. Pasa `pr.yml`.
3. Gabriel lanza `release.yml` sobre `release/1.5`, desde la pestaña Actions o
   con `gh workflow run release.yml --ref release/1.5`. Claude también puede
   lanzarlo, con su permiso.
4. El job espera la aprobación del environment `play-release`. Solo entonces se
   liberan los secretos.
5. Se compila el AAB firmado y pasa las revisiones. Si el PR de esa rama tiene
   `manual-play-upload`, solo queda como artefacto y Gabriel lo sube a mano. Si
   no, se sube como borrador a la pista de pruebas (`alpha` por defecto, como
   POW). Nunca a producción.
6. En Play Console se revisa y se manda a revisión, como hoy.
7. Se mergea el PR. Un job en cada push a `main` crea la etiqueta `v1.5+7`
   cuando cambia `version.properties`.

Boceto del job principal. Las versiones de las acciones son las de POW, y
r0adkll se fija por SHA:

```yaml
name: release
on:
  workflow_dispatch:
    inputs:
      track:
        description: Pista de pruebas en Play
        type: choice
        options: [alpha, internal]
        default: alpha
permissions:
  contents: read
  pull-requests: read
concurrency:
  group: release
  cancel-in-progress: false
jobs:
  aab:
    if: startsWith(github.ref, 'refs/heads/release/')
    runs-on: ubuntu-latest
    environment: play-release          # Gabriel aprueba cada corrida
    timeout-minutes: 45
    env:
      AAB_DIR: android/build/outputs/bundle/release
    steps:
      - uses: actions/checkout@v7
        with: { persist-credentials: false }
      - uses: actions/setup-java@v5
        with: { distribution: temurin, java-version: '21' }
      - uses: gradle/actions/setup-gradle@v6
        with: { cache-read-only: true }

      - name: ¿Etiqueta manual-play-upload?
        id: pr
        env: { GH_TOKEN: '${{ github.token }}' }
        run: |
          labels=$(gh pr view "$GITHUB_REF_NAME" --repo "$GITHUB_REPOSITORY" \
                   --json labels --jq '.labels[].name' || true)
          if grep -qx manual-play-upload <<<"$labels"; then subir=false; else subir=true; fi
          echo "subir=$subir" >> "$GITHUB_OUTPUT"

      - name: Llave de subida a un archivo temporal
        env: { KEYSTORE_B64: '${{ secrets.RELEASE_KEYSTORE_BASE64 }}' }
        run: |
          umask 077
          printf '%s' "$KEYSTORE_B64" | base64 --decode > "$RUNNER_TEMP/upload.p12"
          echo "RELEASE_KEYSTORE_PATH=$RUNNER_TEMP/upload.p12" >> "$GITHUB_ENV"

      - name: Verificar que es la llave correcta
        env:
          RELEASE_STORE_PASSWORD: '${{ secrets.RELEASE_STORE_PASSWORD }}'
          ALIAS: '${{ vars.RELEASE_KEY_ALIAS }}'
          ESPERADA: '${{ vars.UPLOAD_CERT_SHA256 }}'
        run: |
          huella=$(keytool -list -v -storetype PKCS12 -keystore "$RELEASE_KEYSTORE_PATH" \
                   -storepass:env RELEASE_STORE_PASSWORD -alias "$ALIAS" | awk '/SHA256:/{print $2}')
          [ "$huella" = "$ESPERADA" ] || { echo "La huella no coincide"; exit 1; }

      - name: AAB firmado
        env:
          RELEASE_STORE_PASSWORD: '${{ secrets.RELEASE_STORE_PASSWORD }}'
          RELEASE_KEY_PASSWORD: '${{ secrets.RELEASE_KEY_PASSWORD }}'
          RELEASE_KEY_ALIAS: '${{ vars.RELEASE_KEY_ALIAS }}'
        run: ./gradlew :android:bundleRelease -Dorg.gradle.jvmargs=-Xmx4g

      - name: Revisar el AAB (manifest, firma y 16 KB)
        run: python3 README_for_IAs/tools/checkaab.py "$AAB_DIR"/*.aab
        # Aquí va también el tope de tamaño, igual que en release-smoke de pr.yml.

      - uses: actions/upload-artifact@v7
        with: { name: aab, path: 'android/build/outputs/bundle/release/*.aab', retention-days: 30 }

      - name: Subir a Play como borrador
        if: steps.pr.outputs.subir == 'true'
        uses: r0adkll/upload-google-play@<SHA de v1.1.5>
        with:
          serviceAccountJsonPlainText: '${{ secrets.PLAY_SERVICE_ACCOUNT_JSON }}'
          packageName: io.moviles.IPN_Tycoon
          releaseFiles: 'android/build/outputs/bundle/release/*.aab'
          track: '${{ inputs.track }}'
          status: draft
          whatsNewDirectory: distribution/whatsnew

      - name: Borrar la llave
        if: always()
        run: rm -f "$RUNNER_TEMP/upload.p12"
```

Opcionalmente puede ir un job `play-compliance` como el de POW, que revise que
la URL de la política de privacidad responde y que el `targetSdk` cumple el
mínimo de Play. La URL es `https://gabrielhuav.github.io/EDU_Tycoon/policy_en_es.html`, publicada el 9 de diciembre de 2026
([04](04-publicacion-play.md#política-de-privacidad)).

### 6.4 Firma en Gradle

La firma depende de que exista `RELEASE_KEYSTORE_PATH`. Si no existe, como en
cualquier build local, todo sigue igual que hoy: sin firma. Los nombres de las
variables son los de [08](08-workflow-release-pendiente.md).

```groovy
android {
    signingConfigs {
        release {
            def ks = System.getenv('RELEASE_KEYSTORE_PATH')
            if (ks) {
                storeFile file(ks)
                storeType 'pkcs12'
                storePassword System.getenv('RELEASE_STORE_PASSWORD')
                keyAlias System.getenv('RELEASE_KEY_ALIAS')
                keyPassword System.getenv('RELEASE_KEY_PASSWORD')
            }
        }
    }
    buildTypes {
        release {
            if (System.getenv('RELEASE_KEYSTORE_PATH')) {
                signingConfig signingConfigs.release
            }
            // … lo que ya tiene (minifyEnabled true, etc.)
        }
    }
}
```

### 6.5 Versionado

Hoy `versionCode 6` y `versionName "1.4"` están escritos en
`android/build.gradle`. La propuesta es moverlos a `version.properties` en la
raíz:

```properties
versionCode=7
versionName=1.5
```

- `android/build.gradle` lee ese archivo.
- En las ramas `release/*`, `pr.yml` revisa que el versionCode sea mayor que el
  de `main`.
- Al mergear se crea la etiqueta `v<versionName>+<versionCode>`.

**Por qué no `1000 + run_number` como POW:**

- separa los builds locales de los del CI. Un build hecho en Android Studio
  saldría con un código menor que uno ya subido, y Play lo rechazaría;
- el contador se reinicia si se renombra el workflow.

Con el archivo, un build manual y uno del CI dan el mismo código. Si algún día
todo pasa por el CI, se puede cambiar.

### 6.6 Secretos

**Environment `play-release`:**

- revisor obligatorio: Gabriel;
- ramas permitidas: `release/*`;
- secretos: `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`,
  `RELEASE_KEY_PASSWORD` y `PLAY_SERVICE_ACCOUNT_JSON`;
- variables, que no son secretas: `RELEASE_KEY_ALIAS` y `UPLOAD_CERT_SHA256`.
  La huella ya está en [04](04-publicacion-play.md).

**Los carga Gabriel desde su PC.** Nunca pasan por un archivo del repo, por el
chat ni por una IA. Para la llave, en PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("<ruta a la llave>")) | gh secret set RELEASE_KEYSTORE_BASE64 --env play-release
```

Para cada contraseña, `gh secret set RELEASE_STORE_PASSWORD --env play-release`:
`gh` pide el valor y no lo muestra.

**Cuenta de servicio de Play:**

- se crea en Google Cloud solo para esto;
- en Play Console se invita con permiso únicamente para publicar en pistas de
  prueba de esta app;
- su llave JSON va al secreto y la copia local se borra;
- opcional: Workload Identity Federation para no tener una llave de larga vida.
  Hay que verificar que funcione con la acción de subida.

**Si la llave de subida se filtra o se pierde:** con la firma de apps de Play
activa, se pide en Play Console el restablecimiento de la llave de subida.

**Sobre "no hay alternativa".** [04](04-publicacion-play.md) y
[08](08-workflow-release-pendiente.md) dicen que si se pierde la llave no hay
alternativa. Probablemente sea exagerado:

- EDU publica AAB, así que casi seguro usa la firma de apps de Play;
- en ese caso la llave que guarda Gabriel es la *de subida*, y Google la puede
  restablecer.

Hay que confirmarlo en Play Console, en *Integridad de la app* → *Firma de apps*.

### 6.7 CI nocturno (`nightly.yml`)

- **Migraciones de Room:** las 11 pruebas instrumentadas (`connectedAndroidTest`)
  con `reactivecircus/android-emulator-runner`, en un emulador x86_64 con KVM.
- **Presupuesto de rendimiento:**
  - instala el build `benchmark`, corre `late` y lee las líneas `EDU_PERF`;
  - falla si se pasan los MB de texturas, los draw calls, los KB por frame o
    los ms de carga;
  - nada de FPS.
- **Seguridad:** CodeQL `java-kotlin` una vez por semana y alertas de
  Dependabot.

### 6.8 Qué cambia para Gabriel

Hoy firma a mano (jarsigner o Android Studio) y sube el AAB en Play Console. Con
F5 hay dos caminos:

- **Opción 1 (recomendada cuando le acomode):** la llave va al environment. El
  CI firma y sube un borrador; Gabriel aprueba la corrida y manda a revisión en
  Play.
- **Opción 2 (de transición, sin secretos en GitHub):** `release.yml` sin
  firma. Compila el AAB con todas las revisiones, Gabriel lo descarga y lo firma
  con jarsigner como hoy. La etiqueta no aplica.

## 7. Preguntas abiertas para Gabriel

1. ¿Dónde va el enlace a la política dentro de la app, en el menú principal o
   en la configuración? Play Console lo pide además del de la ficha. La ficha
   ya apunta a la política nueva: el cambio se envió a revisión el 10 dic 2026
   ([04](04-publicacion-play.md#política-de-privacidad)).
2. ¿Está activa la firma de apps de Play? Si lo está, la llave de subida se
   puede recuperar ([§6.6](#66-secretos)).
3. ¿La llave va a GitHub (opción 1) o sigue la firma a mano (opción 2)?
4. ¿Hay alguna meta de iOS, web o escritorio? Es lo que decide si conviene ir
   más allá de la opción A.
5. ¿Quién mide en un teléfono real: Gabriel con el arnés en su teléfono, el
   informe previo al lanzamiento de Play o Firebase Test Lab? La IA nunca
   instala en el teléfono físico.
6. ¿Se puede bajar de resolución `computolvl1.png` y `computolvl2.png` (P3)?
7. ¿A qué pista van las subidas automáticas: `alpha` (prueba cerrada, como POW)
   o `internal`?
