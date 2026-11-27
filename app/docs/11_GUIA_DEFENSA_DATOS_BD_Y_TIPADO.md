# Guía de Defensa ante Jurado (Parte 2): Base de Datos SQLite, Tipado, Repositorio y Servicios

Este documento responde preguntas sobre **dónde se conecta la base de datos, cómo están diseñadas las tablas, cómo se maneja el tipado en Java, dónde están las consultas SQL y cómo funcionan los servicios internos**.

---

## 1. Conexión a la Base de Datos SQLite (`AppDatabase.java`)

* **Archivo exacto:** `app/src/main/java/com/upds/studyplan/data/database/AppDatabase.java`
* **Motor real:** **SQLite** embebido en Android, gestionado mediante **AndroidX Room `2.8.5`**.
* **Nombre del archivo físico en el dispositivo:** `studyplan_db` (almacenado de forma privada en `/data/data/com.upds.studyplan/databases/studyplan_db`).

### Puntos clave para explicar al jurado:
1. **Patrón Singleton Thread-Safe (`Double-Checked Locking`):**
   - `AppDatabase.getInstance(Context)` usa `volatile INSTANCE` y `synchronized (AppDatabase.class)` para asegurar una **única conexión abierta** en toda la vida de la app, evitando fugas de memoria o bloqueos (`SQLiteDatabaseLockedException`).
2. **Concurrencia sin ANR (Hilos secundarios):**
   - Define un pool fijo de 4 hilos: `public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);`.
   - Toda operación de escritura (`insert`, `update`, `delete`) y lectura síncrona se ejecuta en `databaseWriteExecutor`, **nunca en el hilo principal (UI Thread)**.
   - Room prohíbe consultas en el hilo principal por defecto (no usamos `.allowMainThreadQueries()`).
3. **Semilla inicial (`crearMateriasSemilla`):**
   - Genera las 4 materias iniciales (*Cálculo I*, *Física II*, *Programación Móvil*, *Base de Datos*) con color hexadecimal e ícono propio para que el estudiante tenga una experiencia lista desde el primer ingreso.

---

## 2. Modelo Relacional 3FN (Diagrama Entidad-Relación)

La base de datos cuenta con **4 tablas normalizadas en Tercera Forma Normal (3FN)**, todas con integridad referencial estricta (`ON DELETE CASCADE`) e índices en claves foráneas para evitar *table scans*:

```mermaid
erDiagram
    ESTUDIANTE ||--o{ MATERIA : "tiene (CASCADE)"
    ESTUDIANTE ||--o{ META_SEMANAL : "define (CASCADE)"
    MATERIA ||--o{ SESION_ESTUDIO : "agrupa (CASCADE)"

    ESTUDIANTE {
        int id_estudiante PK "AutoGenerate"
        string uid_remoto UK "Nullable (Google/Apple)"
        string nombre "NotNull"
        string correo "Nullable"
        string foto_url "Nullable"
        string proveedor_auth "LOCAL | GOOGLE | APPLE_ICLOUD"
        long ultima_sincronizacion "Epoch ms"
    }

    MATERIA {
        int id_materia PK "AutoGenerate"
        int id_estudiante FK "Indexado"
        string nombre_materia "NotNull"
        string color_etiqueta "HEX ej. #2563EB"
        string icono_nombre "calculate | science | code | book"
        boolean pendiente_sync "Offline-First flag"
    }

    SESION_ESTUDIO {
        int id_sesion PK "AutoGenerate"
        int id_materia FK "Indexado"
        string tema "NotNull"
        string fecha "ISO YYYY-MM-DD (Indexado)"
        string hora_inicio "HH:mm 24h"
        string hora_fin "HH:mm 24h"
        string notas "Nullable"
        string estado "PENDIENTE | COMPLETADA | REPROGRAMADA"
        boolean pendiente_sync "Offline-First flag"
    }

    META_SEMANAL {
        int id_meta PK "AutoGenerate"
        int id_estudiante FK "Indexado"
        double horas_objetivo "Default 20.0"
        double horas_completadas "Recalculado desde SQL"
        string fecha_inicio_semana "Lunes ISO YYYY-MM-DD"
        string fecha_fin_semana "Domingo ISO YYYY-MM-DD"
        boolean pendiente_sync "Offline-First flag"
    }
```

### ¿Por qué el jurado valora este diseño?
* **Borrado en cascada seguro:** Si se elimina una `Materia`, SQLite borra automáticamente sus `SesionEstudio` asociadas (y `StudyRepository` recalcula la `MetaSemanal`). Si el estudiante purga sus datos al cerrar sesión (`estudianteDao.deleteAll()`), se limpian limpiamente materias, sesiones y metas sin registros huérfanos.
* **Fechas y horas en formato ISO ordenable lexicográficamente:** Guardar fechas como `YYYY-MM-DD` y horas como `HH:mm` permite comparar rangos con `BETWEEN`, `>=` y `ORDER BY` directamente en SQLite sin problemas de zona horaria.
* **Preparado para sincronización en la nube:** Las columnas `pendiente_sync`, `uid_remoto` y `ultima_sincronizacion` permiten sincronización diferencial sin migrar el esquema en el futuro.

---

## 3. Tipado, Entidades y Modelos (DTOs)

Aunque Java es fuertemente tipado por naturaleza, reforzamos el contrato de tipos en toda la aplicación usando **anotaciones de compilación AndroidX**, **constantes tipadas** y **DTOs específicos por caso de uso**:

### 3.1. Anotaciones de Tipado y Seguridad de Nulos
* `@NonNull` y `@Nullable` (`androidx.annotation.*`): documentan y validan en tiempo de análisis estático qué parámetros o retornos aceptan `null`.
* `@ColorInt`: garantiza que los valores de color pasados a `DonutChartView`, `ColorUtils` o badges sean enteros ARGB resueltos y no IDs de recurso.
* `@DrawableRes`: garantiza que `ColorUtils.resolverIconoMateria(...)` retorne únicamente IDs válidos de recursos `R.drawable.*`.
* `@Ignore` (Room): indica explícitamente qué constructores auxiliares son para código Java y cuál es el constructor canónico para instanciar filas desde SQLite.

### 3.2. Constantes Tipadas (Dominio cerrado)
* **Proveedores de autenticación** en `Estudiante.java`:
  - `PROVEEDOR_LOCAL = "LOCAL"`
  - `PROVEEDOR_GOOGLE = "GOOGLE"`
  - `PROVEEDOR_APPLE = "APPLE_ICLOUD"`
* **Estados de sesión** en `SesionEstudio.java`:
  - `ESTADO_PENDIENTE = "PENDIENTE"`
  - `ESTADO_COMPLETADA = "COMPLETADA"`
  - `ESTADO_REPROGRAMADA = "REPROGRAMADA"`
* **Meta por defecto** en `MetaSemanal.java`:
  - `HORAS_OBJETIVO_DEFAULT = 20.0`

### 3.3. Catálogo de Modelos y DTOs de Proyección

| Clase | Ubicación | Tipo | Para qué sirve |
|---|---|---|---|
| `Estudiante` | `data/entity/Estudiante.java` | `@Entity` Room | Tabla `estudiante` + factory `Estudiante.crearLocal()`. |
| `Materia` | `data/entity/Materia.java` | `@Entity` Room | Tabla `materia` (nombre, color HEX, ícono). |
| `SesionEstudio` | `data/entity/SesionEstudio.java` | `@Entity` Room | Tabla `sesion_estudio` (tema, fecha, rango horario, estado). |
| `MetaSemanal` | `data/entity/MetaSemanal.java` | `@Entity` Room | Tabla `meta_semanal` (objetivo y horas cumplidas Lunes–Domingo). |
| `SesionConMateria` | `data/entity/model/SesionConMateria.java` | DTO SQL (`@Embedded`) | Resultado de un `INNER JOIN` entre `sesion_estudio` y `materia`; evita consultas N+1 al pintar tarjetas. |
| `HorasPorMateria` | `data/entity/model/HorasPorMateria.java` | DTO SQL agregación | Resultado de `GROUP BY m.id_materia` con `total_horas` para Estadísticas. |
| `CalendarioViewModel.DiaCell` | `ui/calendario/CalendarioViewModel.java` | Modelo UI inmutable | Representa cada una de las 42 celdas del calendario (fecha, número de día, si es hoy, si tiene sesiones, si está seleccionado). |
| `EstadisticasViewModel.SegmentoMateria` | `ui/estadisticas/EstadisticasViewModel.java` | Modelo UI inmutable | Segmento procesado (Top 4 + grupo `"Otras"`) con horas, porcentaje y color. |
| `DonutChartView.Slice` | `ui/estadisticas/DonutChartView.java` | Modelo gráfico inmutable | Valor numérico, `@ColorInt` y etiqueta accesible para dibujar el arco en `Canvas`. |

---

## 4. Catálogo de DAOs y Consultas SQL (`data/dao/`)

Room valida **todas las sentencias SQL en tiempo de compilación**; si un nombre de columna o tabla está mal escrito, el proyecto ni siquiera compila.

| DAO | Archivo | Operaciones clave |
|---|---|---|
| **`EstudianteDao`** | `data/dao/EstudianteDao.java` | `insert`, `update`, `getEstudianteActivo()` (`LiveData`), `getEstudianteById(int)` (`LiveData`), `getEstudianteByIdSync(int)`, `getEstudianteByUidSync(String)`, `deleteAll()`. |
| **`MateriaDao`** | `data/dao/MateriaDao.java` | `insert`, `insertAll`, `update`, `delete`, `getTodasLasMaterias()` (`ORDER BY nombre_materia ASC`), `contarMateriasPorEstudianteSync(int)`, `contarPendientesSync()`. |
| **`SesionDao`** | `data/dao/SesionDao.java` | `insert`, `update`, `delete`, `getSesionById(int)`, `getProximaSesion(hoy, horaActual)` (JOIN + orden cronológico `LIMIT 1`), `getSesionesPorFecha(fechaIso)` (JOIN), `getFechasConSesionesEnMes(inicio, fin)` (`DISTINCT fecha`), `getHorasCompletadasEnRango(...)` (`LiveData` y `Sync`), `getHorasPorMateriaEnRango(...)` (`GROUP BY`), `getHorasPorMateriaTotal()` (`GROUP BY`), `contarPendientesSync()`. |
| **`MetaDao`** | `data/dao/MetaDao.java` | `insert`, `update`, `getMetaActiva(id, inicio, fin)` (`LiveData` y `Sync`), `actualizarHorasCompletadas(idMeta, horas)`, `contarPendientesSync()`. |

### Detalle técnico destacado en `SesionDao.java`:
Las horas estudiadas se calculan **directamente en el motor SQLite** evitando traer cientos de filas a memoria Java:
```sql
SELECT COALESCE(SUM(
    (strftime('%s', '2000-01-01 ' || hora_fin || ':00')
     - strftime('%s', '2000-01-01 ' || hora_inicio || ':00')) / 3600.0
), 0.0)
FROM sesion_estudio
WHERE estado = 'COMPLETADA'
  AND fecha BETWEEN :fechaInicio AND :fechaFin
```
* **`COALESCE(..., 0.0)`** garantiza que nunca devuelva `NULL` cuando no hay sesiones en ese rango.

---

## 5. Repositorio Central (`StudyRepository.java`)

* **Archivo exacto:** `app/src/main/java/com/upds/studyplan/data/repository/StudyRepository.java`
* **Patrón:** **Single Source of Truth (Singleton)**. Es el único intermediario entre los ViewModels y los orígenes de datos (Room, `SessionManager`, `AuthManager`, `CloudSyncManager`).

### Responsabilidades clave:
1. **Despacho seguro entre hilos:** ejecuta el trabajo de base de datos en `AppDatabase.databaseWriteExecutor` y devuelve los callbacks a la UI mediante `new Handler(Looper.getMainLooper()).post(...)`.
2. **Arranque y siembra (`registrarPerfilYPrepararDatos`):** inserta o actualiza al estudiante, siembra las 4 materias iniciales si no tiene ninguna, asegura la `MetaSemanal` de la semana en curso (Lunes–Domingo) y persiste la sesión en `SessionManager`.
3. **Integridad de Meta Semanal y Logro (`guardarSesion` + `recalcularMetaSemanalActivaSync`):**
   - Cada vez que se crea, edita o elimina una sesión (o se elimina una materia), recalcula el total real de horas `COMPLETADA` en SQLite para la semana actual y actualiza `meta_semanal`.
   - Si el total alcanza o supera `horas_objetivo` y aún no se celebró el logro esta semana (`!sessionManager.fueLogroMostradoSemana(lunesIso)`), marca el logro y retorna `logroAlcanzadoPorPrimeraVez = true` para disparar el modal `LogroDialogFragment` (**HU-16**) exactamente una vez.
4. **Cierre de sesión seguro (`contarCambiosPendientesSync` y `cerrarSesion`):** calcula cuántos registros tienen `pendiente_sync = 1` antes de salir y, si el usuario confirma, purga los datos locales y limpia las preferencias.

---

## 6. Preferencias y Servicios (`SessionManager`, `AuthManager`, `CloudSyncManager`)

| Componente | Archivo | Tipo / Mecanismo | Qué hace |
|---|---|---|---|
| **`SessionManager`** | `utils/SessionManager.java` | `SharedPreferences` (`studyplan_session_prefs`) | Guarda `id_estudiante_activo`, `proveedor_auth` y `ultima_semana_logro_mostrado` (clave de lunes ISO para no repetir la celebración `HU-16`). Permite que `MainActivity` decida al instante si abrir `LoginFragment` o `HomeFragment`. |
| **`AuthManager`** | `data/remote/AuthManager.java` | Servicio de autenticación desacoplado | Gestiona el ingreso inmediato en Modo Local (`iniciarModoLocal`), cierra sesión (`cerrarSesion`) y expone el punto de extensión para OAuth Google/Apple (`estaAutenticacionNubeDisponible()` devuelve `false` en este MVP sin Firebase). |
| **`CloudSyncManager`** | `data/remote/CloudSyncManager.java` | Servicio de sincronización Offline-First | Centraliza el hook `sincronizarEnSegundoPlano(idEstudiante, callback)` invocado tras cada escritura en `StudyRepository`. Al no depender de Firebase en el MVP, mantiene todos los registros con `pendiente_sync = true` listos para subirse cuando se active un backend remoto. |
