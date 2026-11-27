# 03. Especificación de UI/UX, Jerarquía de Vistas y Componentes Android

Este documento define las directrices visuales, la navegación, el sistema de diseño y los contratos de vistas XML (`ViewBinding`) para **StudyPlan** en Android Studio[cite: 1, 2]. Todo agente de IA que genere código de interfaz debe respetar estrictamente los IDs y tipos de vista aquí definidos.

---

## 1. Sistema de Diseño y Guías Visuales (Material Design 3)
* **Principios de Diseño:** Interfaz minimalista enfocada en la productividad (*Ciclo de Hábitos*: Planificar, Ejecutar, Monitorizar, Analizar), con tarjetas elevadas (`MaterialCardView`) y colores fríos/contrastantes para reducir fatiga visual[cite: 2, 3].
* **Accesibilidad:** Todos los elementos interactivos deben garantizar un área táctil mínima de `48dp x 48dp` y contraste WCAG AA[cite: 1, 2].
* **Paleta de Colores Base (`res/values/colors.xml`):**
    * `colorPrimary`: `#2C3E50` (Azul pizarra oscuro)[cite: 2]
    * `colorSecondary`: `#3498DB` (Azul brillante - Acciones y selección activa)[cite: 2]
    * `colorBackground`: `#F8F9FA` (Fondo de pantallas)
    * `colorSurface`: `#FFFFFF` (Tarjetas `CardView`)
    * `statusCompletada`: `#2ECC71` (Verde esmeralda)[cite: 1, 2]
    * `statusPendiente`: `#F39C12` (Ámbar / Naranja)[cite: 2]
    * `statusReprogramada`: `#9B59B6` (Púrpura)[cite: 2]

---

## 2. Arquitectura de Navegación (`MainActivity`)
* **Contenedor Principal:** `activity_main.xml` utiliza un `ConstraintLayout` con un `FragmentContainerView` (`@+id/nav_host_fragment`) y un `BottomNavigationView` (`@+id/bottom_navigation`) anclado al borde inferior[cite: 1, 2].
* **Flujo de Arranque:** `MainActivity` verifica mediante `SessionManager` si existe un perfil activo (`Google`, `Apple/iCloud` o `Local`). Si no existe, abre `LoginFragment` ocultando el `BottomNavigationView` (`View.GONE`).
* **Menú Inferior (`res/menu/bottom_nav_menu.xml`):**
    1. `@+id/nav_inicio` — `"Inicio"`[cite: 1]
    2. `@+id/nav_calendario` — `"Calendario"`[cite: 1]
    3. `@+id/nav_estadisticas` — `"Estadísticas"`[cite: 1]
    4. `@+id/nav_mas` — `"Más"` (Cuenta, Sincronización, Materias y Metas)[cite: 1]

---

## 3. Especificación Detallada de Pantallas y IDs XML

### 3.0. Pantalla de Inicio de Sesión y Sincronización (`fragment_login.xml` $\rightarrow$ `LoginFragment.java`)
Pantalla limpia de bienvenida con branding institucional y botones oficiales de proveedores OAuth.

| Componente UI | ID XML Obligatorio | Comportamiento y Estado Visual | HU Asociada |
| :--- | :--- | :--- | :--- |
| `ImageView` | `@+id/ivLogoStudyPlan` | Isotipo de StudyPlan (birrete/libro azul con check) centrado en el tercio superior. | HU-00A |
| `TextView` | `@+id/tvTituloBienvenida` | Título `"StudyPlan"` + subtítulo `"Organiza tu tiempo, sincroniza tu progreso"`. | HU-00A |
| `MaterialButton` | `@+id/btnLoginGoogle` | Botón blanco con borde gris sutil, ícono oficial de Google G y texto `"Continuar con Google"`. | HU-00A |
| `MaterialButton` | `@+id/btnLoginApple` | Botón negro sólido (`#000000`), ícono blanco de Apple y texto `"Continuar con Apple / iCloud"`. | HU-00A |
| `MaterialButton` (TextButton)| `@+id/btnContinuarLocal` | Botón secundario sin relleno: `"Continuar sin cuenta (Modo Local)"`. | HU-00A |
| `CircularProgressIndicator`| `@+id/progressAuth` | Indicador centrado (`View.GONE` por defecto), visible durante el intercambio de tokens OAuth y descarga inicial de datos. | HU-00A / HU-00B |

### 3.1. Pantalla Principal (`fragment_home.xml` $\rightarrow$ `HomeFragment.java`)
Diseñada como un `NestedScrollView` para asegurar compatibilidad en pantallas pequeñas[cite: 1].

| Componente UI | ID XML Obligatorio | Comportamiento y Estado Visual | HU Asociada |
| :--- | :--- | :--- | :--- |
| `TextView` | `@+id/tvSaludoUsuario` | Muestra `"¡Hola, [Nombre]!"` recuperado de la tabla `estudiante`[cite: 1]. | HU-01 |
| `ShapeableImageView` | `@+id/ivAvatarUsuario` | Avatar circular (`40dp x 40dp`) en la esquina superior derecha junto al saludo; carga `avatar_uri` o avatar por defecto[cite: 1]. | HU-00A / HU-01 |
| `MaterialCardView` | `@+id/cardMetaSemanal` | Tarjeta superior de resumen de meta semanal[cite: 1]. | HU-01 |
| `LinearProgressIndicator` | `@+id/progressMetaSemanal` | Barra horizontal (`max=100`). Si progreso $\ge 100\%$, cambia `indicatorColor` a `@color/statusCompletada` sin desbordar[cite: 1, 2]. | HU-01 |
| `TextView` | `@+id/tvProgresoHoras` | Texto alineado a la derecha: `"12.0 / 20.0 h"`[cite: 1]. | HU-01 |
| `MaterialCardView` | `@+id/cardProximaSesion` | Muestra materia, ícono, badge de color, fecha y hora de la sesión pendiente más cercana[cite: 1]. | HU-02 |
| `MaterialButton` | `@+id/btnNuevaSesion` | Botón primario `"+ Nueva sesión"` ubicado inmediatamente debajo de `cardProximaSesion`[cite: 1]. | HU-02 |
| `RecyclerView` | `@+id/rvSesionesHoy` | Lista vertical (`nestedScrollingEnabled="false"`) con adaptador `SesionAdapter`[cite: 1]. | HU-03 |
| `TextView` | `@+id/tvEmptySesionesHoy` | Visible (`View.VISIBLE`) solo cuando `rvSesionesHoy` tiene `0` elementos[cite: 1]. | HU-03 |

### 3.2. Registro y Edición de Sesión (`fragment_registro_sesion.xml` $\rightarrow$ `RegistroSesionFragment.java`)
Oculta `BottomNavigationView` al abrirse (`View.GONE`).

| Componente UI | ID XML Obligatorio | Comportamiento y Estado Visual | HU Asociada |
| :--- | :--- | :--- | :--- |
| `TextInputLayout` + `AutoCompleteTextView` | `@+id/tilMateria` / `@+id/actvMateria` | Dropdown expuesto con lista de materias registradas en SQLite[cite: 1]. | HU-05 |
| `TextInputEditText` | `@+id/etFecha` | `focusable="false"`, `clickable="true"`. Abre `MaterialDatePicker`[cite: 1]. | HU-06 |
| `TextInputEditText` | `@+id/etHoraInicio` | `focusable="false"`, `clickable="true"`. Abre `MaterialTimePicker` (24h)[cite: 1]. | HU-06 |
| `TextInputEditText` | `@+id/etHoraFin` | `focusable="false"`, `clickable="true"`. Abre `MaterialTimePicker` (24h). Muestra error en `TextInputLayout` si `horaFin <= horaInicio`[cite: 1, 2]. | HU-06 |
| `ChipGroup` | `@+id/chipGroupEstado` | `app:singleSelection="true"`, `app:selectionRequired="true"`[cite: 1]. | HU-07 |
| `Chip` (x3) | `@+id/chipPendiente`, `@+id/chipCompletada`, `@+id/chipReprogramada` | Cambian color de fondo al seleccionarse (`@color/statusCompletada` para Completada)[cite: 1]. | HU-07 |
| `TextInputEditText` | `@+id/etNotas` | Campo multilínea (`minLines="3"`, `gravity="top"`), opcional[cite: 1]. | HU-08 |
| `MaterialButton` | `@+id/btnGuardarSesion` | Anclado al borde inferior. Deshabilitado visualmente si hay errores de validación[cite: 1, 2]. | HU-09 |

### 3.3. Calendario de Estudio (`fragment_calendario.xml` $\rightarrow$ `CalendarioFragment.java`)

| Componente UI | ID XML Obligatorio | Comportamiento y Estado Visual | HU Asociada |
| :--- | :--- | :--- | :--- |
| `ImageButton` | `@+id/btnMesAnterior` | Retrocede 1 mes en el calendario activo[cite: 1]. | HU-10 |
| `TextView` | `@+id/tvMesAnioActual` | Muestra mes y año capitalizado (ej. `"Abril 2025"`)[cite: 1]. | HU-10 |
| `ImageButton` | `@+id/btnMesSiguiente` | Avanza 1 mes en el calendario activo[cite: 1]. | HU-10 |
| `RecyclerView` | `@+id/rvCalendarioGrid` | `GridLayoutManager` de 7 columnas (Lun - Dom). Cada celda (`item_dia_calendario.xml`) contiene número de día y `View` circular de `6dp` (`@+id/dotIndicadorSesion`) visible si hay sesiones ese día[cite: 1]. | HU-11 |
| `RecyclerView` | `@+id/rvSesionesDiaSeleccionado` | Muestra las sesiones filtradas del día tocado en la cuadrícula[cite: 1]. | HU-12 |
| `TextView` | `@+id/tvEmptyDiaSeleccionado` | Muestra `"No hay sesiones programadas para este día"` si el día está libre[cite: 1, 2]. | HU-12 |

### 3.4. Estadísticas y Logros (`fragment_estadisticas.xml` & `dialog_logro.xml`)

| Componente UI | ID XML Obligatorio | Comportamiento y Estado Visual | HU Asociada |
| :--- | :--- | :--- | :--- |
| `TextView` | `@+id/tvHorasTotales` | Número grande en negrita (ej. `"15 h"`)[cite: 1]. | HU-13 |
| `TextView` | `@+id/tvTendenciaSemanal` | Muestra `"↑ 25% vs. semana anterior"` en verde o descenso en rojo[cite: 1]. | HU-13 |
| `LinearProgressIndicator` | `@+id/progressMetaEstadisticas` | Sincronizado con `HomeFragment`[cite: 1]. | HU-14 |
| `PieChart` (`MPAndroidChart`) | `@+id/pieChartMaterias` | Configurado con `setDrawHoleEnabled(true)` (`holeRadius = 55f`) para estilo **Donut**[cite: 1, 2]. | HU-15 |
| `RecyclerView` | `@+id/rvLeyendaMaterias` | Lista lateral/inferior con cuadro de color hex, nombre de materia y `%`[cite: 1]. | HU-15 |
| `DialogFragment` | `dialog_logro.xml` | Contiene `ImageView` (`@+id/ivTrofeo`), `TextView` (`@+id/tvMensajeLogro`) y `MaterialButton` (`@+id/btnVolverInicio`)[cite: 1]. | HU-16 |

### 3.5. Perfil, Cuenta y Configuración (`fragment_mas_perfil.xml` $\rightarrow$ `MasPerfilFragment.java`)

| Componente UI | ID XML Obligatorio | Comportamiento y Estado Visual | HU Asociada |
| :--- | :--- | :--- | :--- |
| `MaterialCardView` | `@+id/cardCuentaUsuario` | Muestra avatar, nombre, correo, chip de proveedor (`Google` / `Apple iCloud` / `Local`) y fecha de última sincronización. | HU-00B / HU-00C |
| `MaterialButton` | `@+id/btnSincronizarAhora` | Fuerza sincronización inmediata con Cloud Firestore (visible si no es modo local). | HU-00B |
| `MaterialButton` | `@+id/btnVincularCuenta` | Visible solo en Modo Local para migrar datos locales a Google o Apple/iCloud. | HU-00A / HU-00B |
| `MaterialButton` | `@+id/btnCerrarSesion` | Cierra sesión tras diálogo de confirmación. | HU-00C |

---

## 4. Diseño del Ítem de Lista Reutilizable (`item_sesion_estudio.xml`)
Utilizado tanto en `HomeFragment` (HU-03) como en `CalendarioFragment` (HU-12)[cite: 1]:
* **Estructura:** `MaterialCardView` horizontal con margen vertical de `4dp` y esquinas redondeadas (`12dp`).
* **Elementos internos:**
    * `View` (`@+id/viewColorMateria`): Barra vertical izquierda de `6dp` de ancho pintada dinámicamente con `Color.parseColor(materia.colorEtiqueta)`[cite: 1, 2].
    * `ImageView` (`@+id/ivItemIconoMateria`): Ícono representativo de la materia resuelto dinámicamente desde `materia.iconoNombre`[cite: 1].
    * `TextView` (`@+id/tvItemNombreMateria`): Título en negrita (`16sp`)[cite: 1].
    * `TextView` (`@+id/tvItemHorario`): Subtítulo (`"10:00 - 11:30"`, `14sp`)[cite: 1].
    * `ImageView` (`@+id/ivItemEstado`): Ícono a la derecha (`ic_check_circle` verde para `'Completada'`, `ic_schedule` ámbar para `'Pendiente'`, `ic_update` púrpura para `'Reprogramada'`)[cite: 1].
    * 