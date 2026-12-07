# Entrega 3 · Cámara y renderizado del campus

## Español

El PR #15 identificó dos problemas del campus anterior. La capa de teselas tenía 500 × 500 celdas, en su mayoría de césped. Al alejar la cámara crecía el trabajo de dibujado. El arrastre seguía una posición objetivo mediante interpolación por fotograma, por lo que a menor FPS tardaba más en alcanzarla. La propuesta agrupaba las calles por zonas y aplicaba directamente el desplazamiento del dedo a la cámara. [PR #15](https://github.com/gabrielhuav/EDU_Tycoon/pull/15)

El campus actual carga un mapa de capas de objetos. `GameScreen` dibuja el césped con una textura repetida sobre un cuadrilátero y aplica cada desplazamiento del dedo con la escala del zoom y del viewport. `IsometricObjectLayerRenderer` conserva el orden de dibujo de Tiled, incluidos los sprites de `Logica_Clics` y sus volteos. La integración recupera el diagnóstico histórico y registra las pruebas de zoom, arrastre y bordes del campus. La inercia al soltar el dedo se puede evaluar como mejora de jugabilidad. [Mapa Android](../assets/Mapa/Mapa_Android_Optimizado.tmx) · [GameScreen](../core/src/main/kotlin/io/moviles/IPN_Tycoon/GameScreen.kt) · [Renderizador de objetos](../core/src/main/kotlin/io/moviles/IPN_Tycoon/rendering/IsometricObjectLayerRenderer.kt)

### Comparación histórica

Se compararon `ef7836b` y `e273160` en un Small Phone API 35 a 1280 × 720 y 60 Hz, con luz diurna y el reloj del juego en pausa. Se tomaron tres ventanas de 74 fotogramas presentados por la capa `SurfaceView` en cada condición. Las compilaciones muestran mapas y coberturas distintas con el máximo alejamiento de cámara. La cadencia de presentación describe la fluidez de esas escenas. La latencia desde el toque hasta su efecto visual quedó sin medir. La matriz registra la verificación posterior al #16. [Matriz de pruebas](pruebas.md)

## English

PR #15 identified two problems in the previous campus. Its 500 × 500 tile layer consisted mostly of grass. Zooming out increased the amount of drawing. Dragging used per-frame interpolation toward a target position, so the camera took longer to catch up at lower frame rates. The proposal grouped roads by area and made the camera follow touch movement directly. [PR #15](https://github.com/gabrielhuav/EDU_Tycoon/pull/15)

The current campus loads an object-layer map. `GameScreen` draws the grass as a repeating texture on a quad and scales each touch movement by the zoom and viewport. `IsometricObjectLayerRenderer` preserves Tiled draw order, including sprites in `Logica_Clics` and their flips. This integration records the original diagnosis and the tests for zoom, dragging, and campus edges. Momentum after releasing a drag is a possible gameplay improvement. [Android map](../assets/Mapa/Mapa_Android_Optimizado.tmx) · [GameScreen](../core/src/main/kotlin/io/moviles/IPN_Tycoon/GameScreen.kt) · [Object-layer renderer](../core/src/main/kotlin/io/moviles/IPN_Tycoon/rendering/IsometricObjectLayerRenderer.kt)

### Archived comparison

The two builds, `ef7836b` and `e273160`, ran on a Small Phone API 35 emulator at 1280 × 720 and 60 Hz, in daylight with the in-game clock paused. Each condition used three samples of 74 frames presented by the `SurfaceView` layer. The builds show different maps and visible areas when fully zoomed out. The presentation rate describes the smoothness of those scenes. Touch-to-display latency was unmeasured. The matrix records verification after integrating #16. [Test matrix](pruebas.md)

| Condición / Condition | #15 `ef7836b` (FPS) | `main` `e273160` (FPS) |
| --- | ---: | ---: |
| Vista inicial, quieto / Initial view, idle | 59.9 · 59.9 · 60.2 | 60.0 · 60.0 · 59.9 |
| Alejamiento máximo, quieto / Fully zoomed out, idle | 60.0 · 60.0 · 59.0 | 59.9 · 60.0 · 54.8 |
| Alejamiento máximo, arrastre / Fully zoomed out, dragging | 59.8 · 59.9 · 55.5 | 60.0 · 60.0 · 60.0 |
