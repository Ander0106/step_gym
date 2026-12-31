# Modelo de datos de Step_Gym

SQL de la versión 2: [esquema.sql](esquema.sql).

## Tablas de la etapa 1

```mermaid
erDiagram
  SESION ||--|{ SESION_EJERCICIO : contiene
  SESION_EJERCICIO ||--o{ SERIE : registra
  EJERCICIO_CATALOGO ||--o{ SESION_EJERCICIO : "se usa en"
  SESION {
    text id PK
    text rutina_id
    text estado
    text fecha_local
    int iniciada_en
    int terminada_en
    int orden_actual
    int descanso_hasta
  }
  SESION_EJERCICIO {
    text id PK
    text sesion_id FK
    text ejercicio_id
    text reemplaza_a
    int orden
    int series_objetivo
    int valor_objetivo
    int esfuerzo
  }
  SERIE {
    text id PK
    text sesion_ejercicio_id FK
    int numero
    int peso_centesimas
    text unidad
    int repeticiones
    int segundos
    int registrada_en
  }
```

`EJERCICIO_CATALOGO` no es una tabla: es el JSON incluido en la app. El color elegido va en DataStore.

## Por qué está así

- **El peso es un número entero en centésimas**, con su unidad. Evita errores de decimales y conserva lo que la persona escribió.
- **El objetivo se copia al empezar.** Si después cambia el plan, el historial sigue diciendo si aquel día se cumplió.
- **`fecha_local` se guarda aparte de la hora.** Un entrenamiento que cruza la medianoche, o un viaje, no cambia de día.
- **`orden_actual` y `descanso_hasta` están en la sesión** para continuar en el mismo punto.
- **Una serie no se puede duplicar:** la base rechaza dos veces el mismo número en un ejercicio.

## Reglas que controla la app

Room no permite declararlas en las entidades, así que se aplican en el repositorio, dentro de una transacción y con pruebas:

- Solo puede haber una sesión `EN_CURSO`.
- Una serie tiene repeticiones o segundos, nunca ambos.
- Si hay peso, hay unidad, y el peso no es negativo.
- Solo las sesiones `TERMINADA` cuentan para "la última vez".

## Consulta clave: el historial

```sql
SELECT se.id, s.fecha_local, se.series_objetivo, se.valor_objetivo, se.esfuerzo
FROM sesion_ejercicio se
JOIN sesion s ON s.id = se.sesion_id
WHERE se.ejercicio_id = :ejercicio
  AND s.estado = 'TERMINADA'
  AND s.iniciada_en < :antesDe
  AND EXISTS (SELECT 1 FROM serie r WHERE r.sesion_ejercicio_id = se.id)
ORDER BY s.iniciada_en DESC
LIMIT :limite;   -- 1 la última vez, 2 la sugerencia, 6 el historial
```

`:antesDe` permite que el resumen compare con la sesión anterior y no consigo misma.

## Cambios de la etapa 2 (versión 2 de la base)

- **`nota_ejercicio`**: una nota por ejercicio, con `ejercicio_id`, `texto` y `actualizada_en`. Se agrega con una migración automática, probada sobre una base de la versión 1.
- **`esfuerzo`**: 0 al límite, 1 una o dos repeticiones de margen, 2 tres o más.
- **`reemplaza_a`**: ejercicio del plan cuando se usó otra opción. Vuelve a nulo si se regresa a él.
- **La unidad elegida va en DataStore.** Cada serie conserva la unidad con la que se escribió.

## Plan elegido (etapa 3)

Objetivo, nivel, modo y días son preferencias y van en DataStore, sin tabla. El objetivo solo se usa en Progreso. La próxima rutina no se guarda: se calcula con el `rutina_id` de la última sesión terminada que pertenece al plan o que trabajó la zona que tocaba. También se guarda desde cuántas sesiones se puede volver a proponer el nivel 2. Los planes están en `catalogo.json`, por nivel y modo.

## Cambios de la etapa 4 (versión 3 de la base)

- **`medicion`**: una por cada vez que se guarda (puede haber varias por día), con peso corporal, nombre del archivo de la foto, o ambos. Se agregó con una migración automática; la versión 4 le dio id propio (`MIGRACION_3_4`).
- **Las fotos son archivos**, no van en la base. Están en `files/fotos`, la carpeta privada de la app. Al cambiar o borrar una medición se eliminan los archivos que ya nadie usa.
- **Exportar** lee las tablas de la propia base: una tabla nueva entra sin cambiar código. El ZIP lleva `datos.json` (todo), `entrenamientos.csv`, `mediciones.csv` y, si se elige, `fotos/`.

## Formato del catálogo

```json
{
  "id": "prensa_piernas",
  "nombre": "Prensa de piernas",
  "corto": "prensa",
  "nivelMinimo": 1,
  "musculos": ["CUADRICEPS", "GLUTEOS"],
  "equipo": "MAQUINA",
  "medicion": "PESO_REPETICIONES",
  "conteoPeso": "TOTAL",
  "pesoInicial": 2000,
  "pasoPeso": 250,
  "valorInicial": 12,
  "valorObjetivo": 12,
  "ajustes": "...",
  "pasos": ["..."],
  "errores": ["..."],
  "alternativas": ["sentadilla_mancuerna"],
  "fuentes": [],
  "revisadoPor": null
}
```

`corto` es el nombre dentro de su grupo de equipo y `enfoque`, opcional, la parte del músculo que más trabaja. `pesoInicial` es lo que aparece la primera vez y `pasoPeso` lo que suman los botones, en centésimas de kilo. `valorObjetivo` es la meta por serie cuando el ejercicio reemplaza a otro que se mide distinto. El archivo es `app/src/main/assets/catalogo.json` y también contiene las rutinas.

El `id` y el significado del peso nunca cambian. Si un ejercicio pasa a medirse de otra forma, se crea uno nuevo.
