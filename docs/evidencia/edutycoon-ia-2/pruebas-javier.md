# Evidencia de QA — Javier (CP-R12, CP-R13, CP-R14)

| Campo | Valor |
|---|---|
| Dispositivo | Samsung SM-G998U, Android 14 (API 34), físico por USB (sin emulador) |
| APK probado | Base `64559f6` y, encima, `feature/20-rival-difficulty` en `b9263c0`, debug, instalado con `adb install -r` |
| Fecha | 04/12/2026 |
| Operación | Toques, instalación, capturas y log automatizados con `adb` a petición de Javier |
| Logs | `cp-r14-logcat.txt` (todo el caso, sin cierres) y `cp-r12-logcat.txt` (hasta antes del segundo plano) y `cp-r12-segundo-plano-logcat.txt` (repetición); `adb logcat -s RIVAL GUARDADO AndroidRuntime:E` |
| Capturas | Fuera del repositorio, nombradas `NN-cp-rXX-descripcion.png` (01–15) |

## CP-R12 — Guardar, salir y recargar con Fácil · ✅ Pasa

1. Menú principal → Nueva partida → «Fácil» (08) → Comenzar y compra de la ESCOM.
2. A 2x, el rival compra la Cafetería al terminar el ciclo 7. El log registra `Compra cafeteria por 150000 (dinero=150000)`.
3. Panel antes de guardar (09): «Fácil», próxima decisión Ahorrar, dinero $150K, «Cafetería Nv 1» y
   «Ciclo 7: Compró Cafetería por $150K».
4. Guardado en el slot 2 (10) → Menú principal → Cargar partida → slot 2 (saldo propio $320K, ciclos 7).
5. Panel tras recargar (11): «Fácil», $150K, «Cafetería Nv 1», cuota «Rival 14% \| Tú 86%», ciclo #8 y
   «Sin acciones desde que se abrió la partida».
6. `adb shell input keyevent KEYCODE_HOME` con el panel abierto y regreso a la app varios minutos después (más de 60 s).
   El panel seguía en pantalla con «Fácil», $150K, «Cafetería Nv 1», saldo propio $320K y «Ciclo #8 (27s)»; el proceso
   era el mismo (PID 17213), sin reinicio de la app.
7. El paso 6 se repitió para archivar evidencia: cargar el slot 2, abrir el panel (14), `KEYCODE_HOME` a las 15:10:30,
   65 s en segundo plano y regreso (15:11:44). El proceso fue el mismo (PID 32699) y el panel conservó «Fácil», $150K,
   «Cafetería Nv 1», saldo propio $395.0K y «Ciclo #8 (26s)». El saldo es mayor
   que en el paso 5 porque la partida siguió recibiendo ingresos de edificios y se guarda sola al salir. La captura 15 se tomó a las 15:16:12, sin cerrar la app,
   después de quitar el bloqueo táctil que el teléfono puso por inactividad.

Alcance de la evidencia: `cp-r12-logcat.txt` termina antes del paso 6; la repetición del paso 7 está en
`cp-r12-segundo-plano-logcat.txt` (sin líneas de `RIVAL`, `GUARDADO` ni `AndroidRuntime`) y en las capturas 14–15.

## CP-R13 — Áreas táctiles, contraste y texto ampliado · ❌ No pasa

1. Con la app cerrada, `font_scale` de 1.0 a 2.0 con `adb shell settings put system font_scale 2.0` (`cp-r13-font-scale.txt`).
2. App abierta → START → Nueva partida (12). El texto del juego se ve igual que con 1.0 (limitación conocida de libGDX,
   ver CP-R5).
3. Medidas con densidad 450 (`dp = px × 160 / 450`):
   - botones «Cancelar» y «Comenzar»: 117 px = **41.6 dp**, por debajo de 48 dp (medido en la captura 12);
   - filas «Fácil», «Normal» y «Difícil» (descripción de dos líneas): unos 146 px = 52 dp, calculado a partir de la
     separación entre opciones;
   - fila «Sin rival» (una línea): unos 117 px = 41.6 dp, calculado a partir de la separación y del alto mínimo del código.
4. En `DificultadRivalWindow.kt`, `ALTO_MIN_FILA = 52f` son unidades del viewport `ExtendViewport(800, 480)`; en esta
   pantalla (2400×1080) equivalen a 117 px.
5. Contraste, con los colores de las capturas: descripción del selector #BFBFBF sobre #252526 = 8.33:1; texto gris del
   panel #919191 sobre #252526 = 4.86:1. Ambos superan 4.5:1 y se leen bien.
6. Partida guardada «Fácil» → Menú → «Inteligencia del rival» (13): el panel se ve completo y legible.
7. App cerrada y `font_scale` restaurado a 1.0. Sin errores de `AndroidRuntime` en el logcat.

## CP-R14 — Actualizar desde la versión base · ✅ Pasa

1. APK base instalado en un teléfono sin el juego. Nueva partida (la versión base no muestra selector), bienvenida y tutorial.
2. Menú → «Instituto Rival: ACTIVADO» en el ciclo 2 (01) y compra de la ESCOM: saldo $500K → $200K (02).
3. Al terminar el ciclo 4 el rival compra la Cafetería (03). El log registra `Compra cafeteria por 150000 (dinero=350000)`.
4. Menú → «Estadísticas» (04): dinero propio $280K, 707 alumnos, mercado «Tú 86% | Rival 14%», rival «1 edif. | $350K», 4 ciclos.
5. Guardado en el slot 1 (05).
6. `adb install -r` del APK `b9263c0`, sin desinstalar (la fecha de primera instalación del paquete no cambió). La partida
   sigue en el slot 1 (06).
7. Al cargarla: $280K, ciclo #5. Menú → «Inteligencia del rival» (07): «Normal», estado Expandir, próxima decisión Competir con el
   motivo «Tu cuota (86%) supera su umbral (60%): mejorará sus edificios para quitarte alumnos», dinero $350K,
   cuota «Rival 14% | Tú 86%», edificios «Cafetería Nv 1» y «Sin acciones desde que se abrió la partida».

Observación: el dinero y el edificio del rival coinciden con lo anotado en Estadísticas antes de actualizar. El historial
vacío tras cargar es la limitación ya documentada.
