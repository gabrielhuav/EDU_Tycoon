# Sistema de Decoraciones Politécnicas y Bienestar Estudiantil

## Resumen funcional

El módulo de decoraciones permite embellecer zonas fijas del campus de Zacatenco con elementos representativos del Instituto Politécnico Nacional. Las decoraciones son **100 % opcionales** (no pertenecen al mercado disputado por el Instituto Rival ni bloquean el progreso estructural de edificios), pero influyen directamente en la popularidad y estabilidad social de la escuela:

1. **Bonificación de popularidad (aspirantes e ingresos):**
   Cada decoración instalada suma un porcentaje directo (`+5 %` a `+16 %`, hasta `+75 %` acumulado) sobre la matrícula de aspirantes inscritos (`MercadoAlumnos.alumnosJugador`) y sobre las ganancias generadas en cada ciclo de edificio (`BuildingIncomeManager` y `MercadoAlumnos.ingresoEdificio`).
2. **Bienestar estudiantil y paros/huelgas:**
   Conforme el jugador adquiere más edificios escolares (`2+` planteles), la comunidad estudiantil espera contar con áreas verdes, deportivas, estacionamiento y símbolos politécnicos. Si existe déficit de decoraciones:
   - Baja el índice de bienestar estudiantil (`Satisfecho` -> `Inconforme` -> `¡Riesgo de paro!`).
   - Aumenta la frecuencia y el peso de eventos de gasto como **Paro por falta de áreas recreativas**, **Pliego petitorio estudiantil** y **Huelga estudiantil**, además de habilitar la decisión **Asamblea por áreas comunes**.
   - Al instalar decoraciones suficientes, el ánimo sube a **Entusiasta**, se reduce drásticamente el riesgo de huelga y se desbloquea el evento positivo **Festival de Identidad Politécnica**.
3. **Intervención del Ing. Lázaro Cárdenas (`CardenasDecoracionAdvisor`):**
   Cuando el campus comienza a expandirse sin decoraciones (o al pulsar `? Ing. Cárdenas` en el catálogo), el Ing. Lázaro Cárdenas aparece en escena para presentar la función de decorar el campus, mostrar una zona disponible en el mapa y explicar los efectos positivos de embellecer la escuela frente al riesgo de huelgas estudiantiles.

## Catálogo progresivo de decoraciones (\$500K a \$30M)

| ID | Decoración | Categoría | Costo | Popularidad | Bienestar | Zona en `Mapa_General.tmx` |
|---|---|---|---:|---:|---:|---|
| `establo_burritos` | Establo de Burritos Blancos | Identidad Politécnica | \$500,000 | +5 % | +14 | Pradera Norte (ESCOM / Cafetería) |
| `banderas_ipn` | Plaza de Banderas Politécnicas | Identidad Politécnica | \$1,200,000 | +6 % | +15 | Acceso Norte (Arquitectura) |
| `jardin_guinda` | Jardín y Mesas El Queso | Áreas Verdes y Convivencia | \$2,500,000 | +7 % | +16 | Costado Cultural (Auditorio Alejo Peralta) |
| `gimnasio_aire_libre` | Parque de Calistenia IPN | Deporte y Recreación | \$4,800,000 | +8 % | +18 | Zona Este (Matemáticas) |
| `estacionamiento_ipn` | Estacionamiento y Ciclopuerto | Servicios e Infraestructura | \$8,500,000 | +9 % | +20 | Zona Noreste (Arquitectura / Mac & Cheese) |
| `monumento_escudo_ipn` | Fuente del Engrane Politécnico | Áreas Verdes y Convivencia | \$14,000,000 | +11 % | +22 | Glorieta Noreste (Av. Politécnico) |
| `cancha_futbol` | Campo de Fútbol Burros Blancos | Deporte y Recreación | \$21,000,000 | +13 % | +25 | Complejo Deportivo Este (Edificio 2) |
| `estatua_cardenas` | Estatua de Lázaro Cárdenas | Identidad Politécnica | \$30,000,000 | +16 % | +30 | Explanada Sur (Dirección / Turismo) |

## Persistencia en Room (Esquema v7)

- `EscuelaEntity` incorpora `decoracionesJson: String = ""`.
- `AppDatabase` sube de versión `6` a `7` mediante `MIGRATION_6_7`, preservando todas las partidas existentes sin pérdida de progreso.
- `AndroidGameSaveManager` serializa y restaura automáticamente las decoraciones instaladas en cada autoguardado.
