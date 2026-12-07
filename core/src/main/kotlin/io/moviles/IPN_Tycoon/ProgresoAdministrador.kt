package io.moviles.IPN_Tycoon

/**
 * Progreso del administrador: conocimiento (experiencia), energía, salud y retos
 * superados por edificio. No altera los niveles visuales de los edificios.
 *
 * Se guarda con la partida en Room (columna `progresoJson`, ver [serializar]).
 * No depende de libGDX, así que se puede probar con pruebas unitarias.
 */
object ProgresoAdministrador {
    const val ENERGIA_MAX = 20
    const val SALUD_MAX = 100
    const val RETOS_POR_EDIFICIO = 5

    /** Energía que cuesta fallar un reto. */
    const val COSTO_ERROR = 2

    /** Segundos de juego sin comer que cuestan [SALUD_POR_HAMBRE] de salud. */
    const val SEGUNDOS_POR_HAMBRE = 60f
    const val SALUD_POR_HAMBRE = 5

    var experiencia: Int = 0
        private set
    var energia: Int = ENERGIA_MAX
        private set
    var salud: Int = SALUD_MAX
        private set
    var tiempoSinComer: Float = 0f
        private set
    private val retosTerminados = mutableMapOf<String, Int>()

    /** Ciclo escolar en que se cobró el último repaso de cada edificio. */
    private val cicloUltimoRepaso = mutableMapOf<String, Int>()

    /** Experiencia necesaria PARA avanzar desde un nivel determinado. */
    fun xpNecesariaParaNivel(nivel: Int): Int = when (nivel) {
        1 -> 250
        2 -> 400
        3 -> 600
        4 -> 850
        5 -> 1150
        else -> 1150 + (nivel - 5).coerceAtLeast(0) * 350
    }

    /** Nivel de conocimiento y experiencia acumulada dentro de ese nivel. */
    private fun nivelYResto(): Pair<Int, Int> {
        var restante = experiencia
        var nivel = 1
        while (nivel < 1000) {
            val requerida = xpNecesariaParaNivel(nivel)
            if (restante < requerida) break
            restante -= requerida
            nivel++
        }
        return nivel to restante
    }

    val nivelConocimiento: Int get() = nivelYResto().first
    val xpNivel: Int get() = nivelYResto().second
    val xpSiguienteNivel: Int get() = xpNecesariaParaNivel(nivelConocimiento)

    data class ResultadoReto(
        val correcto: Boolean,
        val experienciaGanada: Int = 0,
        val dineroGanado: Long = 0L,
        val energiaRestante: Int = energia,
        val mensaje: String = ""
    )

    data class Alimento(val nombre: String, val precio: Long, val recuperacion: Int)
    val menuRestaurante = listOf(
        Alimento("Ensalada completa", 2500L, 20),
        Alimento("Menú universitario", 4500L, 35),
        Alimento("Plato nutritivo", 7000L, 55)
    )
    val menuPuesto = listOf(
        Alimento("Fruta de temporada", 1000L, 12),
        Alimento("Sándwich", 2500L, 24),
        Alimento("Comida casera", 4000L, 36)
    )

    fun reset() {
        experiencia = 0
        energia = ENERGIA_MAX
        salud = SALUD_MAX
        tiempoSinComer = 0f
        retosTerminados.clear()
        cicloUltimoRepaso.clear()
    }

    fun completados(id: String): Int = (retosTerminados[id] ?: 0).coerceIn(0, RETOS_POR_EDIFICIO)
    fun siguienteReto(id: String): Int = (completados(id) + 1).coerceAtMost(RETOS_POR_EDIFICIO)

    /** true si ya se superaron los cinco retos del edificio y solo queda el repaso. */
    fun enRepaso(id: String): Boolean = completados(id) >= RETOS_POR_EDIFICIO

    /** true si el repaso del edificio ya se cobró en el ciclo escolar actual. */
    fun repasoCobradoEsteCiclo(id: String): Boolean =
        cicloUltimoRepaso[id] == GameState.ciclosJugados

    /** Cada lista indica el nivel exigido para pasar el edificio a niveles 2, 3 y 4. */
    private val requisitosDeMejora = mapOf(
        "escom_hitbox" to intArrayOf(5, 6, 7),
        "Direccion" to intArrayOf(5, 6, 7),
        "Mac_and_cheese" to intArrayOf(2, 4, 6),
        "cafeteria" to intArrayOf(2, 3, 5),
        "auditorio" to intArrayOf(4, 6, 7),
        "Arquitectura" to intArrayOf(4, 6, 7),
        "Biologicas" to intArrayOf(3, 5, 7),
        "Bioquimica" to intArrayOf(5, 6, 7),
        "Matematicas" to intArrayOf(4, 6, 7),
        "Edificio1" to intArrayOf(3, 5, 7),
        "Edificio2" to intArrayOf(4, 6, 7),
        "Museo" to intArrayOf(5, 6, 7),
        "Turismo" to intArrayOf(3, 6, 7),
        "palapas" to intArrayOf(2, 4, 6),
        "Biblioteca" to intArrayOf(3, 5, 7),
        "Arte_diseno_deporte" to intArrayOf(4, 6, 7),
        "Dormitorios" to intArrayOf(2, 3, 5),
        "Gastronomia" to intArrayOf(3, 5, 7)
    )

    /** Edificios que piden conocimiento 3 para comprarse; los demás piden 1. */
    private val compraAvanzada = setOf("Direccion", "Museo", "Bioquimica")

    fun conocimientoRequerido(propiedad: Propiedad): Int {
        if (!propiedad.comprada) {
            return if (propiedad.id in compraAvanzada) 3 else 1
        }
        val indice = (propiedad.nivel - 1).coerceAtLeast(0)
        val escalones = requisitosDeMejora[propiedad.id] ?: intArrayOf(3, 5, 7)
        return escalones.getOrElse(indice) { escalones.last() + (indice - escalones.lastIndex) * 3 }
    }
    fun puedeConstruirOMejorar(propiedad: Propiedad): Boolean =
        nivelConocimiento >= conocimientoRequerido(propiedad)

    fun jugar(propiedad: Propiedad, respuestaCorrecta: Boolean): ResultadoReto {
        if (!propiedad.comprada) return ResultadoReto(false, mensaje = "Debes comprar el edificio para comenzar.")
        if (energia <= 0) return ResultadoReto(false, mensaje = "No tienes energía. Descansa en Dormitorios.")
        val nivel = siguienteReto(propiedad.id)
        val repaso = enRepaso(propiedad.id)
        if (!respuestaCorrecta) {
            energia = (energia - COSTO_ERROR).coerceAtLeast(0)
            return ResultadoReto(false, energiaRestante = energia,
                mensaje = "Respuesta incorrecta. Energía -$COSTO_ERROR. Puedes volver a intentarlo.")
        }
        // El repaso repite siempre la misma pregunta: sin este límite se podría
        // cobrar sin fin. Paga una vez por edificio en cada ciclo escolar.
        if (repaso && repasoCobradoEsteCiclo(propiedad.id)) {
            return ResultadoReto(true, energiaRestante = energia,
                mensaje = "¡Correcto! El repaso de este edificio ya se cobró en este ciclo. " +
                    "Vuelve en el siguiente.")
        }
        val xp = if (repaso) 0 else 25 + nivel * 15
        val base = 35_000L + nivel * 20_000L + (nivelConocimiento - 1) * 12_000L
        val recompensa = if (repaso) base / 2L else base
        retosTerminados[propiedad.id] = nivel
        if (repaso) cicloUltimoRepaso[propiedad.id] = GameState.ciclosJugados
        experiencia += xp
        GameState.acreditar(recompensa)
        io.moviles.IPN_Tycoon.engine.CoinHistoryManager.registrar(
            "Reto superado: ${propiedad.nombre}", recompensa,
            io.moviles.IPN_Tycoon.engine.TipoMovimientoMoneda.RECOMPENSA
        )
        return ResultadoReto(true, xp, recompensa, energia,
            if (repaso) "¡Repaso superado! +\$$recompensa. Los cinco niveles ya están completados."
            else "¡Reto $nivel superado! +$xp conocimiento y +\$$recompensa.")
    }

    fun descansarEnDormitorios(): Int {
        val recuperado = ENERGIA_MAX - energia
        energia = ENERGIA_MAX
        return recuperado
    }

    fun comer(alimento: Alimento): Boolean {
        if (salud <= 0 || !GameState.gastar(alimento.precio)) return false
        io.moviles.IPN_Tycoon.engine.CoinHistoryManager.registrar(
            "Comida: ${alimento.nombre}", -alimento.precio,
            io.moviles.IPN_Tycoon.engine.TipoMovimientoMoneda.SERVICIO
        )
        salud = (salud + alimento.recuperacion).coerceAtMost(SALUD_MAX)
        tiempoSinComer = 0f
        return true
    }

    /**
     * Cada [SEGUNDOS_POR_HAMBRE] de juego sin comer: -[SALUD_POR_HAMBRE] de salud.
     * GameScreen no lo llama con el juego en pausa ni con una ventana bloqueante.
     * @return true si la salud llegó a 0.
     */
    fun avanzarTiempo(delta: Float): Boolean {
        if (salud <= 0) return true
        tiempoSinComer += delta.coerceIn(0f, 0.25f)
        while (tiempoSinComer >= SEGUNDOS_POR_HAMBRE && salud > 0) {
            tiempoSinComer -= SEGUNDOS_POR_HAMBRE
            salud = (salud - SALUD_POR_HAMBRE).coerceAtLeast(0)
        }
        return salud == 0
    }

    // ── Guardado ─────────────────────────────────────────────────────
    // Formato: "xp=120;energia=18;salud=90;sinComer=12.5;retos=escom_hitbox:2,Biblioteca:5"

    fun serializar(): String = buildString {
        append("xp=").append(experiencia)
        append(";energia=").append(energia)
        append(";salud=").append(salud)
        append(";sinComer=").append(tiempoSinComer)
        append(";retos=")
        append(retosTerminados.entries.joinToString(",") { "${it.key}:${it.value}" })
    }

    /** Vacío o ilegible = progreso inicial (partidas guardadas antes de esta columna). */
    fun deserializar(texto: String) {
        reset()
        if (texto.isBlank()) return
        val campos = texto.split(';').mapNotNull { parte ->
            val i = parte.indexOf('=')
            if (i <= 0) null else parte.substring(0, i) to parte.substring(i + 1)
        }.toMap()
        experiencia = campos["xp"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        energia = campos["energia"]?.toIntOrNull()?.coerceIn(0, ENERGIA_MAX) ?: ENERGIA_MAX
        salud = campos["salud"]?.toIntOrNull()?.coerceIn(0, SALUD_MAX) ?: SALUD_MAX
        tiempoSinComer = campos["sinComer"]?.toFloatOrNull()
            ?.takeIf { it.isFinite() }?.coerceIn(0f, SEGUNDOS_POR_HAMBRE) ?: 0f
        campos["retos"]?.split(',')?.forEach { entrada ->
            val p = entrada.split(':')
            if (p.size != 2) return@forEach
            val n = p[1].toIntOrNull()?.coerceIn(0, RETOS_POR_EDIFICIO) ?: return@forEach
            if (n > 0 && PropiedadRepository.propiedades.containsKey(p[0])) retosTerminados[p[0]] = n
        }
    }
}
