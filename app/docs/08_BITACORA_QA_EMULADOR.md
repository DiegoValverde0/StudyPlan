# Bitácora de Pruebas en Emulador — StudyPlan (QA Integral)

- **Dispositivo / Emulador:** `Pixel_10_Pro` (`emulator-5554`, resolución `1280 x 2856`)
- **Aplicación:** `com.upds.studyplan` (`StudyPlan`, 100% Java puro, Offline-First Local sin Firebase)
- **Fecha de ejecución:** 22 de noviembre de 2026
- **Pruebas unitarias previas:** `:app:assembleDebug :app:testDebugUnitTest` — **22/22 en verde** (`0` fallos, `0` omitidas)
- **Estabilidad en Logcat:** `0` crashes, `0` excepciones fatales en toda la corrida interactiva.

---

## 1. Matriz de Casos QA Ejecutados (`04_SKILLS_Y_REGLAS_DESARROLLO_IA.md`)

| Caso | Descripción / Historia | Resultado | Evidencia Observada en Emulador |
|---|---|---|---|
| **QA-00A** | Login social sin Firebase y Modo Local (`HU-00A`) | **PASÓ** | `LoginFragment` oculta `bottom_navigation`. Tap en `"Continuar con Google"` muestra mensaje amigable sin crash. Tap en `"Continuar sin cuenta (Modo Local)"` crea perfil local (`Estudiante`), precarga 3 materias (`Física`, `Matemáticas`, `Programación`), inicializa meta semanal (`20.0 h`) y navega a `HomeFragment` con `bottom_navigation` visible. |
| **QA-00B** | Sincronización en la nube tras reconexión (`HU-00B`) | **N/A (Modo Local)** | Firebase está deshabilitado por decisión explícita del usuario; `AuthManager` y `CloudSyncManager` mantienen desacoplado el contrato para futura integración. Los registros quedan marcados como pendientes locales sin errores. |
| **QA-00C** | Cierre de sesión con registros pendientes (`HU-00C`) | **PASÓ** | Al pulsar `"Cerrar sesión"` en `MasPerfilFragment`, se muestra el diálogo: *"Tienes 14 registro(s) sin sincronizar en la nube. Si cierras sesión y purgas los datos locales se perderán. ¿Deseas continuar?"*. Al confirmar, purga datos locales y redirige a `LoginFragment` con `bottom_navigation` oculto. |
| **QA-01** | Bloqueo al guardar sin seleccionar materia (`HU-05`) | **PASÓ** | En `RegistroSesionFragment`, al pulsar `"Guardar"` sin elegir materia, `tilMateria` muestra `"Seleccione una materia"` y bloquea la inserción en Room. |
| **QA-02** | Validación `hora_fin <= hora_inicio` (`HU-06`) | **PASÓ** | Con `etHoraInicio = 14:00` y `etHoraFin = 11:00`, `tilHoraFin` muestra `"La hora de fin debe ser posterior a la de inicio"` y deshabilita `btnGuardarSesion` (`enabled="false"`). Al corregir a `16:00`, limpia el error y rehabilita el botón. |
| **QA-03** | Guardado exitoso con campo `notas` vacío (`HU-08`, `HU-09`) | **PASÓ** | Al guardar sesión de `Física` (`14:00 - 16:00`, `notas` vacío), no se produce `NullPointerException`, regresa a `HomeFragment` y renderiza la tarjeta en `rvSesionesHoy`. |
| **QA-04** | Selección de día sin sesiones en Calendario (`HU-10`, `HU-11`, `HU-12`) | **PASÓ** | En `CalendarioFragment`: `tvMesAnioActual` muestra `"Noviembre 2026"`, el día `22` presenta `dotIndicadorSesion` y lista `Física (14:00 - 16:00)`. Al pulsar el día `10` (vacío), se oculta `rvSesionesDiaSeleccionado` y se muestra `"No hay sesiones programadas para este día"`. Navegación a `"Diciembre 2026"` y retorno a `"Noviembre 2026"` verificada. |
| **QA-05** | Meta semanal superada (`horas_completadas > horas_objetivo`) y modal de logro (`HU-16`) | **PASÓ** | Se editó la meta semanal a `2.0 h` desde `MasPerfilFragment` (`"2.0 h / semana"`). Se editó la sesión de `Física` (`HU-03`) a `14:00 - 17:00` (`3.0 h`) y estado `Completada`. Al guardar, se desplegó `LogroDialogFragment` (`"¡Excelente trabajo!"`, `"¡Meta semanal alcanzada! ¡Sigue así!"`). Al pulsar `"Volver al inicio"`, `HomeFragment` muestra `"3.0 / 2.0 h"` con `progressMetaSemanal` acotada al 100% sin desbordamiento. Al agregar sesiones completadas adicionales no se duplicó el modal. |
| **QA-06** | Gráfica Donut con 6 materias → Top 4 + `"Otras"` (`HU-13`, `HU-14`, `HU-15`) | **PASÓ** | Se crearon 3 materias adicionales (`Historia`, `Quimica`, `Redes`) para totalizar 6 materias y se registraron sesiones completadas en todas (`8.0 h` totales). En `EstadisticasFragment`: `tvHorasTotales = "8.0 h"`, `tvTendenciaSemanal = "↑ 100% vs. semana anterior"`, `tvProgresoMetaEstadisticas = "8.0 / 2.0 h"`, `pieChartMaterias` visible y `rvLeyendaMaterias` muestra exactamente 5 filas: `Física (3.0 h, 38%)`, `Redes (1.0 h, 13%)`, `Quimica (1.0 h, 13%)`, `Historia (1.0 h, 13%)` y **`Otras (2.0 h, 25%)`**. Cambio a chip `"Histórico"` verificado sin errores. |

---

## 2. Flujos Funcionales Adicionales Verificados

- **HU-02 (Próxima sesión en Dashboard):** Al programar una sesión pendiente para hoy a las `23:00 - 23:30` (`Matemáticas`), `cardProximaSesion` reemplazó el estado vacío por `"Matemáticas"` y `"Hoy, 23:00 - 23:30"` con su indicador de color.
- **HU-03 (Edición de sesión existente):** Al tocar la tarjeta de `Física` en `HomeFragment`, se abrió `RegistroSesionFragment` con título `"Editar sesión"`, datos precargados y botón `"Eliminar sesión"` visible.
- **Gestión en `MasPerfilFragment`:** Edición reactiva de meta semanal (`20.0 h` → `2.0 h`) y alta de nuevas materias con selector de color e ícono reflejadas inmediatamente en `HomeFragment`, `RegistroSesionFragment` y `EstadisticasFragment`.

---

## 3. Observación Menor de Pulido Visual (No Bloqueante)

- En `RegistroSesionFragment`, `containerBotonGuardar` (`btnGuardarSesion`) llega hasta el borde inferior de pantalla (`y = 2856`), quedando ligeramente cerca de la barra de gestos del sistema (`y = 2784..2856`). No impide el toque ni genera errores, pero si se desea pulir en una iteración futura se puede aplicar `WindowInsetsCompat.Type.systemBars().bottom` como padding inferior al contenedor del botón `"Guardar"`.
