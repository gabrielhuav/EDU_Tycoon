package io.moviles.IPN_Tycoon.android.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.moviles.IPN_Tycoon.data.local.daos.EscuelaDao
import io.moviles.IPN_Tycoon.data.local.entities.EscuelaEntity

@Database(entities = [EscuelaEntity::class], version = 7, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun escuelaDao(): EscuelaDao
}

/** 4 -> 5: agrega el estado del Instituto Rival a cada partida guardada. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE escuelas ADD COLUMN rivalJson TEXT NOT NULL DEFAULT ''")
    }
}

/** 5 -> 6: agrega la reputación de los eventos de decisión a cada partida guardada. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE escuelas ADD COLUMN reputacionBonus INTEGER NOT NULL DEFAULT 0")
    }
}

/** 6 -> 7: agrega las decoraciones politécnicas instaladas en cada partida guardada. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE escuelas ADD COLUMN decoracionesJson TEXT NOT NULL DEFAULT ''")
    }
}
