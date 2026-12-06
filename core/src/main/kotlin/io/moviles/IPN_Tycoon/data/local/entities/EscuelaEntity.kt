package io.moviles.IPN_Tycoon.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Una fila = un slot de partida guardada.
 * [slot] es la clave lógica (1 o 2). Slot 3 es solo testing, no se persiste.
 * [edificiosJson] = "escom_hitbox:2,auditorio:1,..."  (solo edificios comprados)
 */
@Entity(tableName = "escuelas")
data class EscuelaEntity(
    @PrimaryKey
    val slot: Int,
    val nombreJugador: String  = "",
    val nombreEscuela: String  = "",
    val dinero: Long           = 1_500_000L,
    val edificiosJson: String  = "",
    val ciclosJugados: Int     = 0,
    val alumnosTotales: Int    = 0,
    val fechaGuardado: Long    = System.currentTimeMillis(),
    /** Estado serializado del Instituto Rival (ver RivalState.serializar). Vacio = partida sin rival. */
    val rivalJson: String      = "",
    /** Puntos de reputación ganados o perdidos en los eventos de decisión (GameState.reputacionBonus). */
    val reputacionBonus: Int   = 0,
    /** Cuadrillas y obras en curso (ver GestorCuadrillas.exportar). Vacío = sin obras. */
    val obrasJson: String      = "",
    /** Progreso del administrador (ver ProgresoAdministrador.serializar). Vacío = progreso inicial. */
    val progresoJson: String   = "",
    /** IDs de decoraciones instaladas en el campus (ver DecoracionRepository.serializar). */
    val decoracionesJson: String = ""
)
