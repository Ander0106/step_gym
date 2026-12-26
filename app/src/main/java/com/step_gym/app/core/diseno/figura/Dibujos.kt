package com.step_gym.app.core.diseno.figura

/** Dibujo de cada ejercicio del catálogo, por id. Las dos poses son el inicio y el final. */
internal val DIBUJOS: Map<String, Dibujo> = mapOf(
    "prensa_piernas" to Dibujo(
        equipo = "M58 62L94 150H142M118 150V180M150 180H285",
        poses = listOf(
            Pose(
                "74 56", "115 135 84 80", "115 135 165 70 208 100", "86 86 104 120 128 143", accesorio = Plataforma(218f),
            ),
            Pose(
                "74 56", "115 135 84 80", "115 135 190 108 252 100", "86 86 104 120 128 143", accesorio = Plataforma(262f),
            ),
        ),
    ),
    "extension_piernas" to Dibujo(
        equipo = "M88 46V132H162M122 132V180M92 180H158",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 112 100 130 122", accesorio = Rodillo(182f, 158f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 222 110", "104 72 112 100 130 122", accesorio = Rodillo(214f, 94f),
            ),
        ),
    ),
    "curl_femoral_sentado" to Dibujo(
        equipo = "M88 46V132H150M118 132V180M88 180H150",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 224 112", "104 72 112 100 130 122", accesorio = Rodillo(218f, 128f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 164 168", "104 72 112 100 130 122", accesorio = Rodillo(149f, 160f),
            ),
        ),
    ),
    "elevacion_talones" to Dibujo(
        equipo = "M160 172H214M160 180H214",
        poses = listOf(
            Pose(
                "150 34", "150 102 150 58", "150 102 150 162 172 162", "150 62 146 84 148 106", accesorio = Mancuerna(148f, 110f),
            ),
            Pose(
                "150 20", "150 88 150 44", "150 88 150 146 172 162", "150 48 146 70 148 92", accesorio = Mancuerna(148f, 96f),
            ),
        ),
    ),
    "plancha" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "74 108", "160 132 95 118", "160 132 206 148 248 166", "95 120 95 168 126 168",
            ),
            Pose(
                "74 108", "160 132 95 118", "160 132 206 148 248 166", "95 120 95 168 126 168",
            ),
        ),
    ),
    "sentadilla_mancuerna" to Dibujo(
        equipo = "M95 181H235",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 160 86 172 70", accesorio = Mancuerna(176f, 64f),
            ),
            Pose(
                "162 66", "128 134 152 90", "128 134 182 138 150 172", "152 94 166 118 178 102", accesorio = Mancuerna(184f, 96f),
            ),
        ),
        principal = 1,
    ),
    "subida_cajon" to Dibujo(
        equipo = "M165 160H235V181M165 160V181M95 181H165",
        poses = listOf(
            Pose(
                "148 32", "140 100 146 56", "140 100 180 108 184 150", "146 60 142 84 144 104", accesorio = Mancuerna(144f, 108f),
                otraPierna = "140 100 138 136 134 172",
            ),
            Pose(
                "190 16", "190 82 190 40", "190 82 192 116 190 150", "190 44 186 66 188 88", accesorio = Mancuerna(188f, 92f),
            ),
        ),
    ),
    "peso_muerto_rumano" to Dibujo(
        equipo = "M95 181H235",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 154 82 154 100", accesorio = Mancuerna(154f, 104f),
            ),
            Pose(
                "202 62", "130 102 178 76", "130 102 154 137 150 172", "176 80 174 104 174 126", accesorio = Mancuerna(174f, 130f),
            ),
        ),
        principal = 1,
    ),
    "bicho_muerto" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "78 160", "160 164 102 164", "160 164 166 122 208 122", "102 160 102 136 102 110",
            ),
            Pose(
                "78 160", "160 164 102 164", "160 164 200 150 246 152", "102 160 84 138 62 122",
                otraPierna = "160 164 166 122 208 122",
            ),
        ),
    ),
)

internal val CELEBRACION = Pose(
    "150 36", "150 104 150 62", "150 104 164 140 170 176", "150 62 178 44 188 14",
    otraPierna = "150 104 136 140 130 176",
    otroBrazo = "150 62 122 44 112 14",
)
