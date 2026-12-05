package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion

/** Estado global del Instituto Rival (mismo patron que GameState). */
object RivalState {

    const val DINERO_INICIAL = 500_000L

    var dinero: Long = DINERO_INICIAL
    /** id de propiedad -> nivel. */
    val edificios: MutableMap<String, Int> = mutableMapOf()
    var estado: RivalEstado = RivalEstado.EXPANDIR
    var ciclosVictoria: Int = 0
    var ciclosDerrota: Int = 0
    var finPartidaMostrado: Boolean = false
    /** Dificultad de esta partida; se guarda con ella. */
    var perfil: RivalPerfil = RivalPerfil.NORMAL

    /** Parametros de la dificultad actual. */
    val parametros: ParametrosRival get() = perfil.p

    /** Ultimas acciones del rival (solo en memoria, no se guarda). */
    val bitacora = BitacoraRival()

    /** Fija la dificultad de una partida nueva y su dinero inicial. */
    fun aplicarPerfil(nuevo: RivalPerfil) {
        perfil = nuevo
        dinero = nuevo.p.dineroInicial
    }

    fun reset() {
        perfil = RivalPerfil.NORMAL
        bitacora.limpiar()
        dinero = DINERO_INICIAL
        edificios.clear()
        estado = RivalEstado.EXPANDIR
        ciclosVictoria = 0
        ciclosDerrota = 0
        finPartidaMostrado = false
    }

    /** Con el rival apagado en la configuración, sus edificios no cuentan en el juego. */
    fun posee(id: String): Boolean = Configuracion.rivalActivo && edificios.containsKey(id)

    /** Nivel del edificio [id] del rival; 0 si no lo tiene o si el rival está apagado. */
    fun nivel(id: String): Int = if (Configuracion.rivalActivo) edificios[id] ?: 0 else 0

    /**
     * Formato v2: "dinero|ESTADO|victoria|derrota|fin|id:nivel,id:nivel|PERFIL".
     * La v1 (sin el ultimo campo) se sigue leyendo como perfil NORMAL.
     */
    fun serializar(): String {
        val ed = edificios.entries.joinToString(",") { "${it.key}:${it.value}" }
        return "$dinero|${estado.name}|$ciclosVictoria|$ciclosDerrota|${if (finPartidaMostrado) 1 else 0}|$ed|${perfil.name}"
    }

    /** Nunca lanza: una cadena vacia o corrupta deja el estado en reset(). */
    fun deserializar(s: String?) {
        if (s.isNullOrBlank()) { reset(); return }
        try {
            val p = s.split("|", limit = 7)
            if (p.size < 6) { reset(); return }
            // v1: 6 campos, partida guardada antes de las dificultades.
            val pf = if (p.size == 6) RivalPerfil.NORMAL else RivalPerfil.valueOf(p[6].trim())
            val d = p[0].trim().toLong()
            val e = RivalEstado.valueOf(p[1].trim())
            val v = p[2].trim().toInt()
            val de = p[3].trim().toInt()
            val f = p[4].trim() == "1"
            val mapa = LinkedHashMap<String, Int>()
            if (p[5].isNotBlank()) {
                for (par in p[5].split(",")) {
                    val kv = par.split(":")
                    if (kv.size != 2 || kv[0].isBlank()) { reset(); return }
                    val nivel = kv[1].trim().toInt()
                    if (nivel < 1) { reset(); return }
                    mapa[kv[0].trim()] = nivel
                }
            }
            if (d < 0 || v < 0 || de < 0) { reset(); return }
            bitacora.limpiar()
            perfil = pf
            dinero = d
            estado = e
            ciclosVictoria = v
            ciclosDerrota = de
            finPartidaMostrado = f
            edificios.clear()
            edificios.putAll(mapa)
        } catch (_: Exception) {
            reset()
        }
    }
}
