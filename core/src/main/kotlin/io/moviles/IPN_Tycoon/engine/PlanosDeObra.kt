package io.moviles.IPN_Tycoon.engine

/**
 * Cortes en bloques de cada edificio, medidos sobre su dibujo de nivel 1.
 * Las coordenadas están en "pixeles de diseño": el dibujo recortado a su parte visible
 * y escalado a 1040 de ancho. La Y crece hacia abajo.
 */
object PlanosDeObra {

    private val planos: Map<String, PlanoObra> = mapOf(
        "escom" to PlanoObra(
            origenU = 0.06179f, origenV = 0.078125f, pasoU = 0.000837932f, pasoV = 0.001536208f,
            altoPersona = 28f, altoDiseno = 596f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(278f, 432f), ingeniera = Punto(437f, 466f), capataz = Punto(592f, 392f),
                cargadorDesde = Punto(275f, 462f), cargadorHasta = Punto(425f, 540f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(529f, 66f, 608f, 26f, 806f, 126f, 806f, 240f, 697f, 296f, 600f, 250f, 532f, 172f),
                    base = floatArrayOf(529f, 200f, 600f, 252f, 697f, 296f, 806f, 240f),
                    cortes = floatArrayOf(48f, 96f)
                ),
                ParteObra(
                    contorno = floatArrayOf(152f, 128f, 292f, 60f, 572f, 204f, 570f, 362f, 435f, 431f, 158f, 295f),
                    base = floatArrayOf(150f, 291f, 158f, 295f, 435f, 431f, 572f, 361f),
                    cortes = floatArrayOf(55f, 110f)
                )
            )
        ),
        "Arquitectura" to PlanoObra(
            origenU = 0.100833f, origenV = 0.017924f, pasoU = 0.000765625f, pasoV = 0.001372293f,
            altoPersona = 55f, altoDiseno = 681f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(230f, 590f), ingeniera = Punto(600f, 548f), capataz = Punto(900f, 500f),
                cargadorDesde = Punto(380f, 625f), cargadorHasta = Punto(470f, 600f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(680f, 100f, 970f, 246f, 970f, 442f, 832f, 500f, 680f, 425f),
                    base = floatArrayOf(680f, 425f, 832f, 500f, 970f, 442f),
                    cortes = floatArrayOf(130f)
                ),
                ParteObra(
                    contorno = floatArrayOf(92f, 208f, 508f, 0f, 688f, 92f, 688f, 225f, 668f, 236f, 668f, 425f, 520f, 500f, 345f, 590f, 310f, 595f, 86f, 468f),
                    base = floatArrayOf(86f, 468f, 320f, 592f, 345f, 590f, 520f, 500f, 690f, 420f),
                    cortes = floatArrayOf(100f, 200f)
                )
            )
        ),
        "Biologicas" to PlanoObra(
            origenU = 0.129167f, origenV = 0.017164f, pasoU = 0.000831731f, pasoV = 0.001489667f,
            altoPersona = 30f, altoDiseno = 612f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(480f, 405f), ingeniera = Punto(760f, 410f), capataz = Punto(330f, 330f),
                cargadorDesde = Punto(430f, 420f), cargadorHasta = Punto(560f, 465f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(430f, 55f, 540f, 25f, 610f, 38f, 660f, 22f, 795f, 95f, 810f, 160f, 780f, 230f, 640f, 250f, 560f, 200f, 470f, 170f),
                    base = floatArrayOf(430f, 200f, 600f, 250f, 700f, 265f, 810f, 200f),
                    cortes = floatArrayOf(80f)
                ),
                ParteObra(
                    contorno = floatArrayOf(752f, 185f, 810f, 157f, 880f, 165f, 915f, 235f, 905f, 320f, 840f, 345f, 760f, 320f),
                    base = floatArrayOf(752f, 300f, 840f, 345f, 915f, 305f),
                    cortes = floatArrayOf(75f)
                ),
                ParteObra(
                    contorno = floatArrayOf(308f, 140f, 330f, 105f, 400f, 92f, 465f, 120f, 480f, 180f, 445f, 200f, 445f, 290f, 380f, 300f, 310f, 230f),
                    base = floatArrayOf(308f, 235f, 400f, 300f, 480f, 255f),
                    cortes = floatArrayOf(75f)
                ),
                ParteObra(
                    contorno = floatArrayOf(438f, 172f, 480f, 180f, 590f, 205f, 600f, 250f, 660f, 238f, 745f, 268f, 750f, 370f, 700f, 415f, 610f, 405f, 580f, 360f, 545f, 375f, 500f, 345f, 438f, 290f),
                    base = floatArrayOf(438f, 290f, 545f, 375f, 660f, 418f, 750f, 375f),
                    cortes = floatArrayOf(75f)
                )
            )
        ),
        "Bioquimica" to PlanoObra(
            origenU = 0.003906f, origenV = 0.033479f, pasoU = 0.000952148f, pasoV = 0.001419214f,
            altoPersona = 32f, altoDiseno = 648f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(280f, 430f), ingeniera = Punto(640f, 450f), capataz = Punto(150f, 360f),
                cargadorDesde = Punto(330f, 470f), cargadorHasta = Punto(470f, 545f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(430f, 45f, 525f, 10f, 608f, 50f, 608f, 170f, 540f, 205f, 472f, 172f, 472f, 75f),
                    base = floatArrayOf(430f, 150f, 540f, 205f, 608f, 170f),
                    cortes = floatArrayOf(75f)
                ),
                ParteObra(
                    contorno = floatArrayOf(233f, 102f, 385f, 28f, 440f, 58f, 472f, 75f, 472f, 180f, 460f, 300f, 330f, 265f, 233f, 190f),
                    base = floatArrayOf(233f, 195f, 345f, 265f, 472f, 200f),
                    cortes = floatArrayOf(90f)
                ),
                ParteObra(
                    contorno = floatArrayOf(127f, 208f, 205f, 164f, 300f, 205f, 300f, 330f, 240f, 368f, 127f, 310f),
                    base = floatArrayOf(127f, 310f, 240f, 368f, 300f, 338f),
                    cortes = floatArrayOf(60f)
                ),
                ParteObra(
                    contorno = floatArrayOf(300f, 265f, 375f, 262f, 470f, 300f, 535f, 330f, 542f, 355f, 542f, 490f, 480f, 525f, 405f, 522f, 300f, 420f),
                    base = floatArrayOf(300f, 422f, 405f, 525f, 480f, 525f, 542f, 490f),
                    cortes = floatArrayOf(75f)
                ),
                ParteObra(
                    contorno = floatArrayOf(500f, 310f, 525f, 265f, 622f, 218f, 692f, 250f, 695f, 370f, 600f, 445f, 540f, 420f),
                    base = floatArrayOf(500f, 375f, 600f, 445f, 695f, 390f),
                    cortes = floatArrayOf(90f)
                )
            )
        ),
        "Direccion" to PlanoObra(
            origenU = 0.039062f, origenV = 0.175293f, pasoU = 0.000885949f, pasoV = 0.000885949f,
            altoPersona = 55f, altoDiseno = 816f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(250f, 530f), ingeniera = Punto(560f, 600f), capataz = Punto(860f, 470f),
                cargadorDesde = Punto(300f, 560f), cargadorHasta = Punto(450f, 660f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(600f, 12f, 995f, 200f, 995f, 380f, 860f, 420f, 800f, 400f, 640f, 330f, 500f, 200f, 420f, 105f),
                    base = floatArrayOf(420f, 300f, 640f, 420f, 800f, 460f, 995f, 380f),
                    cortes = floatArrayOf(110f)
                ),
                ParteObra(
                    contorno = floatArrayOf(130f, 255f, 420f, 105f, 640f, 215f, 800f, 300f, 800f, 420f, 740f, 470f, 640f, 490f, 520f, 580f, 400f, 540f, 230f, 470f, 135f, 395f),
                    base = floatArrayOf(135f, 395f, 230f, 470f, 400f, 545f, 520f, 590f, 640f, 520f, 800f, 430f),
                    cortes = floatArrayOf(80f, 160f)
                )
            )
        ),
        "Edificio1" to PlanoObra(
            origenU = 0.043945f, origenV = 0.030762f, pasoU = 0.000870925f, pasoV = 0.000870925f,
            altoPersona = 45f, altoDiseno = 917f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(250f, 800f), ingeniera = Punto(520f, 660f), capataz = Punto(930f, 420f),
                cargadorDesde = Punto(150f, 750f), cargadorHasta = Punto(260f, 830f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(560f, 200f, 860f, 48f, 990f, 92f, 1000f, 345f, 790f, 455f, 640f, 420f, 560f, 330f),
                    base = floatArrayOf(560f, 490f, 640f, 520f, 1000f, 345f),
                    cortes = floatArrayOf(80f, 160f)
                ),
                ParteObra(
                    contorno = floatArrayOf(108f, 432f, 560f, 200f, 660f, 320f, 790f, 420f, 1035f, 340f, 1035f, 395f, 330f, 780f, 300f, 750f, 255f, 640f, 108f, 600f),
                    base = floatArrayOf(108f, 600f, 300f, 778f, 1035f, 395f),
                    cortes = floatArrayOf(100f, 180f)
                )
            )
        ),
        "Matematicas" to PlanoObra(
            origenU = 0.129167f, origenV = 0.009709f, pasoU = 0.000832933f, pasoV = 0.001492934f,
            altoPersona = 30f, altoDiseno = 615f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(400f, 385f), ingeniera = Punto(720f, 470f), capataz = Punto(280f, 300f),
                cargadorDesde = Punto(260f, 370f), cargadorHasta = Punto(420f, 455f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(190f, 118f, 420f, 5f, 575f, 70f, 580f, 200f, 450f, 260f, 400f, 300f, 190f, 215f),
                    base = floatArrayOf(190f, 215f, 400f, 310f, 580f, 220f),
                    cortes = floatArrayOf(75f)
                ),
                ParteObra(
                    contorno = floatArrayOf(690f, 215f, 790f, 185f, 940f, 248f, 940f, 345f, 705f, 455f, 560f, 380f, 560f, 290f, 660f, 240f),
                    base = floatArrayOf(560f, 385f, 705f, 458f, 940f, 345f),
                    cortes = floatArrayOf(70f)
                ),
                ParteObra(
                    contorno = floatArrayOf(405f, 140f, 580f, 62f, 742f, 148f, 742f, 185f, 775f, 185f, 700f, 215f, 600f, 290f, 570f, 300f, 570f, 390f, 405f, 325f),
                    base = floatArrayOf(405f, 325f, 570f, 390f, 745f, 300f),
                    cortes = floatArrayOf(80f, 150f)
                )
            )
        ),
        "Museo" to PlanoObra(
            origenU = 0.006667f, origenV = 0.008962f, pasoU = 0.000950721f, pasoV = 0.001704056f,
            altoPersona = 28f, altoDiseno = 553f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(560f, 350f), ingeniera = Punto(790f, 390f), capataz = Punto(360f, 290f),
                cargadorDesde = Punto(330f, 300f), cargadorHasta = Punto(520f, 390f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(635f, 48f, 730f, 5f, 882f, 80f, 884f, 155f, 800f, 190f, 635f, 100f),
                    base = floatArrayOf(635f, 105f, 800f, 185f, 884f, 150f),
                    cortes = floatArrayOf()
                ),
                ParteObra(
                    contorno = floatArrayOf(296f, 103f, 498f, 5f, 615f, 62f, 600f, 170f, 500f, 180f, 490f, 285f, 296f, 190f),
                    base = floatArrayOf(296f, 195f, 490f, 285f, 600f, 230f),
                    cortes = floatArrayOf(65f)
                ),
                ParteObra(
                    contorno = floatArrayOf(618f, 255f, 810f, 145f, 952f, 222f, 952f, 300f, 760f, 400f, 618f, 325f),
                    base = floatArrayOf(618f, 325f, 760f, 400f, 952f, 305f),
                    cortes = floatArrayOf(60f)
                ),
                ParteObra(
                    contorno = floatArrayOf(490f, 125f, 600f, 70f, 810f, 145f, 660f, 235f, 630f, 260f, 618f, 340f, 490f, 290f),
                    base = floatArrayOf(490f, 290f, 618f, 340f, 810f, 240f),
                    cortes = floatArrayOf(70f)
                )
            )
        ),
        "Turismo" to PlanoObra(
            origenU = 0.129167f, origenV = 0.005975f, pasoU = 0.000832933f, pasoV = 0.001492934f,
            altoPersona = 28f, altoDiseno = 617f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(520f, 420f), ingeniera = Punto(760f, 440f), capataz = Punto(330f, 300f),
                cargadorDesde = Punto(260f, 370f), cargadorHasta = Punto(420f, 455f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(595f, 70f, 660f, 35f, 730f, 38f, 790f, 90f, 790f, 200f, 700f, 215f, 595f, 160f),
                    base = floatArrayOf(595f, 175f, 690f, 215f, 790f, 180f),
                    cortes = floatArrayOf(60f)
                ),
                ParteObra(
                    contorno = floatArrayOf(300f, 150f, 400f, 100f, 440f, 50f, 520f, 25f, 615f, 40f, 600f, 110f, 580f, 230f, 450f, 250f, 420f, 300f, 310f, 250f),
                    base = floatArrayOf(300f, 235f, 420f, 305f, 600f, 230f),
                    cortes = floatArrayOf(70f)
                ),
                ParteObra(
                    contorno = floatArrayOf(555f, 250f, 700f, 215f, 800f, 142f, 890f, 200f, 910f, 290f, 880f, 390f, 720f, 445f, 580f, 420f, 550f, 390f),
                    base = floatArrayOf(550f, 385f, 650f, 440f, 720f, 448f, 880f, 385f, 910f, 330f),
                    cortes = floatArrayOf(75f)
                ),
                ParteObra(
                    contorno = floatArrayOf(420f, 200f, 555f, 250f, 555f, 390f, 500f, 385f, 420f, 340f),
                    base = floatArrayOf(420f, 340f, 500f, 388f, 555f, 390f),
                    cortes = floatArrayOf(85f)
                )
            )
        ),
        "auditorio" to PlanoObra(
            origenU = 0.036133f, origenV = 0.121582f, pasoU = 0.000889705f, pasoV = 0.000889705f,
            altoPersona = 70f, altoDiseno = 873f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(330f, 745f), ingeniera = Punto(660f, 690f), capataz = Punto(250f, 665f),
                cargadorDesde = Punto(470f, 780f), cargadorHasta = Punto(600f, 730f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(430f, 155f, 610f, 70f, 865f, 205f, 858f, 360f, 760f, 330f, 505f, 210f),
                    base = floatArrayOf(505f, 330f, 760f, 470f, 858f, 420f),
                    cortes = floatArrayOf(85f)
                ),
                ParteObra(
                    contorno = floatArrayOf(195f, 300f, 430f, 185f, 505f, 208f, 508f, 320f, 400f, 420f, 395f, 520f, 260f, 500f, 215f, 455f),
                    base = floatArrayOf(215f, 455f, 400f, 560f, 510f, 500f),
                    cortes = floatArrayOf(80f)
                ),
                ParteObra(
                    contorno = floatArrayOf(240f, 505f, 400f, 430f, 330f, 390f, 505f, 318f, 700f, 430f, 585f, 505f, 585f, 680f, 430f, 745f, 240f, 645f),
                    base = floatArrayOf(240f, 650f, 430f, 748f, 585f, 680f),
                    cortes = floatArrayOf()
                ),
                ParteObra(
                    contorno = floatArrayOf(583f, 495f, 700f, 430f, 760f, 330f, 856f, 362f, 856f, 570f, 600f, 690f, 583f, 680f),
                    base = floatArrayOf(583f, 680f, 600f, 690f, 856f, 565f),
                    cortes = floatArrayOf(115f)
                )
            )
        ),
        "cafeteria" to PlanoObra(
            origenU = 0.129583f, origenV = 0.01791f, pasoU = 0.000830929f, pasoV = 0.001488232f,
            altoPersona = 28f, altoDiseno = 611f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(470f, 400f), ingeniera = Punto(765f, 412f), capataz = Punto(320f, 325f),
                cargadorDesde = Punto(380f, 430f), cargadorHasta = Punto(560f, 490f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(570f, 70f, 690f, 27f, 810f, 100f, 800f, 140f, 920f, 192f, 920f, 240f, 740f, 260f, 580f, 170f),
                    base = floatArrayOf(580f, 200f, 740f, 290f, 920f, 240f),
                    cortes = floatArrayOf(55f)
                ),
                ParteObra(
                    contorno = floatArrayOf(308f, 132f, 555f, 8f, 640f, 45f, 570f, 75f, 580f, 180f, 470f, 190f, 440f, 300f, 310f, 250f),
                    base = floatArrayOf(310f, 255f, 440f, 325f, 580f, 250f),
                    cortes = floatArrayOf(65f)
                ),
                ParteObra(
                    contorno = floatArrayOf(440f, 200f, 530f, 200f, 600f, 255f, 720f, 240f, 915f, 200f, 915f, 300f, 700f, 420f, 668f, 425f, 440f, 310f),
                    base = floatArrayOf(440f, 312f, 668f, 428f, 700f, 420f, 915f, 305f),
                    cortes = floatArrayOf(65f, 125f)
                )
            )
        ),
        "palapas" to PlanoObra(
            origenU = 0.060417f, origenV = 0.012232f, pasoU = 0.000897436f, pasoV = 0.001646671f,
            altoPersona = 36f, altoDiseno = 600f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(300f, 380f), ingeniera = Punto(620f, 455f), capataz = Punto(780f, 370f),
                cargadorDesde = Punto(220f, 350f), cargadorHasta = Punto(440f, 470f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(505f, 160f, 590f, 112f, 692f, 165f, 682f, 235f, 605f, 268f, 512f, 218f),
                    base = floatArrayOf(505f, 225f, 605f, 270f, 690f, 225f),
                    cortes = floatArrayOf()
                ),
                ParteObra(
                    contorno = floatArrayOf(228f, 238f, 418f, 122f, 498f, 198f, 496f, 262f, 325f, 348f, 235f, 296f),
                    base = floatArrayOf(235f, 296f, 325f, 348f, 496f, 262f),
                    cortes = floatArrayOf()
                ),
                ParteObra(
                    contorno = floatArrayOf(638f, 255f, 722f, 200f, 808f, 255f, 805f, 312f, 722f, 350f, 645f, 305f),
                    base = floatArrayOf(645f, 305f, 722f, 352f, 805f, 312f),
                    cortes = floatArrayOf()
                ),
                ParteObra(
                    contorno = floatArrayOf(512f, 332f, 600f, 282f, 688f, 335f, 680f, 390f, 600f, 428f, 518f, 388f),
                    base = floatArrayOf(518f, 388f, 600f, 430f, 682f, 390f),
                    cortes = floatArrayOf()
                )
            )
        ),
        "Edificio2" to PlanoObra(
            origenU = 0.043457f, origenV = 0.030762f, pasoU = 0.000871394f, pasoV = 0.000871394f,
            altoPersona = 45f, altoDiseno = 917f,
            cuadrilla = Cuadrilla(
                carpintero = Punto(250f, 800f), ingeniera = Punto(520f, 660f), capataz = Punto(930f, 420f),
                cargadorDesde = Punto(150f, 750f), cargadorHasta = Punto(260f, 830f)
            ),
            partes = listOf(
                ParteObra(
                    contorno = floatArrayOf(560f, 200f, 860f, 48f, 990f, 92f, 1000f, 345f, 790f, 455f, 640f, 420f, 560f, 330f),
                    base = floatArrayOf(560f, 490f, 640f, 520f, 1000f, 345f),
                    cortes = floatArrayOf(80f, 160f)
                ),
                ParteObra(
                    contorno = floatArrayOf(108f, 432f, 560f, 200f, 660f, 320f, 790f, 420f, 1035f, 340f, 1035f, 395f, 330f, 780f, 300f, 750f, 255f, 640f, 108f, 600f),
                    base = floatArrayOf(108f, 600f, 300f, 778f, 1035f, 395f),
                    cortes = floatArrayOf(100f, 180f)
                )
            )
        )
    )

    /** Plano del edificio según su `texturePrefix`, o null si todavía no tiene dibujo. */
    fun para(texturePrefix: String?): PlanoObra? = planos[texturePrefix]
}
