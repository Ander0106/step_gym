# Requisitos de Step_Gym

# Etapa 1

Alcance: completar un entrenamiento real y no perder ningún registro.
Las etapas siguientes están en [plan.md](plan.md); sus requisitos se escriben al empezar cada una.

## Qué debe hacer

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R1 | Ver la rutina de hoy | Hoy muestra los ejercicios en orden y resalta el que toca |
| R2 | Empezar un entrenamiento | Se abre el primer ejercicio y queda un entrenamiento en curso |
| R3 | Registrar una serie | Con un toque se guardan peso y repeticiones, o segundos |
| R4 | Cambiar los valores | Se puede usar + y −, o escribir el número |
| R5 | Recordar la última vez | Se ven peso y repeticiones de la última sesión terminada con ese ejercicio |
| R6 | Descansar entre series | Empieza una cuenta de 90 segundos que se puede saltar o alargar. Se ve grande en el anillo, en el lugar del dibujo, y nada más se mueve de lugar. El anillo dice la etapa: "Haciendo ejercicio" o "Descansando". Antes de la primera serie de cada entrenamiento, una frase explica que el descanso empieza al tocar "Serie lista" |
| R7 | Continuar tras cerrar la app | Vuelve al mismo ejercicio, con todas las series y el descanso correcto |
| R8 | Terminar o cancelar | Está en el menú ⋯ del entrenamiento, separado del resto. Terminar guarda y muestra el resumen; cancelar pide confirmación |
| R9 | Ver el resumen | Muestra ejercicios, series y duración, primero lo que mejoró con la vez anterior y después el resto. "Listo" queda siempre a la vista. Si todo es nuevo, una sola frase dice que la próxima vez se verá el avance |
| R10 | Ver cómo se hace | Muestra dibujo, pasos, ajustes y errores sin perder el entrenamiento |
| R11 | Elegir el color | Ocho colores: suaves (azul, el inicial, terracota, arena y lavanda) y vivos (azul eléctrico, violeta, fucsia y lima). Cambia al tocarlo, con una muestra de Hoy arriba, en modo claro y oscuro, y se conserva. Verde, naranja y rojo no se ofrecen: ya significan hecho, músculo trabajado y borrar |

## Cómo debe comportarse

| Id | Requisito | Cómo se comprueba |
|---|---|---|
| C1 | Funciona sin internet | Recorrido completo en modo avión |
| C2 | No pierde series | Cerrar la app a la fuerza después de guardar cada serie |
| C3 | Se usa con una mano | Zonas táctiles de 48 dp o más; "Serie lista" visible sin desplazarse |
| C4 | Se lee bien | Contraste de 4,5 a 1 o más; usable con letra al 200 % |
| C5 | Es accesible | Recorrido completo con TalkBack |
| C6 | Respeta la privacidad | La app no pide permiso de internet en esta etapa |

## Casos límite

- Peso cero o vacío, y decimales con coma o con punto.
- Terminar sin ninguna serie: se ofrece cancelar.
- Terminar con ejercicios incompletos: se guarda lo hecho.
- Entrenar dos veces el mismo día.
- Empezar antes de medianoche y terminar después: cuenta para el día en que empezó.
- Cambiar la hora del teléfono durante el descanso.
- Tocar dos veces seguidas "Serie lista": no debe duplicar la serie.

## Fuera de esta etapa

Sugerencia de peso, notas, máquina ocupada, corregir series, libras, niveles, progreso y fotos.

# Etapa 2: progresión e historial

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R12 | Sugerir el peso de hoy | Aparece ya escrito y con una frase que explica por qué. Se calcula solo con lo anotado y siempre se puede cambiar |
| R13 | ~~Preguntar el esfuerzo~~ | Quitado el 2026-12-28: molestaba. El peso se sugiere por las repeticiones completadas. Las respuestas ya guardadas siguen contando |
| R14 | Ver el historial | Cómo se hace muestra primero los pasos, justo debajo del dibujo. Después, la fila "Última vez" se abre y muestra las últimas 6 sesiones de ese ejercicio |
| R15 | Guardar una nota | Se ve en ese ejercicio hoy y en los próximos entrenamientos |
| R16 | Máquina ocupada | Cambia por otra opción antes de la primera serie, y se puede volver |
| R17 | Corregir una serie | Se toca la ficha de una serie hecha. Cambia peso o repeticiones sin tocar el descanso ni lo escrito para la siguiente |
| R18 | Retomar lo terminado | Desde el resumen se reabre el último entrenamiento y se vuelve a la lista, que muestra qué falta |
| R19 | Kilos o libras | Se elige en Ajustes, en una hoja que sube desde abajo. Cambia lo que se ve y la unidad de las series nuevas; lo guardado no se convierte |

## Casos límite

- Cambiar de unidad entre dos sesiones: se comparan convertidas, redondeadas a medio kilo o media libra.
- Cambiar el objetivo del plan: cada sesión se juzga con el que tenía ese día.
- Actualizar la app desde la versión 1 de la base: no se pierde ningún registro.
- Una alternativa que ya está en el entrenamiento no se ofrece.

## Fuera de esta etapa

Vuelta tras una pausa, niveles, planes, peso corporal y fotos. Tampoco se puede borrar una serie, solo corregirla.

# Etapa 3: inicio y planes

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R20 | Bienvenida | La primera vez muestra el logo con el nombre y pide objetivo, experiencia, cuidado de la salud y plan. Tocar una respuesta avanza y una línea arriba muestra cuánto falta. Después no vuelve a aparecer. |
| R21 | Aviso de salud | Si la persona marca un riesgo, recomienda consultar antes, y se lee antes de seguir. La respuesta no se guarda |
| R22 | Elegir el plan | Cuerpo completo o un músculo por día, de 2 a 5 días, con vista previa de lo que viene |
| R23 | Cambiar el plan | Desde Mi plan, en Ajustes, sin perder registros. Nivel, modo y días se eligen igual, con una sola línea de ayuda: la del nivel. "Guardar cambios" aparece solo si lo elegido es distinto de lo guardado |
| R24 | Seguir el orden | Hoy muestra la rutina que sigue a la última hecha, aunque se falte un día |
| R25 | Ver el avance semanal | Hoy marca con ✓ los días entrenados de la semana y avisa al cumplirla. Al terminar dice cuántos lleva de los que eligió |
| R26 | Volver tras una pausa | Hoy lo avisa y el peso aparece ya rebajado, con el motivo |
| R27 | Elegir músculo | Seis zonas con su rutina; dice si cuenta para el plan y si la zona necesita descanso |
| R28 | Nivel inicial | Sale de dos preguntas, no de que la persona se clasifique |
| R29 | Cambiar de nivel | La app propone subir y se puede decir que no; en Mi plan se sube o baja sin perder registros |

# Etapa 4: progreso

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R30 | Ver el avance | Después de la tarjeta del objetivo (R59), y empezando por lo que le importa a ese objetivo, Progreso muestra la constancia de 4 semanas y la fuerza: un renglón por ejercicio con su marca de ahora y, si se repitió, su gráfico al tocarlo. Después, el cuerpo: una fila para agregar peso o foto y, con registros, una sola tarjeta con foto, peso, comparación e historial |
| R31 | Registrar el peso | Se escribe o se mueve de a 0,1 kg, si hay uno anterior del que partir; puede haber varios por día; es opcional y no se juzga el cambio |
| R32 | Tomar una foto privada | Cámara propia con silueta y temporizador; no aparece en la galería |
| R33 | Comparar fotos | Dos fotos lado a lado, a elección, cada una con su fecha y peso, y la diferencia entre las dos |
| R34 | Bloquear las fotos | Vienen protegidas; si el teléfono no tiene PIN ni huella, Ajustes lo avisa: piden huella o rostro, con el PIN del teléfono como respaldo. Pesos, avance e historial quedan a la vista. Se pueden volver a ocultar, y se ocultan solas al salir de la app. Activarlo y quitarlo también lo pide |
| R35 | Exportar | ZIP con todos los registros y, si se elige, las fotos |
| R36 | Borrar todo | Con confirmación, que dice qué se borra; no deja registros, fotos ni preferencias |

## Casos límite

- Cada vez que se guarda se crea un registro nuevo, aunque sea el mismo día. Nunca reemplaza uno anterior.
- Sin permiso de cámara se puede guardar el peso igual.
- Si falta el archivo de una foto, el peso de ese día se sigue viendo.
- Si la exportación falla, se borra el archivo a medias.
- Si el teléfono ya no tiene bloqueo de pantalla, las fotos se abren sin pedirlo y la tarjeta lo avisa.

## Fuera de esta etapa

Volver a cargar un archivo exportado.

# Etapa 5: contenido y prueba con usuarios

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R37 | Más ejercicios | Hay 64, cada uno con dibujo, fuente y otra opción de su zona y nivel |
| R60 | Ejercicios por equipo | Al elegir, cada músculo se divide en barra, mancuernas, poleas, máquinas y sin equipo. Los grupos empiezan cerrados, dicen qué traen, cuántos ya están en la rutina y cuántos se eligieron, y se abren al tocarlos. Si un músculo usa un solo equipo, va la lista directa |
| R38 | Leer la fuente | Desde Cómo se hace se abre la página en el navegador |
| R39 | Recordar los días de entrenar | Se eligen días y hora; propone los del plan y viene apagado. Ajustes muestra la hora elegida |
| R40 | No molestar | No avisa si ya entrenó hoy o tiene un entrenamiento en curso |
| R41 | Usable con letra al doble | Nada se corta y todo botón tiene nombre, en las 11 pantallas que recorre la prueba |

## Casos límite

- El recordatorio puede llegar unos minutos tarde: la hora exacta pide un permiso especial de Android.
- Se vuelve a programar al encender el teléfono, cambiar la hora o abrir la app.
- Sin permiso de notificaciones no se activa, y se explica cómo permitirlas.
- Borrar todos los datos también quita el recordatorio.

## Falta comprobar en un teléfono

Recorrido con TalkBack, cámara con letra grande y llegada real del recordatorio.

## Cambios pedidos en la prueba con usuarios

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R45 | Elegir el modo | En Ajustes, en una hoja que sube desde abajo: claro, oscuro o automático; cambia al instante y se conserva |
| R47 | Editar la rutina de hoy | "Agregar" y "Editar" siempre se ven arriba en Hoy, como texto y en el mismo renglón que la cantidad de ejercicios, antes de empezar o con el entrenamiento abierto. No se quita uno con series ni el último |
| R48 | Sumar ejercicios de cualquier músculo | Se eligen con + y se juntan abajo por músculo; "Agregar a la rutina de hoy" vuelve a Hoy sin empezar. En verde, los músculos de hoy. Brazos y piernas se dividen por músculo. Avisa lo hecho hoy o ayer. Los de un nivel más alto solo se consultan |
| R49 | Guardar la rutina editada | Los cambios valen hasta terminar ese entrenamiento, o para siempre si se guardan. Se puede volver a la original. Si queda menos de la mitad del músculo del día, no se guarda ni avanza el plan |
| R50 | Ver la rutina agrupada | En Hoy cada músculo es un bloque con su nombre, un dibujo de cerca del músculo pintado y sus ejercicios adentro |
| R51 | Cambiar el orden | En Hoy se mantiene presionado un ejercicio y se arrastra dentro de su músculo, antes de empezar o con el entrenamiento abierto. Toca el primero que falte, sin perder series. Vale por hoy, o siempre si se guarda. Con TalkBack: "Mover arriba" y "Mover abajo" |
| R52 | Elegir cuántas series | Empieza en 3 (4 en los principales del nivel 2). Bajo el título "Series", cada una es una ficha, con − y + a los costados para quitar o sumar, de 1 a 10 y sin bajar de las anotadas, también al completar. Vale para ese ejercicio en ese entrenamiento |
| R53 | Nivel intermedio | Se elige en Mi plan o en la bienvenida, con 2 a 6 días y dos modos: Grupos musculares y Libre |
| R54 | Armar una rutina propia | En Libre se eligen los ejercicios de cada día, y se conservan. Un día vacío no se puede empezar: Hoy invita a armarlo |
| R55 | Volver a la lista al completar | Con la última serie, ya guardada, sube una hoja desde abajo con "Volver a la lista" y, como texto, "Hacer una más" (hasta 10). Al volver, el ejercicio queda completado y se vuelve a Hoy, con el próximo que falta listo para empezar y sin ningún descanso en marcha: entre ejercicios cada uno se toma lo que necesite. Tocar uno completado muestra sus series para corregirlas. Cuando no falta ninguno, Hoy ofrece terminar |
| R56 | Ver días anteriores | En Hoy los días se deslizan por semanas, o con TalkBack se mueven con las acciones "Semana anterior" y "Semana siguiente", hasta la del primer entrenamiento. Se lee "Hoy" sobre el día actual, y una pastilla de color marca el que se mira. Los días que faltan van apagados; mañana va en negrita y con un punto solo si se planificó. Tocar un día pasado muestra qué músculos se entrenaron y cada ejercicio en un renglón, con su peso y repeticiones, y en qué cambió con la vez anterior si cambió. Al volver a la pantalla siempre queda elegido hoy |
| R57 | Planificar mañana | En Hoy se toca el día siguiente, o "Planificar" al terminar, junto a lo que toca mañana, y se agrega, quita u ordena sin poder empezar. No cambia lo de hoy. Al llegar ese día es la rutina de hoy, aunque se haya faltado a la anterior; si ese día no entrena, queda para la próxima vez. Al terminar hoy se ve lo hecho, no lo que sigue. Más adelante que mañana no se planifica |
| R58 | Volver un paso en Hoy | Con el gesto de atrás se cierra la edición y, si se mira otro día, se vuelve a hoy. Solo desde hoy se sale de la app, sin aviso: lo anotado ya está guardado |
| R59 | Ver si se acerca a su objetivo | Arriba en Progreso, una tarjeta lo dice con una frase y solo con lo anotado. Ponerse en forma: cuántas de las últimas 4 semanas terminadas cumplió los días de su plan; la semana en que empezó no se le reclama. Ganar músculo: en cuántos ejercicios subió de peso en 4 semanas; dice "más fuerte", porque la app no mide músculo. Bajar de peso: diferencia entre promedios semanales. Sin datos dice que es pronto o invita a anotar el peso; si no avanza lo dice sin regañar. Se cambia ahí mismo y no toca la rutina ni los pesos |
| R46 | Diseño de cristal líquido | Todas las pantallas lo usan, y los textos contrastan en los dos modos y los tres colores |

## Cambios pedidos por el instructor

| Id | Requisito | Se cumple cuando |
|---|---|---|
| R42 | Elegir el descanso | En Ajustes, en una hoja que sube desde abajo: 60, 90, 120 o 150 segundos; vale desde la siguiente serie |
| R43 | Días más completos | 6 ejercicios por día en el nivel 1 y 7 en el nivel 2, sin repetir de un día al otro |
| R44 | Bajar cuando no se puede | Sin completar y al límite, propone un paso menos de peso |

El descanso llega a 150 segundos porque Android solo garantiza el aviso con la pantalla apagada hasta unos 3 minutos.
