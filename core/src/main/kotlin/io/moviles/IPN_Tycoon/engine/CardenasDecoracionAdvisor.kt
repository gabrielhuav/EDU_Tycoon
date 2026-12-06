package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.DecoracionRepository
import io.moviles.IPN_Tycoon.Dialogo
import io.moviles.IPN_Tycoon.PropiedadRepository

/**
 * Gestiona el evento guiado en el que el Ing. Lázaro Cárdenas reaparece en el campus
 * cuando la escuela comienza a expandirse sin decoraciones, explicando los beneficios
 * de popularidad/ingresos y advirtiendo sobre el riesgo de huelgas y paros estudiantiles.
 */
object CardenasDecoracionAdvisor {

    var avisoAutomaticoMostrado: Boolean = false

    fun reset() {
        avisoAutomaticoMostrado = false
    }

    /**
     * Se dispara automáticamente una sola vez por partida cuando el jugador ya adquirió
     * al menos 2 planteles escolares (o completó un ciclo con edificio comprado) y aún
     * no ha construido ninguna decoración politécnica.
     */
    fun debeDispararEvento(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada },
        decoracionesCompradas: Int = DecoracionRepository.cantidadCompradas(),
        ciclosJugados: Int = 0
    ): Boolean {
        if (avisoAutomaticoMostrado) return false
        if (decoracionesCompradas > 0) {
            avisoAutomaticoMostrado = true
            return false
        }
        return condicionCumplida(edificiosComprados, ciclosJugados)
    }

    /** Momento en que el aviso tiene sentido: el campus ya empezó a crecer. */
    fun condicionCumplida(edificiosComprados: Int, ciclosJugados: Int): Boolean =
        edificiosComprados >= 2 || (edificiosComprados >= 1 && ciclosJugados >= 1)

    /**
     * Al cargar una partida: si ya tiene decoraciones, o ya cumplía la condición cuando se guardó,
     * el aviso se mostró en su momento y no debe repetirse en cada carga.
     */
    fun restaurarTrasCargar(edificiosComprados: Int, decoracionesCompradas: Int, ciclosJugados: Int) {
        avisoAutomaticoMostrado = decoracionesCompradas > 0 || condicionCumplida(edificiosComprados, ciclosJugados)
    }

    fun construirDialogos(
        onEnfocarEjemplo: () -> Unit = {},
        onFinalizarEnfoque: () -> Unit = {}
    ): List<Dialogo> = listOf(
        Dialogo(
            nombre     = "Ing. Cárdenas",
            texto      = "¡Director! Tu institución está creciendo muy bien, pero un gran campus necesita identidad politécnica.",
            spritePath = "sprite_saludando.png"
        ),
        Dialogo(
            nombre     = "Ing. Cárdenas",
            texto      = "Abajo a la derecha tienes el botón DECORAR para construir áreas verdes, canchas, banderas, burritos blancos y monumentos.",
            spritePath = "sprite_explicando.png",
            alMostrar  = onEnfocarEjemplo
        ),
        Dialogo(
            nombre     = "Ing. Cárdenas",
            texto      = "Si decoras el campus, subirá su popularidad: se inscribirán más aspirantes y cada edificio te dará mayores ganancias.",
            spritePath = "sprite_hablando.png"
        ),
        Dialogo(
            nombre     = "Ing. Cárdenas",
            texto      = "En cambio, si abres muchas escuelas sin espacios dignos ni recreativos, el alumnado será menos feliz y estallarán huelgas o paros.",
            spritePath = "sprite_serio.png"
        ),
        Dialogo(
            nombre     = "Ing. Cárdenas",
            texto      = "¡Invierte desde el Establo de Burritos hasta los grandes monumentos y pon en alto al Politécnico!",
            spritePath = "sprite_saludando.png",
            alMostrar  = onFinalizarEnfoque
        )
    )
}
