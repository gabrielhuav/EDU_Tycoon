package io.moviles.IPN_Tycoon.theme

import java.text.Normalizer
import java.util.Locale

/**
 * Temas visuales soportados por EduTycoon.
 * VICE_CITY es un Easter Egg secreto que solo se activa por nombre de jugador.
 */
enum class AppTheme {
    DEFAULT_IPN,
    VICE_CITY
}

/**
 * Paleta de colores en formato hexadecimal (RRGGBB) para desacoplar la lógica
 * de temas de libGDX y permitir pruebas unitarias puras.
 */
data class ThemeHexPalette(
    val oceanBlack: String,
    val deepViolet: String,
    val neonPurple: String,
    val magenta: String,
    val coralPink: String,
    val coral: String,
    val miamiPeach: String,
    val warmYellow: String,
    val viceBlue: String,
    val dialogBorder: String,
    val dialogBg: String,
    val dialogText: String,
    val buttonBorder: String,
    val buttonFill: String,
    val buttonHighlight: String,
    val buttonShadow: String
)

/**
 * Gestor central del tema visual y del Easter Egg estilo "Vice City" / Miami (GTA VI).
 *
 * Activación automática (sin selector manual en ajustes):
 * Al ingresar "Jason Duval" o "Lucia Caminos" (sin importar mayúsculas, minúsculas ni acentos)
 * como nombre del jugador al crear una nueva partida (o al cargar una partida con ese nombre).
 */
object ThemeManager {

    private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()
    private val MULTI_SPACE_REGEX = "\\s+".toRegex()

    private val NOMBRES_VICE_CITY = setOf(
        "jason duval",
        "lucia caminos"
    )

    val DEFAULT_PALETTE = ThemeHexPalette(
        oceanBlack      = "141620",
        deepViolet      = "262A3A",
        neonPurple      = "3E3E54",
        magenta         = "660000",
        coralPink       = "8CBD5C",
        coral           = "E57373",
        miamiPeach      = "FFD54F",
        warmYellow      = "FFD700",
        viceBlue        = "00E5FF",
        dialogBorder    = "660000",
        dialogBg        = "FFFFFF",
        dialogText      = "000000",
        buttonBorder    = "3E3E54",
        buttonFill      = "8CBD5C",
        buttonHighlight = "C8E6A1",
        buttonShadow    = "5B8C3F"
    )

    /** Paleta oficial basada en Material Nuevo/GTA VI Theme/image-gta-vi-palette-2.jpg */
    val VICE_CITY_PALETTE = ThemeHexPalette(
        oceanBlack      = "0D0221",
        deepViolet      = "3B146B",
        neonPurple      = "7B208F",
        magenta         = "C9349B",
        coralPink       = "F36A78",
        coral           = "F87572",
        miamiPeach      = "FF9B55",
        warmYellow      = "FFB458",
        viceBlue        = "00D2FF",
        dialogBorder    = "C9349B",
        dialogBg        = "1A0933",
        dialogText      = "FFF3E6",
        buttonBorder    = "0D0221",
        buttonFill      = "C9349B",
        buttonHighlight = "FF9B55",
        buttonShadow    = "3B146B"
    )

    var temaActual: AppTheme = AppTheme.DEFAULT_IPN
        private set

    val isViceCity: Boolean
        get() = temaActual == AppTheme.VICE_CITY

    val palette: ThemeHexPalette
        get() = if (isViceCity) VICE_CITY_PALETTE else DEFAULT_PALETTE

    /**
     * Normaliza el nombre eliminando acentos/diacríticos, espacios redundantes y mayúsculas.
     */
    fun normalizarNombre(nombre: String): String {
        val decomposed = Normalizer.normalize(nombre.trim(), Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(decomposed, "")
            .lowercase(Locale.ROOT)
            .replace(MULTI_SPACE_REGEX, " ")
    }

    /**
     * Indica si el nombre corresponde a Jason Duval o Lucia Caminos.
     */
    fun esNombreEasterEgg(nombre: String): Boolean {
        if (nombre.isBlank()) return false
        return normalizarNombre(nombre) in NOMBRES_VICE_CITY
    }

    /**
     * Evalúa el nombre del jugador y activa automáticamente el tema correspondiente.
     */
    fun aplicarSegunNombreJugador(nombre: String): AppTheme {
        temaActual = if (esNombreEasterEgg(nombre)) AppTheme.VICE_CITY else AppTheme.DEFAULT_IPN
        return temaActual
    }

    /** Restablece el tema al estilo predeterminado IPN. */
    fun restablecerDefault() {
        temaActual = AppTheme.DEFAULT_IPN
    }
}
