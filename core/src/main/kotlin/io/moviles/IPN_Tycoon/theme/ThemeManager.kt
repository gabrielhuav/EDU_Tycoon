package io.moviles.IPN_Tycoon.theme

import java.text.Normalizer
import java.util.Locale

enum class AppTheme {
    DEFAULT_IPN,
    ATARDECER_GUINDA
}

/** Colores RGB hexadecimales, independientes de la interfaz de libGDX. */
data class ThemeHexPalette(
    val oceanBlack: String,
    val deepViolet: String,
    val coralPink: String,
    val warmYellow: String,
    val accentBlue: String,
    val dialogBorder: String,
    val dialogBg: String,
    val dialogText: String,
    val buttonBorder: String,
    val buttonFill: String,
    val buttonHighlight: String,
    val buttonShadow: String
)

/** El nombre de jugador determina el tema de cada partida. */
object ThemeManager {
    private val diacriticos = "\\p{M}+".toRegex()
    private val espacios = "[\\s\\p{Z}]+".toRegex()
    private val nombresAtardecerGuinda = setOf("ambar del campus", "bruno del taller")

    val DEFAULT_PALETTE = ThemeHexPalette(
        oceanBlack = "141620",
        deepViolet = "262A3A",
        coralPink = "8CBD5C",
        warmYellow = "FFD700",
        accentBlue = "00E5FF",
        dialogBorder = "660000",
        dialogBg = "FFFFFF",
        dialogText = "000000",
        buttonBorder = "3E3E54",
        buttonFill = "8CBD5C",
        buttonHighlight = "C8E6A1",
        buttonShadow = "5B8C3F"
    )

    val ATARDECER_GUINDA_PALETTE = ThemeHexPalette(
        oceanBlack = "241217",
        deepViolet = "47242E",
        coralPink = "F2AD79",
        warmYellow = "FFCF81",
        accentBlue = "92DBC9",
        dialogBorder = "AC5261",
        dialogBg = "2B171E",
        dialogText = "FFF2E8",
        buttonBorder = "2A131B",
        buttonFill = "963F54",
        buttonHighlight = "EDAA73",
        buttonShadow = "5D2636"
    )

    var temaActual: AppTheme = AppTheme.DEFAULT_IPN
        private set

    val isAtardecerGuinda: Boolean
        get() = temaActual == AppTheme.ATARDECER_GUINDA

    val palette: ThemeHexPalette
        get() = if (isAtardecerGuinda) ATARDECER_GUINDA_PALETTE else DEFAULT_PALETTE

    fun normalizarNombre(nombre: String): String {
        val descompuesto = Normalizer.normalize(nombre, Normalizer.Form.NFD)
        return diacriticos.replace(descompuesto, "")
            .lowercase(Locale.ROOT)
            .replace(espacios, " ")
            .trim()
    }

    fun esNombreEasterEgg(nombre: String): Boolean =
        normalizarNombre(nombre) in nombresAtardecerGuinda

    fun aplicarSegunNombreJugador(nombre: String): AppTheme {
        temaActual = if (esNombreEasterEgg(nombre)) AppTheme.ATARDECER_GUINDA else AppTheme.DEFAULT_IPN
        return temaActual
    }

    fun restablecerDefault() {
        temaActual = AppTheme.DEFAULT_IPN
    }
}
