package io.moviles.IPN_Tycoon.android.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Verifica las migraciones 4 -> 9 sin fallbackToDestructiveMigration ni DatabaseProvider. */
@RunWith(AndroidJUnit4::class)
class MigracionRivalTest {

    private val nombreDb = "migracion-rival-test.db"
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun limpiar() {
        context.deleteDatabase(nombreDb)
    }

    @After
    fun limpiarAlFinal() {
        context.deleteDatabase(nombreDb)
    }

    private fun crearBaseVersion4() {
        val raw = context.openOrCreateDatabase(nombreDb, Context.MODE_PRIVATE, null)
        raw.execSQL(
            "CREATE TABLE IF NOT EXISTS escuelas (" +
                "slot INTEGER NOT NULL, " +
                "nombreJugador TEXT NOT NULL, " +
                "nombreEscuela TEXT NOT NULL, " +
                "dinero INTEGER NOT NULL, " +
                "edificiosJson TEXT NOT NULL, " +
                "ciclosJugados INTEGER NOT NULL, " +
                "alumnosTotales INTEGER NOT NULL, " +
                "fechaGuardado INTEGER NOT NULL, " +
                "PRIMARY KEY(slot))"
        )
        raw.execSQL(
            "INSERT INTO escuelas VALUES (1, 'Javier', 'ESCOM', 1234567, 'escom_hitbox:2', 7, 600, 1700000000000)"
        )
        raw.version = 4
        raw.close()
    }

    /** Aplica [sql] sobre la base ya creada y la deja en [version]. */
    private fun subirA(version: Int, vararg sql: String) {
        val raw = context.openOrCreateDatabase(nombreDb, Context.MODE_PRIVATE, null)
        sql.forEach(raw::execSQL)
        raw.version = version
        raw.close()
    }

    private fun crearBaseVersion5() {
        crearBaseVersion4()
        subirA(
            5,
            "ALTER TABLE escuelas ADD COLUMN rivalJson TEXT NOT NULL DEFAULT ''",
            "UPDATE escuelas SET rivalJson = '400000|EXPANDIR|0|0|0|cafeteria:1' WHERE slot = 1"
        )
    }

    /** El otro "v5" que existió en desarrollo: obras de cuadrillas pero sin rival. */
    private fun crearBaseVersion5ConObras() {
        crearBaseVersion4()
        subirA(
            5,
            "ALTER TABLE escuelas ADD COLUMN obrasJson TEXT NOT NULL DEFAULT ''",
            "UPDATE escuelas SET obrasJson = 'obras-de-prueba' WHERE slot = 1"
        )
    }

    private fun crearBaseVersion6() {
        crearBaseVersion5()
        subirA(
            6,
            "ALTER TABLE escuelas ADD COLUMN reputacionBonus INTEGER NOT NULL DEFAULT 0",
            "UPDATE escuelas SET reputacionBonus = -15 WHERE slot = 1"
        )
    }

    private fun crearBaseVersion7() {
        crearBaseVersion6()
        subirA(
            7,
            "ALTER TABLE escuelas ADD COLUMN obrasJson TEXT NOT NULL DEFAULT ''",
            "UPDATE escuelas SET obrasJson = 'obras-de-prueba' WHERE slot = 1"
        )
    }

    private fun crearBaseVersion8() {
        crearBaseVersion7()
        subirA(
            8,
            "ALTER TABLE escuelas ADD COLUMN progresoJson TEXT NOT NULL DEFAULT ''",
            "UPDATE escuelas SET progresoJson = 'progreso-de-prueba' WHERE slot = 1"
        )
    }

    /** La "v7" del PR de decoraciones que llegó a teléfonos de prueba: sin obras ni progreso. */
    private fun crearBaseVersion7ConDecoraciones() {
        crearBaseVersion6()
        subirA(
            7,
            "ALTER TABLE escuelas ADD COLUMN decoracionesJson TEXT NOT NULL DEFAULT ''",
            "UPDATE escuelas SET decoracionesJson = 'establo_burritos,cancha_futbol' WHERE slot = 1"
        )
    }

    private fun abrirConMigraciones() =
        Room.databaseBuilder(context, AppDatabase::class.java, nombreDb)
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
            .allowMainThreadQueries()
            .build()

    @Test
    fun migracion8a9ConservaTodoYAgregaDecoracionesVacias() = runBlocking {
        crearBaseVersion8()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("400000|EXPANDIR|0|0|0|cafeteria:1", fila!!.rivalJson)
            assertEquals(-15, fila.reputacionBonus)
            assertEquals("obras-de-prueba", fila.obrasJson)
            assertEquals("progreso-de-prueba", fila.progresoJson)
            assertEquals("", fila.decoracionesJson)
        } finally {
            db.close()
        }
    }

    @Test
    fun migracion7ConDecoracionesA9ConservaDecoracionesYAgregaObrasYProgreso() = runBlocking {
        crearBaseVersion7ConDecoraciones()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("establo_burritos,cancha_futbol", fila!!.decoracionesJson)
            assertEquals(-15, fila.reputacionBonus)
            assertEquals("", fila.obrasJson)
            assertEquals("", fila.progresoJson)
        } finally {
            db.close()
        }
    }

    @Test
    fun migracion7a9ConservaObrasYAgregaProgresoVacio() = runBlocking {
        crearBaseVersion7()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("400000|EXPANDIR|0|0|0|cafeteria:1", fila!!.rivalJson)
            assertEquals(-15, fila.reputacionBonus)
            assertEquals("obras-de-prueba", fila.obrasJson)
            assertEquals("", fila.progresoJson)
            assertEquals("", fila.decoracionesJson)
        } finally {
            db.close()
        }
    }

    @Test
    fun migracion6a9ConservaReputacionYAgregaObrasYProgresoVacios() = runBlocking {
        crearBaseVersion6()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("400000|EXPANDIR|0|0|0|cafeteria:1", fila!!.rivalJson)
            assertEquals(-15, fila.reputacionBonus)
            assertEquals("", fila.obrasJson)
            assertEquals("", fila.progresoJson)
            assertEquals("", fila.decoracionesJson)
        } finally {
            db.close()
        }
    }

    @Test
    fun migracion5a9ConservaRivalYAgregaReputacionEnCero() = runBlocking {
        crearBaseVersion5()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("400000|EXPANDIR|0|0|0|cafeteria:1", fila!!.rivalJson)
            assertEquals(0, fila.reputacionBonus)
            assertEquals("", fila.progresoJson)
            assertEquals("", fila.decoracionesJson)
        } finally {
            db.close()
        }
    }

    @Test
    fun migracion5ConObrasA9ConservaObrasYAgregaRivalYReputacion() = runBlocking {
        crearBaseVersion5ConObras()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("obras-de-prueba", fila!!.obrasJson)
            assertEquals("", fila.rivalJson)
            assertEquals(0, fila.reputacionBonus)
            assertEquals("", fila.progresoJson)
            assertEquals("", fila.decoracionesJson)
        } finally {
            db.close()
        }
    }

    @Test
    fun migracion4a9ConservaFilaYAgregaColumnasVacias() = runBlocking {
        crearBaseVersion4()

        val db = abrirConMigraciones()
        try {
            val fila = db.escuelaDao().getBySlot(1)
            assertNotNull("La fila debe sobrevivir a la migracion", fila)
            assertEquals("Javier", fila!!.nombreJugador)
            assertEquals("ESCOM", fila.nombreEscuela)
            assertEquals(1234567L, fila.dinero)
            assertEquals("escom_hitbox:2", fila.edificiosJson)
            assertEquals(7, fila.ciclosJugados)
            assertEquals(600, fila.alumnosTotales)
            assertEquals("", fila.rivalJson)
            assertEquals(0, fila.reputacionBonus)
            assertEquals("", fila.obrasJson)
            assertEquals("", fila.progresoJson)
            assertEquals("", fila.decoracionesJson)
        } finally {
            db.close()
        }
    }
}