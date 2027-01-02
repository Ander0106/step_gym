# Plan de Step_Gym

Estado (2026-12-28): la app está construida y en prueba con usuarios; sus comentarios entran como cambios en [requisitos.md](requisitos.md). Las vistas actuales están en [CLAUDE.md](../CLAUDE.md).

Detalle por etapa: etapas 1 y 2 construidas y probadas en emulador. Etapas 3 y 4 construidas, con pruebas automáticas y sin revisión visual. La cámara todavía no se probó en un teléfono. Etapa 5: listos los 40 ejercicios, las fuentes, los recordatorios, la revisión automática de accesibilidad y las guías; el instructor Gabriel revisó todo el contenido el 2026-12-26; **la prueba con usuarios ya empezó**. Falta completar un entrenamiento real en un teléfono.

## 1. Qué construimos

Una app que le dice al principiante **qué hacer hoy, cómo hacerlo y con cuánto peso**, aunque no haya un instructor.

- **Usuarios:** quien recién empieza y quien lleva unos meses pero sigue con dudas.
- **Referencia visual:** `diseno/cristal-solido-normal.png` y `diseno/cristal-solido-oscuro.png` (cristal líquido sobre fondo sólido, elegido el 2026-12-26).
- **Referencia de comportamiento:** la propia app y [requisitos.md](requisitos.md). `prototipo/` ya no se usa.

### Decisiones ya tomadas

- Solo Android por ahora.
- Planes, ejercicios y rutinas según el nivel de la persona (sección 4).
- Sin IA: reglas claras y explicables.
- Sin cuenta ni servidor al inicio. Los datos viven en el teléfono.
- Funciona sin internet.
- Modo claro, oscuro o automático (inicial: sigue al teléfono). Color a elección entre ocho, suaves y vivos; el inicial es azul. El fondo no cambia con el color.
- Letra: Figtree, incluida en la app (licencia libre OFL).
- Verde = avance, amarillo = aviso, rojo = error. No cambian con el color elegido.

### Fuera de la versión 1

Nutrición, cuentas de entrenador, sincronización, red social y calorías quemadas.

## 2. Arquitectura y tecnologías

Ver [arquitectura.md](arquitectura.md).

## 3. Requisitos y datos

Ver [requisitos.md](requisitos.md) y [modelo-datos.md](modelo-datos.md).

## 4. Reglas de entrenamiento

Revisadas por el instructor el 2026-12-26. Lo que pidió cambiar ya está aplicado; lo que quedó por aclarar está en la sección 9.

1. **Primera vez:** empezar liviano, terminando con unas 3 repeticiones de reserva.
2. **Subir:** objetivo completo en todas las series, dos sesiones seguidas, con el mismo peso y sin llegar al límite.
3. **Repetir:** si no completó el objetivo.
4. **Bajar:** si llegó al límite sin completar, un paso menos (2,5 kg en máquinas o 1 kg en mancuernas) con el objetivo completo.
5. **Volver tras una pausa:** 10 % menos desde 14 días sin entrenar y 20 % menos desde 28.
6. **Máquina ocupada:** ofrecer una alternativa del mismo músculo, con su propio historial.

Cómo quedaron en la app (`Progresion.kt`), para que el entrenador las revise:

- Subir suma 2,5 kg o 5 lb en máquinas, y 1 kg o 2 lb en mancuernas.
- Completar es hacer todas las series, llegar al objetivo en cada una y no cambiar de peso.
- El esfuerzo ya no se pregunta (2026-12-28): se deduce de lo anotado. Las respuestas guardadas siguen contando. **Gabriel debe confirmar estos números:**
  - 2 repeticiones de más o más en todas las series: sube un paso sin esperar otra sesión.
  - Le faltan repeticiones dos sesiones seguidas con el mismo peso: baja un paso. Dejar series sin hacer no cuenta.
- Completar llegando al límite no sube: repite el peso hasta que sobre algo.
- Sin peso (plancha): mantener la mejor marca y, al llegar al objetivo, sumar un poco más.
- La pausa es el mayor hueco **sin entrenar nada** desde la última vez de ese ejercicio. El peso baja a un múltiplo de lo que suma el ejercicio, así que en pesos chicos puede bajar más del 20 %.

### Niveles

| Nivel | Para quién | Plan | Cómo ayuda la app |
|---|---|---|---|
| **1. Principiante** | Nunca entrenó, o lo dejó hace mucho | Cuerpo completo, 2 o 3 días, máquinas y movimientos simples | Guía cada paso y decide por la persona |
| **2. En progreso** | Entrena seguido y ya domina lo básico | Más ejercicios libres y variantes, 3 o 4 días | Explica por qué y ofrece opciones |
| **3. Intermedio** | Lleva tiempo constante y progresa más lento | Grupos musculares o Libre, de 2 a 6 días | Combina músculos o arma su propia rutina |

- Están los tres niveles. El 3 se agregó el 2026-12-28 y **falta que lo revise el instructor**. Un nivel avanzado, solo si los usuarios lo piden.
- El nivel inicial sale del cuestionario: constancia reciente y ejercicios que sabe hacer. No se le pide a la persona que se clasifique sola.
- Para subir de nivel cuentan las sesiones completadas, la constancia y la técnica, no solo el tiempo. Los valores exactos los define el entrenador.
- La app **propone** subir y la persona decide. También puede bajar sin perder su historial.
- Cada ejercicio indica desde qué nivel se recomienda.

### Plan de principiante

La persona elige el modo y los días (de 2 a 5, empieza en 5). Puede cambiarlos cuando quiera sin perder su historial.

| Modo | Cómo se turna | Series por ejercicio |
|---|---|---|
| **Cuerpo completo** | Rutinas A y B, sin repetir ejercicios de un día al otro | 3 |
| **Un músculo por día** | Piernas y abdomen, pecho y tríceps, espalda y abdomen, hombros y abdomen, brazos | 3 |

- Cada día tiene 6 ejercicios en el nivel 1 y 7 en el nivel 2, como pidió el instructor.
- El descanso entre series se elige en Ajustes: 60, 90, 120 o 150 segundos. Empieza en 90.
- El plan sigue el orden de las rutinas, no el calendario: si falta un día, continúa donde quedó.
- Siempre se empieza con 3 series, y cada persona las cambia al entrenar (R52). Hasta el 2026-12-28, cuerpo completo con 4 o 5 días bajaba a 2, aprobado por el instructor: falta avisarle del cambio.

### Nivel 3, intermedio

De 2 a 6 días, con dos modos. Se elige en la bienvenida o en Mi plan: la app todavía no propone subir del 2 al 3.

- **Grupos musculares:** espalda y tríceps, pecho y bíceps, piernas y hombros. Son 6 rutinas de 7 ejercicios: con 6 días, cada grupo se trabaja dos veces por semana. La segunda vuelta cambia el orden y parte de los ejercicios. Cada ejercicio tiene siempre la misma meta de repeticiones, para que la sugerencia de peso siga sirviendo.
- **Libre:** la persona arma cada día, desde Mi plan o desde Hoy cuando le toca. Se turnan solo los días elegidos. Lo que cambia antes de empezar queda guardado; con el entrenamiento abierto vale por hoy, salvo que elija guardarlo.

### Nivel 2 y Elegir músculo

- **Nivel inicial:** 2 si entrena 2 o más veces por semana y hace lo básico con mancuernas sin ayuda. Si no, 1.
- **Proponer subir:** 24 sesiones, y al menos 2 días de entrenamiento en 6 de las últimas 8 semanas. La persona confirma que controla la técnica. Si dice que no, se vuelve a proponer 12 sesiones después.
- **Qué cambia en el nivel 2:** más mancuernas, 7 ejercicios por día y 4 series en el principal al trabajar por músculo. Todavía no cambia cuánto explica la app.
- **Elegir músculo:** entrenamiento suelto. El plan solo avanza si era la zona que tocaba. Avisa si se trabajó hoy o ayer, pero no lo impide.

El instructor revisó estos valores; falta aclarar los días para pasar de nivel (`Niveles.kt`, `Planes.kt`, `catalogo.json`).

## 5. Contenido

Es la parte que no depende de programar y la que más puede frenar el lanzamiento.

- 64 ejercicios, cada uno con dibujo, textos, otra opción y una fuente. El instructor aprobó 40; faltan tríceps en polea con triángulo y con soga, curl de bíceps con barra, curl en banco inclinado, los jalones en polea cerrado y parado, y ocho de pecho: banca plana, inclinada y declinada con barra, press plano y declinado con mancuernas, y cruce en polea alta, media y baja; y diez de piernas: patada de glúteo en polea, máquina de abductores, máquina de aductores, hiperextensión en banco, prensa a 45°, sentadilla hack, en V, con palanca, en Smith y con barra. Los jalones, los de pecho y los de piernas se agregan desde Elegir ejercicios: no están en ninguna rutina. Falta que diga desde qué nivel ofrecer la banca y la sentadilla con barra (hoy, todos).
- 21 de ellos citan un artículo o una lista de ACE, no la ficha exacta de ese ejercicio. La guía del entrenador los señala.
- Fuente general de las reglas: posición del ACSM de 2026, https://pmc.ncbi.nlm.nih.gov/articles/PMC12965823. Solo se consultó el resumen.
- Por ejercicio: textos, video o ilustración, alternativas, fuente y revisión de un entrenador.
- Los videos deben ser propios o tener licencia para uso en apps.
- Un ejercicio sin `revisadoPor` no sale en la versión pública.

## 6. Privacidad y salud

- Fotos en almacenamiento interno, protegidas desde el principio (se puede quitar) y ocultas en la vista de apps recientes.
- Fotos excluidas de la copia automática de Android en la nube. Sí pasan al transferir los datos de un teléfono a otro.
- El bloqueo usa el PIN, la huella o el rostro del propio teléfono y se vuelve a cerrar al salir de la app.
- El archivo exportado no lleva contraseña, y la app lo avisa si incluye fotos.
- Exportar y borrar todos los datos desde Ajustes.
- Cuestionario de salud al inicio. Si hay señales de riesgo, recomendar consultar a un profesional.
- Mensaje visible: la app no reemplaza a un médico ni a un entrenador.

## 7. Etapas

Cada etapa termina con algo que se puede instalar y probar.

### Etapa 1. Base y registro
Proyecto, tema con los tres colores, catálogo con 9 ejercicios, Hoy, Entrenamiento, Resumen y Cómo se hace.
**Lista cuando:** se completa un entrenamiento en un teléfono real, se cierra la app a la mitad y no se pierde ninguna serie.

### Etapa 2. Progresión e historial
Sugerencia de peso, historial, notas, alternativas, corrección de series, y kilos o libras.
**Lista cuando:** cada regla de la sección 4 tiene pruebas automáticas y la sugerencia coincide con el prototipo.

### Etapa 3. Inicio y planes
Bienvenida, cuestionario, niveles 1 y 2, Tu plan, Elegir músculo y vuelta tras una pausa.
**Lista cuando:** una persona nueva llega a su primer entrenamiento sin ayuda.

### Etapa 4. Progreso
Pantalla Progreso, peso corporal, fotos con silueta, bloqueo, exportar y borrar datos.
**Lista cuando:** las fotos no aparecen en la galería y la exportación contiene todos los registros.

### Etapa 5. Contenido y prueba con usuarios
Catálogo completo y revisado, recordatorios, accesibilidad, y prueba con 10 a 15 principiantes.
**Lista cuando:** se corrigieron los problemas que se repitieron entre los usuarios.

- Guía para los usuarios: [prueba-usuarios.md](prueba-usuarios.md).
- Guía para el entrenador: página «Revisión del entrenador». Sus respuestas traen el id de cada ejercicio; con ellas se corrige `catalogo.json` y se completa `revisadoPor`.

### Etapa 6. Publicación
Nombre definitivo, política de privacidad y ficha de Google Play. El ícono está listo: `docs/logo/icono-512.png` para la ficha y `docs/logo/logo.svg` para ampliarlo.
Los requisitos de Google Play sobre apps de salud y pruebas previas cambian: hay que revisarlos al llegar aquí.

## 8. Riesgos

| Riesgo | Cómo lo reducimos |
|---|---|
| Nadie valida el contenido | Conseguir al entrenador durante la etapa 1 |
| Perder datos al cambiar de teléfono | Exportar ya está; todavía no se puede importar. Evaluar importación o cuentas después |
| El aviso de descanso no suena con la pantalla apagada | Probarlo en teléfonos reales en la etapa 1 |
| Crecer demasiado antes de lanzar | Lo que no esté en las etapas 1 a 5 pasa a la versión 2 |

## 9. Decisiones pendientes

1. **Registro del nombre Step_Gym.** Revisar Google Play y marcas antes de publicar.
2. ~~¿Cuerpo completo o un músculo por día?~~ Decidido: los dos, a elección de la persona.
3. ~~¿Quién es el entrenador que revisa?~~ Gabriel. En la app figura como "Instructor": falta su formación y su permiso para mostrar el nombre.
5. **Días para el nivel 2.** El instructor sugirió "mínimo 4 días, hasta 6 o 7". Falta saber si es el requisito para subir o los días del plan de nivel 2. Hoy se sube con 2 días en 6 de 8 semanas y el plan admite de 2 a 5.
4. **Identificador definitivo.** Antes de publicar: después no se puede cambiar.
