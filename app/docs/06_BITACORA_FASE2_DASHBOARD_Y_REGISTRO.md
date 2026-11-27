# 06. Bitácora Técnica — Fase 2: Dashboard, Registro de Sesiones y Logros

## 1. Alcance Implementado
Se implementaron por completo los módulos principales de operación diaria del estudiante en **Java puro** bajo **MVVM + ViewBinding + Room Offline-First**, cumpliendo los contratos XML del Documento 03 y las historias **HU-01 a HU-09** y **HU-16**.

## 2. Componentes Desarrollados
* **Ítem Reutilizable de Sesión (`HU-03` / `HU-12`):**
  * `res/layout/item_sesion_estudio.xml` (`viewColorMateria`, `ivItemIconoMateria`, `tvItemNombreMateria`, `tvItemHorario`, `ivItemEstado`).
  * `ui/home/SesionAdapter.java`: `ListAdapter` con `DiffUtil`, colores dinámicos por materia, íconos por estado (`ic_check_circle`, `ic_schedule`, `ic_update`) y apertura de edición al tocar una tarjeta.
* **Dashboard Principal (`HU-01`, `HU-02`, `HU-03`):**
  * `res/layout/fragment_home.xml`: `NestedScrollView` con saludo y avatar circular (`ShapeableImageView`), `cardMetaSemanal` + `progressMetaSemanal` + `tvProgresoHoras`, `cardProximaSesion`, botón `btnNuevaSesion` inmediatamente debajo, `rvSesionesHoy` (`nestedScrollingEnabled="false"`) y `tvEmptySesionesHoy`.
  * `ui/home/HomeViewModel.java` y `ui/home/HomeFragment.java`: observación reactiva vía `LiveData`, barra acotada al 100% en color `@color/statusCompletada` al alcanzar/superar la meta (QA-05), avatar cargado con Glide y manejo explícito de *Empty States*.
* **Registro y Edición de Sesiones (`HU-05` a `HU-09`):**
  * `res/layout/fragment_registro_sesion.xml`: `tilMateria`/`actvMateria`, `etFecha`, `etHoraInicio`, `etHoraFin`, `chipGroupEstado` (`chipPendiente`, `chipCompletada`, `chipReprogramada`), `etNotas` y `btnGuardarSesion` anclado al borde inferior, más botón de eliminación en modo edición.
  * `ui/registro/RegistroViewModel.java` y `ui/registro/RegistroSesionFragment.java`:
    * `MaterialDatePicker` con conversión segura en `ZoneOffset.UTC` a ISO `YYYY-MM-DD`.
    * `MaterialTimePicker` 24h con validación en tiempo real (`horaFin > horaInicio`); si es inválida muestra error en `tilHoraFin` e inhabilita `btnGuardarSesion` (QA-02).
    * Validación de materia obligatoria al intentar guardar sin selección (`tilMateria`: *"Seleccione una materia"*, QA-01).
    * Saneamiento seguro de notas opcionales (`trim()`, `null` permitido sin NPE, QA-03).
* **Diálogo de Logros (`HU-16`):**
  * `res/layout/dialog_logro.xml` (`ivTrofeo`, `tvMensajeLogro`, `btnVolverInicio`) y `ui/estadisticas/LogroDialogFragment.java`, disparado automáticamente al completar la meta semanal por primera vez en la semana activa (QA-05).

## 3. Validación y Resultados QA
* **Compilación (`:app:assembleDebug`):** Exitosa sin errores.
* **Pruebas Unitarias (`:app:testDebugUnitTest`):** **17/17 aprobadas** (`TimeValidatorTest`, `DateUtilsTest`, `HomeViewModelTest` [QA-05] y `RegistroViewModelTest` [QA-03]).
