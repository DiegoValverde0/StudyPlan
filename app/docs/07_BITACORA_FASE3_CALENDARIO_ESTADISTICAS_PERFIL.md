# 07. Bitácora Técnica — Fase 3: Calendario, Estadísticas (Donut) y Perfil / Gestión

## 1. Alcance Implementado
Se completaron los tres módulos restantes de la V1.0 de **StudyPlan** en **Java puro**, manteniendo la arquitectura **MVVM + ViewBinding + Room Offline-First** sin dependencias de Firebase y cumpliendo los contratos de IDs XML del Documento 03 y las historias **HU-10 a HU-15**, **HU-00B** y **HU-00C**.

## 2. Componentes Desarrollados
* **Módulo Calendario Mensual (`HU-10`, `HU-11`, `HU-12`, `QA-04`):**
  * `res/layout/fragment_calendario.xml` y `res/layout/item_dia_calendario.xml` (`btnMesAnterior`, `tvMesAnioActual`, `btnMesSiguiente`, `rvCalendarioGrid` de 7 columnas Lun-Dom, `dotIndicadorSesion` de `6dp`, `rvSesionesDiaSeleccionado`, `tvEmptyDiaSeleccionado`).
  * `ui/calendario/CalendarioAdapter.java`, `CalendarioViewModel.java` (con `Transformations.switchMap` sobre mes y día seleccionado) y `CalendarioFragment.java`.
  * Acceso rápido para crear una nueva sesión prellenando la fecha seleccionada (`fecha_inicial`) y edición al tocar cualquier tarjeta.
* **Módulo Estadísticas y Gráfico Donut (`HU-13`, `HU-14`, `HU-15`, `QA-06`):**
  * `res/layout/fragment_estadisticas.xml` y `res/layout/item_leyenda_materia.xml` (`tvHorasTotales`, `tvTendenciaSemanal`, `progressMetaEstadisticas`, `pieChartMaterias` de `MPAndroidChart`, `rvLeyendaMaterias`).
  * `ui/estadisticas/EstadisticasViewModel.java`, `LeyendaMateriaAdapter.java` y `EstadisticasFragment.java`.
  * Gráfico circular tipo **Donut** (`setDrawHoleEnabled(true)`, `holeRadius = 55f`) con filtro `"Esta semana"` / `"Histórico"` y agrupación automática de más de 4 materias en `"Otras"` (`#95A5A6`, QA-06).
* **Módulo Más / Perfil, Materias y Metas (`HU-00B`, `HU-00C`, `QA-00C`):**
  * `res/layout/fragment_mas_perfil.xml`, `item_materia.xml` y `dialog_materia.xml` (`cardCuentaUsuario`, `btnSincronizarAhora`, `btnVincularCuenta`, `btnCerrarSesion`).
  * `ui/perfil/MasPerfilViewModel.java`, `MateriaAdapter.java` y `MasPerfilFragment.java`:
    * Visualización de perfil local/proveedor, edición del nombre del estudiante y edición de la meta semanal SMART (`horas_objetivo`).
    * CRUD completo de materias académicas (crear, editar color/ícono y eliminar con confirmación), permitiendo registrar más de 4 materias para validar el gráfico Donut.
    * Cierre de sesión con diálogo de confirmación que consulta y advierte sobre registros con `pendiente_sync = 1` antes de purgar datos locales y regresar a `LoginFragment`.

## 3. Validación y Resultados QA
* **Regla de Lenguaje:** 0 archivos `.kt` en `app/src/` (100% Java puro).
* **Compilación (`:app:assembleDebug`):** Exitosa sin errores.
* **Pruebas Unitarias (`:app:testDebugUnitTest`):** **22/22 aprobadas** (`TimeValidatorTest`, `DateUtilsTest`, `HomeViewModelTest`, `RegistroViewModelTest`, `CalendarioViewModelTest`, `EstadisticasViewModelTest` [QA-06]).
