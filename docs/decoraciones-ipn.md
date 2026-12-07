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

| ID | Decoración | Categoría | Costo | Popularidad | Bienestar | Zona en el mapa |
|---|---|---|---:|---:|---:|---|
| `establo_burritos` | Establo de Burritos Blancos | Identidad Politécnica | \$500,000 | +5 % | +14 | Entre Bioquímica y Matemáticas |
| `banderas_ipn` | Plaza de Banderas Politécnicas | Identidad Politécnica | \$1,200,000 | +6 % | +15 | Entre Medicina y el Consultorio |
| `jardin_guinda` | Jardín y Mesas El Queso | Áreas Verdes y Convivencia | \$2,500,000 | +7 % | +16 | Entre Bioquímica y Arte, Diseño y Deporte |
| `gimnasio_aire_libre` | Parque de Calistenia IPN | Deporte y Recreación | \$4,800,000 | +8 % | +18 | Junto a la Escuela de Gastronomía |
| `estacionamiento_ipn` | Estacionamiento y Ciclopuerto | Servicios e Infraestructura | \$8,500,000 | +9 % | +20 | Entre el Consultorio y Computación |
| `monumento_escudo_ipn` | Fuente del Engrane Politécnico | Áreas Verdes y Convivencia | \$14,000,000 | +11 % | +22 | Junto a Mac and Cheese |
| `cancha_futbol` | Campo de Fútbol Burros Blancos | Deporte y Recreación | \$21,000,000 | +13 % | +25 | Junto a la Cafetería |
| `estatua_cardenas` | Estatua de Lázaro Cárdenas | Identidad Politécnica | \$30,000,000 | +16 % | +30 | Junto a la fuente y Arquitectura |

## Ubicación en el mapa (Tiled)

Las decoraciones no tienen coordenadas en el código: se colocan en `assets/Mapa/Mapa_General.tmx`, igual que los edificios.

- Capa `Logica_Decoraciones`: un rectángulo por decoración, con `name` igual al id del catálogo. Es el área que se toca para abrir su ficha. En un mapa isométrico el rectángulo de Tiled se ve como el rombo de la losa.
- Capa `Puntos_Decoraciones`: un punto por decoración, con el mismo `name`, en el centro inferior del dibujo. Sus propiedades `renderW` y `renderH` dan el tamaño del PNG en el mapa.
- Propiedad `decoracionId` en objetos de `Logica_Clics`, `Camino`, `Edificios` o `Arboles_arbustos`: el objeto se oculta cuando esa decoración está instalada (árboles, faroles o mesas que quedarían debajo de la losa). Acepta varios ids separados por coma si el objeto queda entre dos decoraciones. Nunca se pone en un edificio comprable.
- Los dibujos están en `assets/Mapa/Decoraciones/<textureName>.png`.

Después de mover algo en Tiled hay que regenerar el mapa que carga el juego:

```
python herramientas/generar_mapa_android.py <carpeta del proyecto>
```

`MapaDecoracionesTest` comprueba que cada decoración tenga área, punto y PNG, que no se encimen, que `decoracionId` apunte a decoraciones existentes y que `Mapa_General.tmx` y `Mapa_Android_Optimizado.tmx` traigan las mismas áreas.

## Persistencia en Room (esquema v9)

- `EscuelaEntity` incorpora `decoracionesJson: String = ""` con los ids instalados.
- `AppDatabase` pasa de la versión 8 a la 9 con `MIGRATION_8_9`, sin perder partidas (la cadena completa 4→9 está cubierta por `MigracionRivalTest`).
- `AndroidGameSaveManager` guarda y restaura las decoraciones en cada autoguardado. Al cargar una partida que ya tenía decoraciones o que ya cumplía la condición del aviso del Ing. Cárdenas, el aviso no se repite.
