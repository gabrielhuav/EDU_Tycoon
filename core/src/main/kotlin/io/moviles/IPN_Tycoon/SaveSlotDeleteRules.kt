package io.moviles.IPN_Tycoon

object SaveSlotDeleteRules {

    fun nombreVisible(slotNum: Int, nombreEscuela: String?): String {
        val limpio = nombreEscuela?.trim().orEmpty()
        return limpio.ifEmpty { "Partida $slotNum" }
    }

    fun mensajeConfirmacion(
        slotNum: Int,
        nombreEscuela: String?,
        nombreJugador: String?,
        ciclosJugados: Int,
    ): String {
        val escuela = nombreVisible(slotNum, nombreEscuela)
        val director = nombreJugador?.trim().orEmpty()
        val ciclosSeguros = ciclosJugados.coerceAtLeast(0)
        val detalleDirector = if (director.isNotEmpty()) " ($director)" else ""
        return "¿Seguro que deseas eliminar \"$escuela\"$detalleDirector del Slot $slotNum?\n" +
            "Ciclos jugados: $ciclosSeguros."
    }

    fun etiquetaSlotVacio(slotNum: Int): String = "Slot $slotNum vacío"
}
