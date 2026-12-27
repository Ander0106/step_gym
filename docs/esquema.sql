-- Step_Gym, base de datos versión 3 (etapa 4).
-- Referencia de diseño: en la app, Room genera estas tablas desde las entidades.
-- Horas en milisegundos UTC. Peso en centésimas de su unidad: 17,5 kg = 1750 KG.

CREATE TABLE sesion (
  id             TEXT    NOT NULL PRIMARY KEY,
  rutina_id      TEXT    NOT NULL,
  estado         TEXT    NOT NULL,            -- EN_CURSO, TERMINADA, CANCELADA
  fecha_local    TEXT    NOT NULL,            -- AAAA-MM-DD del día en que empezó
  iniciada_en    INTEGER NOT NULL,
  terminada_en   INTEGER,
  orden_actual   INTEGER NOT NULL,            -- ejercicio abierto, para continuar ahí
  descanso_hasta INTEGER
);
CREATE INDEX index_sesion_estado_iniciada_en ON sesion (estado, iniciada_en);
CREATE INDEX index_sesion_fecha_local ON sesion (fecha_local);

CREATE TABLE sesion_ejercicio (
  id              TEXT    NOT NULL PRIMARY KEY,
  sesion_id       TEXT    NOT NULL,
  ejercicio_id    TEXT    NOT NULL,           -- id del catálogo JSON
  reemplaza_a     TEXT,                       -- ejercicio original si la máquina estaba ocupada
  orden           INTEGER NOT NULL,
  series_objetivo INTEGER NOT NULL,           -- copia del plan al empezar
  valor_objetivo  INTEGER NOT NULL,           -- repeticiones o segundos
  esfuerzo        INTEGER,                    -- 0 ninguna, 1 una o dos, 2 tres o más de reserva
  FOREIGN KEY (sesion_id) REFERENCES sesion (id) ON DELETE CASCADE
);
CREATE UNIQUE INDEX index_sesion_ejercicio_sesion_id_orden ON sesion_ejercicio (sesion_id, orden);
CREATE INDEX index_sesion_ejercicio_ejercicio_id ON sesion_ejercicio (ejercicio_id);

CREATE TABLE serie (
  id                  TEXT    NOT NULL PRIMARY KEY,
  sesion_ejercicio_id TEXT    NOT NULL,
  numero              INTEGER NOT NULL,
  peso_centesimas     INTEGER,                -- nulo si el ejercicio no usa peso
  unidad              TEXT,                   -- KG o LB, nulo si no usa peso
  repeticiones        INTEGER,
  segundos            INTEGER,
  registrada_en       INTEGER NOT NULL,
  FOREIGN KEY (sesion_ejercicio_id) REFERENCES sesion_ejercicio (id) ON DELETE CASCADE
);
CREATE UNIQUE INDEX index_serie_sesion_ejercicio_id_numero ON serie (sesion_ejercicio_id, numero);

-- Desde la versión 2.
CREATE TABLE nota_ejercicio (
  ejercicio_id   TEXT    NOT NULL PRIMARY KEY,
  texto          TEXT    NOT NULL,
  actualizada_en INTEGER NOT NULL
);

-- Desde la versión 3.
CREATE TABLE medicion (
  fecha_local     TEXT    NOT NULL PRIMARY KEY, -- una por día
  peso_centesimas INTEGER,
  unidad          TEXT,                         -- KG o LB, nulo si no hay peso
  foto            TEXT,                         -- nombre del archivo en files/fotos
  actualizada_en  INTEGER NOT NULL
);
