package io.moviles.IPN_Tycoon.engine

/**
 * Qué zonas cambian en cada mejora, marcadas sobre el dibujo de cada nivel en una
 * imagen de 1000 pixeles de ancho. Se trabajan en el orden en que aparecen.
 */
object PlanosDeMejora {

    fun para(texturePrefix: String?, nivel: Int): PlanoMejora? = planos["$texturePrefix$nivel"]

    private val planos: Map<String, PlanoMejora> by lazy {
        mapOf(
            "escom2" to PlanoMejora(
                alto = 545f,
                zonas = listOf(
                    floatArrayOf(500f, 95f, 575f, 55f, 750f, 145f, 750f, 245f, 640f, 295f, 500f, 215f),
                    floatArrayOf(183f, 150f, 305f, 88f, 548f, 208f, 548f, 350f, 425f, 408f, 190f, 288f),
                    floatArrayOf(645f, 325f, 755f, 265f, 800f, 298f, 890f, 298f, 760f, 398f, 652f, 352f),
                    floatArrayOf(755f, 165f, 830f, 128f, 968f, 195f, 968f, 302f, 885f, 328f, 800f, 292f, 755f, 252f)
                )
            ),
            "palapas2" to PlanoMejora(
                alto = 545f,
                zonas = listOf(
                    floatArrayOf(505f, 150f, 595f, 100f, 685f, 150f, 675f, 228f, 600f, 250f, 515f, 205f),
                    floatArrayOf(258f, 205f, 440f, 105f, 525f, 178f, 505f, 245f, 360f, 322f, 262f, 280f),
                    floatArrayOf(628f, 225f, 710f, 180f, 800f, 232f, 792f, 290f, 710f, 325f, 632f, 285f),
                    floatArrayOf(510f, 295f, 598f, 252f, 692f, 302f, 682f, 360f, 600f, 396f, 515f, 356f)
                )
            ),
            "cafeteria2" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(383f, 105f, 500f, 45f, 592f, 12f, 600f, 75f, 500f, 160f, 500f, 265f, 383f, 215f),
                    floatArrayOf(600f, 30f, 725f, 28f, 805f, 95f, 805f, 152f, 725f, 162f, 600f, 76f),
                    floatArrayOf(500f, 160f, 600f, 76f, 725f, 162f, 615f, 238f, 500f, 200f),
                    floatArrayOf(615f, 238f, 725f, 162f, 725f, 145f, 895f, 165f, 895f, 268f, 692f, 375f, 615f, 312f),
                    floatArrayOf(195f, 225f, 300f, 175f, 383f, 215f, 500f, 268f, 615f, 320f, 660f, 380f, 585f, 465f, 380f, 355f)
                )
            ),
            "auditorio2" to PlanoMejora(
                alto = 1000f,
                zonas = listOf(
                    floatArrayOf(415f, 255f, 530f, 195f, 535f, 115f, 612f, 115f, 722f, 170f, 722f, 230f, 808f, 300f, 790f, 360f, 640f, 335f, 520f, 300f),
                    floatArrayOf(208f, 395f, 330f, 325f, 485f, 300f, 500f, 420f, 400f, 505f, 300f, 445f),
                    floatArrayOf(390f, 505f, 480f, 418f, 625f, 380f, 755f, 440f, 750f, 460f, 620f, 560f, 560f, 575f),
                    floatArrayOf(553f, 562f, 755f, 455f, 800f, 440f, 800f, 640f, 700f, 692f, 553f, 725f),
                    floatArrayOf(245f, 545f, 388f, 505f, 550f, 570f, 550f, 722f, 420f, 785f, 248f, 690f)
                )
            ),
            "Turismo2" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(462f, 40f, 592f, 15f, 602f, 140f, 500f, 172f, 465f, 100f),
                    floatArrayOf(368f, 110f, 465f, 98f, 500f, 172f, 500f, 285f, 370f, 215f),
                    floatArrayOf(600f, 32f, 702f, 28f, 805f, 90f, 805f, 158f, 702f, 192f, 602f, 140f),
                    floatArrayOf(602f, 150f, 702f, 192f, 805f, 158f, 885f, 205f, 885f, 292f, 700f, 375f, 602f, 322f),
                    floatArrayOf(470f, 150f, 602f, 150f, 602f, 322f, 470f, 292f)
                )
            ),
            "Turismo3" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(368f, 100f, 470f, 90f, 485f, 190f, 485f, 288f, 370f, 215f),
                    floatArrayOf(775f, 15f, 885f, 45f, 890f, 140f, 800f, 172f, 775f, 110f),
                    floatArrayOf(470f, 8f, 675f, 8f, 680f, 125f, 602f, 190f, 602f, 300f, 482f, 292f, 470f, 100f),
                    floatArrayOf(590f, 190f, 700f, 140f, 775f, 112f, 862f, 165f, 888f, 232f, 862f, 300f, 700f, 372f, 590f, 302f),
                    floatArrayOf(862f, 185f, 995f, 232f, 995f, 305f, 885f, 355f, 862f, 300f),
                    floatArrayOf(495f, 338f, 700f, 322f, 862f, 345f, 720f, 432f, 640f, 448f, 495f, 392f)
                )
            ),
            "Arquitectura2" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(165f, 170f, 300f, 100f, 488f, 8f, 628f, 82f, 530f, 128f, 300f, 238f),
                    floatArrayOf(500f, 140f, 600f, 100f, 635f, 40f, 685f, 40f, 685f, 130f, 625f, 182f, 500f, 232f),
                    floatArrayOf(495f, 300f, 612f, 262f, 732f, 322f, 722f, 425f, 612f, 458f, 495f, 400f),
                    floatArrayOf(732f, 322f, 822f, 275f, 825f, 358f, 732f, 390f)
                )
            ),
            "Arquitectura3" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(455f, 8f, 635f, 8f, 628f, 82f, 530f, 128f, 460f, 90f),
                    floatArrayOf(165f, 170f, 300f, 100f, 460f, 90f, 500f, 142f, 300f, 238f),
                    floatArrayOf(135f, 300f, 215f, 228f, 300f, 238f, 362f, 300f, 362f, 468f, 300f, 448f, 135f, 382f),
                    floatArrayOf(362f, 335f, 495f, 300f, 612f, 262f, 732f, 322f, 722f, 425f, 612f, 458f, 495f, 400f, 362f, 442f)
                )
            ),
            "Biologicas2" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(608f, 42f, 700f, 28f, 795f, 95f, 795f, 165f, 718f, 202f, 608f, 132f),
                    floatArrayOf(382f, 95f, 515f, 88f, 515f, 200f, 495f, 262f, 385f, 200f),
                    floatArrayOf(718f, 202f, 795f, 138f, 875f, 142f, 890f, 262f, 802f, 292f, 740f, 235f),
                    floatArrayOf(495f, 132f, 608f, 132f, 612f, 330f, 495f, 300f),
                    floatArrayOf(198f, 215f, 300f, 168f, 385f, 200f, 495f, 300f, 385f, 335f),
                    floatArrayOf(540f, 355f, 612f, 326f, 668f, 345f, 668f, 402f, 602f, 445f, 540f, 412f)
                )
            ),
            "Biologicas3" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(608f, 12f, 700f, 10f, 795f, 45f, 795f, 100f, 700f, 112f, 608f, 68f),
                    floatArrayOf(590f, 100f, 700f, 112f, 705f, 172f, 600f, 205f),
                    floatArrayOf(490f, 140f, 600f, 150f, 600f, 268f, 490f, 262f),
                    floatArrayOf(700f, 190f, 800f, 145f, 882f, 152f, 888f, 272f, 742f, 292f),
                    floatArrayOf(495f, 300f, 560f, 268f, 682f, 285f, 682f, 402f, 602f, 452f, 495f, 422f)
                )
            ),
            "Bioquimica2" to PlanoMejora(
                alto = 671f,
                zonas = listOf(
                    floatArrayOf(222f, 35f, 385f, 32f, 452f, 90f, 452f, 175f, 355f, 230f, 310f, 262f, 222f, 192f),
                    floatArrayOf(452f, 90f, 420f, 45f, 498f, 28f, 585f, 70f, 585f, 192f, 502f, 218f, 452f, 175f),
                    floatArrayOf(355f, 230f, 452f, 175f, 535f, 232f, 500f, 302f),
                    floatArrayOf(678f, 182f, 905f, 222f, 965f, 312f, 802f, 382f, 690f, 322f),
                    floatArrayOf(500f, 235f, 602f, 228f, 672f, 265f, 662f, 402f, 560f, 432f, 500f, 372f),
                    floatArrayOf(285f, 272f, 442f, 300f, 518f, 362f, 505f, 505f, 350f, 505f, 285f, 402f),
                    floatArrayOf(4f, 300f, 105f, 248f, 135f, 300f, 205f, 432f, 100f, 425f, 4f, 382f)
                )
            ),
            "Bioquimica3" to PlanoMejora(
                alto = 671f,
                zonas = listOf(
                    floatArrayOf(215f, 12f, 422f, 12f, 422f, 172f, 302f, 262f, 215f, 198f),
                    floatArrayOf(422f, 12f, 602f, 35f, 602f, 112f, 585f, 192f, 502f, 218f, 422f, 172f),
                    floatArrayOf(512f, 138f, 612f, 138f, 620f, 300f, 515f, 300f),
                    floatArrayOf(285f, 262f, 422f, 172f, 512f, 230f, 515f, 300f, 520f, 362f, 505f, 505f, 350f, 505f, 285f, 402f),
                    floatArrayOf(515f, 300f, 672f, 262f, 665f, 402f, 555f, 435f, 505f, 372f),
                    floatArrayOf(672f, 182f, 952f, 222f, 965f, 332f, 720f, 435f, 678f, 322f)
                )
            ),
            "Direccion2" to PlanoMejora(
                alto = 1000f,
                zonas = listOf(
                    floatArrayOf(140f, 352f, 262f, 280f, 378f, 215f, 378f, 180f, 455f, 180f, 455f, 262f, 340f, 332f, 200f, 422f, 140f, 445f),
                    floatArrayOf(555f, 98f, 605f, 98f, 605f, 182f, 702f, 215f, 782f, 232f, 782f, 302f, 702f, 302f, 560f, 215f),
                    floatArrayOf(378f, 262f, 455f, 262f, 560f, 215f, 702f, 302f, 742f, 382f, 742f, 472f, 620f, 472f, 500f, 385f, 378f, 332f),
                    floatArrayOf(318f, 605f, 422f, 640f, 485f, 700f, 400f, 722f, 318f, 668f),
                    floatArrayOf(590f, 590f, 752f, 558f, 862f, 590f, 822f, 662f, 702f, 722f, 590f, 692f)
                )
            ),
            "Direccion3" to PlanoMejora(
                alto = 1000f,
                zonas = listOf(
                    floatArrayOf(418f, 28f, 552f, 28f, 552f, 190f, 478f, 232f, 418f, 152f),
                    floatArrayOf(133f, 185f, 270f, 182f, 362f, 232f, 362f, 322f, 248f, 422f, 242f, 562f, 133f, 502f),
                    floatArrayOf(552f, 252f, 700f, 232f, 842f, 262f, 925f, 348f, 802f, 422f, 700f, 392f, 552f, 305f),
                    floatArrayOf(248f, 422f, 390f, 462f, 502f, 540f, 502f, 645f, 390f, 612f, 242f, 552f),
                    floatArrayOf(588f, 590f, 752f, 558f, 782f, 682f, 650f, 722f, 588f, 662f)
                )
            ),
            "Direccion4" to PlanoMejora(
                alto = 1000f,
                zonas = listOf(
                    floatArrayOf(265f, 165f, 362f, 165f, 362f, 255f, 265f, 255f),
                    floatArrayOf(188f, 298f, 262f, 298f, 262f, 562f, 188f, 545f),
                    floatArrayOf(702f, 332f, 802f, 275f, 925f, 348f, 782f, 425f),
                    floatArrayOf(388f, 520f, 432f, 532f, 432f, 642f, 388f, 622f),
                    floatArrayOf(568f, 215f, 600f, 170f, 700f, 165f, 832f, 132f, 832f, 262f, 782f, 332f, 700f, 392f, 568f, 305f)
                )
            ),
            "Matematicas2" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(288f, 38f, 482f, 8f, 502f, 100f, 452f, 172f, 288f, 102f),
                    floatArrayOf(502f, 100f, 602f, 52f, 748f, 125f, 692f, 172f, 602f, 182f),
                    floatArrayOf(178f, 178f, 300f, 172f, 372f, 222f, 262f, 288f, 178f, 235f),
                    floatArrayOf(602f, 232f, 702f, 185f, 802f, 250f, 702f, 308f, 602f, 272f),
                    floatArrayOf(468f, 122f, 602f, 182f, 602f, 322f, 468f, 292f),
                    floatArrayOf(518f, 318f, 702f, 330f, 715f, 442f, 612f, 472f, 518f, 402f),
                    floatArrayOf(868f, 255f, 962f, 255f, 962f, 332f, 868f, 345f)
                )
            ),
            "Matematicas3" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(8f, 262f, 132f, 200f, 192f, 210f, 172f, 302f, 40f, 348f, 8f, 332f),
                    floatArrayOf(600f, 52f, 702f, 8f, 905f, 95f, 905f, 172f, 832f, 192f, 748f, 162f, 600f, 130f),
                    floatArrayOf(748f, 72f, 812f, 72f, 812f, 232f, 748f, 232f),
                    floatArrayOf(466f, 4f, 602f, 4f, 612f, 182f, 500f, 182f, 466f, 150f),
                    floatArrayOf(768f, 335f, 955f, 290f, 905f, 372f, 642f, 482f, 600f, 442f)
                )
            ),
            "Museo2" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(608f, 48f, 702f, 4f, 842f, 78f, 842f, 150f, 752f, 162f, 608f, 62f),
                    floatArrayOf(808f, 150f, 892f, 112f, 988f, 165f, 988f, 222f, 902f, 252f, 808f, 202f),
                    floatArrayOf(598f, 210f, 782f, 140f, 902f, 210f, 702f, 302f, 598f, 252f),
                    floatArrayOf(468f, 122f, 522f, 118f, 598f, 180f, 598f, 322f, 468f, 292f),
                    floatArrayOf(58f, 228f, 205f, 268f, 292f, 322f, 150f, 402f, 58f, 342f),
                    floatArrayOf(258f, 298f, 352f, 298f, 375f, 432f, 300f, 445f, 258f, 382f)
                )
            ),
            "Museo3" to PlanoMejora(
                alto = 558f,
                zonas = listOf(
                    floatArrayOf(608f, 48f, 702f, 4f, 842f, 78f, 842f, 150f, 752f, 162f, 608f, 62f),
                    floatArrayOf(808f, 150f, 892f, 112f, 988f, 165f, 988f, 222f, 902f, 252f, 808f, 202f),
                    floatArrayOf(588f, 98f, 722f, 120f, 722f, 172f, 600f, 205f),
                    floatArrayOf(598f, 210f, 782f, 140f, 902f, 210f, 702f, 302f, 598f, 252f),
                    floatArrayOf(476f, 98f, 582f, 98f, 582f, 200f, 476f, 200f),
                    floatArrayOf(458f, 332f, 520f, 358f, 665f, 462f, 600f, 485f)
                )
            )
        )
    }
}
