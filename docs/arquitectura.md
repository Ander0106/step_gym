# Arquitectura de Step_Gym

## 1. Visión general

App Android sin servidor. Usa **MVVM con flujo de datos en una sola dirección** y tres capas:

```mermaid
flowchart TD
  P[Pantalla Compose] -->|acción| VM[ViewModel]
  VM -->|estado| P
  VM --> D[Dominio: modelos, reglas y contratos]
  R[Datos: repositorios] -->|cumple los contratos| D
  R --> DB[(Room)]
  R --> DS[(DataStore)]
  R --> C[Catálogo JSON]
```

- **Pantalla:** dibuja un estado y avisa lo que toca la persona. No decide nada.
- **ViewModel:** convierte los datos en estado de pantalla y ejecuta las acciones.
- **Dominio:** reglas del entrenamiento en Kotlin puro. No conoce Android ni la base de datos.
- **Datos:** guarda y lee. Es la única capa que conoce Room, DataStore y el JSON.

**Regla principal:** la base de datos es la única fuente de verdad. Al guardar una serie se escribe en Room, y la pantalla se actualiza porque observa Room. Así no se pierde nada si Android cierra la app.

## 2. Módulos y carpetas

Dos módulos. `:dominio` está separado para que el compilador impida usar Android en las reglas, y para que sus pruebas corran sin emulador.

```
Step_Gym/
  app/                          módulo Android
    core/diseno/                tema, colores, componentes, dibujos
    datos/db/                   entidades, DAO, base de datos, migraciones
    datos/catalogo/             lectura del JSON
    datos/preferencias/         color y ajustes
    datos/repositorio/          implementan los contratos del dominio
    descanso/                   aviso de fin de descanso
    di/                         módulos de Hilt
    pantallas/hoy/              pantalla, ViewModel y estado juntos
    pantallas/entrenamiento/
    pantallas/resumen/
    pantallas/ejercicio/
    pantallas/elegir/
    pantallas/plan/             bienvenida y Mi plan
    pantallas/progreso/
    pantallas/medir/
    pantallas/ajustes/          ajustes, color y recordatorio
    pantallas/datos/
  dominio/                      módulo Kotlin puro
    modelo/  reglas/  contrato/
```

Dependencias permitidas: `:app` usa `:dominio`. Nunca al revés. Una pantalla no usa clases de otra pantalla ni accede a un DAO.

## 3. Tecnologías

Comprobadas al compilar el proyecto. La lista exacta está en `gradle/libs.versions.toml`.

| Pieza | Versión |
|---|---|
| Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0 |
| Kotlin / KSP | 2.2.10 / 2.3.16 |
| Compose BOM | 2026.02.01 |
| Hilt | 2.61 |
| Room | 2.8.5 |
| Navigation Compose | 2.10.2 |
| DataStore | 1.3.0 |
| Serialización JSON | 1.9.0 |
| Java para compilar | 25, el incluido en Android Studio |
| Android mínimo / objetivo | API 26 / API 37 |

CameraX y BiometricPrompt entran en la etapa 4, no antes.

## 4. Ejemplo: guardar una serie

1. La persona toca **Serie lista**.
2. La pantalla llama a `guardarSerie()` en el ViewModel, que bloquea el botón mientras guarda.
3. El repositorio, en una sola transacción, inserta la serie y guarda la hora en que termina el descanso.
4. Room avisa del cambio y el ViewModel publica el nuevo estado.
5. El anillo se pinta de verde.

Si falla el guardado, la serie no aparece como hecha y se muestra un error con opción de reintentar.

## 5. Decisiones

| Decisión | Alternativa descartada | Motivo |
|---|---|---|
| Datos solo en el teléfono | Servidor desde el inicio | Más simple y privado; se puede sincronizar después |
| Identificadores UUID | Números consecutivos | No chocan si algún día se unen datos de dos teléfonos |
| Catálogo en JSON | Catálogo en Room | Es contenido fijo; se corrige sin migrar la base |
| Hora final del descanso guardada | Contador en memoria | Sigue correcto aunque se cierre la app |
| Dos módulos | Uno solo, o uno por pantalla | Protege las reglas sin complicar la compilación |
| Casos de uso solo si hay lógica | Una clase por cada acción | Evita clases que solo reenvían llamadas |

### Aviso de fin de descanso

`DescansoService` es un servicio en primer plano de tipo `shortService`. No necesita el permiso de alarmas exactas y Android le garantiza unos 3 minutos, por eso el descanso llega como máximo a 2:45.

- Con permiso de notificaciones: notificación con sonido y vibración. Sin permiso: solo vibración.
- La cuenta en pantalla usa un reloj que no cambia si se cambia la hora del teléfono.
- Si Android cierra la app durante el descanso, el aviso se programa otra vez al volver al entrenamiento.

Comprobado en un emulador con Android 16 en reposo profundo. **Falta comprobarlo en teléfonos reales**: algunos fabricantes cierran los servicios para ahorrar batería.

## 6. Pruebas

| Qué | Cómo |
|---|---|
| Reglas del dominio | Pruebas unitarias; cada regla con sus casos límite |
| Base de datos | Pruebas en la computadora con Robolectric; las migraciones, además, en un teléfono |
| ViewModel | Pruebas unitarias con repositorios falsos |
| Recorrido principal | Una prueba de interfaz con Robolectric: empezar, registrar, terminar |
| Catálogo | Prueba que revisa ids únicos, alternativas existentes y campos completos |

## 7. Convenciones

- Nombres del negocio en español (`Sesion`, `Serie`); sufijos técnicos en inglés (`ViewModel`, `Repository`, `Dao`).
- Textos visibles en `strings.xml`.
- Colores solo desde el tema. Ninguna pantalla define un color.
- Room exporta su esquema en cada versión. Nunca se usa la migración destructiva.
- Commits en español con emoji y tipo, igual que en HBM.
- Identificador provisional: `com.step_gym.app`. Es definitivo al publicar.
