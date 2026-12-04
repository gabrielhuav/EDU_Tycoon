# Matriz de pruebas — EDU_Tycoon

Este documento reúne la estrategia y los resultados de QA de las Entregas 1 y 2.

## Entrega 1: regla de saldo no negativo

Esta matriz cubre el flujo principal, estados límite, ciclo de vida y accesibilidad de la Entrega 1, además de la regla de saldo no negativo para eventos de gasto.

### Entorno

- **Dispositivo / SO**: dispositivo Android físico (Xiaomi / Samsung / Pixel) y Android Virtual Device (AVD).
- **SDK / nivel de API**: Android 16 (API 36) / target API 36 (`minSdk 21`).
- **Versión de la aplicación**: `1.3.1` (`versionCode 5`).
- **Frameworks**: Kotlin 2.2.10, libGDX 1.14.0, libKTX 1.13.1-rc1.

### Matriz inicial (Sección 2.6)

| ID | Caso de prueba | Categoría | Condiciones iniciales / pasos | Resultado esperado | Resultado real | Estado |
|:---|:---|:---|:---|:---|:---|:---:|
| **TC-01** | Flujo feliz: ingreso pasivo y mejora de edificio | Juego principal | 1. Iniciar la app.<br>2. Completar el diálogo inicial.<br>3. Esperar un ciclo de 30 s.<br>4. Tocar el edificio ESCOM y seleccionar Mejorar. | Se acredita el ingreso pasivo; aumenta el saldo; sube el nivel del edificio y el porcentaje de reputación. | Se acreditó el ingreso y el HUD reflejó correctamente el nuevo nivel y la capacidad de alumnos. | **PASS** |
| **TC-02** | Saldo insuficiente para comprar un edificio | Límite / error | 1. Tener un saldo menor al costo del edificio.<br>2. Abrir `BuildingInfoWindow` de una propiedad sin comprar o mejorable.<br>3. Intentar pulsar el botón de compra. | El botón se deshabilita o muestra «¡Saldo insuficiente!», evitando que el dinero sea negativo. | Se impidió la acción; el botón mostró el aviso rojo y el saldo permaneció intacto. | **PASS** |
| **TC-03** | Recreación de pantalla / pausa y reanudación | Ciclo de vida | 1. Abrir la pantalla de juego.<br>2. Minimizar la app o abrir la vista de aplicaciones recientes.<br>3. Reanudar la app. | El contexto y las texturas se reanudan sin fallos, corrupción de memoria ni problemas en el ciclo de renderizado. | El juego se reanudó en orientación horizontal sin ANR ni cierre inesperado. | **PASS** |
| **TC-04** | Modo sin conexión / red no disponible | Conectividad | 1. Activar modo avión.<br>2. Iniciar el juego.<br>3. Jugar ciclos y mejorar edificios. | El juego funciona localmente con persistencia Room y sin depender de servidores externos. | Funcionamiento autónomo completo; no se requiere conexión a internet. | **PASS** |
| **TC-05** | Accesibilidad y escala de UI (texto y contraste) | Accesibilidad | 1. Ajustar la escala del sistema al máximo (130%+).<br>2. Revisar etiquetas del HUD y textos de eventos. | El texto se mantiene legible sobre fondos oscuros y no se superpone con los botones. | Textos legibles y de alto contraste; las áreas táctiles siguieron respondiendo. | **PASS** |

### QA: regla de saldo no negativo (Sección 3.6 / Feature #1)

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **TC-06** | Evento de gasto con fondos suficientes | 1. Saldo = $500,000.<br>2. Ocurre un evento (p. ej., fuga de agua de -$25,000). | Se descuenta el gasto completo ($475,000 restantes); el HUD sigue en dorado. | Se descontaron $25,000; el saldo se actualizó y el aviso mostró la deducción normal. | **PASS** |
| **TC-07** | Gasto superior al saldo (límite en cero) | 1. Saldo = $30,000.<br>2. Evento de costo $50,000.<br>3. Se ejecuta `descontarHastaCero(50000)`. | El saldo queda estrictamente en **$0** (`maxOf(0L, ...)`); nunca es negativo. | El saldo quedó en $0. | **PASS** |
| **TC-08** | Aviso visual de fondos agotados | 1. Activar un gasto que reduzca el saldo a $0. | El texto y el símbolo `$` del HUD se ponen en **rojo**; el aviso muestra «(¡FONDOS EN CERO!)». | El HUD cambió a rojo y el aviso advirtió que los fondos se agotaron. | **PASS** |
| **TC-09** | Pruebas unitarias automatizadas (`GameStateTest`) | Ejecutar `./gradlew test`. | Pasan las pruebas unitarias que validan los límites de `descontarHastaCero()`. | 5 pruebas ejecutadas, 0 fallos; `BUILD SUCCESSFUL`. | **PASS** |

## Entrega 2: Instituto Rival controlado por IA

La matriz de la Entrega 2 cubre burbujas de ingresos, decisiones, autoguardado, audio y control de ciclos. El plan se escribió antes de ejecutar y los resultados se completaron tras las pruebas en dispositivos físicos (08/11/2026). Equipo: Jesús Ángel González Arellano (`jesusGoliat`) y Javier Gamez (`Javier-Gamez`).

### Entorno y alcance de la QA

| Campo | Valor |
|---|---|
| Dispositivo 1 | Xiaomi 25062PC34G, Android 16 (API 36), físico por USB — probó Jesús |
| Dispositivo 2 | Samsung SM-G998U, Android 14 (API 34), físico por USB — probó Javier |
| App | 1.3.1 (`versionCode 5`), APK debug |
| Compilación | JDK 21, Gradle 9.5.0, AGP 9.3.1 |
| Fecha | 08/11/2026 |

La QA manual se ejecutó en el fork del equipo ([`jesusGoliat/EDU_Tycoon`](https://github.com/jesusGoliat/EDU_Tycoon), PR [#10](https://github.com/jesusGoliat/EDU_Tycoon/pull/10)), cuya rama también contiene la regla de compra de la Entrega 1. Comparado con esta rama, el código de la app solo difiere en `BuildingInfoWindow.kt` y `ReglaCompra.kt` (`git diff --stat` sobre `core/src/main` y `android/src/main`). La lógica del rival, la economía, la persistencia, `StatsWindow` y el diálogo de fin de partida son idénticos, por lo que la evidencia aplica a este PR.

La diferencia observable es el saldo insuficiente (segunda parte de CP-R2): en el fork el botón aparece deshabilitado con el aviso «Te faltan $X»; en este repositorio se conserva el comportamiento original, donde el botón queda activo y al pulsarlo muestra «¡Saldo insuficiente!» sin cobrar.

### Criterios de aceptación

1. Dada una partida en curso, tras al menos 4 ciclos el rival actúa (compra o mejora) y el HUD muestra `Tú X% | Rival Y%`, sumando 100 %.
2. Dado un edificio comprado por el rival, al abrir su ventana se indica «Propiedad del Instituto Rival (Nivel N)» y no se ofrece botón de compra.
3. Dado un guardado con rival en curso, al guardar, salir y cargar, el rival conserva sus edificios y su dinero.
4. Dado un edificio comprado por el jugador, su ventana muestra «Ingreso/ciclo» con el mismo factor ×100 que la economía, no 10× menos.
5. Cuando el jugador alcanza la victoria, el título del diálogo dice «¡Victoria!» con el signo de apertura.
6. Desde el menú de pausa, la cuota Tú/Rival, los alumnos y el ingreso de Estadísticas coinciden con el HUD y `MercadoAlumnos`.

### Riesgos

| # | Riesgo | Impacto | Caso que lo cubre |
|---|---|---|---|
| R1 | La migración Room 4→5 borra partidas existentes | Pérdida de datos del jugador | CP-R4 y `MigracionRivalTest` |
| R2 | El balance del rival hace la partida trivial o imposible | Mala experiencia de juego | CP-R1, CP-R7 y simulación en `docs/rival-ia.md` |
| R3 | El rival bloquea una compra legítima o permite comprar un edificio ajeno | Regla de juego incorrecta | CP-R2 |
| R4 | Las estadísticas contradicen al HUD | Información engañosa al jugador | CP-R8 y `StatsEscuelaTest` |

### Pruebas automáticas

- `./gradlew :core:test` → **50/50** en verde: 42 pruebas de las clases de `rival/` y `engine/`, 2 de `PipelineCompletoTest` (Economy + Students + Rival en un mismo motor), 4 de `StatsEscuelaTest` y 2 de `MercadoAlumnos.ingresoEdificio`.
- `./gradlew :android:assembleDebugAndroidTest` → compila en esta rama.
- `./gradlew :android:connectedAndroidTest` en el celular físico de Javier → **5/5**: `DatabaseTest` (4) y `MigracionRivalTest` (1, cubre `MIGRATION_4_5` sin migración destructiva). Se ejecutó en el fork; las pruebas y la capa de base de datos son idénticas en esta rama. Salida: [`connected-android-test.txt`](evidencia/edutycoon-ia/connected-android-test.txt).

### Pruebas manuales

Las capturas (`.png`) ya no están en el repositorio: se conservan en el commit [`f41e313`](https://github.com/gabrielhuav/EDU_Tycoon/tree/f41e313/docs/evidencia/edutycoon-ia). Los registros de texto (`.txt`) siguen en [`docs/evidencia/edutycoon-ia/`](evidencia/edutycoon-ia/).

| ID | Caso | Pasos | Resultado esperado | Resultado real | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-R1 | Ruta feliz: rival activo | 1. Partida nueva. 2. Jugar hasta el ciclo 4. 3. Revisar HUD y log `RIVAL`. | El rival no actúa en los ciclos 1–3; en el 4 compra o mejora; la cuota suma 100 %. | Al ciclo 4 compró la Cafetería por $150.0K; el HUD pasó a `Tú 0% | Rival 100%` y apareció «Instituto Rival compró: Cafetería». | ✅ Pasa | `qa-cp-r1.png`, `qa-cp-r1-log.txt` |
| CP-R2 | Estado alterno: propiedad del rival | Abrir un edificio que ya compró el rival. | Sin botón de compra y con la etiqueta de propiedad. | La Cafetería mostró «Propiedad del Instituto Rival (Nivel 1)» sin botón. | ✅ Pasa | `qa-cp-r2a-propiedad-rival.png` |
| CP-R2b | Estado alterno: saldo insuficiente | Abrir un edificio más caro que el saldo y pulsar comprar. | No cobra y avisa la falta de saldo. | En el fork, la captura muestra la regla de compra («Te faltan $400.0K»). En este repositorio aplica el aviso original «¡Saldo insuficiente!». | ⚠️ Evidencia del fork | `qa-cp-r2b-saldo-insuficiente.png` |
| CP-R3 | Regresión: compra, mejora e ingreso | Comprar ESCOM, mejorarlo y revisar «Ingreso/ciclo». | La compra y la mejora funcionan; el ingreso usa ×100. | ESCOM quedó en 2/2 con «Ingreso/ciclo: $120.0K» (600 × 2 × 100). | ✅ Pasa | `qa-cp-r3-escuela-nivel2.png` |
| CP-R4 | Navegación y estado: guardar, salir y recargar | Guardar en un slot, salir al menú, cargar y revisar rival y HUD. | El rival conserva edificios y dinero; el HUD reconstruye la cuota. | «Guardado correctamente»; al recargar volvió `Tú 80% | Rival 20%` y la Cafetería siguió como propiedad del rival (Nivel 2). | ✅ Pasa | `qa-cp-r4a-guardado.png`, `qa-cp-r4b-cargado.png`, `qa-cp-r4c-propiedad-rival-nivel2.png` |
| CP-R5 | Accesibilidad: texto ampliado | Ajustar al máximo el tamaño del texto del sistema y abrir el juego y una ventana. | Los textos crecen o siguen legibles. | Con `font_scale = 1.45` los textos del juego no cambian: limitación preexistente de libGDX. | ❌ Falla (preexistente) | `qa-cp-r5a-texto-xxl.png`, `qa-cp-r5-font-scale.txt` |
| CP-R6 | Compatibilidad: sin red | Activar modo avión, jugar y abrir ventanas. | El juego funciona igual (100 % local). | Con `airplane_mode_on = 1`, el HUD, los ciclos y las ventanas siguieron funcionando. | ✅ Pasa | `qa-cp-r6-sin-red.png`, `qa-cp-r6-airplane.txt` |
| CP-R7 | Fin de partida: derrota y victoria | Mantener ≤ 25 % o ≥ 70 % de cuota durante 3 ciclos después del ciclo 10. | El diálogo aparece una vez; «Derrota» o «¡Victoria!». | Derrota al 0 %; victoria al 80 % con «¡Victoria!» y el signo de apertura visible. | ✅ Pasa | `qa-cp-r7-derrota.png`, `qa-cp-r7-victoria.png`, logs |
| CP-R8 | Regresión: Estadísticas | Abrir pausa, entrar en Estadísticas y comparar con el HUD. | Cuota, alumnos e ingreso coinciden con el HUD. | HUD: `Alumnos: 690`, `Tú 80% | Rival 20%`; Estadísticas: 690 alumnos, $69K/ciclo (600 × 100 × 1.15) y la misma cuota. | ✅ Pasa | `qa-cp-r8.png` |

Ficha de QA de Javier (J-CP1 a J-CP4): [`pruebas-javier.md`](evidencia/edutycoon-ia/pruebas-javier.md).

Evidencia individual de ejecución: [`gonzalez-jesus-edutycoon-ia.png`](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/edutycoon-ia/gonzalez-jesus-edutycoon-ia.png) y [`gamez-javier-edutycoon-ia.png`](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/edutycoon-ia/gamez-javier-edutycoon-ia.png).

### Observaciones

- Para CP-R3 y CP-R7 se usó una compilación local temporal que iniciaba con 100 M (`GameState.DINERO_INICIAL_TEST`). Ese cambio no se commiteó.
- La QA preliminar del rival (06/11/2026) está en [`docs/rival-ia.md`](rival-ia.md#qa-manual-en-dispositivo) y [`docs/evidencia/rival-ia/`](evidencia/rival-ia/).
- Hallazgos preexistentes, no causados por esta característica: el tamaño de texto del sistema se ignora (CP-R5) y cambiar `font_scale` con el juego abierto recrea la actividad y provoca `VisUI cannot be loaded twice` en `Main.kt` (J-CP4 de Javier). Después de esta QA, `DatabaseProvider` dejó de usar `fallbackToDestructiveMigration()`: solo recrea la base desde las versiones 1 a 3, y de la 4 en adelante exige una migración.

### Seguimiento en el fork del equipo

El repositorio original tiene las issues deshabilitadas, así que el seguimiento vive en el fork:

| Issue | Tema | Estado |
|---|---|---|
| [#9](https://github.com/jesusGoliat/EDU_Tycoon/issues/9) | Instituto Rival controlado por IA | Cerrada |
| [#3](https://github.com/jesusGoliat/EDU_Tycoon/issues/3) | Ingreso 10× menor en la ventana de edificio | Cerrada |
| [#11](https://github.com/jesusGoliat/EDU_Tycoon/issues/11) | Signo «¡» del diálogo de victoria | Cerrada |
| [#18](https://github.com/jesusGoliat/EDU_Tycoon/issues/18) | Estadísticas con cuota y rival | Cerrada |
| [#19](https://github.com/jesusGoliat/EDU_Tycoon/issues/19) | `DatabaseTest` y migración 4→5 | Cerrada |
