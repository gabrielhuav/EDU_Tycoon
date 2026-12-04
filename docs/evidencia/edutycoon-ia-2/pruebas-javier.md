# Evidencia de QA — Javier (CP-R14)

| Campo | Valor |
|---|---|
| Dispositivo | Samsung SM-G998U, Android 14 (API 34), físico por USB (sin emulador) |
| APK probado | Base `64559f6` y, encima, `feature/20-rival-difficulty` en `b9263c0`, debug, instalado con `adb install -r` |
| Fecha | 04/12/2026 |
| Operación | Toques, instalación, capturas y log automatizados con `adb` a petición de Javier |
| Log | `cp-r14-logcat.txt` (`adb logcat -s RIVAL GUARDADO AndroidRuntime:E` durante todo el caso; sin cierres) |
| Capturas | Fuera del repositorio, nombradas `NN-cp-rXX-descripcion.png` (01–07) |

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
