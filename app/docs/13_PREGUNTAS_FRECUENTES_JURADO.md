# Guía de Defensa ante Jurado (Parte 4): Preguntas Frecuentes y Dónde Demostrarlo en Vivo

Usa esta guía como hoja de referencia rápida durante la defensa oral. Cada pregunta incluye una **respuesta directa de ~30 segundos** y el **archivo/método exacto** que puedes abrir en Android Studio para demostrarlo frente al jurado.

---

## 1. Arquitectura y Diseño

### P1: ¿Qué arquitectura utilizaron y por qué?
* **Respuesta:** Utilizamos **Single-Activity + MVVM (Model-View-ViewModel) + Repository Pattern** con enfoque **Offline-First**. Elegimos MVVM porque separa claramente la interfaz (Fragments/XML) del estado y reglas (ViewModels) y de la persistencia (Repository + Room), evitando pérdida de estado al rotar la pantalla y permitiendo probar la lógica de forma unitaria sin depender de Android.
* **Qué abrir en vivo:** `MainActivity.java`, `HomeFragment.java`, `HomeViewModel.java` y `StudyRepository.java`.

### P2: ¿Dónde está el "Backend" y dónde está el "Frontend"?
* **Respuesta:** Al ser una aplicación móvil nativa **Offline-First**, el **Frontend** vive en `res/layout/` y `ui/` (Fragments, Adapters, ViewBinding y `DonutChartView`), mientras que el **Backend local** vive en `data/` y `utils/`: `StudyRepository` actúa como capa de servicios/orquestación, `AppDatabase` + los 4 `Dao` actúan como motor SQLite transaccional, `SessionManager` gestiona la sesión local y `AuthManager`/`CloudSyncManager` dejan desacoplada la futura conexión a un servidor remoto.
* **Qué abrir en vivo:** Árbol de paquetes `com.upds.studyplan.ui` vs `com.upds.studyplan.data`.

### P3: ¿Por qué usaron Java puro y XML Views en lugar de Kotlin o Compose?
* **Respuesta:** Por requerimiento técnico y consistencia del proyecto (especificado en los documentos SRS `01` y `04`), desarrollamos el 100% del código en **Java 11 puro** con **XML Views + Material Design 3 + ViewBinding**, logrando compatibilidad desde Android 8.0 (`minSdk 26`) hasta Android 17 (`targetSdk 37`) con cero sobrecarga de runtime adicional.
* **Qué abrir en vivo:** `app/build.gradle.kts` (líneas 11–38: `minSdk`, `targetSdk`, `viewBinding = true`, `JavaVersion.VERSION_11`).

---

## 2. Base de Datos SQLite y Concurrencia

### P4: ¿Qué base de datos usan y cómo se conecta la aplicación?
* **Respuesta:** Usamos **SQLite** embebido mediante **AndroidX Room (`2.8.5`)**. Room genera las implementaciones SQL en tiempo de compilación y verifica sintaxis, tipos y columnas antes de compilar el APK. La conexión es un **Singleton thread-safe** (`AppDatabase.getInstance`) que administra la base de datos `studyplan_db`.
* **Qué abrir en vivo:** `data/database/AppDatabase.java` (`@Database`, `getInstance`, `databaseWriteExecutor`).

### P5: ¿Cómo garantizan que las consultas a SQLite no congelen la pantalla (ANR)?
* **Respuesta:** Todas las escrituras y lecturas síncronas se despachan en un pool dedicado de 4 hilos (`AppDatabase.databaseWriteExecutor`) dentro de `StudyRepository`, y las respuestas vuelven a la interfaz mediante `Handler(Looper.getMainLooper())`. Por otro lado, las consultas de lectura que retornan `LiveData` las ejecuta Room automáticamente en segundo plano. Nunca habilitamos `allowMainThreadQueries()`.
* **Qué abrir en vivo:** `AppDatabase.java` (`ExecutorService`) y `StudyRepository.java` (`guardarSesion`, `mainHandler.post`).

### P6: ¿Cómo mantienen la integridad de los datos si elimino una materia que tiene sesiones?
* **Respuesta:** Las 4 tablas están normalizadas en 3FN con llaves foráneas explícitas (`@ForeignKey(..., onDelete = ForeignKey.CASCADE)`) e índices en cada FK. Si se elimina una materia, SQLite elimina automáticamente sus sesiones asociadas en cascada y `StudyRepository.eliminarMateria(...)` recalcula de inmediato las horas completadas de la meta semanal para que el Dashboard y Estadísticas nunca muestren datos inconsistentes.
* **Qué abrir en vivo:** `data/entity/SesionEstudio.java` (`@ForeignKey`), `data/entity/Materia.java` y `StudyRepository.java` (`eliminarMateria`).

### P7: ¿Cómo calculan las horas estudiadas de la semana sin traer todos los registros a memoria?
* **Respuesta:** Delegamos la agregación directamente al motor SQLite en `SesionDao` usando `strftime('%s', '2000-01-01 ' || hora_fin || ':00')` restado de `hora_inicio`, dividido entre `3600.0`, filtrado por `estado = 'COMPLETADA'` y envuelto en `COALESCE(..., 0.0)`. Así el cálculo es atómico, rápido y nunca retorna `null`.
* **Qué abrir en vivo:** `data/dao/SesionDao.java` (`getHorasCompletadasEnRango` y `getHorasPorMateriaEnRango`).

---

## 3. Reglas de Negocio, Eventos y UI

### P8: ¿Cómo funciona la actualización en tiempo real cuando guardo una sesión y vuelvo al Inicio?
* **Respuesta:** Gracias a la reactividad de **Room + `LiveData`**. El `HomeFragment` observa `LiveData` del `HomeViewModel` conectados directamente a los DAOs. Al insertar o editar una fila en `sesion_estudio`, Room invalida las tablas afectadas, re-ejecuta las consultas en segundo plano y notifica automáticamente a la UI sin recargar Activities ni hacer llamadas manuales de refresco.
* **Qué abrir en vivo:** `ui/home/HomeViewModel.java` (`Transformations.switchMap`) y `ui/home/HomeFragment.java` (`observarDatos`).

### P9: ¿Cómo validan que no se registren sesiones con horas inválidas o vacías?
* **Respuesta:** En doble nivel: `TimeValidator.esRangoValido(inicio, fin)` exige formato 24h válido y `horaFin > horaInicio`, y `RegistroViewModel` re-evalúa el estado del formulario ante cada cambio de campo (`materia`, `tema`, `horaInicio`, `horaFin`) para habilitar el botón Guardar solo cuando todos los criterios son válidos, mostrando además feedback textual inmediato.
* **Qué abrir en vivo:** `utils/TimeValidator.java` y `ui/registro/RegistroViewModel.java`.

### P10: ¿Cómo controlan que la celebración de meta semanal (`HU-16`) no aparezca repetida cada vez que edito una sesión?
* **Respuesta:** `StudyRepository.recalcularMetaSemanalActivaSync()` compara `totalCompletadas >= horasObjetivo` y consulta `SessionManager.fueLogroMostradoSemana(lunesIso)`. Solo la **primera vez** que se cruza la meta en esa semana ISO marca la bandera y dispara `LogroDialogFragment`. Si el usuario sube su objetivo por encima de las horas actuales, `actualizarHorasObjetivoSemanal` limpia la marca para poder volver a celebrar cuando alcance la nueva meta.
* **Qué abrir en vivo:** `StudyRepository.java` (líneas 336–338 y 386–403) y `ui/estadisticas/LogroDialogFragment.java`.

### P11: ¿Por qué crearon su propio gráfico Donut en lugar de usar una librería externa?
* **Respuesta:** Inicialmente consideramos `MPAndroidChart`, pero lleva años sin mantenimiento activo y obligaba a depender de `jitpack.io`. Implementamos `DonutChartView` nativo en 154 líneas de Java sobre `android.graphics.Canvas`: es más liviano, no realiza asignaciones de memoria en `onDraw()`, soporta accesibilidad con `contentDescription`, respeta la paleta Material 3 y reduce a **cero** las librerías de terceros del proyecto.
* **Qué abrir en vivo:** `ui/estadisticas/DonutChartView.java` (`setDatos` y `onDraw`) y `gradle/libs.versions.toml`.

---

## 4. Escalabilidad, Seguridad y Calidad

### P12: ¿Qué pasa si mañana quieren conectar Firebase o una API REST sin reescribir la app?
* **Respuesta:** La arquitectura ya está preparada para ello sin tocar ningún Fragment ni ViewModel:
  1. Todas las tablas ya tienen la columna `pendiente_sync` y `Estudiante` tiene `uid_remoto` y `ultima_sincronizacion`.
  2. La lógica de autenticación y sincronización está encapsulada en `AuthManager.java` y `CloudSyncManager.java`.
  3. Solo sería necesario implementar los métodos de esas dos clases y añadir el SDK deseado en Gradle.
* **Qué abrir en vivo:** `data/remote/AuthManager.java` y `data/remote/CloudSyncManager.java`.

### P13: ¿Por qué el `AndroidManifest.xml` no pide permisos de Internet ni de almacenamiento?
* **Respuesta:** Por el principio de **mínimo privilegio** y privacidad Offline-First. Room almacena SQLite en el directorio interno privado de la app (no requiere permiso de almacenamiento externo) y, al operar 100% local en este MVP, no solicitamos `INTERNET` hasta que se integre la sincronización en la nube.
* **Qué abrir en vivo:** `app/src/main/AndroidManifest.xml`.

### P14: ¿Cómo validaron la calidad y ausencia de errores antes de presentar el MVP?
* **Respuesta:** En tres capas complementarias:
  1. **22 pruebas unitarias automatizadas** en JUnit 4 cubriendo validadores de tiempo, fechas, porcentaje de progreso, formulario de registro, matriz de 42 días del calendario y agrupación Top 4 + Otras (`:app:testDebugUnitTest`).
  2. **Análisis estático Android Lint** (`:app:lintDebug`) con **0 errores**.
  3. **Pruebas exploratorias en vivo** en emulador Android verificando todos los flujos y revisando `logcat` con 0 excepciones y 0 crashes.
* **Qué abrir en vivo:** Carpeta `app/src/test/java/com/upds/studyplan/` y las bitácoras `08_BITACORA_QA_EMULADOR.md` y `09_BITACORA_PULIDO_MVP.md`.
