package io.moviles.IPN_Tycoon.android.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.moviles.IPN_Tycoon.data.local.daos.EscuelaDao
import io.moviles.IPN_Tycoon.data.local.entities.EscuelaEntity

@Database(entities = [EscuelaEntity::class], version = 9, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun escuelaDao(): EscuelaDao
}

/**
 * Agrega una columna solo si la tabla no la tiene. Hubo dos esquemas "v5" distintos en
 * desarrollo (obras de cuadrillas en el fork del equipo y rival en el del profe), así que
 * cada migración revisa antes de agregar para no fallar en ninguno de los dos.
 */
private fun agregarColumnaSiFalta(db: SupportSQLiteDatabase, columna: String, definicion: String) {
    val existe = db.query("PRAGMA table_info(escuelas)").use { c ->
        val idx = c.getColumnIndex("name")
        var encontrada = false
        while (c.moveToNext()) if (c.getString(idx) == columna) { encontrada = true; break }
        encontrada
    }
    if (!existe) db.execSQL("ALTER TABLE escuelas ADD COLUMN $columna $definicion")
}

/** 4 -> 5: agrega el estado del Instituto Rival a cada partida guardada. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        agregarColumnaSiFalta(db, "rivalJson", "TEXT NOT NULL DEFAULT ''")
    }
}

/** 5 -> 6: agrega la reputación de los eventos de decisión a cada partida guardada. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Un "v5" del fork del equipo traía obrasJson pero no rivalJson
        agregarColumnaSiFalta(db, "rivalJson", "TEXT NOT NULL DEFAULT ''")
        agregarColumnaSiFalta(db, "reputacionBonus", "INTEGER NOT NULL DEFAULT 0")
    }
}

/** 6 -> 7: guarda las cuadrillas y sus obras sin borrar las partidas existentes. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        agregarColumnaSiFalta(db, "rivalJson", "TEXT NOT NULL DEFAULT ''")
        agregarColumnaSiFalta(db, "reputacionBonus", "INTEGER NOT NULL DEFAULT 0")
        agregarColumnaSiFalta(db, "obrasJson", "TEXT NOT NULL DEFAULT ''")
    }
}

/** 7 -> 8: agrega el progreso del administrador (conocimiento, energía, salud y retos). */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        agregarColumnaSiFalta(db, "progresoJson", "TEXT NOT NULL DEFAULT ''")
    }
}

/**
 * 8 -> 9: agrega las decoraciones politécnicas instaladas en cada partida guardada.
 * También revisa obrasJson y progresoJson: el PR de decoraciones llegó a instalarse en
 * teléfonos de prueba como una "v7" que traía decoracionesJson pero no esas columnas.
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        agregarColumnaSiFalta(db, "obrasJson", "TEXT NOT NULL DEFAULT ''")
        agregarColumnaSiFalta(db, "progresoJson", "TEXT NOT NULL DEFAULT ''")
        agregarColumnaSiFalta(db, "decoracionesJson", "TEXT NOT NULL DEFAULT ''")
    }
}
