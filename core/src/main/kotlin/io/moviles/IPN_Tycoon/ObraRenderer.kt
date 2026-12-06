package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.graphics.glutils.PixmapTextureData
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.utils.Disposable
import io.moviles.IPN_Tycoon.engine.GestorObras
import io.moviles.IPN_Tycoon.engine.MedidasGrua
import io.moviles.IPN_Tycoon.engine.ObraEnCurso
import io.moviles.IPN_Tycoon.engine.PlanoMejora
import io.moviles.IPN_Tycoon.engine.PlanoObra
import io.moviles.IPN_Tycoon.engine.PlanosDeMejora
import io.moviles.IPN_Tycoon.engine.PlanosDeObra
import io.moviles.IPN_Tycoon.engine.Punto
import io.moviles.IPN_Tycoon.engine.TiemposDeObra
import ktx.assets.toInternalFile
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Rectángulo del mundo donde se dibuja un edificio. */
class AreaEdificio(val x: Float, val y: Float, val ancho: Float, val alto: Float)

/**
 * Dibuja las obras de [GestorObras]: el edificio que se arma por bloques, la grúa, los trabajadores
 * y la barra de progreso. Todo sale del dibujo del propio edificio; solo los trabajadores traen su hoja.
 */
class ObraRenderer : Disposable {

    private class Pieza(
        val textura: Texture,
        val borde: Texture,
        /** Esquina superior izquierda y tamaño, como fracción del dibujo completo. */
        val u: Float, val v: Float, val du: Float, val dv: Float,
        /** Tierra u obra negra que queda a la vista mientras se remodela la zona. */
        val tierra: Texture? = null
    )

    private class Visual(
        val plano: PlanoObra,
        val nombre: String,
        /** Dibujo del nivel que se está construyendo. */
        val nueva: Texture,
        /** Dibujo del nivel anterior (solo en mejoras). */
        val anterior: Texture?,
        val terreno: Texture?,
        val piezas: Map<Int, Pieza>,
        /** Solo al remodelar: lo que queda fuera de las zonas y las zonas del nivel anterior. */
        val terrenoViejo: Texture? = null,
        val piezasViejas: Map<Int, Pieza> = emptyMap()
    ) {
        /** La grúa de la obra. Al remodelar se recorre y se alza para librar las piezas de ambos niveles. */
        val grua: MedidasGrua = (piezas.values + piezasViejas.values).let { todas ->
            val base = plano.grua
            if (piezasViejas.isEmpty() || todas.isEmpty()) return@let base
            val izquierda = todas.minOf { (it.u - plano.origenU) / plano.pasoU }
            val derecha = todas.maxOf { (it.u + it.du - plano.origenU) / plano.pasoU }
            val arriba = todas.minOf { (it.v - plano.origenV) / plano.pasoV }
            val x = max(base.x, min(derecha + 30f, (1f - plano.origenU) / plano.pasoU))
            // La orilla derecha del terreno sube en diagonal
            val y = base.y - (x - base.x) * 0.5f
            MedidasGrua(x, y, min(base.alturaPluma, arriba - 110f), x - min(izquierda, x - base.largo + 40f) + 40f)
        }
    }

    private val visuales = mutableMapOf<String, Visual>()
    private val propias = mutableListOf<Texture>()
    private val texturasPorObra = mutableMapOf<String, List<Texture>>()

    private val blanco: Texture by lazy { crearTextura(1, 1) { it.setColor(Color.WHITE); it.fill() } }
    private val circulo: Texture by lazy { crearTextura(64, 64) { it.setColor(Color.WHITE); it.fillCircle(32, 32, 31) } }
    private val trabajadores: Texture by lazy {
        Texture("Construccion/trabajadores.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            propias.add(this)
        }
    }
    private val regionBlanca: TextureRegion by lazy { TextureRegion(blanco) }
    /** La letra pixelada del juego, blanca con contorno negro. */
    private val fuente: BitmapFont by lazy {
        val generador = FreeTypeFontGenerator("font.ttf".toInternalFile())
        val parametros = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = TAMANO_FUENTE
            color = Color.WHITE
            borderColor = Color.BLACK
            borderWidth = TAMANO_FUENTE * 3f / TAMANO_TEXTO
            minFilter = Texture.TextureFilter.Linear
            magFilter = Texture.TextureFilter.Linear
        }
        generador.generateFont(parametros).also {
            it.setUseIntegerPositions(false)
            generador.dispose()
        }
    }
    private var fuenteCreada = false
    private val vertices = FloatArray(20)
    private val medidaTexto = GlyphLayout()

    // ── Preparación ──────────────────────────────────────────────────

    /**
     * Arranca la obra de una propiedad recién comprada o mejorada.
     * Si el edificio todavía no tiene dibujo o plano, aparece terminado como antes.
     */
    fun iniciar(propiedad: Propiedad, nueva: Texture?, anterior: Texture?, nivel: Int = propiedad.nivel) {
        val plano = PlanosDeObra.para(propiedad.texturePrefix) ?: return
        if (nueva == null) return
        val esMejora = nivel > 1
        liberar(propiedad.id)
        try {
            val creadas = mutableListOf<Texture>()
            texturasPorObra[propiedad.id] = creadas
            val nombre = if (propiedad.id == "escom_hitbox") "ESCOM" else propiedad.nombre
            val prefijo = propiedad.texturePrefix
            val ruta = "Mapa/Edificios/${prefijo}lvl${nivel}.png"
            val mejora = if (esMejora && anterior != null) PlanosDeMejora.para(prefijo, nivel) else null

            visuales[propiedad.id] = if (mejora != null) {
                val rutaVieja = "Mapa/Edificios/${prefijo}lvl${nivel - 1}.png"
                val (fuera, zonas) = remodelacion(ruta, mejora, creadas)
                val (fueraVieja, zonasViejas) = remodelacion(rutaVieja, mejora, creadas)
                Visual(plano, nombre, nueva, anterior, fuera, zonas, fueraVieja, zonasViejas)
            } else {
                val bloques = if (esMejora) plano.bloquesDeMejora else (1..plano.numBloques).toList()
                val (terreno, piezas) = recortar(
                    ruta, plano::mapaDeBloques, plano.numBloques, bloques, !esMejora, false, creadas
                )
                Visual(plano, nombre, nueva, if (esMejora) anterior else null, terreno, piezas)
            }
            GestorObras.iniciar(propiedad.id, plano, esMejora, mejora)
        } catch (e: Exception) {
            Gdx.app.error("OBRA", "No se pudo animar ${propiedad.nombre}: ${e.message}")
            liberar(propiedad.id)
        }
    }

    private fun remodelacion(ruta: String, mejora: PlanoMejora, creadas: MutableList<Texture>) =
        recortar(
            ruta, mejora::mapaDeZonas, mejora.zonas.size, (1..mejora.zonas.size).toList(), true, true, creadas,
            conTierra = true
        )

    /**
     * Separa el dibujo en una textura por bloque (y el resto, o terreno) usando un mapa de pixeles.
     * Con [solapar] cada recorte toma un pixel de sus vecinos para que no se noten las uniones.
     */
    private fun recortar(
        ruta: String,
        mapear: (Int, Int) -> ByteArray,
        numBloques: Int,
        bloques: List<Int>,
        conTerreno: Boolean,
        solapar: Boolean,
        creadas: MutableList<Texture>,
        conTierra: Boolean = false
    ): Pair<Texture?, Map<Int, Pieza>> {
        val original = Pixmap(ruta.toInternalFile())
        val ancho = original.width
        val alto = original.height
        val rgba = Pixmap(ancho, alto, Pixmap.Format.RGBA8888)
        rgba.blending = Pixmap.Blending.None
        rgba.drawPixmap(original, 0, 0)
        original.dispose()

        val pixeles = ByteArray(ancho * alto * 4)
        rgba.pixels.position(0)
        rgba.pixels.get(pixeles)
        rgba.pixels.position(0)
        rgba.dispose()

        val mapa = mapear(ancho, alto)
        val total = numBloques + 1
        fun toca(i: Int, b: Int): Boolean {
            if (mapa[i].toInt() == b) return true
            if (!solapar) return false
            return (i % ancho > 0 && mapa[i - 1].toInt() == b) ||
                (i % ancho < ancho - 1 && mapa[i + 1].toInt() == b) ||
                (i >= ancho && mapa[i - ancho].toInt() == b) ||
                (i < ancho * (alto - 1) && mapa[i + ancho].toInt() == b)
        }
        val izq = IntArray(total) { ancho }
        val der = IntArray(total) { -1 }
        val arr = IntArray(total) { alto }
        val aba = IntArray(total) { -1 }
        for (y in 0 until alto) for (x in 0 until ancho) {
            val i = y * ancho + x
            val b = mapa[i].toInt()
            if (b == 0 || (pixeles[i * 4 + 3].toInt() and 0xFF) < 20) continue
            if (x < izq[b]) izq[b] = x
            if (x > der[b]) der[b] = x
            if (y < arr[b]) arr[b] = y
            if (y > aba[b]) aba[b] = y
        }

        val enSuelo = if (conTierra) suelo(pixeles, ancho, alto) else null
        val piezas = mutableMapOf<Int, Pieza>()
        val margen = 4
        for (b in bloques) {
            if (der[b] < 0) continue
            val x0 = max(0, izq[b] - margen)
            val y0 = max(0, arr[b] - margen)
            val w = min(ancho, der[b] + margen + 1) - x0
            val h = min(alto, aba[b] + margen + 1) - y0
            val cuerpo = ByteArray(w * h * 4)
            val borde = ByteArray(w * h * 4)
            fun dentro(x: Int, y: Int) = x in 0 until ancho && y in 0 until alto &&
                mapa[y * ancho + x].toInt() == b && (pixeles[(y * ancho + x) * 4 + 3].toInt() and 0xFF) > 100

            for (y in 0 until h) for (x in 0 until w) {
                val i = (y0 + y) * ancho + x0 + x
                if (!toca(i, b)) continue
                pixeles.copyInto(cuerpo, (y * w + x) * 4, i * 4, i * 4 + 4)
                val gx = x0 + x
                val gy = y0 + y
                if (dentro(gx, gy) && !(dentro(gx - 1, gy) && dentro(gx + 1, gy) && dentro(gx, gy - 1) && dentro(gx, gy + 1))) {
                    for (oy in -3..3) for (ox in -3..3) {
                        val px = x + ox
                        val py = y + oy
                        if (px in 0 until w && py in 0 until h && !dentro(x0 + px, y0 + py)) {
                            val d = (py * w + px) * 4
                            borde[d] = -1; borde[d + 1] = -1; borde[d + 2] = -1; borde[d + 3] = -1
                        }
                    }
                }
            }
            val tierra = enSuelo?.let { dentroDelTerreno ->
                val datos = ByteArray(w * h * 4)
                for (y in 0 until h) for (x in 0 until w) {
                    val i = (y0 + y) * ancho + x0 + x
                    if (!toca(i, b)) continue
                    // En el suelo queda tierra; en lo alto, la obra negra de lo que se quitó
                    val tonos = when {
                        dentroDelTerreno(x0 + x, y0 + y) -> TONOS_TIERRA
                        (pixeles[i * 4 + 3].toInt() and 0xFF) > 100 -> TONOS_OBRA_NEGRA
                        else -> continue
                    }
                    // Grano fijo en cuadritos de 4 pixeles para que no se vea plano
                    val grano = (((x0 + x) / 4 * 73856093) xor ((y0 + y) / 4 * 19349663)).ushr(3) % tonos.size
                    val tono = tonos[grano]
                    val d = (y * w + x) * 4
                    datos[d] = (tono shr 16).toByte()
                    datos[d + 1] = (tono shr 8).toByte()
                    datos[d + 2] = tono.toByte()
                    datos[d + 3] = -1
                }
                texturaDe(datos, w, h).also { creadas.add(it) }
            }
            piezas[b] = Pieza(
                textura = texturaDe(cuerpo, w, h).also { creadas.add(it) },
                borde = texturaDe(borde, w, h).also { creadas.add(it) },
                u = x0.toFloat() / ancho, v = y0.toFloat() / alto,
                du = w.toFloat() / ancho, dv = h.toFloat() / alto,
                tierra = tierra
            )
        }

        val terreno = if (!conTerreno) null else {
            val resto = pixeles.copyOf()
            for (i in mapa.indices) if (!toca(i, 0)) resto[i * 4 + 3] = 0
            texturaDe(resto, ancho, alto).also { creadas.add(it) }
        }
        return terreno to piezas
    }

    /**
     * El rombo del terreno sobre el que está dibujado un edificio, deducido de sus esquinas
     * izquierda, derecha e inferior (la de atrás es la que completa el paralelogramo).
     */
    private fun suelo(pixeles: ByteArray, ancho: Int, alto: Int): (Int, Int) -> Boolean {
        fun opaco(x: Int, y: Int) = (pixeles[(y * ancho + x) * 4 + 3].toInt() and 0xFF) > 100
        val columnas = (0 until ancho).filter { x -> (0 until alto).any { opaco(x, it) } }
        val izq = columnas.first()
        val der = columnas.last()
        fun arriba(x: Int) = (0 until alto).first { opaco(x, it) }
        fun abajo(x: Int) = (alto - 1 downTo 0).first { opaco(x, it) }
        val yIzq = arriba(izq).toFloat()
        val yDer = arriba(der).toFloat()
        // El canto de tierra mide lo mismo que la columna de la orilla
        val canto = abajo(izq) - yIzq
        val xAbajo = columnas.maxByOrNull { abajo(it) } ?: (ancho / 2)
        val yAbajo = abajo(xAbajo) - canto
        val xAtras = (izq + der - xAbajo).toFloat()
        val yAtras = yIzq + yDer - yAbajo
        val xs = floatArrayOf(izq.toFloat(), xAtras, der.toFloat(), xAbajo.toFloat())
        val ys = floatArrayOf(yIzq, yAtras, yDer, yAbajo)
        return { x, y ->
            var dentro = false
            var j = 3
            for (i in 0 until 4) {
                if ((ys[i] > y) != (ys[j] > y) && x < xs[i] + (y - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i])) {
                    dentro = !dentro
                }
                j = i
            }
            dentro
        }
    }

    private fun texturaDe(datos: ByteArray, ancho: Int, alto: Int): Texture {
        val pixmap = Pixmap(ancho, alto, Pixmap.Format.RGBA8888)
        pixmap.pixels.position(0)
        pixmap.pixels.put(datos)
        pixmap.pixels.position(0)
        return texturaAdministrada(pixmap)
    }

    private fun crearTextura(ancho: Int, alto: Int, pintar: (Pixmap) -> Unit): Texture {
        val pixmap = Pixmap(ancho, alto, Pixmap.Format.RGBA8888)
        pintar(pixmap)
        return texturaAdministrada(pixmap).also { propias.add(it) }
    }

    /** Textura que libGDX puede volver a cargar si Android pierde el contexto gráfico. */
    private fun texturaAdministrada(pixmap: Pixmap) =
        Texture(PixmapTextureData(pixmap, null, false, false, true)).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }

    // ── Dibujo ───────────────────────────────────────────────────────

    fun tieneObra(propiedadId: String): Boolean =
        propiedadId in visuales && GestorObras.obra(propiedadId) != null

    /** El edificio a medio armar. Va en la misma pasada que los demás edificios. */
    fun dibujarEdificio(batch: Batch, propiedadId: String, area: AreaEdificio) {
        val visual = visuales[propiedadId] ?: return
        val obra = GestorObras.obra(propiedadId) ?: return

        if (obra.remodela) {
            dibujarRemodelacion(batch, visual, obra, area)
            return
        }
        if (obra.esMejora) {
            (visual.anterior ?: visual.nueva).let { batch.draw(it, area.x, area.y, area.ancho, area.alto) }
        } else {
            dibujarFantasma(batch, visual.nueva, area)
            visual.terreno?.let {
                batch.setColor(1f, 1f, 1f, obra.terreno)
                batch.draw(it, area.x, area.y, area.ancho, area.alto)
                batch.color = Color.WHITE
            }
        }
        // Los bloques ya colocados, en el orden de atrás hacia adelante del plano
        obra.bloques.take(obra.colocados).forEach { b ->
            visual.piezas[b]?.let { dibujarPieza(batch, it.textura, it, area, 0f, 0f) }
        }
    }

    /** Una mejora: lo que no se toca cambia poco a poco y cada zona muestra lo viejo, lo que quedó al quitarlo o ya lo nuevo. */
    private fun dibujarRemodelacion(batch: Batch, visual: Visual, obra: ObraEnCurso, area: AreaEdificio) {
        val avance = obra.progreso
        listOf(visual.terrenoViejo to 2f * (1f - avance), visual.terreno to 2f * avance).forEach { (textura, alfa) ->
            if (textura != null && alfa > 0f) {
                batch.setColor(1f, 1f, 1f, alfa.coerceAtMost(1f))
                batch.draw(textura, area.x, area.y, area.ancho, area.alto)
            }
        }
        batch.color = Color.WHITE
        obra.bloques.forEachIndexed { i, zona ->
            when {
                i < obra.colocados -> visual.piezas[zona]?.let { dibujarPieza(batch, it.textura, it, area, 0f, 0f) }
                // La zona en turno queda en obra: la grúa se lleva lo viejo y baja lo nuevo en dibujarRemodelado
                i == obra.indiceActual -> visual.piezasViejas[zona]?.let { p ->
                    val enganchando = obra.avanceBloque < ObraEnCurso.RETIRO * 0.3f
                    val textura = if (enganchando) p.textura else p.tierra
                    textura?.let { dibujarPieza(batch, it, p, area, 0f, 0f) }
                }
                else -> visual.piezasViejas[zona]?.let { dibujarPieza(batch, it.textura, it, area, 0f, 0f) }
            }
        }
    }

    /** La grúa trabaja la zona en turno: primero se lleva lo viejo y después baja lo nuevo. */
    private fun dibujarRemodelado(l: Lienzo, visual: Visual, obra: ObraEnCurso, area: AreaEdificio) {
        val plano = l.plano
        val batch = l.batch
        val grua = visual.grua

        fun izquierdaDe(p: Pieza) = (p.u - plano.origenU) / plano.pasoU
        fun anchoDe(p: Pieza) = p.du / plano.pasoU
        fun arribaDe(p: Pieza) = (p.v - plano.origenV) / plano.pasoV
        fun centroDe(p: Pieza) = izquierdaDe(p) + anchoDe(p) / 2f
        /** Cuánto sube una pieza hasta quedar justo bajo la pluma, y cuánto se recorre hacia la grúa. */
        fun alturaDe(p: Pieza) = max(60f, arribaDe(p) - (grua.plumaEn(centroDe(p)) + 55f))
        fun recorridoDe(p: Pieza) = (grua.x - 130f - centroDe(p)).coerceIn(0f, 150f)

        fun polvoBajo(p: Pieza, q: Float) {
            val abajo = (p.v + p.dv - plano.origenV) / plano.pasoV
            val alto = p.dv / plano.pasoV
            polvo.a = (0.86f * (1f - q)).coerceIn(0f, 1f)
            for (j in 0..10) {
                val f = j / 10f
                val radio = 8f + q * 18f + (j % 3) * 3f
                // La base de una zona isométrica baja hacia el centro
                val y = abajo - alto * 0.22f * kotlin.math.abs(f - 0.5f) * 2f - q * 8f
                l.disco(Punto(izquierdaDe(p) + anchoDe(p) * (0.08f + 0.84f * f), y), radio * 2f, radio * 1.2f, polvo)
            }
        }

        fun cable(ganchoX: Float, gancho: Punto) {
            l.linea(Punto(ganchoX, grua.plumaEn(ganchoX) + 9f), gancho, 4f, CONTORNO)
            l.disco(gancho, 14f, 14f, AMARILLO)
        }

        /** Cuelga la pieza del gancho y la dibuja desplazada [dx] y [subida] pixeles de diseño. */
        fun cargar(p: Pieza, dx: Float, subida: Float, alfa: Float, r: Float, g: Float, b: Float) {
            batch.setColor(1f, 1f, 1f, alfa)
            dibujarPieza(batch, p.textura, p, area, dx * plano.pasoU, subida * plano.pasoV)
            batch.setColor(r, g, b, alfa)
            dibujarPieza(batch, p.borde, p, area, dx * plano.pasoU, subida * plano.pasoV)
            batch.color = Color.WHITE
            val x = centroDe(p) + dx
            val gancho = Punto(x, arribaDe(p) - subida - 34f)
            listOf(0.22f, 0.5f, 0.78f).forEach { f ->
                l.linea(gancho, Punto(izquierdaDe(p) + anchoDe(p) * f + dx, arribaDe(p) - subida + 30f), 2f, CONTORNO)
            }
            cable(x, gancho)
        }

        val indice = obra.indiceActual
        val zona = if (indice >= 0) obra.bloques[indice] else null
        val vieja = zona?.let { visual.piezasViejas[it] }
        val nueva = zona?.let { visual.piezas[it] }
        val u = obra.avanceBloque
        val reposo = grua.x - 120f
        // En una mejora larga la carga se mece, y arranca a paso parejo para que nunca parezca detenida
        val vaiven = if (obra.continua) sin(obra.reloj * 1.7f) * 7f else 0f
        fun arranque(t: Float) = if (obra.continua) t else t * t

        // Dónde está el carro de la grúa en cada momento
        val enganche = 0.3f
        val retiro = u / ObraEnCurso.RETIRO
        val llevando = ((retiro - enganche) / (1f - enganche)).coerceIn(0f, 1f)
        val bajando = ((u - ObraEnCurso.RETIRO) / (ObraEnCurso.ENCAJE - ObraEnCurso.RETIRO)).coerceIn(0f, 1f)
        val soltando = ((u - ObraEnCurso.ENCAJE) / (1f - ObraEnCurso.ENCAJE)).coerceIn(0f, 1f)
        val siguiente = obra.bloques.getOrNull(indice + 1)?.let { visual.piezasViejas[it] }
        val ganchoX = when {
            vieja == null || nueva == null -> reposo
            u < ObraEnCurso.RETIRO -> centroDe(vieja) + recorridoDe(vieja) * arranque(llevando) + vaiven * llevando
            u < ObraEnCurso.ENCAJE -> centroDe(nueva) + recorridoDe(nueva) * (1f - suave(bajando / 0.45f)) + vaiven * (1f - bajando)
            else -> centroDe(nueva) + ((siguiente?.let { centroDe(it) } ?: reposo) - centroDe(nueva)) * suave(soltando)
        }

        val balanceo = if (obra.esperando) sin(obra.reloj * 1.3f) * 26f else 0f
        if (obra.montaje > 0f) dibujarGrua(l, grua, obra.montaje, ganchoX + balanceo)
        if (vieja == null || nueva == null) return
        if (obra.esperando) {
            cable(ganchoX + balanceo, Punto(ganchoX + balanceo, grua.plumaEn(ganchoX) + 60f))
            return
        }

        if (u < ObraEnCurso.RETIRO) {
            if (retiro < enganche) {
                // El gancho baja hasta lo que se va a quitar
                val desde = grua.plumaEn(ganchoX) + 30f
                val hasta = arribaDe(vieja) - 34f
                batch.setColor(0.95f, 0.45f, 0.15f, 1f)
                dibujarPieza(batch, vieja.borde, vieja, area, 0f, 0f)
                batch.color = Color.WHITE
                cable(ganchoX, Punto(ganchoX, desde + (hasta - desde) * suave(retiro / enganche)))
            } else {
                if (!obra.continua) polvoBajo(vieja, llevando)
                // El polvo va a su ritmo aunque la grúa trabaje despacio: dos nubes al desprender la zona
                else if (llevando < 0.5f) {
                    polvoBajo(vieja, (obra.reloj * 1.4f) % 1f)
                    polvoBajo(vieja, (obra.reloj * 1.4f + 0.5f) % 1f)
                }
                cargar(
                    vieja, recorridoDe(vieja) * arranque(llevando) + vaiven * llevando, alturaDe(vieja) * arranque(llevando),
                    ((1f - llevando) / 0.45f).coerceIn(0f, 1f), 0.95f, 0.45f, 0.15f
                )
            }
        } else if (u < ObraEnCurso.ENCAJE) {
            batch.setColor(1f, 0.9f, 0.35f, 1f)
            dibujarPieza(batch, nueva.borde, nueva, area, 0f, 0f)
            cargar(
                nueva, recorridoDe(nueva) * (1f - suave(bajando / 0.45f)) + vaiven * (1f - bajando),
                alturaDe(nueva) * (1f - suave((bajando - 0.35f) / 0.65f)),
                (bajando / 0.3f).coerceIn(0f, 1f), 0.16f, 0.12f, 0.1f
            )
        } else {
            polvoBajo(nueva, soltando)
        }
    }

    /** Grúa, bloque en el aire, polvo, trabajadores y barra: se dibujan encima de todos los edificios. */
    fun dibujarEfectos(batch: Batch, propiedadId: String, area: AreaEdificio) {
        val visual = visuales[propiedadId] ?: return
        val obra = GestorObras.obra(propiedadId) ?: return
        val lienzo = Lienzo(batch, visual.plano, area)
        val plano = visual.plano
        val grua = plano.grua

        if (obra.remodela) {
            dibujarRemodelado(lienzo, visual, obra, area)
            dibujarCierre(lienzo, visual, obra)
            return
        }

        val indice = obra.indiceActual
        val bloque = if (indice >= 0) obra.bloques[indice] else null
        val pieza = bloque?.let { visual.piezas[it] }
        val u = obra.avanceBloque
        val enVuelo = pieza != null && u < ObraEnCurso.ENCAJE

        var ganchoX = grua.x - 120f
        var dx = 0f
        var subida = 0f
        var izquierda = 0f
        var arriba = 0f
        var derecha = 0f
        if (pieza != null) {
            izquierda = (pieza.u - plano.origenU) / plano.pasoU
            derecha = izquierda + pieza.du / plano.pasoU
            arriba = (pieza.v - plano.origenV) / plano.pasoV
            val centro = (izquierda + derecha) / 2f
            if (obra.esMejora) {
                subida = 220f * (1f - suave(u / ObraEnCurso.ENCAJE))
            } else {
                val alturaMaxima = max(60f, arriba - (grua.plumaEn(centro) + 55f))
                dx = (1f - suave(u / 0.3f)) * (grua.x - 130f - centro).coerceIn(0f, 150f)
                subida = alturaMaxima * (1f - suave((u - 0.3f) / 0.48f))
                if (obra.esperando) {
                    dx += sin(obra.reloj * 1.3f) * 14f
                    subida += sin(obra.reloj * 2.1f) * 6f
                }
                ganchoX = centro + dx
            }
        }

        if (!obra.esMejora && obra.montaje > 0f) dibujarGrua(lienzo, grua, obra.montaje, ganchoX)

        if (enVuelo) {
            batch.setColor(1f, 0.9f, 0.35f, 1f)
            dibujarPieza(batch, pieza.borde, pieza, area, 0f, 0f)
            val alfa = if (obra.esMejora) (u / 0.2f).coerceIn(0f, 1f) else 1f
            batch.setColor(1f, 1f, 1f, alfa)
            dibujarPieza(batch, pieza.textura, pieza, area, dx * plano.pasoU, subida * plano.pasoV)
            batch.setColor(0.16f, 0.12f, 0.1f, alfa)
            dibujarPieza(batch, pieza.borde, pieza, area, dx * plano.pasoU, subida * plano.pasoV)
            batch.color = Color.WHITE
            if (!obra.esMejora) {
                val gancho = Punto(ganchoX, arriba - subida - 34f)
                lienzo.linea(Punto(ganchoX, grua.plumaEn(ganchoX) + 9f), gancho, 4f, CONTORNO)
                val ancho = derecha - izquierda
                listOf(0.22f, 0.5f, 0.78f).forEach { f ->
                    lienzo.linea(gancho, Punto(izquierda + ancho * f + dx, arriba - subida + 30f), 2f, CONTORNO)
                }
                lienzo.disco(gancho, 14f, 14f, AMARILLO)
            }
        } else if (bloque != null && pieza != null) {
            dibujarPolvo(lienzo, plano, bloque, izquierda, derecha, (u - ObraEnCurso.ENCAJE) / (1f - ObraEnCurso.ENCAJE))
        }

        dibujarCierre(lienzo, visual, obra)
    }

    private fun dibujarCierre(l: Lienzo, visual: Visual, obra: ObraEnCurso) {
        dibujarCuadrilla(l, obra)
        if (obra.colocacionCompleta) dibujarDestellos(l, l.plano, obra.tiempoDeCierre - 0.15f)
        dibujarBarra(l, visual.nombre, obra)
    }

    fun dibujarFantasma(batch: Batch, textura: Texture, area: AreaEdificio, opacidad: Float = 1f) {
        val shader = shaderFantasma
        if (shader != null) {
            batch.shader = shader
            batch.setColor(1f, 1f, 1f, opacidad)
            batch.draw(textura, area.x, area.y, area.ancho, area.alto)
            batch.color = Color.WHITE
            batch.shader = null
        } else {
            // Sin shader: un tinte azulado translúcido
            batch.setColor(FANTASMA.r, FANTASMA.g, FANTASMA.b, FANTASMA.a * opacidad)
            batch.draw(textura, area.x, area.y, area.ancho, area.alto)
            batch.color = Color.WHITE
        }
    }

    /** Aclara el dibujo hacia azul y lo hace translúcido. */
    private val shaderFantasma: ShaderProgram? by lazy {
        try {
            ShaderProgram(VERTICES_FANTASMA, FRAGMENTOS_FANTASMA).takeIf {
                if (!it.isCompiled) Gdx.app.error("OBRA", "Shader fantasma: ${it.log}")
                it.isCompiled
            }
        } catch (e: Exception) {
            Gdx.app.error("OBRA", "Shader fantasma no disponible: ${e.message}")
            null
        }
    }

    /** Dibuja una pieza en su lugar, desplazada [dx] y [subida] en fracción del ancho y alto del dibujo. */
    private fun dibujarPieza(batch: Batch, textura: Texture, p: Pieza, area: AreaEdificio, dx: Float, subida: Float) {
        batch.draw(
            textura,
            area.x + (p.u + dx) * area.ancho,
            area.y + (1f - p.v - p.dv + subida) * area.alto,
            p.du * area.ancho,
            p.dv * area.alto
        )
    }

    private fun dibujarGrua(l: Lienzo, g: MedidasGrua, montaje: Float, ganchoX: Float) {
        val tope = g.alturaPluma
        val alturaTotal = g.y - 9f - tope
        val altura = alturaTotal * montaje
        if (altura < 20f) return
        l.caja(g.x, g.y + 16f, 34f, 34f, 16f, CONCRETO_A, CONCRETO_B, CONCRETO_C)

        val patas = listOf(Punto(g.x, g.y), Punto(g.x - 18f, g.y - 9f), Punto(g.x + 18f, g.y - 9f), Punto(g.x, g.y - 18f))
        intArrayOf(3, 1, 2, 0).forEach { i ->
            l.viga(patas[i], patas[i].subir(altura), if (i == 3) 3f else 5f)
        }
        var z = 0f
        while (z < altura - 20f) {
            val z2 = min(altura, z + 34f)
            listOf(1 to 0, 0 to 2).forEach { (a, b) ->
                l.viga(patas[a].subir(z), patas[b].subir(z2), 2f)
                l.viga(patas[a].subir(z2), patas[b].subir(z2), 2f)
            }
            z = z2
        }
        if (montaje < 0.98f) return

        val punta = Punto(g.x - g.largo, g.plumaEn(g.x - g.largo))
        val cola = Punto(g.x + 110f, tope + 42f)
        val cima = Punto(g.x, tope - 62f)
        fun enPluma(f: Float) = Punto(cola.x + (punta.x - cola.x) * f, cola.y + (punta.y - cola.y) * f)

        l.viga(Punto(g.x, tope), cima, 6f)
        l.viga(cola, punta, 5f)
        l.viga(cola.subir(16f), punta.subir(16f), 3f)
        val tramos = 24
        for (i in 0 until tramos) {
            val medio = enPluma((i + 0.5f) / tramos).subir(16f)
            l.viga(enPluma(i.toFloat() / tramos), medio, 2f)
            l.viga(medio, enPluma((i + 1f) / tramos), 2f)
        }
        l.linea(cima, punta.subir(16f), 2f, CONTORNO)
        l.linea(cima, cola.subir(16f), 2f, CONTORNO)
        l.caja(cola.x - 6f, cola.y + 40f, 20f, 30f, 34f, PESA_A, PESA_B, PESA_C)
        l.caja(g.x + 8f, tope + 40f, 26f, 22f, 30f, CABINA_A, CABINA_B, CABINA_C)
        l.caja(ganchoX, g.plumaEn(ganchoX) + 9f, 10f, 10f, 8f, PESA_A, PESA_B, PESA_C)
    }

    private fun dibujarPolvo(l: Lienzo, plano: PlanoObra, bloque: Int, izquierda: Float, derecha: Float, q: Float) {
        val parte = plano.parteDe(bloque)
        val anteriores = plano.partes.takeWhile { it !== parte }.sumOf { it.numBloques }
        val piso = bloque - anteriores - 1
        val corte = if (piso == 0) 0f else parte.cortes[piso - 1]
        polvo.a = (0.86f * (1f - q)).coerceIn(0f, 1f)
        for (j in 0..12) {
            val x = izquierda + (derecha - izquierda) * j / 12f
            val radio = 7f + q * 17f + (j % 3) * 3f
            l.disco(Punto(x, parte.baseEn(x) - corte - q * 8f), radio * 2f, radio * 1.2f, polvo)
        }
    }

    private fun dibujarCuadrilla(l: Lienzo, obra: ObraEnCurso) {
        val t = obra.reloj
        val visible = obra.tiempo > obra.preparacion * 0.65f && (!obra.colocacionCompleta || obra.tiempoDeCierre < 0.3f)
        if (!visible) return
        val c = l.plano.cuadrilla
        trabajador(l, c.carpintero, CARPINTERO, t, 0.2f, false)
        trabajador(l, c.ingeniera, INGENIERA, t, 0.4f, false)
        // Una mejora larga también lleva a quien acarrea material, para que la obra se vea activa
        if (obra.esMejora && !obra.continua) return
        if (!obra.esMejora) trabajador(l, c.capataz, CAPATAZ, t, 2.2f, true)
        val v = (sin(t * 1.4f) + 1f) / 2f
        val cargador = Punto(
            c.cargadorDesde.x + (c.cargadorHasta.x - c.cargadorDesde.x) * v,
            c.cargadorDesde.y + (c.cargadorHasta.y - c.cargadorDesde.y) * v
        )
        trabajador(l, cargador, CARGADOR, t, 1.5f, cos(t * 1.4f) < 0f)
    }

    private fun trabajador(l: Lienzo, pies: Punto, fila: Int, t: Float, fase: Float, volteado: Boolean) {
        val vuelta = ((t * 10f + fase) / MathUtils.PI2) % 1f
        val cuadro = (vuelta * CUADROS).toInt().coerceIn(0, CUADROS - 1)
        // La hoja mide 120 x 100 unidades por cuadro, con los pies en (60, 86); la escala sale de la gente del dibujo
        val unidad = l.plano.altoPersona / 56f
        val ancho = 120f * unidad * l.escalaX
        val alto = 100f * unidad * l.escalaY
        l.batch.draw(
            trabajadores,
            l.x(pies.x) - ancho / 2f, l.y(pies.y) - alto * 14f / 100f, ancho, alto,
            cuadro * CUADRO_ANCHO, fila * CUADRO_ALTO, CUADRO_ANCHO, CUADRO_ALTO,
            volteado, false
        )
    }

    private fun dibujarDestellos(l: Lienzo, plano: PlanoObra, q: Float) {
        if (q < 0f) return
        val tam = 10f * (1f - q)
        if (tam <= 0.5f) return
        val centroX = (plano.partes.minOf { it.minX } + plano.partes.maxOf { it.maxX }) / 2f
        val centroY = plano.partes.map { it.baseEn(centroX) }.average().toFloat() - 60f
        val radio = 90f + q * 430f
        for (i in 0 until 30) {
            val a = i / 30f * MathUtils.PI2
            val p = Punto(centroX + cos(a) * radio, centroY + sin(a) * radio * 0.55f)
            l.cuad(Punto(p.x, p.y - tam * 1.8f), Punto(p.x + tam, p.y), Punto(p.x, p.y + tam * 1.8f), Punto(p.x - tam, p.y), DESTELLO)
        }
    }

    /** Texto y barra de progreso centrados debajo del terreno. */
    private fun dibujarBarra(l: Lienzo, nombre: String, obra: ObraEnCurso) {
        val base = l.plano.altoDiseno
        l.redondeado(300f, base + 33f, 440f, 30f, 10f, CONTORNO)
        l.redondeado(303f, base + 36f, 434f, 24f, 8f, FONDO_BARRA)
        if (obra.progreso > 0.02f) {
            val relleno = if (obra.colocacionCompleta) VERDE else AMARILLO
            l.redondeado(305f, base + 38f, 430f * obra.progreso, 20f, 7f, relleno)
        }

        val texto = when {
            obra.colocacionCompleta -> "¡Obra terminada!"
            obra.esMejora           -> "Mejorando $nombre..."
            else                    -> "Construyendo $nombre..."
        }.let { base ->
            val falta = obra.restante
            if (falta == null || obra.colocacionCompleta) base else "$base ${TiemposDeObra.texto(falta)}"
        }
        fuenteCreada = true
        fuente.data.setScale(TAMANO_TEXTO / TAMANO_FUENTE * l.escalaX)
        medidaTexto.setText(fuente, texto)
        fuente.draw(l.batch, medidaTexto, l.x(520f) - medidaTexto.width / 2f, l.y(base + 9f) + medidaTexto.height / 2f)
    }

    // ── Limpieza ─────────────────────────────────────────────────────

    /** Suelta las texturas de una obra que ya terminó. */
    fun liberar(propiedadId: String) {
        visuales.remove(propiedadId)
        texturasPorObra.remove(propiedadId)?.forEach { descartar(it) }
    }

    /** Suelta todas las obras (al salir de la partida o cargar otra). */
    fun limpiar() = visuales.keys.toList().forEach { liberar(it) }

    private fun descartar(textura: Texture) {
        val datos = textura.textureData
        textura.dispose()
        if (datos is PixmapTextureData) datos.consumePixmap().dispose()
    }

    override fun dispose() {
        limpiar()
        propias.forEach { descartar(it) }
        propias.clear()
        shaderFantasma?.dispose()
        if (fuenteCreada) fuente.dispose()
    }

    private fun suave(t: Float): Float {
        val u = t.coerceIn(0f, 1f)
        return u * u * (3f - 2f * u)
    }

    private fun Punto.subir(z: Float) = Punto(x, y - z)

    /** Dibuja figuras usando pixeles de diseño del plano (con la Y hacia abajo). */
    private inner class Lienzo(val batch: Batch, val plano: PlanoObra, val area: AreaEdificio) {
        val escalaX = plano.pasoU * area.ancho
        val escalaY = plano.pasoV * area.alto

        fun x(px: Float) = area.x + (plano.origenU + px * plano.pasoU) * area.ancho
        fun y(py: Float) = area.y + (1f - plano.origenV - py * plano.pasoV) * area.alto

        fun linea(a: Punto, b: Punto, grosor: Float, color: Color) {
            val x1 = x(a.x)
            val y1 = y(a.y)
            val largo = hypot(x(b.x) - x1, y(b.y) - y1)
            val g = grosor * escalaX
            batch.color = color
            batch.draw(
                regionBlanca, x1, y1 - g / 2f, 0f, g / 2f, largo, g, 1f, 1f,
                MathUtils.atan2(y(b.y) - y1, x(b.x) - x1) * MathUtils.radiansToDegrees
            )
            batch.color = Color.WHITE
        }

        fun viga(a: Punto, b: Punto, grosor: Float) {
            linea(a, b, grosor + 3f, CONTORNO)
            linea(a, b, grosor, AMARILLO)
        }

        fun disco(centro: Punto, ancho: Float, alto: Float, color: Color) {
            val w = ancho * escalaX
            val h = alto * escalaY
            batch.color = color
            batch.draw(circulo, x(centro.x) - w / 2f, y(centro.y) - h / 2f, w, h)
            batch.color = Color.WHITE
        }

        fun cuad(a: Punto, b: Punto, c: Punto, d: Punto, color: Color) {
            val bits = color.toFloatBits()
            listOf(a, b, c, d).forEachIndexed { i, p ->
                vertices[i * 5] = x(p.x)
                vertices[i * 5 + 1] = y(p.y)
                vertices[i * 5 + 2] = bits
                vertices[i * 5 + 3] = 0f
                vertices[i * 5 + 4] = 0f
            }
            batch.draw(blanco, vertices, 0, vertices.size)
        }

        /** Rectángulo con esquinas redondeadas; ([px], [py]) es la esquina superior izquierda. */
        fun redondeado(px: Float, py: Float, ancho: Float, alto: Float, radio: Float, color: Color) {
            val r = min(radio, min(ancho, alto) / 2f)
            val rx = r * escalaX
            val ry = r * escalaY
            val x0 = x(px)
            val y0 = y(py + alto)
            val w = ancho * escalaX
            val h = alto * escalaY
            batch.color = color
            batch.draw(blanco, x0 + rx, y0, w - rx * 2f, h)
            batch.draw(blanco, x0, y0 + ry, rx, h - ry * 2f)
            batch.draw(blanco, x0 + w - rx, y0 + ry, rx, h - ry * 2f)
            // Un cuarto del círculo en cada esquina (la textura mide 64 x 64)
            batch.draw(circulo, x0, y0 + h - ry, rx, ry, 0, 0, 32, 32, false, false)
            batch.draw(circulo, x0 + w - rx, y0 + h - ry, rx, ry, 32, 0, 32, 32, false, false)
            batch.draw(circulo, x0, y0, rx, ry, 0, 32, 32, 32, false, false)
            batch.draw(circulo, x0 + w - rx, y0, rx, ry, 32, 32, 32, 32, false, false)
            batch.color = Color.WHITE
        }

        /** Caja isométrica: ([px], [py]) es la esquina del frente; [a] va a la izquierda y [b] a la derecha. */
        fun caja(px: Float, py: Float, a: Float, b: Float, h: Float, tapa: Color, izq: Color, der: Color) {
            val f = Punto(px, py)
            val l = Punto(px - a, py - a / 2f)
            val r = Punto(px + b, py - b / 2f)
            val k = Punto(px - a + b, py - a / 2f - b / 2f)
            cara(f, l, l.subir(h), f.subir(h), izq)
            cara(f, r, r.subir(h), f.subir(h), der)
            cara(f.subir(h), l.subir(h), k.subir(h), r.subir(h), tapa)
        }

        private fun cara(a: Punto, b: Punto, c: Punto, d: Punto, color: Color) {
            cuad(a, b, c, d, color)
            linea(a, b, 1.5f, CONTORNO)
            linea(b, c, 1.5f, CONTORNO)
            linea(c, d, 1.5f, CONTORNO)
            linea(d, a, 1.5f, CONTORNO)
        }
    }

    private companion object {
        const val VERTICES_FANTASMA = """
attribute vec4 a_position;
attribute vec4 a_color;
attribute vec2 a_texCoord0;
uniform mat4 u_projTrans;
varying vec4 v_color;
varying vec2 v_texCoords;
void main() {
    v_color = a_color;
    v_color.a = v_color.a * (255.0 / 254.0);
    v_texCoords = a_texCoord0;
    gl_Position = u_projTrans * a_position;
}
"""
        const val FRAGMENTOS_FANTASMA = """
#ifdef GL_ES
precision mediump float;
#endif
varying vec4 v_color;
varying vec2 v_texCoords;
uniform sampler2D u_texture;
void main() {
    vec4 t = texture2D(u_texture, v_texCoords);
    gl_FragColor = vec4(mix(t.rgb, vec3(0.51, 0.78, 1.0), 0.55), t.a * 0.5) * v_color;
}
"""
        const val CUADROS = 8
        const val TAMANO_FUENTE = 64
        const val TAMANO_TEXTO = 24f
        const val CUADRO_ANCHO = 180
        const val CUADRO_ALTO = 150
        const val CARPINTERO = 0
        const val CARGADOR = 1
        const val INGENIERA = 2
        const val CAPATAZ = 3

        fun rgb(r: Int, g: Int, b: Int, a: Int = 255) = Color(r / 255f, g / 255f, b / 255f, a / 255f)

        val FANTASMA = Color(0.55f, 0.85f, 1f, 0.5f)
        val TONOS_TIERRA = intArrayOf(0x9B7350, 0x936C4B, 0xA37A55, 0x8C6646, 0x9B7350)
        val TONOS_OBRA_NEGRA = intArrayOf(0x9A9690, 0x928E88, 0xA29E97, 0x8B8781, 0x9A9690)
        val CONTORNO = rgb(40, 30, 25)
        val AMARILLO = rgb(255, 198, 40)
        val VERDE = rgb(110, 215, 90)
        val FONDO_BARRA = rgb(30, 30, 40)
        val DESTELLO = rgb(255, 222, 70)
        val CONCRETO_A = rgb(190, 188, 182)
        val CONCRETO_B = rgb(120, 118, 114)
        val CONCRETO_C = rgb(150, 148, 142)
        val PESA_A = rgb(150, 150, 155)
        val PESA_B = rgb(90, 90, 96)
        val PESA_C = rgb(115, 115, 122)
        val CABINA_A = rgb(250, 200, 70)
        val CABINA_B = rgb(190, 135, 20)
        val CABINA_C = rgb(225, 168, 30)
        val polvo = rgb(236, 224, 196)
    }
}
