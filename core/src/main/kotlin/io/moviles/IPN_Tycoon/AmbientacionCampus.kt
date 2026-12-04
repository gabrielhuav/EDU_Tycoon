package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.utils.Array as GdxArray
import com.badlogic.gdx.utils.Disposable
import kotlin.math.abs
import kotlin.math.floor

/**
 * Vegetación y mobiliario del campus (árboles, arbustos, faroles y bancas).
 *
 * Las piezas se colocan una sola vez al cargar el mapa, de forma determinista
 * (misma semilla = mismo campus en cada partida), lejos de las calles y fuera
 * de los terrenos de los edificios. Se guardan en cubetas por zona del mundo
 * para que cada frame solo se revisen las que están cerca de la cámara.
 *
 * Coordenadas: "tiled" son las del cargador TMX (32 unidades por celda en
 * ambos ejes); "mundo" son las del render isométrico (x = tx + ty, y = (ty - tx) / 2),
 * igual que las que usa GameScreen para los edificios.
 */
class AmbientacionCampus : Disposable {

    class Pieza(
        val textura: Texture,
        /** Centro horizontal en el mundo. */
        val x: Float,
        /** Punto de apoyo en el suelo (base del sprite). */
        val y: Float,
        val ancho: Float,
        val alto: Float,
        /** Detalle menor: se omite con la cámara muy alejada. */
        val menor: Boolean,
        /** Farol: de noche se le dibuja un resplandor. */
        val farol: Boolean = false
    )

    /** Zona del mundo donde no se coloca nada (terreno de un edificio). */
    class Rombo(val cx: Float, val cy: Float, val semiAncho: Float, val semiAlto: Float) {
        fun contiene(x: Float, y: Float) = abs(x - cx) / semiAncho + abs(y - cy) / semiAlto <= 1f
    }

    private val texturas = HashMap<String, Texture>()
    private val cubetas = HashMap<Long, GdxArray<Pieza>>()
    /** Losas de andador (a ras de suelo), centradas en cada celda de calle: bordes y relleno. */
    private val cubetasSuelo = HashMap<Long, GdxArray<Pieza>>()
    private val cubetasRelleno = HashMap<Long, GdxArray<Pieza>>()
    var total = 0
        private set

    private fun tex(nombre: String) = texturas.getOrPut(nombre) {
        Texture(Gdx.files.internal("Mapa/Ambientacion/$nombre.png"), true).apply {
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
    }

    fun generar(map: TiledMap, zonasTiled: List<Rectangle>, terrenos: List<Rombo>) {
        val inicio = System.nanoTime()
        cubetas.clear(); cubetasSuelo.clear(); cubetasRelleno.clear(); total = 0
        val capa = (0 until map.layers.count)
            .map { map.layers[it] }
            .filterIsInstance<TiledMapTileLayer>()
            .firstOrNull { it.isVisible } ?: return
        val ancho = capa.width
        val alto = capa.height

        // Corre en el hilo de render al entrar al mapa (500×500 celdas): todo con
        // arreglos primitivos y una sola lectura del mapa para no trabar el juego.
        val ids = IntArray(ancho * alto)
        for (r in 0 until alto) for (c in 0 until ancho) {
            ids[r * ancho + c] = capa.getCell(c, r)?.tile?.id ?: -1
        }
        // El tile más común es el césped (muestreo); cualquier otro es calle o cruce.
        val muestra = HashMap<Int, Int>()
        for (i in ids.indices step 97) if (ids[i] >= 0) muestra[ids[i]] = (muestra[ids[i]] ?: 0) + 1
        val idCesped = muestra.maxByOrNull { it.value }?.key ?: return

        val calle = BooleanArray(ancho * alto)
        val celdasCalle = ArrayList<Int>()
        for (i in ids.indices) if (ids[i] >= 0 && ids[i] != idCesped) { calle[i] = true; celdasCalle += i }

        // Celdas a menos de RADIO_CALLE de una calle (dilatación desde cada celda de calle).
        val cerca = BooleanArray(ancho * alto)
        for (i in celdasCalle) {
            val c0 = i % ancho; val r0 = i / ancho
            for (r in maxOf(0, r0 - RADIO_CALLE)..minOf(alto - 1, r0 + RADIO_CALLE))
                for (c in maxOf(0, c0 - RADIO_CALLE)..minOf(ancho - 1, c0 + RADIO_CALLE))
                    cerca[r * ancho + c] = true
        }
        fun esCalle(c: Int, r: Int) = c in 0 until ancho && r in 0 until alto && calle[r * ancho + c]
        fun cercaDeCalle(c: Int, r: Int) = c !in 0 until ancho || r !in 0 until alto || cerca[r * ancho + c]

        fun libre(tx: Float, ty: Float, wx: Float, wy: Float): Boolean {
            for (z in zonasTiled) if (z.contains(tx, ty)) return false
            for (t in terrenos) if (t.contiene(wx, wy)) return false
            return true
        }

        // ── Andadores: una losa ancha sobre cada celda de calle ──
        // Las calles del TMX miden una celda; encadenar rombos grandes a lo largo
        // del eje isométrico forma una franja de banqueta con bordes rectos.
        val borde = tex("andador_borde"); val losa = tex("andador")
        for (i in celdasCalle) {
            val c = i % ancho; val r = i / ancho
            // En tramos rectos basta una losa de cada tres: los rombos van alineados con la
            // calle y se traslapan, así la franja se ve igual con mucho menos dibujo.
            // Cruces, curvas y extremos conservan todas sus losas.
            val e = esCalle(c + 1, r); val o = esCalle(c - 1, r)
            val n = esCalle(c, r + 1); val s = esCalle(c, r - 1)
            val rectaC = e && o && !n && !s
            val rectaR = n && s && !e && !o
            if ((rectaC && c % 3 != 0) || (rectaR && r % 3 != 0)) continue
            val tx = (c + 0.5f) * CELDA; val ty = (r + 0.5f) * CELDA
            val wx = tx + ty + OFFSET_X; val wy = (ty - tx) * 0.5f + OFFSET_Y
            agregarSuelo(cubetasSuelo, Pieza(borde, wx, wy, ANDADOR_W + 28f, (ANDADOR_W + 28f) * 0.5f, menor = false))
            agregarSuelo(cubetasRelleno, Pieza(losa, wx, wy, ANDADOR_W, ANDADOR_W * 0.5f, menor = false))
        }

        val arboles = listOf("arbol_verde", "arbol_verde", "arbol_verde2", "arbol_verde2", "arbol_otono")

        // ── Árboles y arbustos: bosquecillos guiados por ruido suave ──
        val paso = 6
        for (c0 in 0 until ancho step paso) for (r0 in 0 until alto step paso) {
            val h = hash(c0, r0)
            val densidad = ruido(c0 / 40f, r0 / 40f)
            if (densidad < 0.45f) continue
            if (frac(h) > (densidad - 0.35f) * 1.3f) continue
            val c = c0 + (frac(h * 3.1f) * paso)
            val r = r0 + (frac(h * 7.7f) * paso)
            if (cercaDeCalle(c.toInt(), r.toInt())) continue
            val tx = c * CELDA; val ty = r * CELDA
            val wx = tx + ty + OFFSET_X; val wy = (ty - tx) * 0.5f + OFFSET_Y
            if (!libre(tx, ty, wx, wy)) continue

            val tipo = frac(h * 13.3f)
            val escala = 0.85f + frac(h * 5.9f) * 0.35f
            // Zonas de pinar: otro ruido, más lento, decide dónde dominan las coníferas.
            val pinar = ruido(c0 / 55f + 100f, r0 / 55f + 100f) > 0.68f
            when {
                tipo < 0.07f -> {
                    val nombre = if (tipo < 0.035f) "flores_calidas" else "flores_frias"
                    agregar(Pieza(tex(nombre), wx, wy, FLORES_W, FLORES_W * 80f / 130f, menor = true))
                }
                tipo < 0.16f -> {
                    val nombre = if (tipo < 0.10f) "arbusto_flores" else "arbusto"
                    agregar(Pieza(tex(nombre), wx, wy, ARBUSTO_W, ARBUSTO_W * 80f / 120f, menor = true))
                }
                pinar || tipo > 0.90f -> {
                    val nombre = if (frac(h * 17.7f) < 0.5f) "pino" else "pino2"
                    val w = PINO_W * escala
                    agregar(Pieza(tex(nombre), wx, wy, w, w * 240f / 150f, menor = false))
                }
                tipo > 0.83f -> {
                    agregar(Pieza(tex("cerezo"), wx, wy, ARBOL_W * escala, ARBOL_W * escala * 200f / 160f, menor = false))
                }
                else -> {
                    val nombre = arboles[(frac(h * 11.1f) * arboles.size).toInt().coerceAtMost(arboles.size - 1)]
                    agregar(Pieza(tex(nombre), wx, wy, ARBOL_W * escala, ARBOL_W * escala * 200f / 160f, menor = false))
                }
            }
        }

        // ── Faroles y bancas a la orilla de las calles ──
        val vecinos = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
        for (i in celdasCalle) {
            val c = i % ancho; val r = i / ancho
            if ((c * 7 + r * 13) % 29 != 0) continue
            val v = vecinos.firstOrNull { !esCalle(c + it[0], r + it[1]) } ?: continue
            val cc = c + v[0] * 3.2f + 0.5f
            val rr = r + v[1] * 3.2f + 0.5f
            val tx = cc * CELDA; val ty = rr * CELDA
            val wx = tx + ty + OFFSET_X; val wy = (ty - tx) * 0.5f + OFFSET_Y
            if (!libre(tx, ty, wx, wy)) continue
            agregar(Pieza(tex("farol"), wx, wy, FAROL_H * 48f / 200f, FAROL_H, menor = false, farol = true))
            if (frac(hash(c, r) * 2.3f) < 0.45f) {
                val bx = wx + BANCA_W * 0.75f
                if (libre(tx, ty, bx, wy)) {
                    agregar(Pieza(tex("banca"), bx, wy - 6f, BANCA_W, BANCA_W * 80f / 120f, menor = true))
                    // Macizo de flores junto a la banca
                    val fx = bx + BANCA_W * 0.95f
                    if (libre(tx, ty, fx, wy)) {
                        val nombre = if (frac(hash(r, c) * 3.7f) < 0.5f) "flores_calidas" else "flores_frias"
                        agregar(Pieza(tex(nombre), fx, wy - 4f, FLORES_W, FLORES_W * 80f / 130f, menor = true))
                    }
                }
            }
        }

        // Orden de pintado dentro de cada cubeta: de atrás (y mayor) hacia adelante.
        for (lista in cubetas.values) lista.sort { a, b -> b.y.compareTo(a.y) }
        Gdx.app.log("AMBIENTACION", "Piezas: $total, losas: ${cubetasSuelo.values.sumOf { it.size } * 2} de ${celdasCalle.size} calles, " +
            "${(System.nanoTime() - inicio) / 1_000_000} ms")
    }

    /** Agrega a [salida] las piezas que tocan [vista] (coordenadas de mundo). */
    fun visibles(vista: Rectangle, incluirMenores: Boolean, salida: GdxArray<Pieza>) {
        salida.clear()
        val x0 = floor(vista.x / CUBETA).toInt() - 1
        val x1 = floor((vista.x + vista.width) / CUBETA).toInt() + 1
        val y0 = floor(vista.y / CUBETA).toInt() - 1
        val y1 = floor((vista.y + vista.height) / CUBETA).toInt() + 1
        for (bx in x0..x1) for (by in y0..y1) {
            val lista = cubetas[clave(bx, by)] ?: continue
            for (p in lista) {
                if (p.menor && !incluirMenores) continue
                if (p.x + p.ancho < vista.x || p.x - p.ancho > vista.x + vista.width) continue
                if (p.y + p.alto < vista.y || p.y > vista.y + vista.height) continue
                salida.add(p)
            }
        }
        salida.sort { a, b -> b.y.compareTo(a.y) }
    }

    /** Losas de andador que tocan [vista]: primero todos los bordes, luego todo el relleno. */
    fun sueloVisible(vista: Rectangle, salida: GdxArray<Pieza>) {
        salida.clear()
        juntarSuelo(cubetasSuelo, vista, salida)
        juntarSuelo(cubetasRelleno, vista, salida)
    }

    private fun juntarSuelo(mapa: HashMap<Long, GdxArray<Pieza>>, vista: Rectangle, salida: GdxArray<Pieza>) {
        val x0 = floor(vista.x / CUBETA).toInt() - 1
        val x1 = floor((vista.x + vista.width) / CUBETA).toInt() + 1
        val y0 = floor(vista.y / CUBETA).toInt() - 1
        val y1 = floor((vista.y + vista.height) / CUBETA).toInt() + 1
        for (bx in x0..x1) for (by in y0..y1) {
            val lista = mapa[clave(bx, by)] ?: continue
            for (p in lista) {
                if (p.x + p.ancho < vista.x || p.x - p.ancho > vista.x + vista.width) continue
                if (p.y + p.alto < vista.y || p.y - p.alto > vista.y + vista.height) continue
                salida.add(p)
            }
        }
    }

    private fun agregarSuelo(mapa: HashMap<Long, GdxArray<Pieza>>, p: Pieza) {
        val k = clave(floor(p.x / CUBETA).toInt(), floor(p.y / CUBETA).toInt())
        mapa.getOrPut(k) { GdxArray(false, 64) }.add(p)
    }

    private fun agregar(p: Pieza) {
        val k = clave(floor(p.x / CUBETA).toInt(), floor(p.y / CUBETA).toInt())
        cubetas.getOrPut(k) { GdxArray(false, 32) }.add(p)
        total++
    }

    override fun dispose() {
        texturas.values.forEach { it.dispose() }
        texturas.clear()
        cubetas.clear()
        cubetasSuelo.clear()
        cubetasRelleno.clear()
    }

    private companion object {
        const val CELDA = 32f
        const val CUBETA = 1024f
        /** Distancia mínima (en celdas) de un árbol a una calle; el andador ya ocupa ~3. */
        const val RADIO_CALLE = 6
        // Desfase entre la esquina de la celda y el centro visible del tile (100×65).
        const val OFFSET_X = 18f
        const val OFFSET_Y = 40f

        const val ARBOL_W = 320f
        const val ARBUSTO_W = 200f
        const val PINO_W = 260f
        const val FLORES_W = 210f
        const val FAROL_H = 340f
        const val BANCA_W = 170f
        /** Ancho del rombo de cada losa de andador (la celda de calle mide 64). */
        const val ANDADOR_W = 300f

        fun clave(x: Int, y: Int): Long = (x.toLong() shl 32) or (y.toLong() and 0xffffffffL)

        fun hash(x: Int, y: Int): Float {
            var h = x * 374761393 + y * 668265263
            h = (h xor (h ushr 13)) * 1274126177
            h = h xor (h ushr 16)
            return (h and 0xffffff) / 16777216f * 997f
        }

        fun frac(v: Float) = v - floor(v)

        /** Ruido de valor suavizado en [0, 1]. */
        fun ruido(x: Float, y: Float): Float {
            val xi = floor(x).toInt(); val yi = floor(y).toInt()
            val fx = x - xi; val fy = y - yi
            val sx = fx * fx * (3 - 2 * fx); val sy = fy * fy * (3 - 2 * fy)
            val a = frac(hash(xi, yi)); val b = frac(hash(xi + 1, yi))
            val c = frac(hash(xi, yi + 1)); val d = frac(hash(xi + 1, yi + 1))
            return MathUtils.lerp(MathUtils.lerp(a, b, sx), MathUtils.lerp(c, d, sx), sy)
        }
    }
}
