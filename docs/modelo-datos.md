# Modelo de datos de Step_Gym

SQL de la versión 1: [esquema.sql](esquema.sql).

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

## Consulta clave: la última vez

```sql
SELECT se.id, s.fecha_local
FROM sesion_ejercicio se
JOIN sesion s ON s.id = se.sesion_id
WHERE se.ejercicio_id = :ejercicio
  AND s.estado = 'TERMINADA'
  AND s.iniciada_en < :antesDe
  AND EXISTS (SELECT 1 FROM serie r WHERE r.sesion_ejercicio_id = se.id)
ORDER BY s.iniciada_en DESC
LIMIT 1;
```

`:antesDe` permite que el resumen compare con la sesión anterior y no consigo misma.

## Tablas que llegan después

Se agregan con una migración en su etapa, para no crear tablas que nadie usa.

| Etapa | Tabla | Para qué |
|---|---|---|
| 2 | `nota_ejercicio` | "Asiento en posición 4" |
| 3 | `perfil` | Objetivo, nivel, días, equipo |
| 3 | `cambio_nivel` | Historial de niveles, para que subir o bajar no borre nada |
| 3 | `plan_activo` | Plan en uso y próxima rutina |
| 4 | `medicion` | Peso corporal y nombre del archivo de la foto |

## Formato del catálogo

```json
{
  "id": "prensa_piernas",
  "nombre": "Prensa de piernas",
  "nivelMinimo": 1,
  "musculos": ["CUADRICEPS", "GLUTEOS"],
  "equipo": "MAQUINA",
  "medicion": "PESO_REPETICIONES",
  "conteoPeso": "TOTAL",
  "pesoInicial": 2000,
  "pasoPeso": 250,
  "valorInicial": 12,
  "ajustes": "...",
  "pasos": ["..."],
  "errores": ["..."],
  "alternativas": ["sentadilla_mancuerna"],
  "fuentes": [],
  "revisadoPor": null
}
```

`pesoInicial` es lo que aparece la primera vez y `pasoPeso` lo que suman los botones, en centésimas de kilo. El archivo es `app/src/main/assets/catalogo.json` y también contiene las rutinas.

El `id` y el significado del peso nunca cambian. Si un ejercicio pasa a medirse de otra forma, se crea uno nuevo.
