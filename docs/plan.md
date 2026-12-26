# Plan de Step_Gym

Estado: aprobado, solo Android. Etapa 1 construida y probada en emulador; falta completar un entrenamiento real en un teléfono.

## 1. Qué construimos

Una app que le dice al principiante **qué hacer hoy, cómo hacerlo y con cuánto peso**, aunque no haya un instructor.

- **Usuarios:** quien recién empieza y quien lleva unos meses pero sigue con dudas.
- **Referencia visual:** `diseno/colores-fondo-oscuro.png`. Para las pantallas que ahí no aparecen, `diseno/alternativa-d3.png`.
- **Referencia de comportamiento:** `prototipo/index.html`.

### Decisiones ya tomadas

- Solo Android por ahora.
- Planes, ejercicios y rutinas según el nivel de la persona (sección 4).
- Sin IA: reglas claras y explicables.
- Sin cuenta ni servidor al inicio. Los datos viven en el teléfono.
- Funciona sin internet.
- Fondo oscuro fijo y color a elección: terracota (inicial), azul o arena.
- Verde = avance, amarillo = aviso, rojo = error. No cambian con el color elegido.

### Fuera de la versión 1

Nutrición, cuentas de entrenador, sincronización, red social y calorías quemadas.

## 2. Arquitectura y tecnologías

Ver [arquitectura.md](arquitectura.md).

## 3. Requisitos y datos

Ver [requisitos.md](requisitos.md) y [modelo-datos.md](modelo-datos.md).

## 4. Reglas de entrenamiento

Son una propuesta. **Un entrenador debe validarlas antes de que las usen otras personas.**

1. **Primera vez:** empezar liviano, terminando con unas 3 repeticiones de reserva.
2. **Subir:** objetivo completo en todas las series, dos sesiones seguidas, con el mismo peso y sin llegar al límite.
3. **Repetir:** si no completó el objetivo.
4. **Repetir o bajar:** si llegó al límite sin completar.
5. **Volver tras una pausa:** bajar el peso. Falta definir cuánto según los días.
6. **Máquina ocupada:** ofrecer una alternativa del mismo músculo, con su propio historial.

### Niveles

| Nivel | Para quién | Plan | Cómo ayuda la app |
|---|---|---|---|
| **1. Principiante** | Nunca entrenó, o lo dejó hace mucho | Cuerpo completo, 2 o 3 días, máquinas y movimientos simples | Guía cada paso y decide por la persona |
| **2. En progreso** | Entrena seguido y ya domina lo básico | Más ejercicios libres y variantes, 3 o 4 días | Explica por qué y ofrece opciones |
| **3. Intermedio** | Lleva tiempo constante y progresa más lento | Reparto por músculos, 4 días o más | Da más control y menos explicaciones |

- La versión 1 incluye los niveles 1 y 2. El 3 se agrega después, y un nivel avanzado solo si los usuarios lo piden.
- El nivel inicial sale del cuestionario: constancia reciente y ejercicios que sabe hacer. No se le pide a la persona que se clasifique sola.
- Para subir de nivel cuentan las sesiones completadas, la constancia y la técnica, no solo el tiempo. Los valores exactos los define el entrenador.
- La app **propone** subir y la persona decide. También puede bajar sin perder su historial.
- Cada ejercicio indica desde qué nivel se recomienda.

### Punto a revisar: el reparto semanal

En los diseños puse un músculo por día (lunes pecho, miércoles espalda, viernes piernas). Para principiantes suele recomendarse más bien **cuerpo completo 2 o 3 días por semana**: cada ejercicio se practica más seguido y faltar un día no deja un músculo sin entrenar.

Propuesta: usar cuerpo completo en el plan inicial, y dejar el reparto por músculos para quien ya tiene experiencia. Cambia el contenido de la rutina, no el diseño.

## 5. Contenido

Es la parte que no depende de programar y la que más puede frenar el lanzamiento.

- Unos 40 ejercicios, empezando por los 9 del prototipo.
- Por ejercicio: textos, video o ilustración, alternativas, fuente y revisión de un entrenador.
- Los videos deben ser propios o tener licencia para uso en apps.
- Un ejercicio sin `revisadoPor` no sale en la versión pública.

## 6. Privacidad y salud

- Fotos en almacenamiento interno, con bloqueo opcional y ocultas en la vista de apps recientes.
- Fotos excluidas de la copia automática de Android, salvo que la persona la active.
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

### Etapa 6. Publicación
Nombre definitivo, ícono, política de privacidad y ficha de Google Play.
Los requisitos de Google Play sobre apps de salud y pruebas previas cambian: hay que revisarlos al llegar aquí.

## 8. Riesgos

| Riesgo | Cómo lo reducimos |
|---|---|
| Nadie valida el contenido | Conseguir al entrenador durante la etapa 1 |
| Perder datos al cambiar de teléfono | Exportar en la etapa 4; evaluar cuentas después |
| El aviso de descanso no suena con la pantalla apagada | Probarlo en teléfonos reales en la etapa 1 |
| Crecer demasiado antes de lanzar | Lo que no esté en las etapas 1 a 5 pasa a la versión 2 |

## 9. Decisiones pendientes

1. **Registro del nombre Step_Gym.** Revisar Google Play y marcas antes de publicar.
2. **¿Cuerpo completo o un músculo por día?** Antes de la etapa 3. Recomendación: cuerpo completo para principiantes.
3. **¿Quién es el entrenador que revisa?** Antes de la etapa 5; mejor durante la etapa 1.
4. **Identificador definitivo.** Antes de publicar: después no se puede cambiar.
