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
    "press_pecho_maquina" to Dibujo(
        equipo = "M88 46V132H162M122 132V180M92 180H158",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 106 102 132 86", accesorio = Rodillo(134f, 84f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 134 78 164 80", accesorio = Rodillo(168f, 80f),
            ),
        ),
        principal = 1,
    ),
    "press_mancuernas_suelo" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "78 160", "160 164 102 164", "160 164 194 124 210 168", "102 160 122 166 122 134", accesorio = Mancuerna(122f, 130f),
            ),
            Pose(
                "78 160", "160 164 102 164", "160 164 194 124 210 168", "102 160 104 132 104 104", accesorio = Mancuerna(104f, 100f),
            ),
        ),
    ),
    "aperturas_maquina" to Dibujo(
        equipo = "M150 50V134M118 136H182M150 136V180M122 180H178",
        poses = listOf(
            Pose(
                "150 40", "150 112 150 66", "150 112 172 124 172 168 184 172", "150 70 182 82 212 68", accesorio = Varios(Rodillo(214f, 62f), Rodillo(86f, 62f)),
                otraPierna = "150 112 128 124 128 168 116 172",
                otroBrazo = "150 70 118 82 88 68",
            ),
            Pose(
                "150 40", "150 112 150 66", "150 112 172 124 172 168 184 172", "150 70 184 84 164 66", accesorio = Varios(Rodillo(166f, 60f), Rodillo(134f, 60f)),
                otraPierna = "150 112 128 124 128 168 116 172",
                otroBrazo = "150 70 116 84 136 66",
            ),
        ),
    ),
    "flexiones_inclinadas" to Dibujo(
        equipo = "M168 134H240M182 134V180M226 134V180M45 181H265",
        poses = listOf(
            Pose(
                "198 52", "130 110 184 68", "130 110 96 136 62 160 70 176", "182 72 190 98 196 124",
            ),
            Pose(
                "208 86", "130 126 188 96", "130 126 96 144 62 160 70 176", "186 98 164 112 196 124",
            ),
        ),
    ),
    "jalon_polea" to Dibujo(
        equipo = "M84 132H146M115 132V180M85 180H230M222 180V4H132M222 98H156",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 122 46 130 20", accesorio = Cable(130f, 20f, 132f, 4f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 118 98 132 72", accesorio = Cable(132f, 72f, 132f, 4f),
            ),
        ),
    ),
    "remo_sentado_polea" to Dibujo(
        equipo = "M80 146H146M96 146V180M130 146V180M80 180H265M214 104V150M252 180V96",
        poses = listOf(
            Pose(
                "104 54", "104 130 104 80", "104 130 152 116 196 130", "104 86 130 96 158 100", accesorio = Cable(158f, 100f, 252f, 100f),
            ),
            Pose(
                "104 54", "104 130 104 80", "104 130 152 116 196 130", "104 86 92 112 122 104", accesorio = Cable(122f, 104f, 252f, 100f),
            ),
        ),
        principal = 1,
    ),
    "remo_mancuerna" to Dibujo(
        equipo = "M112 146H232M136 146V181M216 146V181M80 181H245",
        poses = listOf(
            Pose(
                "208 64", "126 92 184 76", "126 92 116 132 106 172", "180 80 176 106 174 130", accesorio = Mancuerna(174f, 134f),
                otraPierna = "126 92 148 134 108 138",
                otroBrazo = "184 80 194 108 198 138",
            ),
            Pose(
                "208 64", "126 92 184 76", "126 92 116 132 106 172", "180 80 152 74 162 100", accesorio = Mancuerna(162f, 104f),
                otraPierna = "126 92 148 134 108 138",
                otroBrazo = "184 80 194 108 198 138",
            ),
        ),
        principal = 1,
    ),
    "press_hombros_maquina" to Dibujo(
        equipo = "M88 46V132H162M122 132V180M92 180H158",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 122 94 130 64", accesorio = Rodillo(130f, 60f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 122 46 128 16", accesorio = Rodillo(128f, 12f),
            ),
        ),
        principal = 1,
    ),
    "press_hombros_mancuernas" to Dibujo(
        equipo = "M88 46V132H162M122 132V180M92 180H158",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 122 94 130 64", accesorio = Mancuerna(130f, 60f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 122 46 128 16", accesorio = Mancuerna(128f, 12f),
            ),
        ),
        principal = 1,
    ),
    "elevaciones_laterales" to Dibujo(
        equipo = "M95 183H205",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 161 135 164 172 176 176", "150 60 170 82 174 108", accesorio = Varios(Mancuerna(174f, 112f), Mancuerna(126f, 112f)),
                otraPierna = "150 98 139 135 136 172 124 176",
                otroBrazo = "150 60 130 82 126 108",
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 161 135 164 172 176 176", "150 60 184 66 216 60", accesorio = Varios(Mancuerna(218f, 60f), Mancuerna(82f, 60f)),
                otraPierna = "150 98 139 135 136 172 124 176",
                otroBrazo = "150 60 116 66 84 60",
            ),
        ),
        principal = 1,
    ),
    "remo_cara" to Dibujo(
        equipo = "M95 181H265M250 181V30",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 62 178 58 206 52", accesorio = Cable(206f, 52f, 250f, 40f),
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 62 134 48 170 42", accesorio = Cable(170f, 42f, 250f, 40f),
            ),
        ),
    ),
    "curl_biceps_mancuerna" to Dibujo(
        equipo = "M95 181H205",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 158 108", accesorio = Mancuerna(159f, 112f),
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 172 68", accesorio = Mancuerna(175f, 64f),
            ),
        ),
        principal = 1,
    ),
    "curl_martillo" to Dibujo(
        equipo = "M95 181H205",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 158 108", accesorio = Mancuerna(159f, 112f),
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 172 68", accesorio = Mancuerna(175f, 64f, vertical = true),
            ),
        ),
        principal = 1,
    ),
    "extension_triceps_polea" to Dibujo(
        equipo = "M95 181H240M226 181V4H178",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 174 74", accesorio = Cable(174f, 74f, 178f, 4f),
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 164 112", accesorio = Cable(164f, 112f, 178f, 4f),
            ),
        ),
    ),
    "extension_triceps_mancuerna" to Dibujo(
        equipo = "M80 132H162M122 132V180M92 180H158",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 118 46 92 50", accesorio = Mancuerna(88f, 54f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 118 46 116 18", accesorio = Mancuerna(116f, 14f),
            ),
        ),
        principal = 1,
    ),
    "puente_gluteos" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "78 160", "160 164 102 164", "160 164 194 124 210 168", "102 160 126 168 152 170",
            ),
            Pose(
                "78 160", "164 134 102 160", "164 134 210 122 210 168", "102 160 126 168 152 170",
            ),
        ),
        principal = 1,
    ),
    "elevacion_cadera_banco" to Dibujo(
        equipo = "M70 130H118M80 130V180M108 130V180M50 181H260",
        poses = listOf(
            Pose(
                "80 88", "146 158 100 108", "146 158 184 124 200 172", "100 108 124 122 144 136", accesorio = Mancuerna(152f, 140f),
            ),
            Pose(
                "74 106", "164 118 100 114", "164 118 206 122 206 172", "100 112 126 100 156 100", accesorio = Mancuerna(164f, 100f),
            ),
        ),
        principal = 1,
    ),
    "sentadilla_banco" to Dibujo(
        equipo = "M70 136H124M80 136V180M114 136V180M60 181H220",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 154 135 156 172", "150 60 178 66 204 62",
            ),
            Pose(
                "146 52", "112 118 134 76", "112 118 160 126 156 172", "134 80 162 84 190 78",
            ),
        ),
        principal = 1,
    ),
    "zancada_atras" to Dibujo(
        equipo = "M75 181H235",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 152 84 152 106", accesorio = Mancuerna(152f, 110f),
            ),
            Pose(
                "152 50", "150 118 152 74", "150 118 192 130 188 172", "152 80 154 104 154 126", accesorio = Mancuerna(154f, 130f),
                otraPierna = "150 118 138 162 96 168 90 178",
            ),
        ),
        principal = 1,
    ),
    "curl_femoral_acostado" to Dibujo(
        equipo = "M66 138H182M84 138V180M164 138V180M66 180H190",
        poses = listOf(
            Pose(
                "64 112", "150 120 88 120", "150 120 198 122 244 124", "88 122 78 146 92 160", accesorio = Rodillo(238f, 110f),
            ),
            Pose(
                "64 112", "150 120 88 120", "150 120 198 122 206 76", "88 122 78 146 92 160", accesorio = Rodillo(192f, 82f),
            ),
        ),
        principal = 1,
    ),
    "elevacion_talones_sentado" to Dibujo(
        equipo = "M88 132H150M118 132V180M88 180H150M172 180H206",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 162 118 170 164 188 170", "104 72 118 98 144 104", accesorio = Mancuerna(152f, 104f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 162 106 172 150 188 170", "104 72 118 94 144 94", accesorio = Mancuerna(152f, 92f),
            ),
        ),
    ),
    "perro_pajaro" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "80 104", "168 116 106 114", "168 116 168 168 208 172 222 174", "106 114 108 142 106 170",
            ),
            Pose(
                "80 104", "168 116 106 114", "168 116 216 112 262 108", "106 112 76 90 44 82",
                otraPierna = "168 116 168 168 208 172 222 174",
                otroBrazo = "106 114 108 142 106 170",
            ),
        ),
        principal = 1,
    ),
    "plancha_lateral" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "76 104", "164 140 100 116", "164 140 206 164 240 172 254 176", "100 120 100 168 128 170",
                otroBrazo = "100 114 128 104 152 128",
            ),
            Pose(
                "76 104", "164 140 100 116", "164 140 206 164 240 172 254 176", "100 120 100 168 128 170",
                otroBrazo = "100 114 128 104 152 128",
            ),
        ),
    ),
    "encogimiento_abdominal" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "78 160", "160 164 102 164", "160 164 194 124 210 168", "102 158 126 150 112 140",
            ),
            Pose(
                "92 126", "160 164 110 144", "160 164 194 124 210 168", "110 140 136 138 126 126",
            ),
        ),
        principal = 1,
    ),
    "press_inclinado_mancuernas" to Dibujo(
        equipo = "M88 56L134 138H172M134 138V180M100 180H168",
        poses = listOf(
            Pose(
                "94 44", "138 118 108 68", "138 118 188 122 190 172", "110 72 126 100 142 78", accesorio = Mancuerna(143f, 74f),
            ),
            Pose(
                "94 44", "138 118 108 68", "138 118 188 122 190 172", "110 72 124 46 128 18", accesorio = Mancuerna(128f, 14f),
            ),
        ),
        principal = 1,
    ),
    "flexiones_rodillas" to Dibujo(
        equipo = "M50 180H275",
        poses = listOf(
            Pose(
                "84 92", "156 138 108 104", "156 138 196 170 232 152", "108 108 112 138 110 172",
            ),
            Pose(
                "80 138", "154 158 104 146", "154 158 196 170 232 152", "104 146 136 130 112 172",
            ),
        ),
    ),
    "remo_maquina" to Dibujo(
        equipo = "M84 132H146M115 132V180M85 180H230M222 180V104H124M124 80V112",
        poses = listOf(
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 134 84 166 82", accesorio = Rodillo(170f, 81f),
            ),
            Pose(
                "104 40", "104 116 104 66", "104 116 168 116 168 170", "104 72 84 98 136 90", accesorio = Rodillo(140f, 88f),
            ),
        ),
        principal = 1,
    ),
    "elevaciones_frontales" to Dibujo(
        equipo = "M95 181H205",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 154 84 158 106", accesorio = Mancuerna(159f, 110f),
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 178 62 206 58", accesorio = Mancuerna(211f, 58f, vertical = true),
            ),
        ),
        principal = 1,
    ),
    "aperturas_inversas" to Dibujo(
        equipo = "M150 50V134M118 136H182M150 136V180M122 180H178",
        poses = listOf(
            Pose(
                "150 40", "150 112 150 66", "150 112 172 124 172 168 184 172", "150 70 184 84 164 66", accesorio = Varios(Rodillo(166f, 60f), Rodillo(134f, 60f)),
                otraPierna = "150 112 128 124 128 168 116 172",
                otroBrazo = "150 70 116 84 136 66",
            ),
            Pose(
                "150 40", "150 112 150 66", "150 112 172 124 172 168 184 172", "150 70 184 72 216 70", accesorio = Varios(Rodillo(220f, 68f), Rodillo(80f, 68f)),
                otraPierna = "150 112 128 124 128 168 116 172",
                otroBrazo = "150 70 116 72 84 70",
            ),
        ),
        principal = 1,
    ),
    "curl_biceps_polea" to Dibujo(
        equipo = "M95 181H240M226 181V146",
        poses = listOf(
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 162 108", accesorio = Cable(163f, 110f, 226f, 150f),
            ),
            Pose(
                "150 30", "150 98 150 54", "150 98 152 135 150 172", "150 60 148 86 172 68", accesorio = Cable(174f, 66f, 226f, 150f),
            ),
        ),
        principal = 1,
    ),
    "patada_triceps" to Dibujo(
        equipo = "M112 146H232M136 146V181M216 146V181M80 181H245",
        poses = listOf(
            Pose(
                "208 64", "126 92 184 76", "126 92 116 132 106 172", "180 80 150 74 156 102", accesorio = Mancuerna(156f, 106f),
                otraPierna = "126 92 148 134 108 138",
                otroBrazo = "184 80 194 108 198 138",
            ),
            Pose(
                "208 64", "126 92 184 76", "126 92 116 132 106 172", "180 80 150 74 122 68", accesorio = Mancuerna(118f, 67f, vertical = true),
                otraPierna = "126 92 148 134 108 138",
                otroBrazo = "184 80 194 108 198 138",
            ),
        ),
        principal = 1,
    ),
)

internal val CELEBRACION = Pose(
    "150 36", "150 104 150 62", "150 104 164 140 170 176", "150 62 178 44 188 14",
    otraPierna = "150 104 136 140 130 176",
    otroBrazo = "150 62 122 44 112 14",
)
