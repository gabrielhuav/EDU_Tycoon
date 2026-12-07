# Matriz de pruebas — Edutycoon-IA (Instituto Rival controlado por IA)

> La matriz de la Entrega 2 (burbujas de ingresos, decisiones, autoguardado,
> audio y control de ciclos) está en [`pruebas-entrega-2.md`](pruebas-entrega-2.md).

> Plan escrito antes de ejecutar y resultados llenados después de correr los
> casos en celulares físicos (08/11/2026). Equipo: Jesús Ángel González
> Arellano (`jesusGoliat`) y Javier Gamez (`Javier-Gamez`).

# INTEGRACIÓN DEL CAMPUS ESTABLE (#7) CON CUADRILLAS Y DÍA/NOCHE (#13) Y DIFICULTAD DEL RIVAL (#10)

**Rama:** `campus-integrado`  
**Dispositivo:** emulador Medium Phone, Android 15 (API 35), 2400x1080, build debug  
**Pruebas automatizadas:** 222 pruebas unitarias (0 fallas, 1 omitida) y 9 instrumentadas (`MigracionRivalTest` 5, `DatabaseTest` 4)

El arte de los edificios cambió en el #7, así que los planos por bloques del #13 ya no
coinciden: mientras se rehacen, un edificio en obra se dibuja como plano azul translúcido
con la etiqueta "En obra mm:ss" (la prueba de cobertura de planos queda omitida).
Los edificios fantasma sin comprar no se dibujan: las fachadas de nivel 1 ocupan unos
140 MB de memoria de video y vuelven cuando se reduzcan los assets.

| ID | Caso de Prueba | Resultado Observado | Estado |
| :--- | :--- | :--- | :--- |
| **CP-INT-01** | Nueva partida con dificultad del rival (#10) | La ventana de dificultad abre y la partida inicia en Difícil. | ✅ APROBADO |
| **CP-INT-02** | Comprar un edificio con cuadrilla | La ficha muestra tiempo de obra y cuadrillas libres; al comprar se descuenta el costo y OBRAS pasa a 1/1. | ✅ APROBADO |
| **CP-INT-03** | Edificio en obra | Se ve el plano translúcido con "En obra 1:30" y la ventana OBRAS lista la obra. | ✅ APROBADO |
| **CP-INT-04** | Fin de la obra | El edificio aparece completo, llegan 292 alumnos y sube la reputación. | ✅ APROBADO |
| **CP-INT-05** | Mejorar sin conocimiento | Aparece "Necesitas conocimiento N3 (tienes N1)" y el botón queda deshabilitado; no se cobra. | ✅ APROBADO |
| **CP-INT-06** | Noche y luces | El mapa se oscurece, el reloj indica "ingresos -50%" y aparece "Encender luces". | ✅ APROBADO |
| **CP-INT-07** | Resumen del día | Aparece al amanecer; si no se cierra, el siguiente lo reemplaza. | ✅ APROBADO |
| **CP-INT-08** | Interior del edificio | Abre el interior, la barra de acciones queda abajo y VOLVER restaura la cámara. | ✅ APROBADO |
| **CP-INT-09** | Rival en el mapa | Sus edificios se ven teñidos y la ventana de derrota permite seguir jugando. | ✅ APROBADO |
| **CP-INT-10** | Migración de partidas 4→8 | `MigracionRivalTest` conserva dinero, edificios, obras y agrega el progreso vacío. | ✅ APROBADO |

---

# PARTE 0: MATRIZ DE QA - EDIFICIOS FANTASMA, CONSTRUCCIÓN ANIMADA, CUADRILLAS Y VISTA COMPLETA DEL MAPA

**Rama:** `feature/brandon-construccion-campus`  
**Versión de la app:** `1.3.1` (versionCode `5`), build debug  
**Dispositivo:** Samsung SM-A566E, Android 17 (API 37)  
**Pruebas automatizadas:** 41 pruebas unitarias nuevas (`ConstruccionTest`, `VistaMapaTest`, `FantasmasEncimadosTest`, `MejorasTest`, `CuadrillasTest`)

| ID | Caso de Prueba | Categoría | Pasos de Ejecución | Resultado Esperado | Resultado Observado | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CP-OBRA-01** | Edificios sin comprar visibles como fantasmas | Flujo principal | 1. Iniciar partida.<br>2. Recorrer el mapa. | Cada terreno sin comprar muestra su edificio translúcido. | Los edificios sin comprar se ven como fantasmas. | ✅ APROBADO |
| **CP-OBRA-02** | Construcción animada al comprar | Flujo principal | 1. Tocar un edificio sin comprar.<br>2. Comprarlo.<br>3. Esperar el tiempo de obra. | Grúa y trabajadores arman el edificio por bloques; la barra muestra el tiempo restante y el edificio se entrega al llegar a 0:00. | La obra avanza con contador, ESCOM se entrega, los alumnos pasan de 0 a 600 y aparece el aviso. | ✅ APROBADO |
| **CP-OBRA-03** | Mejora con remodelación por zonas | Flujo principal | 1. Comprar ESCOM.<br>2. Mejorar a nivel 2. | La grúa retira lo anterior y coloca lo nuevo sin que aparezcan elementos de golpe al final. | La mejora corre de 0:59 a 0:00 sin pausas; ESCOM sube a nivel 2 y los alumnos pasan de 600 a 1.2K. | ✅ APROBADO |
| **CP-OBRA-04** | Alejar la cámara hasta ver todo el terreno | Navegación | 1. Alejar el zoom al máximo. | El terreno completo cabe en pantalla. | Se ve el mapa completo. | ✅ APROBADO |
| **CP-OBRA-05** | Transparencia gradual de fantasmas que tapan | Usabilidad | 1. Comprar ESCOM.<br>2. Acercarse a ESCOM.<br>3. Deslizar la cámara hacia Biológicas. | El fantasma se aclara al enfocar ESCOM y recupera opacidad al alejarse. | El cambio es gradual en ambos sentidos. | ✅ APROBADO |
| **CP-OBRA-06** | Compra con saldo insuficiente | Estado alterno | 1. Abrir un edificio más caro que el saldo. | El botón queda deshabilitado, no inicia obra y el edificio sigue como fantasma. | Sin saldo suficiente no se permite comprar. | ✅ APROBADO |
| **CP-OBRA-07** | Pausa y velocidad 2x durante la obra | Estado alterno | 1. Comprar un edificio.<br>2. Pausar, reanudar y cambiar a 2x. | La obra y su contador se detienen en pausa y avanzan al doble en 2x. | El contador se detiene en pausa y avanza al doble en 2x. | ✅ APROBADO |
| **CP-OBRA-08** | Minimizar la app durante la obra | Ciclo de vida | 1. Comprar un edificio y anotar el tiempo.<br>2. Ir a Inicio, esperar 20 s y regresar. | La app regresa sin cierres y el contador descontó el tiempo fuera. | Al regresar, el contador descontó el tiempo fuera. | ✅ APROBADO |
| **CP-OBRA-09** | Texto del sistema ampliado | Accesibilidad | 1. Subir el tamaño de fuente al máximo.<br>2. Comprar un edificio. | La barra y su texto siguen legibles y la ventana de compra es usable. | Con la letra al máximo, la barra y las ventanas se pueden usar. | ✅ APROBADO |
| **CP-OBRA-10** | Cola de obras | Flujo principal | 1. Con 1 cuadrilla, encargar dos edificios. | El segundo muestra "En cola 1" y arranca solo al terminar el primero. | La obra en cola inicia sola al terminar la anterior. | ✅ APROBADO |
| **CP-OBRA-11** | Contratar cuadrilla | Flujo principal | 1. Abrir OBRAS.<br>2. Contratar una cuadrilla con una obra en cola. | Se descuenta el costo y la obra en cola inicia. | Se contrata la segunda cuadrilla y el panel muestra 2. | ✅ APROBADO |
| **CP-OBRA-12** | Terminar ya y cancelar | Estado alterno | 1. Tocar una obra y usar TERMINAR YA.<br>2. En otra, tocar CANCELAR dos veces. | TERMINAR YA cobra y entrega el edificio; cancelar devuelve el monto indicado y quita la obra. | TERMINAR YA y cancelar funcionan como se espera. | ✅ APROBADO |
| **CP-OBRA-13** | Obras con la app cerrada | Ciclo de vida | 1. Encargar una obra.<br>2. Cerrar la app, esperar y abrir la misma partida. | El contador avanzó o la obra aparece terminada con su aviso. | Al reabrir la partida, la obra avanzó o terminó. | ✅ APROBADO |
| **CP-OBRA-14** | Actualizar sin perder partidas | Compatibilidad | 1. Con una partida guardada en la versión anterior, instalar esta versión.<br>2. Cargarla. | La partida conserva dinero y edificios, con 1 cuadrilla y sin obras. | La partida guardada en main se carga correctamente tras instalar esta versión encima. | ✅ APROBADO |

---

# PARTE I: MATRIZ DE QA OFICIAL - ENTREGA 2 (ACTUALIZACIÓN GOOGLE PLAY)
## Entorno

| Campo | Valor |
|---|---|
| Dispositivo 1 | Xiaomi 25062PC34G, Android 16 (API 36), físico por USB — probó Jesús |
| Dispositivo 2 | Samsung SM-G998U, Android 14 (API 34), físico por USB — probó Javier |
| App | 1.3.1 (`versionCode 5`), APK debug |
| Compilación | JDK 21, Gradle 9.5.0, AGP 9.3.1 |
| Fecha | 08/11/2026 |

### Sobre el código probado

La QA manual se ejecutó en el fork del equipo
([`jesusGoliat/EDU_Tycoon`](https://github.com/jesusGoliat/EDU_Tycoon), PR
[#10](https://github.com/jesusGoliat/EDU_Tycoon/pull/10)), cuya rama además
contiene la regla de compra de la Entrega 1 del curso. Comparado con esta rama,
el código de la app **solo difiere en `BuildingInfoWindow.kt` y
`ReglaCompra.kt`** (`git diff --stat` sobre `core/src/main` y
`android/src/main`). La lógica del rival, la economía, la persistencia,
`StatsWindow` y el diálogo de fin de partida son idénticos, así que la evidencia
aplica a este PR.

La única diferencia observable es el saldo insuficiente (segunda parte de
CP-R2): en el fork el botón aparece deshabilitado con el aviso «Te faltan $X»;
en este repositorio se conserva el comportamiento original, donde el botón
queda activo y al pulsarlo muestra «¡Saldo insuficiente!» sin cobrar.

## Criterios de aceptación

1. **Dado** una partida en curso, **cuando** pasan al menos 4 ciclos, **entonces** el rival actúa (compra o mejora) y el HUD muestra `Tú X% | Rival Y%` sumando 100 %.
2. **Dado** un edificio comprado por el rival, **cuando** el jugador abre su ventana, **entonces** dice «Propiedad del Instituto Rival (Nivel N)» y no ofrece botón de compra.
3. **Dado** un guardado con rival en curso, **cuando** se guarda, se sale y se vuelve a cargar, **entonces** el rival conserva sus edificios y su dinero.
4. **Dado** un edificio comprado por el jugador, **cuando** se abre su ventana, **entonces** «Ingreso/ciclo» usa el mismo factor ×100 que la economía y ya no muestra 10× menos.
5. **Dado** que el jugador alcanza la victoria, **cuando** se muestra el diálogo, **entonces** el título dice «¡Victoria!» con el signo de apertura.
6. **Dado** el menú de pausa, **cuando** se abren las Estadísticas, **entonces** la cuota Tú/Rival, los alumnos y el ingreso coinciden con el HUD y con `MercadoAlumnos`.

## Riesgos

| # | Riesgo | Impacto | Caso que lo cubre |
|---|---|---|---|
| R1 | La migración Room 4→5 borra partidas existentes | Pérdida de datos del jugador | CP-R4 y `MigracionRivalTest` |
| R2 | El balance del rival hace la partida trivial o imposible | Mala experiencia de juego | CP-R1, CP-R7 y simulación en `docs/rival-ia.md` |
| R3 | El rival bloquea una compra legítima o permite comprar un edificio ajeno | Regla de juego incorrecta | CP-R2 |
| R4 | Las estadísticas contradicen al HUD | Información engañosa al jugador | CP-R8 y `StatsEscuelaTest` |

## Pruebas automáticas

- `./gradlew :core:test` → **48/48** en verde: 42 de las clases de `rival/` y
  `engine/`, 2 de `PipelineCompletoTest` (Economy + Students + Rival en un mismo
  motor) y 4 de `StatsEscuelaTest`. Las correcciones posteriores sumaron 2
  pruebas de `MercadoAlumnos.ingresoEdificio` (50/50).
- `./gradlew :android:assembleDebugAndroidTest` → compila en esta rama.
- `./gradlew :android:connectedAndroidTest` en el celular físico de Javier →
  **5/5**: `DatabaseTest` (4) y `MigracionRivalTest` (1, cubre `MIGRATION_4_5`
  sin migración destructiva). Se ejecutó en el fork; las pruebas y la capa de
  base de datos son idénticas en esta rama. Salida:
  [`connected-android-test.txt`](evidencia/edutycoon-ia/connected-android-test.txt).

## Pruebas manuales

Las capturas (`.png`) ya no están en el repositorio: se conservan en el commit
[`f41e313`](https://github.com/gabrielhuav/EDU_Tycoon/tree/f41e313/docs/evidencia/edutycoon-ia).
Los registros de texto (`.txt`) siguen en
[`docs/evidencia/edutycoon-ia/`](evidencia/edutycoon-ia/).

| ID | Caso | Pasos | Resultado esperado | Resultado real | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-R1 | Ruta feliz: rival activo | 1. Partida nueva. 2. Jugar hasta el ciclo 4. 3. Revisar HUD y log `RIVAL`. | El rival no actúa en los ciclos 1–3; en el 4 compra o mejora; la cuota suma 100 % | Al ciclo 4 compró la Cafetería por $150.0K; el HUD pasó a `Tú 0% \| Rival 100%` y apareció «Instituto Rival compró: Cafetería». | ✅ Pasa | `qa-cp-r1.png`, `qa-cp-r1-log.txt` |
| CP-R2 | Estado alterno: propiedad del rival | 1. Abrir un edificio que ya compró el rival. | Sin botón de compra y con la etiqueta de propiedad | La Cafetería mostró «Propiedad del Instituto Rival (Nivel 1)» sin botón. | ✅ Pasa | `qa-cp-r2a-propiedad-rival.png` |
| CP-R2b | Estado alterno: saldo insuficiente | 1. Abrir un edificio más caro que el saldo. 2. Pulsar comprar. | No cobra y avisa la falta de saldo | Ver «Sobre el código probado»: la captura muestra la regla de compra del fork («Te faltan $400.0K»). En este repositorio aplica el aviso original «¡Saldo insuficiente!». | ⚠️ Evidencia del fork | `qa-cp-r2b-saldo-insuficiente.png` |
| CP-R3 | Regresión: compra, mejora e ingreso | 1. Comprar ESCOM. 2. Mejorarla. 3. Revisar «Ingreso/ciclo». | La compra y la mejora funcionan; el ingreso usa ×100 | ESCOM quedó en 2/2 con «Ingreso/ciclo: $120.0K» (600 × 2 × 100). | ✅ Pasa | `qa-cp-r3-escuela-nivel2.png` |
| CP-R4 | Navegación y estado: guardar, salir y recargar | 1. Guardar en un slot. 2. Salir al menú. 3. Cargar. 4. Revisar rival y HUD. | El rival conserva edificios y dinero; el HUD reconstruye la cuota | «Guardado correctamente»; al recargar volvió `Tú 80% \| Rival 20%` y la Cafetería siguió como propiedad del rival (Nivel 2). | ✅ Pasa | `qa-cp-r4a-guardado.png`, `qa-cp-r4b-cargado.png`, `qa-cp-r4c-propiedad-rival-nivel2.png` |
| CP-R5 | Accesibilidad: texto ampliado | 1. Tamaño de texto del sistema al máximo. 2. Abrir el juego y una ventana. | Los textos crecen o siguen legibles | Con `font_scale = 1.45` los textos del juego no cambian: limitación preexistente de libGDX, no de esta característica. | ❌ Falla (preexistente) | `qa-cp-r5a-texto-xxl.png`, `qa-cp-r5-font-scale.txt` |
| CP-R6 | Compatibilidad: sin red | 1. Activar modo avión. 2. Jugar y abrir ventanas. | El juego funciona igual (100 % local) | Con `airplane_mode_on = 1` el HUD, los ciclos y las ventanas siguieron funcionando. | ✅ Pasa | `qa-cp-r6-sin-red.png`, `qa-cp-r6-airplane.txt` |
| CP-R7 | Fin de partida: derrota y victoria | 1. Mantener ≤ 25 % o ≥ 70 % de cuota 3 ciclos después del ciclo 10. | El diálogo aparece una vez; «Derrota» o «¡Victoria!» | Derrota al 0 %; victoria al 80 % con «¡Victoria!» y el signo de apertura visible. | ✅ Pasa | `qa-cp-r7-derrota.png`, `qa-cp-r7-victoria.png`, logs |
| CP-R8 | Regresión: Estadísticas | 1. Abrir pausa. 2. Estadísticas. 3. Comparar con el HUD. | Cuota, alumnos e ingreso coinciden con el HUD | HUD: `Alumnos: 690`, `Tú 80% \| Rival 20%`; Estadísticas: 690 alumnos, $69K/ciclo (600 × 100 × 1.15) y la misma cuota. | ✅ Pasa | `qa-cp-r8.png` |

Ficha de QA de Javier (J-CP1 a J-CP4):
[`pruebas-javier.md`](evidencia/edutycoon-ia/pruebas-javier.md).

Evidencia individual de ejecución:
[`gonzalez-jesus-edutycoon-ia.png`](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/edutycoon-ia/gonzalez-jesus-edutycoon-ia.png) y
[`gamez-javier-edutycoon-ia.png`](https://github.com/gabrielhuav/EDU_Tycoon/blob/f41e313/docs/evidencia/edutycoon-ia/gamez-javier-edutycoon-ia.png).

## Observaciones

- Para CP-R3 y CP-R7 se usó una compilación local temporal que iniciaba con
  100 M (`GameState.DINERO_INICIAL_TEST`). Ese cambio no se commiteó.
- La QA preliminar del rival (06/11/2026) está en
  [`docs/rival-ia.md`](rival-ia.md#qa-manual-en-dispositivo) y
  [`docs/evidencia/rival-ia/`](evidencia/rival-ia/).
- Hallazgos preexistentes, no causados por esta característica: el tamaño de
  texto del sistema se ignora (CP-R5) y cambiar `font_scale` con el juego
  abierto recrea la actividad y provoca `VisUI cannot be loaded twice` en
  `Main.kt` (J-CP4 de Javier). Después de esta QA, `DatabaseProvider` dejó de
  usar `fallbackToDestructiveMigration()`: solo recrea la base desde las
  versiones 1 a 3, y de la 4 en adelante exige una migración.

## Seguimiento en el fork del equipo

El repositorio original tiene las issues deshabilitadas, así que el seguimiento
vive en el fork:

| Issue | Tema | Estado |
|---|---|---|
| [#9](https://github.com/jesusGoliat/EDU_Tycoon/issues/9) | Instituto Rival controlado por IA | Cerrada |
| [#3](https://github.com/jesusGoliat/EDU_Tycoon/issues/3) | Ingreso 10× menor en la ventana de edificio | Cerrada |
| [#11](https://github.com/jesusGoliat/EDU_Tycoon/issues/11) | Signo «¡» del diálogo de victoria | Cerrada |
| [#18](https://github.com/jesusGoliat/EDU_Tycoon/issues/18) | Estadísticas con cuota y rival | Cerrada |
| [#19](https://github.com/jesusGoliat/EDU_Tycoon/issues/19) | `DatabaseTest` y migración 4→5 | Cerrada |

---

# Matriz de pruebas — Edutycoon-IA 2 (dificultad del rival y panel de inteligencia)

> Issue [#20](https://github.com/jesusGoliat/EDU_Tycoon/issues/20) del fork.
> Plan escrito **antes** de ejecutar: las columnas «Resultado real» y «Estado»
> se llenan después de correr cada caso en celulares físicos (sin emulador).
> SHA base: `64559f6` (`main` del repositorio original, 22/11/2026).

## Entorno

| Campo | Valor |
|---|---|
| Dispositivo 1 | Xiaomi 25062PC34G, Android 16 (API 36), físico por USB — probó Jesús, APK `b9263c0`, 03/12/2026 |
| Dispositivo 2 | Samsung SM-G998U, Android 14 (API 34), físico por USB — operado con `adb` automatizado a petición de Javier, APK `b9263c0`, 04/12/2026 |
| App base | `64559f6`, 1.3.1 (`versionCode 5`), APK debug |
| App de la rama | `feature/20-rival-difficulty`, APK debug (SHA probado al ejecutar) |
| Compilación | JDK 21, `./gradlew android:assembleDebug` |

## Criterios de aceptación

1. **AC1 — Selector.** **Dado** el menú principal, **cuando** el jugador inicia una
   partida nueva (botón «Nueva partida» o un slot vacío), **entonces** elige entre
   «Sin rival», «Fácil», «Normal» y «Difícil», con «Sin rival» preseleccionado, y
   el perfil elegido cambia el comportamiento del rival.
2. **AC2 — Panel.** **Dado** una partida en curso, **cuando** el jugador abre
   Menú → «Inteligencia del rival», **entonces** ve el estado del rival, el motivo
   de ese estado, la dificultad, el dinero, sus edificios, la cuota y sus últimas
   5 acciones, coherentes con los avisos del juego.
3. **AC3 — Compatibilidad.** **Dado** una partida guardada con la versión base,
   **cuando** se carga con la nueva versión, **entonces** el rival conserva dinero
   y edificios y juega con el perfil «Normal».

## Riesgos

| # | Riesgo | Impacto | Caso que lo cubre |
|---|---|---|---|
| R1 | Las partidas guardadas con el formato anterior de `rivalJson` reinician al rival | Pérdida de progreso del jugador al actualizar | CP-R14, `RivalSerializacionV2Test`, `MigracionRivalTest` |
| R2 | La dificultad no se restaura al salir y volver a cargar la partida | El rival cambia de comportamiento sin aviso | CP-R12 |
| R3 | La ventana del rival queda tapada o bloqueada por el menú de pausa (modal) | El panel no se puede usar | CP-R9, CP-R11 |
| R4 | Los cambios rompen el balance del perfil Normal o el fin de partida | Regresión de Edutycoon-IA | CP-R11, `RivalPerfilTest`, `SimuladorBalanceTest` |

## Pruebas manuales

| ID | Categoría | Caso | Pasos | Resultado esperado | Resultado real | Estado | Ejecuta | Evidencia |
|---|---|---|---|---|---|---|---|---|
| CP-R9 | Ruta feliz | Difícil y panel | 1. Menú principal → «Nueva partida». 2. Comprobar que «Sin rival» está marcado. 3. Elegir «Difícil» → «Comenzar». 4. Terminar el diálogo y comprar ESCOM. 5. Jugar 5 ciclos. 6. Menú → «Inteligencia del rival». | El panel dice «Difícil», muestra estado y motivo, y las acciones listadas coinciden con los avisos del rival | «Sin rival» viene marcado. En Difícil el rival compró la Cafetería al terminar el ciclo 2 (gracia de 1 ciclo), la mejoró en el 3 y compró el Edificio 1 en el 4. El panel dice «Difícil», «Expandir → Ahorrar» con el motivo «su dinero ($32K) está por debajo de su reserva mínima ($80K)» y lista las 5 acciones con su ciclo, iguales al log. La ventana se abre por encima del menú | ✅ Pasa | Jesús | `qa-cp-r9-r11-logcat.txt`, capturas 01, 02, 06 |
| CP-R10 | Alterna / límite | Sin rival y activación posterior | 1. Nueva partida con «Sin rival». 2. Abrir el panel. 3. Activar el rival desde el menú. 4. Reabrir el panel antes del ciclo 4. 5. Jugar hasta el ciclo 5 y reabrirlo. | Paso 2: «Rival desactivado». Paso 4: perfil Normal y motivo «periodo de gracia». Paso 5: acciones listadas | Paso 2: «Rival desactivado» con la indicación para activarlo y «Dificultad guardada: Normal»; la barra superior no muestra cuota. Paso 4 (ciclo 2): «Normal» y «Periodo de gracia: empezará a actuar al terminar el ciclo 4». Paso 5: «Ciclo 4: Compró Cafetería por $150K», igual al log | ✅ Pasa | Jesús | `qa-cp-r9-r11-logcat.txt`, capturas 07–10 |
| CP-R11 | Regresión | Normal se comporta como antes | 1. Nueva partida en «Normal». 2. Jugar hasta el ciclo 13 sin comprar. 3. Con el panel abierto desde el menú, observar el contador de ciclo. | Los avisos del rival y el fin de partida funcionan igual que en la base (derrota al ciclo 12); el ciclo no avanza mientras el menú y el panel están abiertos | Sin comprar nada: el rival compra Cafetería (c4) y Mac and Cheese (c5), mejora (c6) y ahorra (c7); dos partidas seguidas repitieron la misma secuencia. «Derrota: Tú 0% \| Rival 100%» al terminar el ciclo 12, como en la base. Con el menú abierto el contador se quedó en «Ciclo #8 (26s)» durante 21 s. El panel es no modal como «Estadísticas»: sin el menú detrás el juego sigue corriendo | ✅ Pasa | Jesús | `qa-cp-r9-r11-logcat.txt`, capturas 11–15 |
| CP-R12 | Navegación y estado | Guardar, salir y recargar | 1. Nueva partida en «Fácil». 2. Guardar en un slot. 3. Menú principal. 4. Cargar el slot. 5. Abrir el panel. 6. Enviar la app a segundo plano 1 min y volver. | El panel sigue diciendo «Fácil»; tras el segundo plano el estado se conserva | Partida «Fácil» guardada en el slot 2 tras la compra de la Cafetería por el rival (ciclo 7). Al recargar, el panel dice «Fácil», con $150K y «Cafetería Nv 1», en el ciclo #8. Tras HOME y volver más de 60 s después, el panel conserva «Fácil», dinero, edificio y ciclo, con el mismo proceso. El paso de segundo plano se repitió con captura antes y después (65 s en HOME, mismo proceso) | ✅ Pasa | Javier (`adb` automatizado) | `cp-r12-logcat.txt`, `cp-r12-segundo-plano-logcat.txt`, `pruebas-javier.md`, capturas 08–11 y 14–15 |
| CP-R13 | Accesibilidad | Áreas táctiles, contraste y texto ampliado | 1. Con la app cerrada, poner el texto del sistema al máximo. 2. Abrir la app y el selector de dificultad. 3. Medir en captura la altura de cada opción. 4. Abrir el panel y revisar el contraste del texto. | Opciones de al menos 48 dp, texto legible sobre el fondo. El texto del sistema no cambia el juego (limitación preexistente de libGDX, ver CP-R5) | Con `font_scale` 2.0 el texto del juego no cambia. Botones «Cancelar» y «Comenzar»: 41.6 dp (< 48 dp); fila «Sin rival»: unos 41.6 dp; filas de dos líneas: unos 52 dp. Contraste del gris: 8.33:1 en el selector y 4.86:1 en el panel. Fuente restaurada a 1.0, sin cierres | ❌ No pasa | Javier (`adb` automatizado) | `cp-r13-font-scale.txt`, `pruebas-javier.md`, capturas 12–13 |
| CP-R14 | Compatibilidad | Actualizar desde la versión base | 1. Instalar el APK base `64559f6`. 2. Nueva partida, activar el rival, jugar hasta que compre un edificio y guardar. 3. Instalar el APK de la rama encima, sin desinstalar. 4. Cargar la partida y abrir el panel. | El rival conserva dinero y edificios; el panel dice «Normal»; sin cierres | Actualizado con `adb install -r` sobre la base. Antes: rival con la Cafetería y $350K (Estadísticas y log). Después, al cargar el slot 1: el panel dice «Normal», conserva $350K y «Cafetería Nv 1», muestra «Sin acciones desde que se abrió la partida» y no hubo cierres | ✅ Pasa | Javier (`adb` automatizado) | `cp-r14-logcat.txt`, `pruebas-javier.md`, capturas 01–07 |

TalkBack no aplica: libGDX dibuja la interfaz en un único lienzo OpenGL y no
expone sus controles al árbol de accesibilidad de Android (limitación previa a
esta característica). Por eso CP-R13 se basa en área táctil, contraste y texto.

---

# Matriz de pruebas — Entrega 1: regla de saldo no negativo

Esta matriz cubre el flujo principal, estados límite, ciclo de vida y accesibilidad de la Entrega 1, además de la regla de saldo no negativo para eventos de gasto.

## Entorno

- **Dispositivo / SO**: dispositivo Android físico (Xiaomi / Samsung / Pixel) y Android Virtual Device (AVD).
- **SDK / nivel de API**: Android 16 (API 36) / target API 36 (`minSdk 21`).
- **Versión de la aplicación**: `1.3.1` (`versionCode 5`).
- **Frameworks**: Kotlin 2.2.10, libGDX 1.14.0, libKTX 1.13.1-rc1.

## Matriz inicial (Sección 2.6)

| ID | Caso de prueba | Categoría | Condiciones iniciales / pasos | Resultado esperado | Resultado real | Estado |
|:---|:---|:---|:---|:---|:---|:---:|
| **TC-01** | Flujo feliz: ingreso pasivo y mejora de edificio | Juego principal | 1. Iniciar la app.<br>2. Completar el diálogo inicial.<br>3. Esperar un ciclo de 30 s.<br>4. Tocar el edificio ESCOM y seleccionar Mejorar. | Se acredita el ingreso pasivo; aumenta el saldo; sube el nivel del edificio y el porcentaje de reputación. | Se acreditó el ingreso y el HUD reflejó correctamente el nuevo nivel y la capacidad de alumnos. | **PASS** |
| **TC-02** | Saldo insuficiente para comprar un edificio | Límite / error | 1. Tener un saldo menor al costo del edificio.<br>2. Abrir `BuildingInfoWindow` de una propiedad sin comprar o mejorable.<br>3. Intentar pulsar el botón de compra. | El botón se deshabilita o muestra «¡Saldo insuficiente!», evitando que el dinero sea negativo. | Se impidió la acción; el botón mostró el aviso rojo y el saldo permaneció intacto. | **PASS** |
| **TC-03** | Recreación de pantalla / pausa y reanudación | Ciclo de vida | 1. Abrir la pantalla de juego.<br>2. Minimizar la app o abrir la vista de aplicaciones recientes.<br>3. Reanudar la app. | El contexto y las texturas se reanudan sin fallos, corrupción de memoria ni problemas en el ciclo de renderizado. | El juego se reanudó en orientación horizontal sin ANR ni cierre inesperado. | **PASS** |
| **TC-04** | Modo sin conexión / red no disponible | Conectividad | 1. Activar modo avión.<br>2. Iniciar el juego.<br>3. Jugar ciclos y mejorar edificios. | El juego funciona localmente con persistencia Room y sin depender de servidores externos. | Funcionamiento autónomo completo; no se requiere conexión a internet. | **PASS** |
| **TC-05** | Accesibilidad y escala de UI (texto y contraste) | Accesibilidad | 1. Ajustar la escala del sistema al máximo (130%+).<br>2. Revisar etiquetas del HUD y textos de eventos. | El texto se mantiene legible sobre fondos oscuros y no se superpone con los botones. | Textos legibles y de alto contraste; las áreas táctiles siguieron respondiendo. | **PASS** |

## QA: regla de saldo no negativo (Sección 3.6 / Feature #1)

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **TC-06** | Evento de gasto con fondos suficientes | 1. Saldo = $500,000.<br>2. Ocurre un evento (p. ej., fuga de agua de -$25,000). | Se descuenta el gasto completo ($475,000 restantes); el HUD sigue en dorado. | Se descontaron $25,000; el saldo se actualizó y el aviso mostró la deducción normal. | **PASS** |
| **TC-07** | Gasto superior al saldo (límite en cero) | 1. Saldo = $30,000.<br>2. Evento de costo $50,000.<br>3. Se ejecuta `descontarHastaCero(50000)`. | El saldo queda estrictamente en **$0** (`maxOf(0L, ...)`); nunca es negativo. | El saldo quedó en $0. | **PASS** |
| **TC-08** | Aviso visual de fondos agotados | 1. Activar un gasto que reduzca el saldo a $0. | El texto y el símbolo `$` del HUD se ponen en **rojo**; el aviso del evento añade «(fondos en cero)» (la fuente del juego no trae «¡»). | El HUD cambió a rojo y el aviso advirtió que los fondos se agotaron. | **PASS** |
| **TC-09** | Pruebas unitarias automatizadas (`GameStateTest`) | Ejecutar `./gradlew test`. | Pasan las pruebas unitarias que validan los límites de `descontarHastaCero()`. | 5 pruebas ejecutadas, 0 fallos; `BUILD SUCCESSFUL`. | **PASS** |

# Matriz de pruebas — Decoraciones politécnicas (#11)

## Entorno

- **Dispositivo**: AVD Medium Phone API 35, 2400×1080, compilación de depuración.
- **Pruebas automáticas**: `./gradlew :core:test` (239 pruebas, incluye `DecoracionPopularidadTest`, `HuelgaDecoracionesTest` y `MapaDecoracionesTest`) y `./gradlew :android:connectedDebugAndroidTest` (migraciones 4→9 de Room).

## Pruebas manuales

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **DEC-01** | Botón DECORAR y bienestar | Partida nueva. | Abajo a la derecha aparecen el bienestar (80 %, +0 % pop.) y DECORAR, sin encimarse con OBRAS. | Como se esperaba. | **PASS** |
| **DEC-02** | Ver zona en mapa | Catálogo → «Ver zona en mapa» de cada decoración. | La cámara va a la zona, la resalta y abre la ficha si no está comprada. | Las 8 zonas se enfocan bien. | **PASS** |
| **DEC-03** | Compra e instalación | Comprar desde la ficha y desde el catálogo. | Se descuenta el costo, la losa aparece sobre pasto sin tapar banquetas ni edificios, y se ocultan los árboles o mesas que quedaban debajo. | 7 de 8 instaladas en el emulador (la estatua, sin saldo); la estatua se revisó en la vista previa del mapa. | **PASS** |
| **DEC-04** | Saldo insuficiente | Abrir una decoración más cara que el saldo. | «Faltan $X» en el catálogo y «SALDO INSUFICIENTE» deshabilitado en la ficha. | Como se esperaba. | **PASS** |
| **DEC-05** | Bienestar no baja al decorar | Instalar la primera decoración con 0–1 edificios. | El bienestar sube (80 % → 87 %). | Como se esperaba. | **PASS** |
| **DEC-06** | Déficit de decoraciones | Comprar 2 edificios sin decoraciones. | Bienestar 48 % en naranja (Inconforme). | Como se esperaba. | **PASS** |
| **DEC-07** | Aviso del Ing. Cárdenas | Partida nueva, comprar un edificio y esperar un ciclo. | Aparece el diálogo, enfoca el establo, pausa el juego y no se repite al recargar la partida. | Como se esperaba; espera a que se cierre el resumen del día. | **PASS** |
| **DEC-08** | Persistencia | Instalar 3, salir al menú, cerrar el emulador y cargar el slot. | Siguen instaladas, con el mismo saldo y bono. | Como se esperaba. | **PASS** |
| **DEC-09** | Reinicio por salud en cero | Dejar que la salud llegue a 0 y reiniciar. | La partida nueva empieza sin decoraciones y reaparece lo que estaban ocultando. | Como se esperaba. | **PASS** |
| **DEC-10** | Bloqueos | Tocar DECORAR con una decisión abierta o dentro de un interior. | No se abre el catálogo. | Como se esperaba. | **PASS** |
| **DEC-11** | Menú de pausa y estadísticas | MENÚ → «Decoraciones politécnicas» y «Estadísticas». | Abre el catálogo; Estadísticas muestra «Decoraciones 2/8 (+24 % pop.)» y el bienestar. | Como se esperaba. | **PASS** |
| **DEC-12** | Paros y asamblea | Varios ciclos con déficit de decoraciones. | Eventos de paro y la decisión de asamblea más frecuentes. | Cubierto por `HuelgaDecoracionesTest`; en el emulador no salió un paro en los ciclos observados. | **PARCIAL** |

# Matriz de pruebas — Monedas voladoras, contador progresivo y ventanas del HUD (#14)

## Entorno

- **Dispositivo**: AVD Medium Phone API 35, 2400×1080, compilación de depuración, partida cargada (2 edificios, ciclo 22).
- **Pruebas automáticas**: `./gradlew :core:test` (251 pruebas, 0 fallos; incluye `CoinHistoryManagerTest`, `HudMetricsHelperTest` y `CoinHistoryGastosTest`). El #14 no cambia el esquema de Room.
- **Integración con main**: las ventanas y las monedas se conectan al HUD de tarjetas de main (`HUDTematico`). La barra `TopHudBar` del PR no se usa y se quitó junto con sus dos íconos.

## Pruebas manuales

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **MON-01** | Cobro con monedas voladoras | Tocar la burbuja de un edificio listo. | Onda dorada, leyenda «+$X» y monedas que vuelan al icono de la tarjeta DINERO, que rebota; el saldo sube poco a poco hasta el total exacto. | Consultorio: +$25.0K, el saldo pasó de 46.90M a 46.93M al llegar las monedas. | **PASS** |
| **MON-02** | Ventana de Dinero | Tocar la tarjeta DINERO y bajar hasta el final. | Saldo exacto, ingresos y gastos de la sesión, cómo conseguir monedas e historial reciente. | Como se esperaba; sin glifos faltantes. | **PASS** |
| **MON-03** | Historial de monedas | Responder decisiones, encender luces, comprar una decoración, sufrir un evento. | Cada movimiento aparece con su ciclo, concepto y monto; el número de ciclo coincide con el del HUD. | Se anotaron «Evento: Fuga de agua», «Decisión: Donación con condiciones», «Luces nocturnas» y la decoración. | **PASS** |
| **MON-04** | Ventana de Alumnos | Tocar la tarjeta ALUMNOS. | El total coincide con la tarjeta (rival y bono de decoraciones incluidos) y hay desglose por plantel con su tiempo de producción. | 600 alumnos en la tarjeta y en la ventana; Consultorio 250 y Biblioteca 350. | **PASS** |
| **MON-05** | Ventana de Reputación | Tocar la etiqueta «Reputación». | Reputación actual con su rango y color, desglose por edificios y decisiones, escala de colores. | 8 % (Baja) = 3 % por edificios + 5 % por decisiones; la etiqueta del HUD usa los mismos colores. | **PASS** |
| **MON-06** | Bloqueos | Tocar DINERO con una decisión abierta; abrir el MENÚ con una ventana del HUD abierta. | Con la decisión no se abre nada; el menú cierra la ventana del HUD. | Como se esperaba. Tocar el mapa también la cierra. | **PASS** |
| **MON-07** | Cargar partida | Cargar el slot 2 y abrir la ventana de Dinero. | El historial empieza con «Saldo al cargar la partida» y el ciclo actual. | «[Ciclo 31] Saldo al cargar la partida: +$46.93M». | **PASS** |
| **MON-08** | Gastos de cuadrillas, comida y retos | Encargar y cancelar una obra, comer, superar un reto. | Se anotan la compra, el reembolso (resta de los gastos, no cuenta como ingreso), la comida y la recompensa. | Cubierto por `CoinHistoryGastosTest`; en el emulador no se encargó obra en esta sesión. | **PARCIAL** |

# Matriz de pruebas — Atardecer Guinda (#16)

## Entorno

- AVD Small Phone API 35, 1280×720, emulador 5556. Para probar la introducción se desactivó temporalmente su omisión en una APK de depuración. Se restauró el launcher y se usó la APK debug normal para recargar y probar el campus.
- `./gradlew :core:test :android:compileDebugKotlin :android:assembleDebug` compiló correctamente. Pasaron 255 pruebas, incluidas las cinco de `ThemeManagerTest`, y se omitió una prueba preexistente.
- El tema se vuelve a calcular a partir del nombre guardado en Room 9. El HUD, la burbuja y las fichas en vuelo reutilizan los iconos del campus con tintes de la paleta.

## Pruebas manuales

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **TEM-01** | Activación por nombre | Crear una partida en un slot vacío e introducir un alias con mayúsculas y espacios repetidos. | Cambian el diálogo y el fondo de la introducción. | El primer alias activó el tema con dos espacios entre palabras. El segundo también lo activó. | **PASS** |
| **TEM-02** | Corregir el nombre | Tras confirmar un alias, pulsar Atrás y escribir un nombre ordinario. | El diálogo vuelve a la paleta IPN y usa el nombre corregido. | El saludo mostró el nuevo nombre y el diálogo volvió al fondo blanco. | **PASS** |
| **TEM-03** | HUD y ventanas | Terminar el tutorial con el tema activo. Abrir FICHAS, luego MENÚ. | Se aplican los colores del tema y la tarjeta sigue abriendo el historial de saldo. | Se vio el HUD guinda, la ventana Fichas Guinda y el menú de pausa. | **PASS** |
| **TEM-04** | Guardar y recargar | Guardar el slot, reiniciar el proceso con la APK debug normal y cargar el slot. | El tema se aplica antes de mostrar el campus cargado. | El slot conservó el jugador y el saldo de $50,000,000 y abrió con el HUD temático. | **PASS** |
| **TEM-05** | Compra y recolección | Comprar Biblioteca Central con una cuadrilla, terminar la obra y cobrar su burbuja. | Las fichas vuelan al HUD y se acredita el monto exacto. | Se vieron las fichas voladoras. Biblioteca abonó $35,000, y la ventana mostró un saldo final de $47,800,000. | **PASS** |
| **TEM-06** | Partida posterior | Volver al menú desde la partida temática e iniciar otra partida. | El HUD recupera la paleta IPN y la tarjeta DINERO. | El campus nuevo mostró las tarjetas azules y el título DINERO. | **PASS** |

# Matriz de pruebas — Cámara y renderizado del campus (#15)

## Entorno

- Base `edbd3f2`, con el #16 integrado. AVD Small Phone API 35 (`emulator-5556`), 1280 × 720, 60 Hz y renderizado por software (SwiftShader).
- APK de depuración, partida sin rival y reloj en pausa a las 08:20 para medir la cámara. Se tomaron tres muestras de 74 fotogramas presentados por `SurfaceView` para cada condición. Los intervalos de presentación describen la cadencia en este entorno. La latencia del toque quedó fuera de la medición.
- Pasaron 255 pruebas, con una preexistente omitida y sin fallos. Compilaron Kotlin de Android y la APK de depuración.

| Condición | FPS por muestra | Percentil 95 del intervalo por muestra |
|---|---|---|
| Vista inicial, quieto | 58,2 / 59,9 / 56,9 | 20,1 / 17,9 / 24,5 ms |
| Máximo alejamiento, quieto | 59,1 / 58,4 / 59,1 | 18,3 / 18,7 / 18,7 ms |
| Máximo alejamiento, arrastrando | 59,2 / 55,4 / 58,5 | 19,0 / 31,7 / 18,4 ms |

La comparación con el mapa anterior está en la [nota técnica de la Entrega 3](entrega-3.md).

## Pruebas manuales

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **CP-E3-05** | Zoom y arrastre | Alejar al máximo con un pellizco y hacer tres arrastres horizontales alternos de 530 px. | La cámara cambia de escala y desplaza el mapa en ambos sentidos. | El mapa siguió los arrastres al máximo alejamiento. Se registraron 55,4 a 59,2 FPS en las tres muestras de arrastre. | **PASS** |
| **CP-E3-06** | Cuatro extremos del campus | Mantener el alejamiento máximo. Arrastrar hasta cada esquina y repetir un gesto hacia fuera. | La cámara se limita a los bordes y el césped mantiene cobertura. | Se vio césped continuo en los cuatro encuadres. El gesto adicional mantuvo el encuadre visible en cada extremo. | **PASS** |
| **CP-E3-07** | Selección con el mapa actual | Tras alejar y arrastrar, volver a la plaza y tocar Biblioteca Central. | Se abre la ficha del edificio a través de su zona táctil. | Se abrió la ficha de Biblioteca Central al máximo alejamiento. En el TMX se verificó que se conservan los 280 sprites de `Logica_Clics` y los 105 objetos con volteo vertical. | **PASS** |
| **CP-E3-08** | Regresión del tema del #16 | Reiniciar la app y cargar el slot temático del QA anterior. | El juego carga el campus y aplica el tema de la partida. | Se restauró la partida con el HUD Atardecer Guinda, 350 alumnos y $47,80 M de saldo. | **PASS** |

# Matriz de pruebas — Diálogo y etiquetas del mapa con estilo tycoon (#12)

## Entorno

- Base `81afd0f` (main con el #15) más el #12 integrado. Del PR entran el cuadro de diálogo (`DialogoActor`, `EstiloUI`, la fuente Fredoka One con su licencia OFL e `ic_play.png`) y las etiquetas en píldora del mapa. No entran la escenografía, la construcción animada ni el ciclo de día y noche: el mapa del #7, las cuadrillas y el día y noche del #13 ya cubren esas partes.
- Pasaron 262 pruebas, 6 nuevas en `EstiloUITest`, con una preexistente omitida y sin fallos. Compilaron Kotlin de Android y la APK de depuración.
- Diálogo: AVD Small Phone API 35 (`emulator-5556`), 1280 × 720, con una APK de depuración local que no omite la introducción. Mapa y rendimiento: AVD Medium Phone API 35 (`emulator-5554`), 2400 × 1080, con la APK de depuración normal. Se usaron las partidas de prueba 2 ($46,8 M de saldo, dos edificios comprados) y 1 ($14,5 M, sin edificios).

## Pruebas manuales

| ID | Escenario | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|:---:|
| **EST-01** | Diálogo de la introducción | Nueva partida con rival Normal. Avanzar los diálogos de Cárdenas. | Caja azul noche, placa verde con el nombre de quien habla, texto en Fredoka e indicador «Toca para continuar» al terminar cada línea. | La placa pasó de «?????» a «Ing. Cárdenas» y se ensanchó con el nombre. El indicador apareció al terminar cada línea y se ocultó mientras se escribía el texto. | **PASS** |
| **EST-02** | Signos del español | Leer las líneas con «¡» y «¿». | Se ven «¡», «¿» y los acentos; la fuente de VisUI no trae «¡». | Se vieron completos «¡Hola!», «¿Y por qué no?», «¡¡IMPERIO EDUCATIVO!!» y «¡¡HUÉLUM!!». | **PASS** |
| **EST-03** | Campo del nombre | En «¿Cuál es tu nombre?», escribir un nombre y confirmar con Enter. | Campo claro con borde verde y texto oscuro. Enter avanza. | El campo mostró el texto oscuro con cursor verde. Enter llevó a «¡Un gusto conocerte...!» con el nombre escrito. | **PASS** |
| **EST-04** | Tema Atardecer Guinda | Escribir el alias del tema. | El diálogo toma la paleta del tema. | Caja vino con filo rosa, placa guinda con brillo durazno, nombre en amarillo y texto crema. El fondo de la introducción también tomó el tono del tema. | **PASS** |
| **EST-05** | Corregir el nombre | Pulsar Atrás y escribir «Prueba». | El diálogo vuelve al estilo tycoon. | Atrás regresó a la pregunta con el campo vacío y en colores del tema. Con «Prueba» volvieron la caja azul y la placa verde. | **PASS** |
| **EST-06** | Escuela y tutorial | Escribir el nombre de la escuela y terminar el tutorial. | La segunda respuesta se guarda como escuela. El tutorial usa el mismo diálogo. | «¿Escuela de Prueba? Suena genial» confirmó la escuela. El tutorial terminó en el campus con el mismo diálogo y sin errores en el registro. | **PASS** |
| **EST-07** | Etiquetas de decoraciones | En la partida 2, de noche, abrir DECORAR y pulsar «Ver zona en mapa» en un sitio libre. Cargar la partida 1, al atardecer. | Píldora azul noche con borde y texto cian. | «Establo de Burritos Blancos», «Jardín y Mesas El Queso» y «Fuente del Engrane Politécnico» salieron en píldora con borde y texto cian. El texto midió (6, 111, 136) de noche y (57, 202, 189) al atardecer: cian con el tono de cada hora. En main ese texto sale blanco. | **PASS** |
| **EST-08** | Etiquetas de edificios | En la partida 1, arrastrar el mapa hasta edificios sin comprar. | Píldora con borde y texto dorados. | «Edificio de Bioquímica» de noche y «Edificio de Arte, Diseño y Deporte» de día salieron en dorado. De día, el texto midió (255, 209, 5). | **PASS** |
| **EST-09** | Etiqueta de obra | Comprar Arte, Diseño y Deporte por $1,40 M con la cuadrilla libre. | Píldora naranja con el tiempo restante sobre la obra. | Apareció «En obra 1:58» en naranja sobre la obra. OBRAS pasó a 1/1 y el saldo, de $14,50 M a $13,10 M. Al terminar la obra apareció el edificio, se quitó la etiqueta y OBRAS volvió a 0/1. | **PASS** |
| **EST-10** | Burbujas y textos flotantes | Al terminar la obra, esperar la burbuja de monedas y tocarla. Después, instalar «Jardín y Mesas El Queso» desde «Ver zona en mapa». | Los montos y avisos del mapa se leen con la fuente nueva y conservan su color. | La burbuja mostró «+$54.2K» en verde. Al tocarla salió el aro con el monto en amarillo y las monedas volaron al contador de DINERO. Al instalar el jardín flotó «+7% popularidad» en amarillo sobre la decoración. | **PASS** |
| **EST-11** | Cárdenas dentro del juego | En DECORAR, pulsar «? Ing. Cárdenas» y avanzar hasta el final. | El consejo usa el mismo diálogo de la introducción y el juego sigue al cerrarlo. | Salieron la placa verde, la caja azul noche, «¡» en el texto y el aviso «Toca para continuar». La cámara mostró el Establo de Burritos durante el consejo. El reloj se detuvo mientras hablaba y siguió al terminar. | **PASS** |
| **EST-12** | Rendimiento | Leer los FPS que el juego registra cada pocos segundos: 33 s quieto en la vista inicial de la partida 2 y luego 12 arrastres, alternando main y el #12 dos veces. Repetir con el #12 y la etiqueta de Matemáticas en pantalla. | Sin caída frente a main. | En la vista inicial, el #12 dio 59–61 FPS quieto y 60–61 arrastrando en las dos rondas. Main se midió con una APK de `edbd3f2`, compilada antes de unir el #15: dio 60–61 en las dos fases de su ronda válida. En su primera ronda, Android avisó que la app no respondía en la selección de partida y no hubo muestras. Con la etiqueta en pantalla, el #12 dio 60–61 quieto y arrastrando, y el registro de EGL marcó 5,3 ms por cuadro de media. No hubo avisos JNI. Ambas versiones llegan al tope de 60 FPS del emulador. | **PASS** |
