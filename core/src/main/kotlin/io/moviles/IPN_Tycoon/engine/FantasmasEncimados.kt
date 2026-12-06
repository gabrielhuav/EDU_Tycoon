package io.moviles.IPN_Tycoon.engine

/**
 * Algunos terrenos del mapa están tan juntos que el dibujo del edificio de enfrente
 * tapa parte del de atrás. Mientras el de enfrente sea un fantasma y la cámara esté
 * cerca y enfocando lo que ya se compró, se aclara para dejarlo ver, sin quitarlo de su lugar.
 */
object FantasmasEncimados {
    /** Con este zoom o más lejos, los fantasmas se ven como siempre. */
    const val ZOOM_SIN_EFECTO = 5.6f

    /** Con este zoom o más cerca, el efecto es completo. */
    const val ZOOM_EFECTO_COMPLETO = 4.2f

    /** Parte de su opacidad normal que conserva un fantasma que estorba. */
    const val OPACIDAD_MINIMA = 0.3f

    /** Con este enfoque o menos (la cámara mira más al fantasma), se ve como siempre. */
    const val ENFOQUE_NULO = 0.35f

    /** Con este enfoque o más (la cámara mira al edificio comprado), el efecto es completo. */
    const val ENFOQUE_COMPLETO = 0.65f

    /** Edificio de enfrente → edificios de atrás a los que su dibujo tapa en algún nivel. */
    private val tapaA: Map<String, List<String>> = mapOf(
        "Biologicas"   to listOf("escom_hitbox"),
        "escom_hitbox" to listOf("palapas"),
        "Bioquimica"   to listOf("Biologicas"),
        "Edificio1"    to listOf("Biologicas"),
        "Edificio2"    to listOf("Edificio1"),
        "Direccion"    to listOf("Bioquimica")
    )

    /**
     * Opacidad (de [OPACIDAD_MINIMA] a 1) con la que se dibuja el fantasma [fantasmaId]
     * con la cámara a ese [zoom]. [estaComprado] dice qué edificios ya son del jugador y
     * [distancia] qué tan lejos está el centro de la pantalla de cada edificio.
     */
    fun opacidad(
        fantasmaId: String,
        zoom: Float,
        estaComprado: (String) -> Boolean,
        distancia: (String) -> Float
    ): Float {
        val tapados = tapaA[fantasmaId] ?: return 1f
        val cercania = ((ZOOM_SIN_EFECTO - zoom) / (ZOOM_SIN_EFECTO - ZOOM_EFECTO_COMPLETO)).coerceIn(0f, 1f)
        if (cercania == 0f) return 1f
        var efecto = 0f
        for (tapado in tapados) {
            if (estaComprado(tapado)) {
                efecto = maxOf(efecto, enfoque(distancia(fantasmaId), distancia(tapado)))
            }
        }
        return 1f - (1f - OPACIDAD_MINIMA) * cercania * efecto
    }

    /** De 0 a 1, según cuánto más cerca del centro de la pantalla está el edificio comprado que el fantasma. */
    private fun enfoque(alFantasma: Float, alComprado: Float): Float {
        val total = alFantasma + alComprado
        if (total <= 0f) return 1f
        val t = ((alFantasma / total - ENFOQUE_NULO) / (ENFOQUE_COMPLETO - ENFOQUE_NULO)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }
}
