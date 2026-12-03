package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import ktx.actors.onChange
import ktx.app.clearScreen
import ktx.assets.toInternalFile
import ktx.scene2d.*

class SeleccionPartida(game: Main) : BaseScreen(game) {

    private var pixelFont: BitmapFont? = null

    private val backgroundTexture: Texture by lazy {
        Texture("back_seleccion.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }


    private fun generatePixelFont(size: Int): BitmapFont {
        val fontFile = "font.ttf".toInternalFile()
        return if (fontFile.exists()) {
            val generator = FreeTypeFontGenerator(fontFile)
            val parameter = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
                this.size = size
                color = Color.WHITE
                borderWidth = 2f
                borderColor = Color.valueOf("3e3e54")
                minFilter = Texture.TextureFilter.Nearest
                magFilter = Texture.TextureFilter.Nearest
            }
            val font = generator.generateFont(parameter)
            generator.dispose()
            font
        } else {
            BitmapFont().apply { data.setScale(size / 15f) }
        }
    }

    override fun show() {
        super.show()
        io.moviles.IPN_Tycoon.engine.AudioManager.iniciarMusicaAmbiental()
        pixelFont = generatePixelFont(24)

        val font = pixelFont!!
        val estiloNueva  = EstiloUI.boton(font, EstiloUI.Variante.VERDE)
        val estiloCargar = EstiloUI.boton(font, EstiloUI.Variante.NARANJA)

        stage.actors {
            stack {
                setFillParent(true)

                image(backgroundTexture) {
                    setScaling(Scaling.fill)
                    setAlign(Align.center)
                }

                table {
                    setFillParent(true)
                    center()

                    table {
                        textButton("NUEVA PARTIDA") {
                            style = estiloNueva
                            onChange {
                                GameState.reset(GameState.DINERO_INICIAL_REAL)
                                io.moviles.IPN_Tycoon.rival.RivalState.reset()
                                PropiedadRepository.resetProgress()
                                val screen = game.getScreen<GameScreen>()
                                screen.modoCarga = false
                                game.setScreen<GameScreen>()
                            }
                        }.cell(width = 450f, height = 90f, padBottom = 25f)

                        row()

                        // ← ÚNICO CAMBIO: va a PartidasGuardadas en vez de GameScreen
                        textButton("CARGAR PARTIDA") {
                            style = estiloCargar
                            onChange {
                                game.setScreen<PartidasGuardadas>()
                            }
                        }.cell(width = 450f, height = 90f)
                    }.cell(padTop = 120f)
                }
            }
        }
    }

    override fun render(delta: Float) {
        clearScreen(0f, 0f, 0f, 1f)
        stage.act(delta)
        stage.draw()
    }

    override fun dispose() {
        super.dispose()
        backgroundTexture.dispose()
        pixelFont?.dispose()
    }
}
