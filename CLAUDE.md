# Step_Gym

App Android de gimnasio (`com.step_gym.app`): dice qué hacer hoy, cómo y con cuánto peso. **Esta carpeta es la app real.** Ya está construida y en prueba con usuarios: los pedidos nuevos son cambios sobre ella.

`prototipo/` y `diseno/` son historia. No se editan ni sirven para saber cómo se comporta la app: manda el código. `C:\Users\alex_\Proyectos_Android\gymbody` es la carpeta vieja del prototipo.

## Vistas

Rutas en `app/src/main/java/com/step_gym/app/Navegacion.kt`; cada vista está en `pantallas/<carpeta>/`. La barra de abajo tiene Hoy, Progreso y Ajustes.

| Vista | Carpeta | Qué hace |
|---|---|---|
| Hoy | `hoy` | Días por semana (los pasados muestran lo hecho; mañana se planifica, sin empezar), rutina del día en bloques por músculo, editar, agregar y cambiar el orden arrastrando. Al completar un ejercicio se vuelve aquí; al completar todos, se termina desde aquí |
| Entrenamiento | `entrenamiento` | Ejecución: series, peso sugerido, descanso, nota, máquina ocupada y terminar. Con la última serie ofrece una más o volver a Hoy |
| Resumen | `resumen` | Lo hecho y la diferencia con la vez anterior; permite retomar |
| Cómo se hace | `ejercicio` | Dibujo, pasos, errores, historial y fuente |
| Elegir ejercicios | `elegir` | Figura y músculos arriba; abajo, sus ejercicios en grupos por equipo que se abren. Suma los de cualquier músculo a la rutina de hoy, o arma un día del modo Libre |
| Bienvenida | `plan` (`InicioPantalla`) | Objetivo, experiencia, salud y plan. Solo la primera vez |
| Mi plan | `plan` (`PlanPantalla`) | Nivel (principiante, en progreso, intermedio), modo y días; en Libre, armar cada día |
| Progreso | `progreso` | Tarjeta del objetivo, constancia, fuerza por ejercicio y cuerpo |
| Medir | `medir` | Peso corporal y foto privada con cámara propia |
| Ajustes | `ajustes` | Tres grupos de filas con su valor actual: entrenamiento, apariencia y privacidad. Descanso, unidad y modo se eligen en una hoja desde abajo |
| Color, Recordatorio | `ajustes` | Una pantalla cada uno |
| Tus datos | `datos` | Exportar y borrar todo |

## Reglas al cambiar algo

- Cambiar la lista de Hoy no cambia cómo funciona la ejecución (`entrenamiento`), salvo que se pida.
- La rutina de hoy y la de mañana se cambian solo por `EditorRutina`. Los ejercicios del mismo músculo van siempre juntos.
- Nunca se pierde una serie anotada.
- Textos en `strings.xml`, colores desde el tema, y toda acción por gesto tiene otra forma de hacerse con TalkBack.
- Requisito nuevo o cambiado: actualizar `docs/requisitos.md`. Vista nueva: actualizar esta tabla.

## Comprobar

`./gradlew :dominio:test :app:testDebugUnitTest`. No necesita emulador y tarda un par de minutos.

## Más detalle

[Arquitectura](docs/arquitectura.md) · [Requisitos](docs/requisitos.md) · [Datos](docs/modelo-datos.md) · [Plan y pendientes](docs/plan.md)
