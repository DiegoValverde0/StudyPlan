# 05. Bitácora Técnica — Fase 1: Entorno y Arquitectura Base (StudyPlan)

## 1. Resumen de Implementación
Se preparó completamente el entorno del proyecto Android nativo en **Java puro** (sin archivos Kotlin en código fuente), migrando el paquete base a `com.upds.studyplan` y estableciendo la arquitectura **MVVM + Offline-First (Room)** lista para implementar los módulos funcionales.

## 2. Decisiones Arquitectónicas y Configuración
* **Migración de Paquete:** `namespace` y `applicationId` actualizados de `com.example.diego` a `com.upds.studyplan` en `app/build.gradle.kts` y `AndroidManifest.xml`. Se eliminó el código plantilla Kotlin anterior.
* **SDK y Build:** `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`, Java 11, `viewBinding = true`.
* **Dependencias Configuradas (`gradle/libs.versions.toml`):**
  * Room (`2.8.5`) con `annotationProcessor` para Java.
  * Lifecycle ViewModel & LiveData (`2.11.1`).
  * Navigation Fragment & UI (`2.10.2`).
  * Material Design 3 (`1.14.0`), ConstraintLayout (`2.2.2`), RecyclerView (`1.4.0`), Glide (`5.0.10`) y MPAndroidChart (`v3.1.0` vía JitPack en `settings.gradle.kts`).
* **Estrategia Sin Firebase (Fase Inicial):** `AuthManager` y `CloudSyncManager` quedaron desacoplados sin dependencias de Firebase ni requerimiento de `google-services.json`, permitiendo operar completamente en **Modo Local Offline-First** mientras conservan las banderas `pendiente_sync` en Room para una futura conexión a Firebase Auth / Cloud Firestore sin refactorización de la UI.

## 3. Estructura Creada
* **Recursos (`app/src/main/res/`):**
  * `values/colors.xml`, `values/themes.xml`, `values-night/themes.xml` (`Theme.StudyPlan`), `values/strings.xml`.
  * `drawable/`: íconos vectoriales de navegación, materias semilla, estados de sesión, trofeo y avatar.
  * `menu/bottom_nav_menu.xml` y `navigation/nav_graph.xml`.
  * `layout/`: `activity_main.xml`, `fragment_login.xml` (con IDs del Doc 03) y esqueletos base para Home, Registro, Calendario, Estadísticas y Perfil.
* **Capa de Datos (`com.upds.studyplan.data`):**
  * Entidades 3FN: `Estudiante`, `Materia`, `SesionEstudio`, `MetaSemanal` y proyecciones `SesionConMateria`, `HorasPorMateria`.
  * DAOs: `EstudianteDao`, `MateriaDao`, `SesionDao`, `MetaDao`.
  * Persistencia: `AppDatabase` (Singleton + `ExecutorService` de 4 hilos + semilla de 3 materias base).
  * Remoto y Repositorio: `AuthManager`, `CloudSyncManager`, `StudyRepository`.
* **Utilidades (`com.upds.studyplan.utils`):**
  * `TimeValidator`, `DateUtils`, `ColorUtils`, `SessionManager`.
* **UI Base (`com.upds.studyplan.ui`):**
  * `MainActivity` (control de `NavController`, inicio dinámico por `SessionManager` y visibilidad del `BottomNavigationView`).
  * `LoginFragment` + `AuthViewModel` (acceso inmediato en Modo Local operativo).
  * Esqueletos conectados en navegación: `HomeFragment`, `RegistroSesionFragment`, `CalendarioFragment`, `EstadisticasFragment`, `MasPerfilFragment`.

## 4. Validación y Resultados QA
* **Gradle Sync:** Exitoso.
* **Compilación (`:app:assembleDebug`):** Exitosa (generación verificada de Room DAOs y clases `ViewBinding`).
* **Pruebas Unitarias (`:app:testDebugUnitTest`):** **11/11 aprobadas** (`TimeValidatorTest` incluyendo QA-02 `14:00` vs `13:30`, y `DateUtilsTest`).
