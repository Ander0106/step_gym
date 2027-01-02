package com.step_gym.app.core.diseno.figura

private const val SUELO = "M84 178H214"
private const val ASIENTO = "M92 146H128M110 146V178M86 178H168"
private const val ASIENTO_RESPALDO = "M92 82V146H128M110 146V178M86 178H168"
private const val BANCO = "M110 146H214M124 146V178M202 146V178M84 178H228"

private val PARADO = Hasta(146, 166, 1)
private val SENTADO = Hasta(144, 166, 1)
private val PIES_CERCA = Hasta(198, 166, 1)
private val PIERNA_DE_FRENTE = Puntos(168, 136, 168, 166)
private val RODILLA_EN_BANCO = Angulos(5, -88, pie = 170)
private val RODILLA_EN_SUELO = Angulos(0, -90, pie = 170)
private val MANO_EN_BANCO = Hasta(178, 139, -1)

/**
 * Dibujo de cada ejercicio del catálogo, por id, sobre un lienzo de unos 300 × 190. Las dos poses son el
 * inicio y el final. El suelo está en y = 174, así que un pie apoyado tiene el tobillo en y = 166.
 */
internal val DIBUJOS: Map<String, Dibujo> = mapOf(
    "prensa_piernas" to Dibujo(
        equipo = "M62 106L93 151L122 154M104 154V178M76 178H206",
        poses = listOf(
            Pose(104, 140, -35, Hasta(149, 123, 1, pie = -110), Hasta(106, 138, -1)),
            Pose(104, 140, -35, Hasta(166, 117, 1, pie = -110), Hasta(106, 138, -1)),
        ),
        accesorio = Plataforma,
    ),
    "prensa_45" to Dibujo(
        equipo = "M60 118L122 170H136L222 88V178M76 132V178M66 178H232",
        poses = listOf(
            Pose(126, 150, -50, Hasta(153, 123, 1, pie = -135), Hasta(128, 140, -1)),
            Pose(126, 150, -50, Hasta(170, 106, 1, pie = -135), Hasta(128, 140, -1)),
        ),
        accesorio = PlataformaConDiscos,
    ),
    "sentadilla_hack" to Dibujo(
        equipo = "M92 45L156 156V178M104 66V178M172 171L206 151V178M84 178H220",
        poses = listOf(
            Pose(146, 103, -30, Hasta(178, 158, 1, pie = -30), Angulos(-5, 185)),
            Pose(161, 129, -30, Hasta(178, 158, 1, pie = -30), Angulos(-5, 185)),
        ),
        accesorio = DiscosEnHombros,
        principal = 1,
        bajaPrimero = true,
    ),
    "sentadilla_smith" to Dibujo(
        equipo = "M142 178V6H206V178M84 178H222",
        poses = listOf(
            Pose(146, 99, 0, Hasta(158, 166, 1), Angulos(-35, 155)),
            Pose(127, 132, 24, Hasta(158, 166, 1), Angulos(-59, 131)),
        ),
        accesorio = DiscosEnHombros,
        principal = 1,
        bajaPrimero = true,
    ),
    "sentadilla_v" to Dibujo(
        equipo = "M84 152V178M66 178H214",
        poses = listOf(
            Pose(140, 101, -10, Hasta(160, 166, 1), Hasta(143, 53, -1)),
            Pose(124, 130, -14, Hasta(160, 166, 1), Hasta(124, 82, -1)),
        ),
        accesorio = RespaldoMovil(84, 152),
        principal = 1,
        bajaPrimero = true,
    ),
    "sentadilla_palanca" to Dibujo(
        equipo = "M222 74V178M84 178H236",
        poses = listOf(
            Pose(118, 99, 10, Hasta(120, 166, 1), Hasta(146, 54, -1)),
            Pose(92, 130, 40, Hasta(120, 166, 1), Hasta(143, 94, -1)),
        ),
        accesorio = Palanca(222, 74),
        principal = 1,
        bajaPrimero = true,
    ),
    "sentadilla_barra" to Dibujo(
        equipo = SUELO,
        poses = listOf(
            Pose(146, 99, 4, PARADO, Angulos(-39, 151)),
            Pose(118, 132, 34, PARADO, Angulos(-69, 121)),
        ),
        accesorio = DiscosEnHombros,
        principal = 1,
        bajaPrimero = true,
    ),
    "extension_piernas" to Dibujo(
        equipo = ASIENTO_RESPALDO,
        poses = listOf(
            Pose(110, 132, 0, Angulos(90, 5), Hasta(120, 131, -1)),
            Pose(110, 132, 0, Angulos(90, 84), Hasta(120, 131, -1)),
        ),
        accesorio = Rodillo(1),
        principal = 1,
    ),
    "curl_femoral_sentado" to Dibujo(
        equipo = "M92 82V146H128M110 146V178M86 178H168M126 117H140",
        poses = listOf(
            Pose(110, 132, 0, Angulos(90, 80), Hasta(133, 111, -1)),
            Pose(110, 132, 0, Angulos(90, -5), Hasta(133, 111, -1)),
        ),
        accesorio = Rodillo(-1),
        principal = 1,
    ),
    "elevacion_talones" to Dibujo(
        equipo = "M160 170H204M160 178H204",
        poses = listOf(
            Pose(145, 95, 0, Hasta(145, 162, 1, pie = -12), Angulos(0, 6)),
            Pose(153, 84, 0, Hasta(153, 151, 1, pie = 32), Angulos(0, 6)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "plancha" to Dibujo(
        equipo = "M70 178H236",
        poses = listOf(Pose(154, 148, 83, Angulos(-83, -83), Angulos(0, 90), cabeza = 70)),
    ),
    "sentadilla_mancuerna" to Dibujo(
        equipo = SUELO,
        poses = listOf(
            Pose(146, 99, 0, PARADO, Hasta(170, 65, -1), giro = 90),
            Pose(118, 132, 32, PARADO, Hasta(166, 105, -1), giro = 90),
        ),
        accesorio = Mancuerna,
        principal = 1,
        bajaPrimero = true,
    ),
    "subida_cajon" to Dibujo(
        equipo = "M162 162H226V178M162 162V178M90 178H226",
        poses = listOf(
            Pose(140, 100, 8, Hasta(178, 150, 1), Angulos(0, 6), otraPierna = Hasta(134, 166, 1)),
            Pose(178, 83, 0, Hasta(178, 150, 1), Angulos(0, 6), otraPierna = Hasta(146, 142, 1, pie = 20)),
        ),
        accesorio = Mancuerna,
    ),
    "peso_muerto_rumano" to Dibujo(
        equipo = SUELO,
        poses = listOf(
            Pose(146, 99, 0, PARADO, Angulos(4, 8)),
            Pose(124, 104, 68, PARADO, Angulos(-6, -4)),
        ),
        accesorio = Mancuerna,
        principal = 1,
        bajaPrimero = true,
    ),
    "bicho_muerto" to Dibujo(
        equipo = "M56 178H230",
        poses = listOf(
            Pose(
                150, 160, -90, Angulos(175, 90), Angulos(180, 180),
                otraPierna = Angulos(175, 90), otroBrazo = Angulos(180, 180),
            ),
            Pose(
                150, 160, -90, Angulos(102, 92), Angulos(180, 180),
                otraPierna = Angulos(175, 90), otroBrazo = Angulos(255, 255),
            ),
        ),
        principal = 1,
        bajaPrimero = true,
    ),
    "press_pecho_maquina" to Dibujo(
        equipo = ASIENTO_RESPALDO,
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Hasta(134, 98, -1)),
            Pose(110, 132, 0, SENTADO, Hasta(158, 92, -1)),
        ),
        accesorio = Agarre,
        principal = 1,
    ),
    "press_mancuernas_suelo" to Dibujo(
        equipo = "M56 178H230",
        poses = listOf(
            Pose(150, 160, -90, PIES_CERCA, Angulos(80, 180)),
            Pose(150, 160, -90, PIES_CERCA, Angulos(180, 180)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "aperturas_maquina" to Dibujo(
        equipo = "M150 56V136M124 142H176M150 142V178M124 178H176",
        poses = listOf(
            Pose(150, 126, 0, PIERNA_DE_FRENTE, Puntos(188, 86, 212, 80)),
            Pose(150, 126, 0, PIERNA_DE_FRENTE, Puntos(176, 94, 157, 86)),
        ),
        accesorio = Agarre,
        vista = Vista.FRENTE,
    ),
    "banca_plana" to Dibujo(
        equipo = "M84 138H168M96 138V178M156 138V178M52 178H210M58 178V72H66",
        poses = listOf(
            Pose(150, 121, -90, Hasta(186, 166, 1), Angulos(80, 180)),
            Pose(150, 121, -90, Hasta(186, 166, 1), Angulos(180, 180)),
        ),
        accesorio = BarraDeLado,
        principal = 1,
    ),
    "banca_inclinada" to Dibujo(
        equipo = "M64 102L104 146H134M112 146V178M90 178H172",
        poses = listOf(
            Pose(112, 134, -42, Hasta(146, 166, 1), Hasta(104, 92, -1)),
            Pose(112, 134, -42, Hasta(146, 166, 1), Hasta(90, 51, -1)),
        ),
        accesorio = BarraDeLado,
        principal = 1,
    ),
    "banca_declinada" to Dibujo(
        equipo = "M84 150L163 119L186 113M102 143V178M158 121V178M84 178H206M182 138H204",
        poses = listOf(
            Pose(150, 106, -112, Angulos(100, 14, pie = -14), Hasta(116, 99, -1)),
            Pose(150, 106, -112, Angulos(100, 14, pie = -14), Hasta(110, 76, -1)),
        ),
        accesorio = BarraDeLado,
        principal = 1,
    ),
    "press_banca_mancuernas" to Dibujo(
        equipo = "M84 138H168M96 138V178M156 138V178M76 178H210",
        poses = listOf(
            Pose(150, 121, -90, Hasta(186, 166, 1), Angulos(80, 180)),
            Pose(150, 121, -90, Hasta(186, 166, 1), Angulos(180, 180)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "press_declinado_mancuernas" to Dibujo(
        equipo = "M84 150L163 119L186 113M102 143V178M158 121V178M84 178H206M182 138H204",
        poses = listOf(
            Pose(150, 106, -112, Angulos(100, 14, pie = -14), Hasta(116, 99, -1)),
            Pose(150, 106, -112, Angulos(100, 14, pie = -14), Hasta(110, 76, -1)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "cruce_polea_alta" to Dibujo(
        equipo = "M62 178V6M238 178V6M52 178H248",
        poses = listOf(
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(187, 46, 208, 34)),
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(176, 72, 157, 90)),
        ),
        accesorio = Poleas(238, 12),
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "cruce_polea_media" to Dibujo(
        equipo = "M62 178V6M238 178V6M52 178H248",
        poses = listOf(
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(188, 58, 211, 56)),
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(180, 66, 157, 62)),
        ),
        accesorio = Poleas(238, 56),
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "cruce_polea_baja" to Dibujo(
        equipo = "M62 178V6M238 178V6M52 178H248",
        poses = listOf(
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(184, 70, 204, 84)),
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(178, 66, 157, 50)),
        ),
        accesorio = Poleas(238, 160),
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "flexiones_inclinadas" to Dibujo(
        equipo = "M162 138H236M174 138V178M224 138V178M56 178H244",
        poses = listOf(
            Pose(125, 113, 50, Angulos(-50, -50), Hasta(176, 128, -1)),
            Pose(134, 128, 65, Angulos(-65, -65), Hasta(176, 128, -1)),
        ),
        bajaPrimero = true,
    ),
    "jalon_polea" to Dibujo(
        equipo = "M92 146H128M110 146V178M86 178H214M206 178V6H130M206 117H140",
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Hasta(130, 42, -1), otroBrazo = Hasta(139, 46, -1)),
            Pose(110, 132, -8, SENTADO, Hasta(126, 88, -1), otroBrazo = Hasta(139, 85, -1)),
        ),
        accesorio = Cable(134, 6),
        principal = 1,
    ),
    "jalon_polea_cerrado" to Dibujo(
        equipo = "M92 146H128M110 146V178M86 178H214M206 178V6H130M206 117H140",
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Hasta(129, 42, -1), otroBrazo = Hasta(138, 45, -1)),
            Pose(110, 132, -10, SENTADO, Hasta(123, 92, -1), otroBrazo = Hasta(132, 89, -1)),
        ),
        accesorio = Cable(134, 6, AgarrePolea.TRIANGULO),
        principal = 1,
    ),
    "jalon_polea_parado" to Dibujo(
        equipo = "M95 178H250M240 178V6H212",
        poses = listOf(
            Pose(140, 99, 15, PARADO, Angulos(120, 135), otroBrazo = Angulos(129, 146)),
            Pose(140, 99, 15, PARADO, Angulos(5, 20), otroBrazo = Angulos(14, 32)),
        ),
        accesorio = Cable(212, 6),
    ),
    "remo_sentado_polea" to Dibujo(
        equipo = "M80 160H122M90 160V178M114 160V178M72 178H240M170 118V160M230 178V104",
        poses = listOf(
            Pose(100, 146, 0, Hasta(158, 140, 1, pie = -90), Hasta(147, 108, -1), otroBrazo = Hasta(148, 97, -1)),
            Pose(100, 146, 0, Hasta(158, 140, 1, pie = -90), Hasta(118, 117, -1), otroBrazo = Hasta(123, 106, -1)),
        ),
        accesorio = Cable(230, 106),
        principal = 1,
    ),
    "remo_mancuerna" to Dibujo(
        equipo = BANCO,
        poses = listOf(
            Pose(
                128, 102, 78, Hasta(118, 166, 1), Angulos(0, 0),
                otraPierna = RODILLA_EN_BANCO, otroBrazo = MANO_EN_BANCO,
            ),
            Pose(
                128, 102, 78, Hasta(118, 166, 1), Angulos(-85, 0),
                otraPierna = RODILLA_EN_BANCO, otroBrazo = MANO_EN_BANCO,
            ),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "press_hombros_maquina" to Dibujo(
        equipo = ASIENTO_RESPALDO,
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Hasta(134, 78, -1)),
            Pose(110, 132, 0, SENTADO, Hasta(122, 38, -1)),
        ),
        accesorio = Agarre,
        principal = 1,
    ),
    "press_hombros_mancuernas" to Dibujo(
        equipo = ASIENTO_RESPALDO,
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Hasta(134, 78, -1)),
            Pose(110, 132, 0, SENTADO, Hasta(122, 38, -1)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "elevaciones_laterales" to Dibujo(
        equipo = "M95 178H205",
        poses = listOf(
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Angulos(10, 6)),
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Angulos(88, 82)),
        ),
        accesorio = Mancuerna,
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "remo_cara" to Dibujo(
        equipo = "M95 178H250M240 178V28",
        poses = listOf(
            Pose(146, 99, 0, PARADO, Puntos(171, 51, 194, 46), otroBrazo = Puntos(173, 47, 196, 39)),
            Pose(146, 99, 0, PARADO, Puntos(137, 51, 161, 48), otroBrazo = Puntos(150, 46, 170, 37)),
        ),
        accesorio = Cable(240, 38, AgarrePolea.SOGA),
        principal = 1,
    ),
    "curl_biceps_mancuerna" to Dibujo(
        equipo = SUELO,
        poses = listOf(
            Pose(146, 99, 0, PARADO, Angulos(0, 12)),
            Pose(146, 99, 0, PARADO, Angulos(0, 140)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "curl_martillo" to Dibujo(
        equipo = SUELO,
        poses = listOf(
            Pose(146, 99, 0, PARADO, Angulos(0, 12), giro = -12),
            Pose(146, 99, 0, PARADO, Angulos(0, 135), giro = -100),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "extension_triceps_polea" to Dibujo(
        equipo = "M95 178H224M214 178V6H178",
        poses = listOf(
            Pose(146, 99, 6, PARADO, Angulos(0, 115), otroBrazo = Angulos(24, 108)),
            Pose(146, 99, 6, PARADO, Angulos(0, 14), otroBrazo = Angulos(14, 40)),
        ),
        accesorio = Cable(178, 6),
        principal = 1,
    ),
    "extension_triceps_mancuerna" to Dibujo(
        equipo = ASIENTO,
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Angulos(187, 290)),
            Pose(110, 132, 0, SENTADO, Angulos(187, 180)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "puente_gluteos" to Dibujo(
        equipo = "M56 178H230",
        poses = listOf(
            Pose(150, 160, -90, Hasta(192, 166, 1), Angulos(82, 90), cabeza = -90),
            Pose(147, 143, -112, Hasta(192, 166, 1), Angulos(82, 90), cabeza = -90),
        ),
        principal = 1,
    ),
    "elevacion_cadera_banco" to Dibujo(
        equipo = "M70 138H104M78 138V178M98 138V178M62 178H214",
        poses = listOf(
            Pose(140, 150, -52, Hasta(182, 166, 1), Hasta(146, 134, 1)),
            Pose(150, 122, -90, Hasta(182, 166, 1), Hasta(148, 105, 1)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "sentadilla_banco" to Dibujo(
        equipo = "M70 146H118M80 146V178M108 146V178M60 178H214",
        poses = listOf(
            Pose(146, 99, 0, PARADO, Angulos(82, 86)),
            Pose(112, 132, 30, PARADO, Angulos(82, 86)),
        ),
        principal = 1,
        bajaPrimero = true,
    ),
    "zancada_atras" to Dibujo(
        equipo = "M75 178H214",
        poses = listOf(
            Pose(160, 99, 0, Hasta(160, 166, 1), Angulos(0, 6), otraPierna = Hasta(158, 166, 1)),
            Pose(146, 122, 0, Hasta(168, 166, 1), Angulos(0, 6), otraPierna = Hasta(98, 157, 1, pie = 45)),
        ),
        accesorio = Mancuerna,
        principal = 1,
        bajaPrimero = true,
    ),
    "patada_gluteo_polea" to Dibujo(
        equipo = "M84 178H222M202 178V40",
        poses = listOf(
            Pose(
                140, 99, 16, Angulos(14, 4), Hasta(196, 76, -1),
                otraPierna = Hasta(138, 166, 1), otroBrazo = Hasta(196, 66, -1),
            ),
            Pose(
                140, 99, 24, Angulos(-40, -48), Hasta(196, 76, -1),
                otraPierna = Hasta(138, 166, 1), otroBrazo = Hasta(196, 66, -1),
            ),
        ),
        accesorio = CableTobillo(202, 164),
        principal = 1,
    ),
    "maquina_abductores" to Dibujo(
        equipo = "M150 56V136M120 142H180M150 142V178M124 178H176M180 128V142M120 128V142",
        poses = listOf(
            Pose(150, 126, 0, Puntos(161, 138, 161, 166), Puntos(180, 102, 180, 125)),
            Pose(150, 126, 0, Puntos(190, 135, 196, 163), Puntos(180, 102, 180, 125)),
        ),
        accesorio = Almohadillas(1),
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "hiperextension_banco" to Dibujo(
        equipo = "M144 118L130 132M137 126V178M80 144L102 166M92 156V178M76 178H200",
        poses = listOf(
            Pose(140, 96, 45, Angulos(-45, -45), Angulos(-25, 105)),
            Pose(140, 96, 130, Angulos(-45, -45), Angulos(-110, 20)),
        ),
        principal = 1,
        bajaPrimero = true,
    ),
    "maquina_aductores" to Dibujo(
        equipo = "M150 56V136M120 142H180M150 142V178M124 178H176M180 128V142M120 128V142",
        poses = listOf(
            Pose(150, 126, 0, Puntos(190, 135, 196, 163), Puntos(180, 102, 180, 125)),
            Pose(150, 126, 0, Puntos(164, 138, 164, 166), Puntos(180, 102, 180, 125)),
        ),
        accesorio = Almohadillas(-1),
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "curl_femoral_acostado" to Dibujo(
        equipo = "M118 138H206M130 138V178M194 138V178M100 178H222",
        poses = listOf(
            Pose(142, 124, 90, Angulos(-90, -90), Hasta(204, 156, -1), cabeza = 75),
            Pose(142, 124, 90, Angulos(-90, -170), Hasta(204, 156, -1), cabeza = 75),
        ),
        accesorio = Rodillo(-1),
        principal = 1,
    ),
    "elevacion_talones_sentado" to Dibujo(
        equipo = "M84 140H122M103 140V178M84 178H190M154 170H186",
        poses = listOf(
            Pose(104, 126, 0, Hasta(137, 161, 1, pie = -10), Hasta(128, 112, -1)),
            Pose(104, 126, 0, Hasta(144, 151, 1, pie = 28), Hasta(130, 104, -1)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "perro_pajaro" to Dibujo(
        equipo = "M56 178H230",
        poses = listOf(
            Pose(
                120, 134, 73, RODILLA_EN_SUELO, Angulos(0, 0), cabeza = 75,
                otraPierna = RODILLA_EN_SUELO, otroBrazo = Angulos(0, 0),
            ),
            Pose(
                120, 134, 73, Angulos(-95, -95, pie = 95), Angulos(0, 0), cabeza = 75,
                otraPierna = RODILLA_EN_SUELO, otroBrazo = Angulos(105, 100),
            ),
        ),
        principal = 1,
    ),
    "plancha_lateral" to Dibujo(
        equipo = "M56 178H230",
        poses = listOf(
            Pose(
                130, 150, 65, Puntos(103, 168, 90, 161), Angulos(0, 90),
                otraPierna = Puntos(97, 157, 84, 149), otroBrazo = Hasta(130, 136, -1),
            ),
        ),
        vista = Vista.FRENTE,
    ),
    "encogimiento_abdominal" to Dibujo(
        equipo = "M56 178H230",
        poses = listOf(
            Pose(150, 160, -90, PIES_CERCA, Puntos(127, 151, 110, 148)),
            Pose(150, 160, -62, PIES_CERCA, Puntos(134, 141, 120, 131), cabeza = -50),
        ),
        principal = 1,
    ),
    "press_inclinado_mancuernas" to Dibujo(
        equipo = "M64 102L104 146H134M112 146V178M90 178H172",
        poses = listOf(
            Pose(112, 134, -42, Hasta(146, 166, 1), Hasta(104, 92, -1)),
            Pose(112, 134, -42, Hasta(146, 166, 1), Hasta(90, 51, -1)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "flexiones_rodillas" to Dibujo(
        equipo = "M50 178H220",
        poses = listOf(
            Pose(120, 148, 55, Angulos(-55, -125), Hasta(168, 169, -1)),
            Pose(125, 161, 78, Angulos(-78, -125), Hasta(168, 169, -1)),
        ),
        bajaPrimero = true,
    ),
    "remo_maquina" to Dibujo(
        equipo = "M92 146H128M110 146V178M86 178H214M200 178V110H130M130 82V112",
        poses = listOf(
            Pose(110, 132, 0, SENTADO, Hasta(158, 92, -1)),
            Pose(110, 132, 0, SENTADO, Hasta(124, 104, -1)),
        ),
        accesorio = Agarre,
        principal = 1,
    ),
    "elevaciones_frontales" to Dibujo(
        equipo = SUELO,
        poses = listOf(
            Pose(146, 99, 0, PARADO, Angulos(6, 12)),
            Pose(146, 99, 0, PARADO, Angulos(84, 92), giro = -90),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "aperturas_inversas" to Dibujo(
        equipo = "M150 56V136M124 142H176M150 142V178M124 178H176",
        poses = listOf(
            Pose(150, 126, 0, PIERNA_DE_FRENTE, Puntos(176, 90, 158, 84)),
            Pose(150, 126, 0, PIERNA_DE_FRENTE, Puntos(189, 82, 213, 80)),
        ),
        accesorio = Agarre,
        principal = 1,
        vista = Vista.ESPALDA,
    ),
    "curl_biceps_polea" to Dibujo(
        equipo = "M95 178H224M210 178V150",
        poses = listOf(
            Pose(146, 99, 0, PARADO, Angulos(0, 20), otroBrazo = Angulos(14, 34)),
            Pose(146, 99, 0, PARADO, Angulos(0, 140), otroBrazo = Angulos(14, 126)),
        ),
        accesorio = Cable(210, 154),
        principal = 1,
    ),
    "patada_triceps" to Dibujo(
        equipo = BANCO,
        poses = listOf(
            Pose(
                128, 102, 78, Hasta(118, 166, 1), Angulos(-82, 0),
                otraPierna = RODILLA_EN_BANCO, otroBrazo = MANO_EN_BANCO,
            ),
            Pose(
                128, 102, 78, Hasta(118, 166, 1), Angulos(-82, -84), giro = 90,
                otraPierna = RODILLA_EN_BANCO, otroBrazo = MANO_EN_BANCO,
            ),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
    "extension_triceps_triangulo" to Dibujo(
        equipo = "M95 178H224M214 178V6H178",
        poses = listOf(
            Pose(146, 99, 6, PARADO, Angulos(0, 115), otroBrazo = Angulos(24, 108)),
            Pose(146, 99, 6, PARADO, Angulos(0, 14), otroBrazo = Angulos(14, 40)),
        ),
        accesorio = Cable(178, 6, AgarrePolea.TRIANGULO),
        principal = 1,
    ),
    "extension_triceps_soga" to Dibujo(
        equipo = "M95 178H224M214 178V6H178",
        poses = listOf(
            Pose(146, 99, 6, PARADO, Angulos(0, 115), otroBrazo = Angulos(14, 110)),
            Pose(146, 99, 6, PARADO, Angulos(0, 4), otroBrazo = Angulos(14, 46)),
        ),
        accesorio = Cable(178, 6, AgarrePolea.SOGA),
        principal = 1,
    ),
    "curl_biceps_barra" to Dibujo(
        equipo = "M95 178H205",
        poses = listOf(
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(168, 77, 170, 101)),
            Pose(150, 98, 0, Angulos(6, 3, pie = 0), Puntos(168, 77, 169, 59)),
        ),
        accesorio = Barra,
        principal = 1,
        vista = Vista.FRENTE,
    ),
    "curl_banco_inclinado" to Dibujo(
        equipo = "M64 102L104 146H134M112 146V178M90 178H172",
        poses = listOf(
            Pose(112, 134, -42, Hasta(146, 166, 1), Angulos(0, 8)),
            Pose(112, 134, -42, Hasta(146, 166, 1), Angulos(0, 138)),
        ),
        accesorio = Mancuerna,
        principal = 1,
    ),
)

internal val CELEBRACION = Dibujo(
    equipo = "",
    poses = listOf(Pose(150, 104, 0, Angulos(12, 6, pie = 0), Angulos(140, 165))),
    vista = Vista.FRENTE,
)
