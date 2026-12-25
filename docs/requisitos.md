# Requisitos de Step_Gym: etapa 1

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
| R6 | Descansar entre series | Empieza una cuenta de 90 segundos que se puede saltar o alargar |
| R7 | Continuar tras cerrar la app | Vuelve al mismo ejercicio, con todas las series y el descanso correcto |
| R8 | Terminar o cancelar | Terminar guarda y muestra el resumen; cancelar pide confirmación |
| R9 | Ver el resumen | Muestra ejercicios, series, duración y diferencia con la vez anterior |
| R10 | Ver cómo se hace | Muestra dibujo, pasos, ajustes y errores sin perder el entrenamiento |
| R11 | Elegir el color | Terracota, azul o arena; cambia al instante y se conserva |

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
