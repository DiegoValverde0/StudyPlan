# Guía de Defensa ante Jurado (Parte 3): Interfaz (UI), Navegación, Eventos, Funciones y Pruebas

Este documento sirve como mapa interactivo para señalar rápidamente **dónde está cada pantalla, cómo se conectan los botones/eventos con la lógica, qué hace cada utilidad y dónde están las pruebas automatizadas**.

---

## 1. Arquitectura de Navegación Single-Activity (`MainActivity` + `nav_graph.xml`)

StudyPlan utiliza el patrón oficial **Single-Activity** recomendado por Android Jetpack:

* **Contenedor único:** `app/src/main/java/com/upds/studyplan/ui/main/MainActivity.java` + `app/src/main/res/layout/activity_main.xml`.
* **Grafo de rutas:** `app/src/main/res/navigation/nav_graph.xml`.
* **Barra inferior (4 pestañas):** `app/src/main/res/menu/bottom_nav_menu.xml` (`Inicio`, `Calendario`, `Estadísticas`, `Más`).

### Comportamientos clave en `MainActivity.java`:
1. **Pantalla inicial dinámica:** Antes de inflar el grafo, consulta `SessionManager.haySesionActiva()`. Si ya existe una sesión local, configura `startDestination = R.id.homeFragment`; si no, arranca en `R.id.loginFragment`.
2. **Visibilidad inteligente de la barra inferior:** Un `OnDestinationChangedListener` oculta `BottomNavigationView` automáticamente en `loginFragment` y `registroSesionFragment`, y la muestra en las 4 pestañas principales.
3. **Soporte Edge-to-Edge moderno:** Usa `WindowCompat.setDecorFitsSystemWindows(getWindow(), false)` y `ViewCompat.setOnApplyWindowInsetsListener(...)` para respetar barra de estado y gestos de navegación sin recortar botones.

---

## 2. Mapa Maestro de Pantallas (Frontend ↔ Lógica ↔ Historias HU)

| Pantalla | Layout XML (Vista) | Fragment (Controlador UI) | ViewModel (Estado/Lógica) | Adapters / Diálogos | Historias (HU) |
|---|---|---|---|---|---|
| **Acceso / Bienvenida** | `fragment_login.xml` | `ui/auth/LoginFragment.java` | `ui/auth/AuthViewModel.java` | — | `HU-00A`, `HU-00B` |
| **Inicio (Dashboard)** | `fragment_home.xml`<br>`item_sesion_estudio.xml` | `ui/home/HomeFragment.java` | `ui/home/HomeViewModel.java` | `SesionAdapter.java` | `HU-01`, `HU-02`, `HU-03`, `HU-04` |
| **Registro / Edición Sesión** | `fragment_registro_sesion.xml` | `ui/registro/RegistroSesionFragment.java` | `ui/registro/RegistroViewModel.java` | `NoFilterMateriaAdapter` (interna), `MaterialDatePicker`, `MaterialTimePicker`, `LogroDialogFragment` | `HU-05`, `HU-06`, `HU-07`, `HU-08`, `HU-09`, `HU-10`, `HU-16` |
| **Calendario Mensual** | `fragment_calendario.xml`<br>`item_dia_calendario.xml` | `ui/calendario/CalendarioFragment.java` | `ui/calendario/CalendarioViewModel.java` | `CalendarioAdapter.java` (`ListAdapter` + `DiffUtil`), `SesionAdapter.java` | `HU-11`, `HU-12` |
| **Estadísticas** | `fragment_estadisticas.xml`<br>`item_leyenda_materia.xml`<br>`dialog_logro.xml` | `ui/estadisticas/EstadisticasFragment.java` | `ui/estadisticas/EstadisticasViewModel.java` | **`DonutChartView.java`** (Custom View nativa), `LeyendaMateriaAdapter.java`, `LogroDialogFragment.java` | `HU-13`, `HU-14`, `HU-15`, `HU-16` |
| **Más / Perfil / Materias** | `fragment_mas_perfil.xml`<br>`item_materia.xml`<br>`dialog_materia.xml` | `ui/perfil/MasPerfilFragment.java` | `ui/perfil/MasPerfilViewModel.java` | `MateriaAdapter.java` (`ListAdapter` + `DiffUtil`), `MaterialAlertDialogBuilder` | `HU-00C`, CRUD Materias, Meta semanal |

---

## 3. Trazabilidad de Eventos (Flujo Completo: Clic → Lógica → SQLite → UI)

Cuando el jurado pregunte *"¿Qué pasa internamente cuando presiono este botón?"*, sigue exactamente estas 8 rutas:

### Evento 1: Ingresar en Modo Local (`HU-00A`)
1. Usuario toca `btnModoLocal` en `LoginFragment.java`.
2. Llama a `authViewModel.ingresarModoLocal()`.
3. `AuthViewModel` invoca `AuthManager.iniciarModoLocal(...)` → crea `Estudiante.crearLocal()`.
4. `StudyRepository.registrarPerfilYPrepararDatos(...)` en hilo secundario inserta al estudiante, siembra las 4 materias iniciales, crea la `MetaSemanal` (20h por defecto) y guarda la sesión en `SessionManager`.
5. `AuthViewModel` publica `navegarAlDashboard = true` → `LoginFragment` navega a `homeFragment` limpiando el backstack (`popUpTo`).

### Evento 2: Visualización Reactiva del Dashboard (`HU-01`, `HU-02`, `HU-03`)
1. `HomeFragment` observa `estudianteActivo`, `metaSemanalActiva`, `proximaSesion` y `sesionesDeHoy` de `HomeViewModel`.
2. `HomeViewModel` usa `Transformations.switchMap` sobre `estudianteActivo` para enlazar reactivamente la meta semanal del estudiante activo.
3. Cuando cambia cualquier fila en SQLite (`sesion_estudio`, `meta_semanal` o `estudiante`), Room emite el nuevo valor por `LiveData` y `HomeFragment` actualiza saludo, avatar (`ShapeableImageView`), barra de progreso (0–100%), tarjeta de próxima sesión y lista del día sin recargar la pantalla.

### Evento 3: Crear / Editar Sesión con Validación en Tiempo Real (`HU-05` a `HU-10`)
1. Usuario abre `RegistroSesionFragment` desde el FAB `+` (modo creación, `idSesion = -1`) o al tocar una tarjeta de sesión (modo edición, `idSesion > 0` pasado como argumento en `nav_graph.xml`).
2. **Dropdown sin filtrado destructivo:** El selector de materia usa `NoFilterMateriaAdapter` (extiende `ArrayAdapter<String>` con filtro neutro) para evitar el bug clásico de Android donde `AutoCompleteTextView` oculta el resto de opciones al seleccionar una materia en modo edición.
3. **Validación horaria instantánea (`HU-08`):** Al elegir hora inicio o fin con `MaterialTimePicker`, `RegistroViewModel.validarRangoHorario()` usa `TimeValidator.esRangoValido()` para exigir estrictamente `horaFin > horaInicio`, habilitar/deshabilitar `btnGuardar` y mostrar la duración calculada (`"Duración: 1.5 h"`).
4. **Teclado / Insets:** El formulario aplica `WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()` en el contenedor inferior para que el botón *Guardar* nunca quede oculto tras el teclado.
5. Al guardar, `StudyRepository.guardarSesion(...)` inserta/actualiza la fila, recalcula la `MetaSemanal` en SQLite y avisa al ViewModel si se cumplió el logro semanal.

### Evento 4: Celebración de Logro Semanal (`HU-16`)
1. Si `StudyRepository` retorna `logroAlcanzadoPorPrimeraVez = true` (meta alcanzada por primera vez en la semana ISO activa), `RegistroSesionFragment` registra un `FragmentResultListener` (`LogroDialogFragment.REQUEST_KEY`) y muestra `LogroDialogFragment`.
2. Al presionar *"Continuar"*, el diálogo emite `setFragmentResult(...)` y `RegistroSesionFragment` ejecuta `popBackStack()` limpiamente (evitando crashes si la vista se destruye o rota).

### Evento 5: Calendario Mensual Interactivo (`HU-11`, `HU-12`)
1. `CalendarioFragment` muestra un `RecyclerView` con `GridLayoutManager(context, 7)` y `CalendarioAdapter` (`ListAdapter` + `DiffUtil`).
2. `CalendarioViewModel` combina `mesActual`, `fechaSeleccionada` y `fechasConSesionesEnMes` (desde `SesionDao`) en un `MediatorLiveData<List<DiaCell>>` que genera la matriz de 42 días con puntos indicadores donde hay sesiones.
3. Al tocar cualquier día, actualiza `fechaSeleccionada`, lo que dispara un `Transformations.switchMap` hacia `getSesionesPorFecha(fecha)` y actualiza la lista inferior del día seleccionado.

### Evento 6: Estadísticas y Gráfico Donut Nativo (`HU-13`, `HU-14`, `HU-15`)
1. `EstadisticasViewModel` observa en paralelo: horas completadas de la semana actual, horas de la semana anterior, meta activa, horas por materia de la semana e histórico total.
2. Calcula la variación porcentual (`DateUtils.calcularVariacionPorcentual`) y agrupa las materias en **Top 4 + categoría `"Otras"`** (`construirSegmentos(...)`).
3. `EstadisticasFragment` convierte cada `SegmentoMateria` en un `DonutChartView.Slice` y llama a `donutChart.setDatos(slices, textoTotal)`.
4. **`DonutChartView.java`** dibuja en `onDraw(Canvas)` cada arco proporcional (`strokeWidth` = anillo con hueco del 55%, separación `2.5°` cuando hay >1 segmento, texto centrado y `contentDescription` accesible) **sin crear ningún objeto en `onDraw()`** (cero presión al Garbage Collector).

### Evento 7: Gestión de Materias y Regla de Duplicados (`MasPerfilFragment`)
1. Desde la pestaña `Más`, `MasPerfilFragment` permite editar el nombre del estudiante, ajustar la meta semanal (1 a 168 horas) y crear/editar/eliminar materias en `dialog_materia.xml`.
2. `MasPerfilViewModel.existeNombreMateriaDuplicado(...)` valida nombres duplicados (insensible a mayúsculas/espacios) antes de guardar.
3. Al eliminar una materia, se muestra confirmación informando que sus sesiones asociadas también se eliminarán (`ON DELETE CASCADE` en Room) y `StudyRepository` recalcula la meta semanal.

### Evento 8: Cierre de Sesión Seguro (`HU-00C`)
1. Usuario presiona *"Cerrar sesión"* en `MasPerfilFragment`.
2. `MasPerfilViewModel.solicitarConteoPendientes()` consulta en background cuántos registros tienen `pendiente_sync = true`.
3. `MasPerfilFragment` muestra un diálogo con texto pluralizado correctamente (`R.plurals.perfil_cerrar_sesion_pendientes` en `strings.xml`).
4. Si el usuario confirma, `StudyRepository.cerrarSesion(true, ...)` borra datos locales, limpia `SessionManager` y navega a `loginFragment` limpiando todo el stack de navegación.

---

## 4. Funciones Puras y Utilidades (`utils/`)

Separamos la lógica pura (sin dependencias de Android UI ni base de datos) en `app/src/main/java/com/upds/studyplan/utils/` para hacerla reutilizable y 100% testeable en JVM:

| Clase | Métodos principales | Responsabilidad |
|---|---|---|
| **`TimeValidator.java`** | `parsearAMinutos(String)`, `esRangoValido(inicio, fin)`, `calcularDuracionHoras(inicio, fin)`, `formatearHora24(h, m)` | Validación estricta de formato 24h `HH:mm`, regla `horaFin > horaInicio` y cálculo de duración en horas decimales. |
| **`DateUtils.java`** | `hoyIso()`, `horaActual24()`, `formatearIso(LocalDate)`, `obtenerLunesSemana(LocalDate)`, `obtenerDomingoSemana(LocalDate)`, `obtenerRangoSemanaActual()`, `obtenerRangoSemanaAnterior()`, `obtenerRangoMes(YearMonth)`, `formatearMesAnioEs(YearMonth)`, `calcularVariacionPorcentual(actual, anterior)` | Aritmética de fechas con `java.time` (`LocalDate`, `YearMonth`, `DayOfWeek.MONDAY`), formato español y cálculo seguro de variación semanal (maneja división entre cero). |
| **`ColorUtils.java`** | `parseColorSeguro(hex, fallback)`, `resolverIconoMateria(iconoNombre)` | Conversión defensiva de colores HEX a `@ColorInt` y mapeo de nombres de ícono (`calculate`, `science`, `code`, `book`) a `@DrawableRes`. |
| **`SessionManager.java`** | `guardarSesion`, `haySesionActiva`, `getIdEstudianteActivo`, `getProveedorAuth`, `marcarLogroMostradoSemana`, `fueLogroMostradoSemana`, `limpiarLogroSemana`, `limpiarSesion` | Persistencia liviana de estado de sesión en `SharedPreferences`. |

---

## 5. Pruebas Automatizadas (`app/src/test/` y `app/src/androidTest/`)

Toda la lógica crítica cuenta con **22 pruebas unitarias en JVM** ejecutables con `./gradlew :app:testDebugUnitTest`:

| Archivo de prueba | Qué valida |
|---|---|
| `test/.../TimeValidatorTest.java` | Parseo `HH:mm`, rechazo de horas fuera de rango/invertidas/iguales y cálculo exacto de duración en horas. |
| `test/.../DateUtilsTest.java` | Cálculo de Lunes–Domingo, rango de mes (incluyendo años bisiestos), formateo en español y variación porcentual con casos borde (`0.0`). |
| `test/.../HomeViewModelTest.java` | Cálculo del porcentaje de progreso semanal (0%, intermedios, tope 100% cuando se supera la meta y división segura por 0). |
| `test/.../RegistroViewModelTest.java` | Validación integral de campos de formulario de sesión (materia, tema, rango horario válido/inválido). |
| `test/.../CalendarioViewModelTest.java` | Construcción exacta de la grilla de 42 celdas del calendario mensual, marcado de día actual, día seleccionado e indicadores de sesiones. |
| `test/.../EstadisticasViewModelTest.java` | Algoritmo de agrupación Top 4 + `"Otras"`, cálculo de porcentajes y ordenamiento descendente. |
| `androidTest/.../AppPackageInstrumentedTest.java` | Verifica que el `applicationId` instalado en dispositivo/emulador corresponde exactamente a `com.upds.studyplan`. |
