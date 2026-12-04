# Instituto Rival controlado por IA

## Resumen

El Instituto Rival es una escuela competidora que compra y mejora edificios del mismo mapa que el jugador. Su comportamiento lo decide una máquina de estados finita de **gdx-ai** (`DefaultStateMachine`), evaluada una vez por ciclo de juego (30 s). Es una IA de juego determinista y local: no usa red, servicios externos ni claves de API.

Código principal:

- `core/.../rival/MercadoAlumnos.kt`: modelo de mercado (poder, cuota, factor de atracción).
- `core/.../rival/RivalAgent.kt` y `RivalEstado.kt`: agente y estados.
- `core/.../rival/RivalState.kt`: estado global y serialización.
- `core/.../rival/ReglaFinPartida.kt`: victoria y derrota.
- `core/.../engine/RivalEngine.kt`: integración con el ciclo.
- `core/.../rival/RivalPerfil.kt`: dificultades (Edutycoon-IA 2).
- `core/.../rival/BitacoraRival.kt` e `InformeRival.kt`: últimas acciones y explicación de cada decisión (Edutycoon-IA 2).
- `core/.../NuevaPartida.kt`, `DificultadRivalWindow.kt` y `RivalIAWindow.kt`: selector de dificultad y ventana «Inteligencia del rival» (Edutycoon-IA 2).

## Activarlo y desactivarlo

El rival está **apagado por defecto**. Al crear una partida se elige «Sin rival» (marcado por defecto) o una dificultad (ver [Dificultades](#dificultades-edutycoon-ia-2)). Además se enciende y se apaga en Pausa → «Instituto Rival: ACTIVADO/DESACTIVADO». La opción vive en `Configuracion.rivalActivo` (Preferences de libGDX, archivo `edu_tycoon_config`): vale para todas las partidas y se conserva al cerrar la app. Elegir una dificultad la enciende y elegir «Sin rival» la apaga.

Apagado, el juego queda como antes de la IA:

- `RivalEngine` no cobra, no juega y no evalúa el fin de partida.
- El factor del jugador es 1.0 (`MercadoAlumnos.factorJugador`) y el poder del rival cuenta como 0.
- El HUD no muestra la cuota y Estadísticas oculta «Mercado» y «Rival».
- Los edificios del rival no cuentan (`RivalState.posee` y `RivalState.nivel`), así que el jugador puede comprarlos; al comprarlo, el edificio deja de ser del rival.

Lo que el rival ya tenía se guarda igual en la partida y vuelve a contar si se enciende otra vez.

## Dificultades (Edutycoon-IA 2)

**Problema medido.** Con un solo perfil y la economía de burbujas de la Entrega 2,
una simulación de 40 ciclos sobre `64559f6` mostró que la partida siempre se
decide en el ciclo 12 (lo más pronto que permite `ReglaFinPartida`), que contra un
jugador óptimo el rival termina con un solo edificio y 825 K sin gastar, y que el
jugador no puede ver qué hace el rival ni por qué.

**Selector.** «Nueva partida» y un slot vacío abren `DificultadRivalWindow` con
cuatro opciones (`OpcionRival`): **Sin rival** (marcada), **Fácil**, **Normal** y
**Difícil**, cada una con una frase que la describe. Toda la fila es táctil (alto
mínimo 52 unidades). `NuevaPartida.iniciar(opcion, slot)` reinicia la partida
(antes el mismo bloque estaba copiado en `SeleccionPartida` y `PartidasGuardadas`),
aplica el perfil y enciende o apaga el rival. Cargar una partida no pasa por el selector.

**Perfiles** (`RivalPerfil`, parámetros en `ParametrosRival`). **Normal** usa
exactamente las constantes de siempre, así que las partidas y las pruebas
anteriores se comportan igual.

| Parámetro | Fácil | Normal | Difícil |
|---|---|---|---|
| Dinero inicial | 300 K | 500 K | 700 K |
| Multiplicador de ingreso | ×0.8 | ×1.0 | ×1.25 |
| Reserva mínima (por debajo solo ahorra) | 250 K | 150 K | 80 K |
| Umbral para competir (cuota del jugador) | 75 % | 60 % | 45 % |
| Ciclos de gracia | 6 | 3 | 1 |
| Ciclo mínimo de fin / ciclos seguidos | 10 / 2 | 10 / 3 | 15 / 4 |
| Victoria / derrota del jugador (cuota) | ≥ 60 % / ≤ 15 % | ≥ 70 % / ≤ 25 % | ≥ 80 % / ≤ 30 % |
| Ruido al elegir edificio | 25 % | 2 % | 0 % |

`RivalAgent`, `ReglaFinPartida` y `RivalEngine` leen `RivalState.parametros` en
cada turno: al cargar una partida con otra dificultad el agente cambia sin
recrearse. Las constantes de `RivalAgent` y `ReglaFinPartida` quedan como los
valores de Normal.

**Ventana «Inteligencia del rival».** Pausa → «Inteligencia del rival» abre
`RivalIAWindow`, que muestra la dificultad, el estado actual, la próxima decisión
con su motivo, el dinero, la cuota, los edificios con su nivel y las últimas 5
acciones con su ciclo. Con el rival apagado avisa «Rival desactivado» y la
dificultad guardada.

- La regla AHORRAR > COMPETIR > EXPANDIR vive en `MotivoRival.decidir`, que usa
  `RivalAgent.siguienteEstado()`; `MotivoRival.texto` la explica con los mismos
  datos (`ContextoRival`). Así el motivo mostrado siempre es lo que hará el rival.
- `RivalEngine` escribe cada acción en `RivalState.bitacora` antes de avisar a
  `GameScreen`, que no cambió. La bitácora vive en memoria: se vacía al crear o
  cargar una partida.
- `InformeRival.calcular` es lógica pura, como `StatsEscuela.calcular`.

## Modelo de mercado

Para cada escuela, el **poder** es la suma de `baseAlumnos * nivel` de sus edificios.

```
poderJ = Σ baseAlumnos * nivel   (edificios comprados por el jugador)
poderR = Σ baseAlumnos * nivel   (edificios en RivalState.edificios)

cuotaJugador    = poderJ / (poderJ + poderR)      (0.5 si ambos son 0)
factorAtraccion = clamp(0.75 + 0.5 * cuota, 0.75, 1.25)
```

El factor del jugador usa `cuotaJugador`; el del rival usa `1 - cuotaJugador`. Con cuota 0 el factor es 0.75 y con cuota 1 es 1.25. Si el rival no tiene edificios y el jugador sí, la cuota es 1.0 (bonus de monopolio).

Desde la Entrega 2 el jugador no cobra al final de cada ciclo global: cada edificio produce con su propio temporizador y el dinero se recoge tocando su burbuja (`BuildingIncomeManager`). El monto de cada burbuja es `MercadoAlumnos.ingresoEdificio`, con el mismo factor de atracción. El rival sigue cobrando cada ciclo en `RivalEngine`.

| Magnitud | Fórmula |
|---|---|
| Alumnos del jugador | `round(Σ baseAlumnos*nivel * factor(cuotaJ))` |
| Ingreso/ciclo del jugador | `round(Σ baseAlumnos*nivel*100 * factor(cuotaJ))` (`INGRESO_POR_ALUMNO = 100`) |
| Ingreso/ciclo del rival | `round(Σ baseAlumnos*nivel*100 * factor(1 - cuotaJ))` |

`EstudiantesEngine` escribe `GameState.alumnosTotales = alumnosJugador()` y `EconomyEngine` usa `ingresoJugador()`. El dinero inicial del rival es `RivalState.DINERO_INICIAL = 500_000`.

## Máquina de estados

Valores del perfil Normal (las otras dificultades cambian reserva, umbral, gracia y ruido; ver [Dificultades](#dificultades-edutycoon-ia-2)). Constantes (`RivalAgent`): `RESERVA_MINIMA = 150_000`, `UMBRAL_COMPETIR = 0.60`, `NIVEL_INICIAL = 1`, `CICLOS_GRACIA = 3`, `EDIFICIOS_PROTEGIDOS = {"escom_hitbox"}` (la escuela inicial del jugador, que el rival nunca compra).

Definiciones: *compras asequibles* son los edificios no comprados por el jugador, no poseídos por el rival, no protegidos y con `precio <= dinero` del rival. *Mejoras asequibles* son edificios del rival con `nivel < mejoraMax` y `precio * nivel <= dinero`.

Durante los ciclos `<= CICLOS_GRACIA` el agente no actúa. Después, en cada ciclo calcula el estado destino con esta prioridad (la primera condición que se cumple gana) y ejecuta la acción de ese estado:

| Prioridad | Estado destino | Condición | Acción |
|---|---|---|---|
| 1 | AHORRAR | `dinero < 150000`, o no hay compras ni mejoras asequibles | Ninguna (acumula dinero) |
| 2 | COMPETIR | `cuotaJugador > 0.60` y hay mejoras asequibles | Mejora el edificio con mayor `baseAlumnos / costo` |
| 3 | EXPANDIR | hay compras asequibles | Compra el edificio con mayor `baseAlumnos * factorRival / precio` |
| 4 | COMPETIR | solo quedan mejoras asequibles | Mejora (como en la prioridad 2) |

Costo de mejora: `precio * nivelActual`. A ambos puntajes se les aplica un ruido aleatorio de hasta 2 % para desempatar. Cada transición se informa como `RivalAccion.CambioEstado`.

```mermaid
stateDiagram-v2
    [*] --> EXPANDIR
    EXPANDIR --> AHORRAR: dinero < 150000 o sin opciones
    COMPETIR --> AHORRAR: dinero < 150000 o sin opciones
    AHORRAR --> EXPANDIR: hay compras y cuota <= 0.60
    AHORRAR --> COMPETIR: cuota > 0.60 con mejoras, o solo mejoras
    EXPANDIR --> COMPETIR: cuota > 0.60 con mejoras, o solo mejoras
    COMPETIR --> EXPANDIR: hay compras y cuota <= 0.60
```

## Integración

- `ResolutionOrder.RIVAL` es la cuarta etapa del ciclo: `ECONOMY`, `CONSTRUCTION`, `STUDENTS`, **`RIVAL`**, `REPUTATION`, `EVENTS`. Corre después de `STUDENTS`, por lo que ve alumnos y poder ya actualizados.
- `RivalEngine.onResolveCycle`: (1) suma `ingresoRival()` al dinero del rival, (2) `agent.tomarTurno(ciclo)`, (3) `ReglaFinPartida.evaluar`. El ciclo se toma de `GameState.ciclosJugados`, porque el contador del motor no se reinicia entre partidas.
- Callbacks en `GameScreen`: `onAccion` registra en logcat (etiqueta `RIVAL`), muestra un toast ("Instituto Rival compró/mejoró: ...") y marca el HUD como sucio; `onFinPartida` abre `FinPartidaWindow`.
- HUD: etiqueta "Tú X% | Rival Y%" (color salmón). Se reinicia `lastCuota` al entrar a la pantalla para forzar el redibujado.
- Mapa: los edificios del rival se dibujan con tinte rojo (`setColor(1, 0.55, 0.55, 1)`) y la textura según su nivel.
- Bloqueo de compra: los edificios del rival no son clicables para comprar; `BuildingInfoWindow` muestra "Propiedad del Instituto Rival (Nivel N)" sin botón. Si el rival lo compra con la ventana abierta, el botón pasa a "Propiedad del rival" y se deshabilita.
- Nueva partida: `NuevaPartida.iniciar` (llamado desde `SeleccionPartida` y `PartidasGuardadas` tras el selector) hace `RivalState.reset()` y aplica la dificultad.

## Fin de partida

Reglas de `ReglaFinPartida` en Normal (solo desde el ciclo 10, `CICLO_MINIMO`; Fácil y Difícil cambian los umbrales y los ciclos, ver [Dificultades](#dificultades-edutycoon-ia-2)):

- **Victoria**: `cuotaJugador >= 0.70` durante 3 ciclos consecutivos.
- **Derrota**: `cuotaJugador <= 0.25` durante 3 ciclos consecutivos.
- Los contadores `ciclosVictoria` y `ciclosDerrota` se reinician a 0 si la condición se rompe.
- El resultado se informa **una sola vez por partida** (`finPartidaMostrado`, que también se guarda).
- `FinPartidaWindow` ofrece "Continuar jugando" (cierra el diálogo) y "Menú".

## Persistencia

- Columna nueva `rivalJson TEXT NOT NULL DEFAULT ''` en la tabla `escuelas` (`EscuelaEntity`).
- `AppDatabase` pasa a la versión 5 con `MIGRATION_4_5` (`ALTER TABLE ... ADD COLUMN`), registrada en `DatabaseProvider`. Los datos existentes se conservan.
- Formato v2 de `RivalState.serializar()` (Edutycoon-IA 2): `dinero|ESTADO|ciclosVictoria|ciclosDerrota|fin|id:nivel,id:nivel|PERFIL` (`fin` es 0 o 1). Ejemplo: `120000|AHORRAR|0|0|0|Edificio2:1,Mac_and_cheese:2|DIFICIL`.
- Compatibilidad: una cadena v1 (seis campos, sin perfil) se lee igual y con perfil Normal, así que las partidas guardadas antes de las dificultades cargan sin pérdida y **no hace falta migración de Room** (`rivalJson` es texto). Un perfil vacío o desconocido cuenta como cadena corrupta.
- `deserializar` nunca lanza: una cadena vacía, corrupta, con valores negativos o con nivel menor que 1 deja el rival en `reset()`.
- Partidas guardadas antes de la versión 5 cargan con `rivalJson = ''`, es decir, un rival nuevo.
- `AndroidGameSaveManager` guarda con `RivalState.serializar()` y carga con `RivalState.deserializar(...)`.

## Pruebas automatizadas

Edutycoon-IA 2: `./gradlew :core:test` ejecuta **139 pruebas, 0 fallos** (97 que ya
existían en `64559f6`, sin cambios, y 42 nuevas):

| Clase nueva | Pruebas | Qué cubre |
|---|---|---|
| `rival.RivalPerfilTest` | 5 | Normal = constantes anteriores; orden de dificultad; «Sin rival» por defecto |
| `rival.RivalSerializacionV2Test` | 5 | Ida y vuelta por perfil; cadenas v1 cargan como Normal; perfil inválido reinicia |
| `rival.RivalPerfilEnJuegoTest` | 6 | Gracia, reserva, fin de partida e ingreso según el perfil |
| `rival.BitacoraRivalTest` | 6 | Tope de 5, orden, textos, registro desde `RivalEngine`, limpieza |
| `rival.InformeRivalTest` | 8 | Motivo de cada estado; el motivo coincide con lo que hace el agente; informe |
| `NuevaPartidaTest` | 5 | Cada opción del selector; slot; limpieza de la partida anterior |
| `rival.SimuladorBalanceTest` | 7 | Partidas completas simuladas por dificultad (ver «Balance simulado») |

Clases de la primera versión de Edutycoon-IA (48 pruebas en su momento):

| Clase | Pruebas |
|---|---|
| `rival.MercadoAlumnosTest` | 7 |
| `rival.RivalAgentTest` | 8 |
| `rival.RivalEstadoTest` | 7 |
| `rival.ReglaFinPartidaTest` | 5 |
| `rival.RivalSerializacionTest` | 5 |
| `engine.RivalEngineTest` | 4 |
| `engine.GameCycleEngineTest` | 3 |
| `engine.PipelineCompletoTest` | 2 |
| `StatsEscuelaTest` | 4 |
| `GameStateTest` | 3 |

## QA manual en dispositivo

Dispositivo Xiaomi 25062PC34G, Android 16, APK debug `versionName 1.3.1`, 2026-11-06. Registro completo: [`qa-rival-logcat-completo.txt`](evidencia/rival-ia/qa-rival-logcat-completo.txt).

| ID | Caso | Resultado | Evidencia |
|---|---|---|---|
| CP-R1 | Partida nueva: el HUD muestra "Tú X% \| Rival Y%" y el rival compra tras el periodo de gracia (log: `Compra Edificio2 por 400000`). | PASS | [captura](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/rival-ia/cp1-cp2-hud-cuota-y-edificio-rival.png) |
| CP-R2 | El edificio del rival se ve en rojo y su ventana dice "Propiedad del Instituto Rival (Nivel 1)" sin botón de compra. | PASS | [mapa](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/rival-ia/cp1-cp2-hud-cuota-y-edificio-rival.png), [ventana](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/rival-ia/cp2-ventana-propiedad-rival.png) |
| CP-R3 | Al superar 60 % de cuota el rival pasa a COMPETIR y mejora (log: `AHORRAR -> COMPETIR`, `Mejora Mac_and_cheese a nivel 2`). | PASS | [log](evidencia/rival-ia/qa-rival-logcat-completo.txt) |
| CP-R4 | Guardar, salir y cargar conserva los edificios del rival (migración 4→5 sin pérdida). | PASS | [log](evidencia/rival-ia/qa-rival-logcat-completo.txt) |
| CP-R5 | Victoria tras el ciclo 10 con 98 % (log: `Fin de partida: VICTORIA`); "Continuar jugando" cierra el diálogo y no reaparece. | PASS | [dominio](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/rival-ia/cp5-dominio-99-vs-1.png), [diálogo](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/rival-ia/cp5-dialogo-victoria.png), [log](evidencia/rival-ia/qa-rival-logcat-completo.txt) |

Nota sobre CP-R5: para acelerarlo se usó una compilación local temporal que iniciaba con 100 M (`DINERO_INICIAL_TEST`). Ese cambio no se incluyó en ningún commit.

### Defecto encontrado y corregido

Al volver a entrar a `GameScreen` (por ejemplo, tras cargar una partida) la etiqueta de cuota quedaba vacía hasta que cambiaba el valor, porque `lastCuota` conservaba el valor anterior. Se corrigió en el commit `a518a2b`, que reinicia `lastCuota = -1` al configurar los controles. Captura previa a la corrección: [bug-hud-cuota-vacia-antes-del-fix.png](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/rival-ia/bug-hud-cuota-vacia-antes-del-fix.png).

### Balance simulado

Con un agente determinista (`Random(42)`) y 30 ciclos se compararon dos estrategias de jugador:

| Jugador | Cuota final | Rival al ciclo 30 | Duración |
|---|---|---|---|
| Compra un edificio cada ciclo (óptimo) | 87 % | `Edificio2` nivel 1 (poder 250) | victoria ≈ ciclo 10 |
| Compra cada 4 ciclos (casual) | 77 % | `cafeteria` nivel 2 + `Edificio2` nivel 1 (poder 450) | victoria ≈ ciclo 25 |

El rival compra, cambia a COMPETIR y mejora cuando la cuota del jugador supera
0.60. **No se cambiaron las constantes**: el rango de 10–25 ciclos se considera
razonable y el ajuste fino requiere playtesting humano con testers.

**Edutycoon-IA 2.** Desde la Entrega 2 el jugador cobra con burbujas y aquella
tabla ya no aplica. `SimuladorBalanceTest` juega 40 ciclos contra la IA real
(`Random(42)`), con un jugador que cobra sus burbujas (cada edificio produce
30 s / su ciclo veces por ciclo global) y compra lo que más alumnos le da por su
precio: el **óptimo** compra cada ciclo y cobra todo, el **casual** compra cada 4
ciclos y cobra el 60 %, y el **pasivo** nunca compra. La fila Normal reproduce la
línea base de `64559f6`.

| Jugador | Dificultad | Fin | Edificios del rival (c30) | Poder del rival (c30) | Tu cuota (c30) |
|---|---|---|---|---|---|
| óptimo | Fácil | victoria en ciclo 11 | 0 | 0 | 100% |
| óptimo | Normal | victoria en ciclo 12 | 1 | 250 | 92% |
| óptimo | Difícil | victoria en ciclo 18 | 3 | 470 | 89% |
| casual | Fácil | victoria en ciclo 11 | 1 | 200 | 92% |
| casual | Normal | victoria en ciclo 12 | 3 | 360 | 85% |
| casual | Difícil | sin fin en 40 ciclos | 5 | 820 | 69% |
| pasivo | Fácil | derrota en ciclo 11 | 2 | 250 | 0% |
| pasivo | Normal | derrota en ciclo 12 | 3 | 420 | 0% |
| pasivo | Difícil | derrota en ciclo 18 | 7 | 1620 | 0% |

La prueba exige relaciones, no cifras exactas: con cada tipo de jugador el
rival es más fuerte cuanto mayor es la dificultad; el óptimo gana en las tres,
pero más tarde en Difícil; el casual gana en Fácil y Normal y en Difícil la
partida sigue abierta pasado el ciclo 30; el pasivo pierde en las tres. Supuesto
del simulador: el jugador cobra sus burbujas al instante; un jugador real cobra
menos, así que en el celular el rival rinde algo mejor que en la tabla.

## Limitaciones conocidas

- El balance del rival se validó por simulación (ver arriba) y en partidas manuales; conviene más playtesting con jugadores reales.
- La ventana de edificio muestra el ingreso base (×100) sin el factor de mercado; el HUD y las Estadísticas muestran lo que realmente se acredita.
- `DatabaseProvider` conserva `fallbackToDestructiveMigration()` para saltos de versión distintos de 4→5.
- El tamaño de texto del sistema no afecta al juego (limitación de libGDX, previa a esta función).
- Edutycoon-IA 2: la bitácora del rival no se guarda; tras cargar una partida la ventana dice «Sin acciones desde que se abrió la partida» hasta que el rival vuelve a actuar.
- Edutycoon-IA 2: «Instituto Rival: ACTIVADO/DESACTIVADO» sigue siendo global. Una partida creada en Difícil y cargada con el rival apagado lo muestra apagado (la ventana lo avisa y muestra la dificultad guardada).
- Edutycoon-IA 2: en Fácil el rival casi no compite contra un jugador activo (ver la tabla); es intencional para quien empieza.
- Edutycoon-IA 2: instalar una versión anterior encima de una partida v2 reinicia al rival (el formato v2 no se lee en versiones viejas; Play no permite bajar de versión).

Resuelto en esta contribución: el signo «¡» del diálogo de victoria (fuente
FreeType generada desde `assets/font.ttf`), `StatsWindow` con `MercadoAlumnos`
y la cuota Tú/Rival, y `DatabaseTest` reparado con la prueba de
`MIGRATION_4_5`. Matriz completa en [`docs/pruebas.md`](pruebas.md).

## Cómo probar

```bash
./gradlew :core:test
./gradlew :android:assembleDebug
adb install -r android/build/outputs/apk/debug/android-debug.apk
adb logcat -s RIVAL
```

(Ajustar el nombre del APK si `assembleDebug` genera otro en `android/build/outputs/apk/debug/`.)

## Uso de asistentes de IA

Para el desarrollo de Edutycoon-IA se utilizó **Claude (Anthropic) a través de Claude Code** como apoyo en la implementación del módulo `rival/`, su integración con el ciclo de juego, las pruebas unitarias y la documentación técnica. El alcance, la validación en dispositivo físico y la revisión del código fueron realizadas por los integrantes del equipo.

### Edutycoon-IA 2 (dificultad y panel del rival)

Se usó **Claude (Anthropic) mediante Claude Code**:

- Jesús lo usó en la implementación de los perfiles de dificultad, el selector, el panel, el formato de guardado v2, las pruebas unitarias, el simulador de balance y la documentación.
- Jesús también lo usó para automatizar con `adb` la toma de capturas y logs de sus casos CP-R9 a CP-R11.
- Javier lo usó para compilar y correr las pruebas unitarias, ejecutar CP-R12 a CP-R14 en su celular físico (el agente instaló los APK, operó el juego, tomó capturas y logs con `adb`), redactar su ficha de evidencia, publicar las capturas en el PR y preparar un borrador de revisión que no se publicó.

Hecho por personas: el alcance y las decisiones (por ejemplo, «Sin rival» por defecto), la revisión del código y la aprobación final de este texto.
