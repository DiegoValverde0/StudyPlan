---

### Archivo 2: `02_SRS_HISTORIAS_FLUJOS_Y_EVENTOS.md`

```markdown
# 02. Especificación de Requisitos Funcionales: Historias de Usuario, Flujos y Eventos

Este documento detalla las **19 Historias de Usuario (HU)** del sistema **StudyPlan** (3 de Autenticación/Sincronización + 16 de Gestión Académica), organizadas por módulo/pantalla[cite: 1]. Cada historia especifica su definición formal, criterios de aceptación, criterios de calidad y el flujo técnico (*Trigger $\rightarrow$ Validación $\rightarrow$ SQL Room $\rightarrow$ Respuesta UI*)[cite: 1, 2, 4].

---

## Módulo 0: Autenticación y Sincronización de Cuenta (`LoginFragment` & `MasPerfilFragment`)

### HU-00A: Inicio de Sesión Federado (Google y Apple / iCloud)
* **Descripción:** Como estudiante, quiero iniciar sesión usando mi cuenta de Google o mi cuenta de Apple (iCloud) desde una pantalla de bienvenida limpia para proteger mi perfil y sincronizar mis datos entre dispositivos.
* **Criterios de Aceptación:**
    * Muestra botones oficiales siguiendo las guías de marca: `"Continuar con Google"` y `"Continuar con Apple / iCloud"`.
    * Incluye la opción `"Continuar sin cuenta (Modo Local)"` para uso inmediato sin conexión.
    * Maneja errores de red o cancelación del usuario mostrando un `Snackbar` informativo sin cerrar la aplicación.
* **Criterios de Calidad:**
    * **Seguridad:** Intercambio de tokens OAuth 2.0 / OIDC mediante `CredentialManager` y `FirebaseAuth` sobre canales cifrados HTTPS.
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Clic en `btnLoginGoogle`, `btnLoginApple` o `btnContinuarLocal`.
    2. **Acción del ViewModel / AuthManager:**
        * *Google:* Invoca `CredentialManager` (`GetGoogleIdOption`) para obtener el `idToken` y autentica con `FirebaseAuth.getInstance().signInWithCredential()`.
        * *Apple / iCloud:* Invoca `OAuthProvider.newBuilder("apple.com")` en `FirebaseAuth` solicitando los scopes `email` y `name` mediante flujo web seguro (Custom Tabs).
        * *Modo Local:* Crea un perfil local con `proveedor_auth = 'LOCAL'` y `uid_remoto = null`.
    3. **Persistencia Local (Room):** Al recibir el `FirebaseUser`, `StudyRepository` inserta o actualiza la fila en `estudiante` (`uid_remoto`, `nombre`, `correo`, `avatar_uri`, `proveedor_auth`).
    4. **Respuesta del Sistema:** Dispara la sincronización inicial (`HU-00B`) y navega a `HomeFragment` limpiando el *BackStack* de login.

### HU-00B: Sincronización y Respaldo Automático de Datos de Cuenta
* **Descripción:** Como estudiante autenticado, quiero que mis materias, sesiones de estudio y metas semanales se respalden y sincronicen automáticamente en la nube para no perder mi historial si cambio o formateo mi teléfono.
* **Criterios de Aceptación:**
    * Estrategia *Offline-First*: Todo cambio se guarda primero en `Room` (`pendiente_sync = 1`) y se sincroniza en segundo plano cuando hay conectividad.
    * Si el usuario tenía datos creados en Modo Local antes de iniciar sesión, el sistema los vincula (`id_estudiante`) y los sube a su cuenta en la nube sin borrarlos.
* **Criterios de Calidad:**
    * **Confiabilidad:** Cero pérdida de datos ante cortes intermitentes de red; reintento automático en el próximo guardado o inicio de app.
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Inicio de sesión exitoso (`HU-00A`), guardado de sesión (`HU-09`) o clic en botón manual `"Sincronizar ahora"` en `MasPerfilFragment`.
    2. **Acción del CloudSyncManager:**
        * **Subida (Push):** Consulta registros en Room donde `pendiente_sync = 1`, los escribe en Cloud Firestore bajo `users/{uid_remoto}/...` y actualiza `pendiente_sync = 0`.
        * **Descarga (Pull):** Descarga documentos remotos más recientes y actualiza las tablas locales `materia`, `sesion_estudio` y `meta_semanal`.
    3. **Respuesta del Sistema:** Actualiza `ultima_sincronizacion` en tabla `estudiante` y muestra indicador `"Sincronizado hace un momento"` en el perfil.

### HU-00C: Gestión de Sesión Activa y Cierre de Sesión (Logout)
* **Descripción:** Como estudiante, quiero visualizar el estado de mi cuenta vinculada y poder cerrar sesión de forma segura cuando lo desee.
* **Criterios de Aceptación:**
    * Muestra foto/avatar, nombre, correo y proveedor vinculado (`Google`, `Apple/iCloud` o `Local`).
    * Al cerrar sesión, solicita confirmación mediante diálogo modal advirtiendo si existen cambios pendientes de sincronizar.
* **Criterios de Calidad:**
    * **Seguridad y Privacidad:** Limpieza completa de credenciales y datos locales del usuario saliente tras confirmar el cierre.
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Clic en `btnCerrarSesion` dentro de `MasPerfilFragment`.
    2. **Acción del ViewModel:** Ejecuta `FirebaseAuth.getInstance().signOut()`, limpia `SessionManager` y purga las tablas locales (si el usuario confirma).
    3. **Respuesta del Sistema:** Redirige a `LoginFragment`.

---

## Módulo 1: Pantalla Principal (Dashboard - `HomeFragment`)

### HU-01: Visualización de Progreso de Meta Semanal
* **Descripción:** Como estudiante, quiero visualizar una barra de progreso de mi meta semanal en la pantalla principal para conocer rápidamente cuántas horas he estudiado en relación con mi objetivo[cite: 1].
* **Criterios de Aceptación:**
    * La barra muestra visualmente la fracción de horas completadas respecto a la meta total (ej. `12 / 20 horas`)[cite: 1].
    * Si las horas estudiadas superan la meta, la barra se mantiene al 100% visualmente sin desbordar el diseño y actualiza el texto indicador[cite: 1, 2].
* **Criterios de Calidad:**
    * **Usabilidad y Rendimiento:** Lectura inmediata a simple vista al abrir la aplicación (`< 500 ms`)[cite: 1, 2].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** `HomeFragment.onViewCreated()`.
    2. **Consulta DAO:** `SELECT SUM((strftime('%s', hora_fin) - strftime('%s', hora_inicio)) / 3600.0) FROM sesion_estudio WHERE estado = 'Completada' AND fecha BETWEEN :lunes AND :domingo`.
    3. **Respuesta del Sistema:** `LiveData` actualiza `progressMetaSemanal` y `tvProgresoHoras` (`"12.0 / 20.0 h"`)[cite: 1].

### HU-02: Visualización de Próxima Sesión de Estudio
* **Descripción:** Como estudiante, quiero ver los detalles de mi próxima sesión de estudio programada (materia, fecha y hora) en la pantalla principal para prepararme con anticipación[cite: 1].
* **Criterios de Aceptación:**
    * Muestra el nombre de la materia (ej. *Matemáticas*), su ícono/color y el horario de inicio y fin (`Hoy, 10:00 - 11:30`)[cite: 1, 3].
    * Incluye un botón visible `"+ Nueva sesión"` inmediatamente debajo para agregar registros rápidamente[cite: 1].
* **Criterios de Calidad:**
    * **Eficiencia:** El botón `"Nueva sesión"` redirige sin demoras (`< 300 ms`) a la pantalla de registro[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Consulta DAO:** `SELECT s.*, m.nombre, m.color_etiqueta, m.icono_nombre FROM sesion_estudio s INNER JOIN materia m ON s.id_materia = m.id_materia WHERE s.estado = 'Pendiente' AND (s.fecha > :hoy OR (s.fecha = :hoy AND s.hora_inicio >= :horaActual)) ORDER BY s.fecha ASC, s.hora_inicio ASC LIMIT 1`[cite: 1, 2].
    2. **Respuesta del Sistema:** Renderiza la tarjeta o muestra el *Empty State*; al tocar `btnNuevaSesion`, navega a `RegistroSesionFragment`[cite: 1].

### HU-03: Lista de Sesiones de Hoy
* **Descripción:** Como estudiante, quiero visualizar una lista de todas las sesiones programadas para el día actual para tener un resumen de mis actividades pendientes y completadas[cite: 1].
* **Criterios de Aceptación:**
    * La lista muestra cada materia, su horario y un indicador visual de su estado (check verde para `'Completada'`, reloj ámbar para `'Pendiente'`, flecha púrpura para `'Reprogramada'`)[cite: 1, 2].
    * Al tocar una sesión de la lista, abre la vista de edición de esa sesión[cite: 1].
* **Criterios de Calidad:**
    * **Usabilidad:** Indicadores visuales consistentes y accesibles[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Observación de `LiveData<List<SesionConMateria>>` filtrada por la fecha de hoy (`YYYY-MM-DD`)[cite: 2].
    2. **Respuesta del Sistema:** `SesionAdapter` renderiza las tarjetas; clic en tarjeta pasa `id_sesion` en `Bundle` hacia `RegistroSesionFragment`[cite: 1].

### HU-04: Menú de Navegación Inferior
* **Descripción:** Como estudiante, quiero utilizar una barra de navegación en la parte inferior de la pantalla para cambiar rápidamente entre las secciones principales de la aplicación[cite: 1].
* **Criterios de Aceptación:**
    * Contiene 4 íconos claramente identificables: `Inicio`, `Calendario`, `Estadísticas` y `Más`[cite: 1].
    * El ícono de la sección actual está resaltado visualmente para indicar la ubicación del usuario[cite: 1].
* **Criterios de Calidad:**
    * **Usabilidad:** Navegación intuitiva en un solo toque sin apilar fragmentos duplicados[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** `BottomNavigationView.setOnItemSelectedListener()`.
    2. **Respuesta del Sistema:** Cambia el fragmento activo en `FragmentContainerView`[cite: 1].

---

## Módulo 2: Registro y Edición de Sesión (`RegistroSesionFragment`)

### HU-05: Selección de Materia
* **Descripción:** Como estudiante, quiero seleccionar la materia de mi sesión de estudio desde una lista desplegable para categorizar y organizar mis horas de estudio[cite: 1].
* **Criterios de Aceptación:**
    * Muestra una lista desplegable con todas las materias previamente registradas por el usuario[cite: 1].
    * Permite la selección de una única materia por sesión[cite: 1].
* **Criterios de Calidad:**
    * **Eficiencia:** La lista desplegable carga instantáneamente las opciones disponibles desde Room[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Apertura del formulario (`onViewCreated`).
    2. **Consulta DAO:** `SELECT * FROM materia ORDER BY nombre ASC`.
    3. **Respuesta del Sistema:** Pobla `actvMateria` con ícono, color y nombre de cada materia registrada[cite: 1].

### HU-06: Configuración de Fecha y Horario
* **Descripción:** Como estudiante, quiero establecer la fecha, hora de inicio y hora de fin de mi sesión para planificar exactamente el bloque de tiempo que dedicaré al estudio[cite: 1].
* **Criterios de Aceptación:**
    * Incluye selectores nativos (`MaterialDatePicker` y `MaterialTimePicker`) para la fecha y las horas[cite: 1].
    * Valida que la `Hora de fin` sea estrictamente posterior a la `Hora de inicio`[cite: 1, 2].
* **Criterios de Calidad:**
    * **Usabilidad:** Prevención de errores mediante validación de horarios ilógicos antes de permitir guardar[cite: 1, 2].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Clic en `etFecha`, `etHoraInicio` o `etHoraFin` abre el selector nativo y formatea a ISO (`YYYY-MM-DD`) y 24h (`HH:mm`)[cite: 1, 2].
    2. **Validación en ViewModel:** Convierte `hora_inicio` y `hora_fin` a minutos desde medianoche. Si `minFin <= minInicio`, muestra error en `tilHoraFin` (*"La hora de fin debe ser posterior a la de inicio"*) e inhabilita `btnGuardarSesion`[cite: 1, 2].

### HU-07: Asignación de Estado de Sesión
* **Descripción:** Como estudiante, quiero asignar el estado de mi sesión (`Completada`, `Pendiente`, `Reprogramada`) al registrarla o editarla para llevar un control real de mi cumplimiento[cite: 1].
* **Criterios de Aceptación:**
    * Muestra los estados como botones o `'chips'` seleccionables (`ChipGroup` con `singleSelection="true"`)[cite: 1].
    * Solo un estado está activo a la vez, resaltándose visualmente el seleccionado (ej. fondo verde `#2ECC71` y check para `'Completada'`)[cite: 1].
* **Criterios de Calidad:**
    * **Usabilidad:** Fácil distinción visual del estado actual mediante colores e íconos consistentes[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** `chipGroupEstado.setOnCheckedStateChangeListener()`.
    2. **Respuesta del Sistema:** Actualiza `estadoSeleccionado` en `RegistroViewModel` (por defecto `"Pendiente"` en registros nuevos)[cite: 1, 2].

### HU-08: Adición de Notas de Estudio
* **Descripción:** Como estudiante, quiero disponer de un campo de texto opcional para agregar notas y apuntes específicos (ej. *"Repasar ejercicios del capítulo 4"*)[cite: 1].
* **Criterios de Aceptación:**
    * Campo de texto multilínea (`inputType="textMultiLine"`).
    * El registro se guarda exitosamente aunque este campo se deje en blanco (`null` o `""`)[cite: 1].
* **Criterios de Calidad:**
    * **Mantenibilidad:** Saneamiento de espacios extremos (`.trim()`) antes de persistir en SQLite[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Entrada de texto en `etNotas`.
    2. **Respuesta del Sistema:** Asigna la cadena sanitizada al objeto `SesionEstudio`[cite: 1].

### HU-09: Guardar Registro de Sesión
* **Descripción:** Como estudiante, quiero un botón para guardar la sesión configurada y que esta se refleje inmediatamente en mi calendario, estadísticas y respaldo en la nube[cite: 1].
* **Criterios de Aceptación:**
    * Botón `"Guardar"` visible en la parte inferior de la pantalla[cite: 1].
    * Valida campos obligatorios (`id_materia > 0`, `fecha`, `hora_inicio`, `hora_fin`) antes de persistir[cite: 1, 2].
    * Tras guardar con éxito, redirige a la pantalla anterior[cite: 1].
* **Criterios de Calidad:**
    * **Eficiencia:** El proceso de guardado local y redirección toma menos de `1 segundo`[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Clic en `btnGuardarSesion`.
    2. **Persistencia (Hilo Secundario):** Inserta/actualiza en `sesion_estudio` con `pendiente_sync = 1`, recalcula `meta_semanal` si `estado = 'Completada'` y dispara sincronización en segundo plano (`HU-00B`)[cite: 1, 2].
    3. **Respuesta del Sistema:** Ejecuta `NavController.navigateUp()` o dispara `LogroDialogFragment` si se cumplió la meta semanal (`HU-16`)[cite: 1, 2].

---

## Módulo 3: Calendario de Estudio (`CalendarioFragment`)

### HU-10: Navegación Mensual en Calendario
* **Descripción:** Como estudiante, quiero navegar entre los meses del calendario para revisar mis sesiones pasadas o planificar mis estudios futuros[cite: 1].
* **Criterios de Aceptación:**
    * Incluye controles (flechas anterior/siguiente) para avanzar o retroceder de mes[cite: 1].
    * El mes y año seleccionado (ej. *Abril 2025*) son claramente visibles en la parte superior[cite: 1].
* **Criterios de Calidad:**
    * **Usabilidad:** Cambio fluido entre meses sin recargar toda la Activity[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Clic en `btnMesAnterior` o `btnMesSiguiente` actualiza `YearMonth` activo en `CalendarioViewModel`[cite: 1].

### HU-11: Visualización de Días con Sesiones
* **Descripción:** Como estudiante, quiero ver indicadores visuales en los días del mes que tienen sesiones programadas para identificar rápidamente mis días ocupados[cite: 1].
* **Criterios de Aceptación:**
    * Los días con al menos 1 sesión muestran un marcador visual (punto de color) en la cuadrícula del mes[cite: 1].
    * El día seleccionado actualmente se destaca con un círculo relleno de color primario[cite: 1].
* **Criterios de Calidad:**
    * **Usabilidad:** Alto contraste entre días ocupados, día seleccionado y días libres[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Consulta DAO:** `SELECT DISTINCT fecha FROM sesion_estudio WHERE fecha BETWEEN :inicioMes AND :finMes`.
    2. **Respuesta del Sistema:** El adaptador del calendario compara cada celda con el `Set<String>` de fechas ocupadas y renderiza `dotIndicadorSesion`[cite: 1].

### HU-12: Lista de Sesiones por Día Seleccionado
* **Descripción:** Como estudiante, quiero seleccionar un día específico en el calendario y ver la lista detallada de mis sesiones para esa fecha, organizando así mi jornada[cite: 1].
* **Criterios de Aceptación:**
    * Al tocar un día en el calendario, la lista inferior se actualiza mostrando las sesiones exclusivas de esa fecha (materia, horario y estado)[cite: 1].
    * Si el día seleccionado no tiene sesiones, muestra `"No hay sesiones programadas para este día"`[cite: 1, 2].
* **Criterios de Calidad:**
    * **Eficiencia:** Actualización instantánea mediante `LiveData` al cambiar el día seleccionado[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Clic en celda de día dispara `Transformations.switchMap()` hacia `sesionDao.getSesionesPorFecha(fechaSeleccionada)`[cite: 1].
    2. **Respuesta del Sistema:** Actualiza `rvSesionesDiaSeleccionado` o alterna visibilidad con `tvEmptyDiaSeleccionado`[cite: 1, 2].

---

## Módulo 4: Estadísticas y Logros (`EstadisticasFragment`)

### HU-13: Resumen de Horas Totales
* **Descripción:** Como estudiante, quiero ver el total de horas que he estudiado en un periodo determinado para evaluar mi dedicación general[cite: 1].
* **Criterios de Aceptación:**
    * Muestra el número total de horas acumuladas (ej. `15 h`)[cite: 1].
    * Incluye un indicador de tendencia comparativa con la semana anterior (ej. `↑ 25% vs. semana anterior`)[cite: 1].
* **Criterios de Calidad:**
    * **Motivación:** Visualización comparativa clara para incentivar la constancia[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Cálculo en ViewModel:** Compara horas completadas de la semana actual ($H_{actual}$) vs. semana previa ($H_{previa}$):
       $$\text{Variación (\%)} = \frac{H_{actual} - H_{previa}}{H_{previa}} \times 100$$
    2. **Respuesta del Sistema:** Renderiza el total en `tvHorasTotales` y la variación en `tvTendenciaSemanal`[cite: 1].

### HU-14: Progreso de Meta Semanal en Estadísticas
* **Descripción:** Como estudiante, quiero visualizar el progreso de mi meta semanal dentro de la sección de estadísticas para tener el contexto de mis objetivos junto a mis resultados[cite: 1].
* **Criterios de Aceptación:**
    * Muestra la misma barra de progreso que en la pantalla principal (ej. `12 / 20 h`), sincronizada en tiempo real[cite: 1].
* **Criterios de Calidad:**
    * **Consistencia:** Datos idénticos entre `HomeFragment` y `EstadisticasFragment`[cite: 1].
* **Flujo de Eventos y Sistema:** Observa el mismo `LiveData` del `StudyRepository` que `HomeFragment`[cite: 1].

### HU-15: Gráfico de Distribución por Materia
* **Descripción:** Como estudiante, quiero ver un gráfico que muestre cómo he distribuido mi tiempo de estudio entre las diferentes materias para identificar desequilibrios en mi preparación[cite: 1].
* **Criterios de Aceptación:**
    * Muestra un gráfico circular tipo **Donut** (`PieChart` de `MPAndroidChart`) con secciones proporcionales al tiempo dedicado a cada materia[cite: 1, 2].
    * Incluye leyenda lateral/inferior que relaciona color, nombre de materia y porcentaje exacto (ej. *Matemáticas 40%*)[cite: 1].
    * Agrupa las materias menores bajo la categoría `"Otras"` (`#95A5A6`) si hay más de 4 materias[cite: 1].
* **Criterios de Calidad:**
    * **Usabilidad:** Gráfico fácil de interpretar a simple vista con colores distinguibles[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Consulta DAO:** `SELECT m.nombre, m.color_etiqueta, SUM((strftime('%s', s.hora_fin) - strftime('%s', s.hora_inicio)) / 3600.0) as totalHoras FROM sesion_estudio s INNER JOIN materia m ON s.id_materia = m.id_materia WHERE s.estado = 'Completada' GROUP BY m.id_materia ORDER BY totalHoras DESC`[cite: 1].
    2. **Respuesta del Sistema:** `EstadisticasViewModel` genera las entradas `PieEntry`, aplica los colores hexadecimales y actualiza `pieChartMaterias`[cite: 1, 2].

### HU-16: Pantalla / Diálogo de Motivación (Logros)
* **Descripción:** Como estudiante, quiero recibir mensajes de motivación y visualización de logros al alcanzar hitos importantes para mantener mi constancia en el estudio[cite: 1].
* **Criterios de Aceptación:**
    * Muestra un ícono representativo (trofeo), un mensaje alentador (ej. *"¡Sigue así!"*) y un botón visible `"Volver al inicio"`[cite: 1].
* **Criterios de Calidad:**
    * **Experiencia de Usuario (UX):** Refuerzo positivo atractivo al cumplir metas[cite: 1].
* **Flujo de Eventos y Sistema:**
    1. **Evento (Trigger):** Al guardar una sesión `'Completada'` (`HU-09`), cuando `horas_completadas >= horas_objetivo` por primera vez en la semana activa[cite: 1, 2].
    2. **Respuesta del Sistema:** Despliega `LogroDialogFragment`; al presionar `"Volver al inicio"`, cierra el diálogo y navega a `HomeFragment`[cite: 1].
3. 