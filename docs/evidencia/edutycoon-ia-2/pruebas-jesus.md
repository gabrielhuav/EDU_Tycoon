# Evidencia de QA — Jesús (CP-R9, CP-R10, CP-R11)

| Campo | Valor |
|---|---|
| Dispositivo | Xiaomi 25062PC34G, Android 16 (API 36), físico por USB (sin emulador) |
| APK probado | `feature/20-rival-difficulty` en `b9263c0`, debug, instalado con `adb install -r` |
| Fecha | 03/12/2026 |
| Log | `qa-cp-r9-r11-logcat.txt` (`adb logcat -s RIVAL GUARDADO AndroidRuntime:E` durante toda la sesión; sin cierres) |
| Capturas | Fuera del repositorio, nombradas `NN-cp-rXX-descripcion.png` (01–15) |

## CP-R9 — Difícil y panel · ✅ Pasa

1. Menú principal → Nueva partida: el selector muestra las 4 opciones con su descripción y «Sin rival» marcado (01).
2. Difícil → Comenzar → comprar ESCOM (02, ciclo 2, «Tú 100% | Rival 0%»).
3. Log: compra de Cafetería al terminar el ciclo 2 (gracia de 1 ciclo en Difícil, dinero 700K → 550K), mejora a nivel 2 en el ciclo 3 y compra del Edificio 1 por 400K en el ciclo 4.
4. Menú → «Inteligencia del rival» (06): «Difícil», estado Expandir, próxima decisión Ahorrar con el motivo
   «Su dinero ($32K) está por debajo de su reserva mínima ($80K): ahorrará», cuota 43%, edificios
   «Cafetería Nv 2, Edificio 1 Nv 1» y las 5 últimas acciones con su ciclo, iguales al log.

Observaciones:
- La ventana se abre por encima del menú de pausa (riesgo R3 descartado).
- En el primer intento se cargó por error una partida guardada antes (slot 1, de la versión anterior). El panel
  la mostró como «Normal», sin acciones registradas desde la carga (05). Es el comportamiento esperado para una partida antigua.
- La ventana es alta y tapa parte de la barra superior; se puede arrastrar. Detalle visual, no bloquea.

## CP-R10 — Sin rival y activación posterior · ✅ Pasa

1. Nueva partida con «Sin rival» (07). Panel: «Rival desactivado.» con la indicación de activarlo desde el menú y
   «Dificultad guardada en esta partida: Normal»; la barra superior no muestra cuota (08).
2. Menú → «Instituto Rival: ACTIVADO» → panel en el ciclo 2: «Normal», «Periodo de gracia: empezará a actuar al
   terminar el ciclo 4», $500K, ningún edificio (09).
3. Ciclo 5: «Ciclo 4: Compró Cafetería por $150K» y el motivo pasa a «Puede pagar 2 edificio(s) libre(s)…» (10).
   El log registra la misma compra (`dinero=350000`).

## CP-R11 — Normal se comporta como antes · ✅ Pasa

1. Nueva partida en «Normal», sin comprar nada, a 2x.
2. Panel en el ciclo 8 (11–12): compra de Cafetería (c4) y Mac and Cheese (c5), mejora de la Cafetería (c6) y paso
   a Ahorrar (c7), con el motivo «Su dinero ($143K) está por debajo de su reserva mínima ($150K)».
3. Con el menú abierto el contador se quedó en «Ciclo #8 (26s)» durante 21 s (13–14): el juego se pausa.
4. Se inició otra partida Normal sin compras; el log repite exactamente la misma secuencia (c4, c5, c6, c7) y
   termina en `Fin de partida: DERROTA (Tú 0% | Rival 100%)` al acabar el ciclo 12. La ventana «Derrota» aparece en el ciclo 13 (15),
   igual que en la versión base.

Observación: el panel no es modal, igual que «Estadísticas». Si se cierra el menú y se deja solo el panel, el juego sigue corriendo.
