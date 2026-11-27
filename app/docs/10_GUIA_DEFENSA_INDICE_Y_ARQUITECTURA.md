# Guía de Defensa ante Jurado (Parte 1): Índice Maestro, Arquitectura y Optimización

Este conjunto de 4 documentos (`10_` a `13_`) está diseñado para que puedas **ubicar instantáneamente cualquier componente de StudyPlan (`com.upds.studyplan`)** y explicar con claridad ante un jurado técnico dónde vive el frontend (UI), la lógica de presentación, el "backend" local, la base de datos SQLite, el tipado, los eventos, las utilidades, los servicios y las pruebas automatizadas.

---

## 1. Índice de la Guía de Defensa

| Documento | Qué explica y cuándo usarlo en la defensa |
|---|---|
| **[10_GUIA_DEFENSA_INDICE_Y_ARQUITECTURA.md](./10_GUIA_DEFENSA_INDICE_Y_ARQUITECTURA.md)** *(este archivo)* | Mapa global de carpetas, separación **Frontend vs Lógica vs Backend Local**, arquitectura MVVM + Offline-First y optimización de dependencias (0 librerías de terceros). |
| **[11_GUIA_DEFENSA_DATOS_BD_Y_TIPADO.md](./11_GUIA_DEFENSA_DATOS_BD_Y_TIPADO.md)** | Conexión SQLite con Room (`AppDatabase`), diagrama Entidad-Relación 3FN, Foreign Keys e índices, tipado/modelos/DTOs, catálogo SQL de los 4 DAOs, `StudyRepository`, `SessionManager` y servicios desacoplados (`AuthManager`, `CloudSyncManager`). |
| **[12_GUIA_DEFENSA_UI_EVENTOS_Y_LOGICA.md](./12_GUIA_DEFENSA_UI_EVENTOS_Y_LOGICA.md)** | Mapa completo Pantalla ↔ XML ↔ Fragment ↔ ViewModel ↔ Adapter, navegación Single-Activity, trazabilidad paso a paso de los **8 eventos principales**, gráfico Donut nativo (`DonutChartView`), utilidades puras y las 22 pruebas unitarias. |
| **[13_PREGUNTAS_FRECUENTES_JURADO.md](./13_PREGUNTAS_FRECUENTES_JURADO.md)** | 14 preguntas frecuentes de jurado técnico con respuesta directa de 30 segundos + archivo y método exacto que debes abrir en Android Studio para demostrarlo en vivo. |

---

## 2. Ficha Técnica Rápida del Proyecto

* **Aplicación:** StudyPlan (`com.upds.studyplan`)
* **Lenguaje:** 100% **Java puro** (Java 11, cero archivos Kotlin en `app/src/`).
* **SDK Android:** `minSdk = 26` (Android 8.0 Oreo), `compileSdk = 37`, `targetSdk = 37`.
* **Arquitectura:** **Single-Activity + MVVM (Model-View-ViewModel) + Repository Pattern + Offline-First**.
* **Motor de Base de Datos:** **SQLite nativo** mediante **AndroidX Room `2.8.5`** (ORM oficial en tiempo de compilación).
* **Interfaz de Usuario:** **XML Views + Material Design 3 (`material 1.14.0`) + ViewBinding** (sin `findViewById`).
* **Dependencias externas de terceros:** **0** (100% librerías oficiales de Google/AndroidX; sin JitPack, sin Glide, sin MPAndroidChart).
* **Calidad verificada:** 22/22 pruebas unitarias JUnit 4 en verde, `lintDebug` con **0 errores**, probado en vivo en emulador Android.

---

## 3. ¿Dónde está cada capa? (Frontend vs Lógica vs Backend Local)

En una app móvil Android Offline-First no existe un servidor web separado obligatorio; el equivalente a **Frontend**, **Controlador/Lógica** y **Backend/Datos** está separado limpiamente por paquetes dentro de `app/src/main/`:

| Concepto que pregunta el jurado | Dónde está en StudyPlan | Responsabilidad exacta |
|---|---|---|
| **Interfaz / Frontend (Vista)** | `app/src/main/res/layout/*.xml`<br>`app/src/main/res/values/*.xml`<br>`app/src/main/res/navigation/nav_graph.xml`<br>`app/src/main/java/com/upds/studyplan/ui/**` (`*Fragment`, `*Adapter`, `MainActivity`, `DonutChartView`, `LogroDialogFragment`) | Dibuja pantallas, recibe clics/entradas del usuario, enlaza vistas con **ViewBinding** y observa `LiveData`. **No contiene SQL ni reglas de negocio.** |
| **Lógica de Presentación (Estado UI)** | `ui/auth/AuthViewModel.java`<br>`ui/home/HomeViewModel.java`<br>`ui/registro/RegistroViewModel.java`<br>`ui/calendario/CalendarioViewModel.java`<br>`ui/estadisticas/EstadisticasViewModel.java`<br>`ui/perfil/MasPerfilViewModel.java` | Sobrevive a rotaciones de pantalla, valida formularios, calcula resúmenes/porcentajes/grillas, expone `LiveData` inmutable a los Fragments y delega persistencia al `StudyRepository`. |
| **Backend Local / Lógica de Negocio** | `data/repository/StudyRepository.java`<br>`utils/TimeValidator.java`<br>`utils/DateUtils.java`<br>`utils/ColorUtils.java`<br>`utils/SessionManager.java` | Orquesta lecturas/escrituras asíncronas, garantiza consistencia de la meta semanal y logro (`HU-16`), siembra materias iniciales, gestiona sesión en `SharedPreferences` y ejecuta validaciones puras. |
| **Capa de Datos / Conexión a BD (SQLite)** | `data/database/AppDatabase.java`<br>`data/dao/*.java` (4 DAOs)<br>`data/entity/*.java` (4 tablas + 2 DTOs) | Abre la base de datos SQLite (`studyplan_db`), aplica integridad referencial (`FOREIGN KEY ... ON DELETE CASCADE`), ejecuta SQL compilado y gestiona el pool de 4 hilos (`ExecutorService`). |
| **Servicios (Autenticación y Nube)** | `data/remote/AuthManager.java`<br>`data/remote/CloudSyncManager.java` | Capa desacoplada para autenticación local/OAuth y sincronización diferencial Offline-First (`pendiente_sync`). Permite enchufar Firebase o una API REST sin modificar ni un solo Fragment ni ViewModel. |

---

## 4. Diagrama de Arquitectura (Flujo Reactivo MVVM + Offline-First)

```mermaid
flowchart TD
    subgraph UI ["FRONTEND / CAPA DE INTERFAZ (Hilo Principal)"]
        XML["XML Layouts + Material 3 + ViewBinding"]
        FRAG["Fragments + Adapters + DonutChartView"]
        NAV["MainActivity + NavController + BottomNav"]
    end

    subgraph VM ["LOGICA DE PRESENTACION"]
        VIEWMODEL["ViewModels (6 clases)<br/>Validaciones + Transformaciones + LiveData"]
    end

    subgraph DOMAIN ["BACKEND LOCAL / REPOSITORIO Y SERVICIOS"]
        REPO["StudyRepository (Singleton)<br/>Single Source of Truth + Handler(MainLooper)"]
        UTILS["Utilidades Puras<br/>TimeValidator · DateUtils · ColorUtils"]
        PREFS["SessionManager<br/>SharedPreferences"]
        SERVICES["Servicios Desacoplados<br/>AuthManager · CloudSyncManager"]
    end

    subgraph DB ["BASE DE DATOS SQLITE (Hilos Secundarios - Pool 4 threads)"]
        DAO["4 DAOs Room<br/>EstudianteDao · MateriaDao · SesionDao · MetaDao"]
        SQLITE[("AppDatabase (Room)<br/>SQLite: studyplan_db")]
    end

    NAV --> FRAG
    XML -. ViewBinding .-> FRAG
    FRAG -- "1. Eventos de usuario (clics, guardar)" --> VIEWMODEL
    VIEWMODEL -- "2. Comandos y consultas" --> REPO
    VIEWMODEL --> UTILS
    REPO --> PREFS
    REPO --> SERVICES
    REPO -- "3. ExecutorService (background)" --> DAO
    DAO --> SQLITE
    SQLITE -- "4. LiveData reactivo automatico" --> VIEWMODEL
    VIEWMODEL -- "5. Observadores actualizan UI" --> FRAG
```

---

## 5. Mapa Completo del Árbol de Carpetas

```text
Diego/
├── settings.gradle.kts                          # Repositorios oficiales: google() y mavenCentral() (sin JitPack)
├── gradle/libs.versions.toml                    # Catálogo central de versiones (100% AndroidX/Material/JUnit)
└── app/
    ├── build.gradle.kts                         # Namespace com.upds.studyplan, ViewBinding, Room compiler, R8
    ├── docs/                                    # Especificaciones SRS (01-04), Bitácoras (05-09), Defensa (10-13)
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml              # 1 Activity (MainActivity), sin permisos innecesarios
        │   ├── java/com/upds/studyplan/
        │   │   ├── data/
        │   │   │   ├── database/AppDatabase.java          # Conexión SQLite Singleton + ExecutorService(4)
        │   │   │   ├── entity/                            # 4 tablas Room (Estudiante, Materia, SesionEstudio, MetaSemanal)
        │   │   │   │   └── model/                         # 2 DTOs de consulta SQL (SesionConMateria, HorasPorMateria)
        │   │   │   ├── dao/                               # 4 interfaces SQL (EstudianteDao, MateriaDao, SesionDao, MetaDao)
        │   │   │   ├── remote/                            # Servicios desacoplados (AuthManager, CloudSyncManager)
        │   │   │   └── repository/StudyRepository.java    # Repositorio central Singleton
        │   │   ├── ui/
        │   │   │   ├── main/MainActivity.java             # Host Single-Activity, Edge-to-Edge, BottomNav
        │   │   │   ├── auth/                              # LoginFragment, AuthViewModel
        │   │   │   ├── home/                              # HomeFragment, HomeViewModel, SesionAdapter
        │   │   │   ├── registro/                          # RegistroSesionFragment, RegistroViewModel
        │   │   │   ├── calendario/                        # CalendarioFragment, CalendarioViewModel, CalendarioAdapter
        │   │   │   ├── estadisticas/                      # EstadisticasFragment, EstadisticasViewModel, DonutChartView,
        │   │   │   │                                      # LeyendaMateriaAdapter, LogroDialogFragment
        │   │   │   └── perfil/                            # MasPerfilFragment, MasPerfilViewModel, MateriaAdapter
        │   │   └── utils/                                 # TimeValidator, DateUtils, ColorUtils, SessionManager
        │   └── res/
        │       ├── layout/                                # 12 layouts XML (activity, 6 fragments, 4 items, 2 dialogs)
        │       ├── navigation/nav_graph.xml               # Grafo de navegación declarativo y argumentos tipados
        │       ├── menu/bottom_nav_menu.xml               # 4 pestañas de la barra inferior
        │       ├── drawable/                              # Íconos vectoriales XML (Material Symbols) y fondos
        │       └── values/                                # colors.xml, themes.xml, strings.xml (incluye <plurals>)
        ├── test/java/com/upds/studyplan/                  # 6 suites JUnit 4 (22 pruebas unitarias rápidas en JVM)
        └── androidTest/java/com/upds/studyplan/           # Prueba instrumentada de paquete Android
```

---

## 6. Optimización y Simplificación Realizada (Punto Fuerte para el Jurado)

Para dejar el MVP liviano, seguro, libre de dependencias obsoletas y fácil de mantener, se realizó una auditoría y simplificación integral del proyecto:

| Elemento | Antes | Después (Estado Actual Optimizado) | Beneficio Técnico |
|---|---|---|---|
| **Gráfico de Distribución** | `MPAndroidChart v3.1.0` vía `jitpack.io` (librería sin mantenimiento activo desde 2019) | **`DonutChartView.java`** nativo en 154 líneas sobre `android.graphics.Canvas` | Cero dependencias externas, sin asignaciones en `onDraw()`, soporta accesibilidad (`contentDescription`) y elimina el repositorio `jitpack.io`. |
| **Carga de Avatar** | `Glide 5.0.10` (librería pesada para descarga HTTP de imágenes) | `ShapeableImageView` nativo (`setImageURI` / `setImageResource`) | Al ser un MVP Offline-First con avatar vectorial/local, se ahorra peso de APK, tiempo de compilación y superficie de dependencias. |
| **Dependencias Gradle** | 16 librerías (incluyendo `activity`, `fragment` redundantes y 3 librerías de test sin uso) | **10 librerías de producción + 2 de test**, todas 100% oficiales (`androidx.*`, `material`, `junit`) | Árbol de dependencias mínimo y auditable en `gradle/libs.versions.toml`. |
| **Permisos Android** | `INTERNET` y `ACCESS_NETWORK_STATE` declarados sin uso real | **0 permisos peligrosos ni de red** en `AndroidManifest.xml` | Principio de mínimo privilegio y total transparencia de privacidad Offline-First. |
| **Código muerto en DAOs** | Métodos de sync no invocados generaban SQL extra en `*_Impl.java` | DAOs y `StudyRepository` estrictamente limpios con solo métodos usados | Menor código generado por `room-compiler`, mayor legibilidad y cobertura real. |
