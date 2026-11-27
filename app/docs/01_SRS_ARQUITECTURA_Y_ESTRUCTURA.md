# 01. Especificación de Requisitos de Software (SRS) - Estructura Base del Proyecto: StudyPlan

## 1. Información General, Fundamentos y Propósito del Sistema
* **Nombre del Proyecto:** StudyPlan (Gestión y Planificación del Tiempo de Estudio)
* **Plataforma Objetivo:** Android Nativo (Mínimo SDK 26 / Android 8.0 Oreo en adelante)
* **Entorno de Desarrollo (IDE):** Android Studio
* **Lenguaje Principal:** Java (Orientado a Objetos, compatible con Java 11/17)
* **Metodología de Gestión:** Scrum (Sprints iterativos de 1 a 2 semanas; roles: Product Owner, Scrum Master, Development Team).
* **Fundamentos Conceptuales:**
    * **Time Blocking (Bloques de Tiempo):** División de la jornada en bloques cerrados con hora de inicio y fin exactas para evitar la procrastinación y la fatiga mental[cite: 2, 3].
    * **Metodología SMART:** Fijación de metas semanales específicas y medibles en horas.
    * **Ciclo de Hábitos y Refuerzo Positivo:** Flujo continuo de *Planificar $\rightarrow$ Ejecutar $\rightarrow$ Monitorizar $\rightarrow$ Analizar* apoyado por barras de progreso, gráficos y logros[cite: 2, 3].
* **Naturaleza de la Aplicación:** Aplicación móvil *Offline-First* con autenticación federada (Google / Apple-iCloud / Modo Local) y respaldo sincronizado en la nube.

### 1.1. Alcance y Límites (Scope)
* **Dentro del Alcance (In-Scope V1.0):**
    * Autenticación mediante **Google Sign-In**, **Apple/iCloud Sign-In (OAuth 2.0 / OIDC)** y acceso inmediato en **Modo Invitado Local**, con sincronización bidireccional de datos de cuenta.
    * Gestión de perfil de estudiante (nombre, correo, proveedor de autenticación y avatar).
    * CRUD de materias académicas con asignación de colores e íconos identificadores únicos.
    * Planificación, registro y edición de sesiones de estudio con validación estricta de rangos horarios y estados (`Completada`, `Pendiente`, `Reprogramada`).
    * Visualización de sesiones en calendario mensual interactivo con marcadores de días ocupados.
    * Seguimiento de metas semanales en tiempo real y generación de estadísticas visuales (gráficos circulares tipo *Donut* y métricas comparativas)[cite: 1, 3].
* **Fuera del Alcance V1.0 (Reservado para Roadmap V2.0):**
    * Notificaciones Push y alarmas locales programadas con `WorkManager` (dejar interfaces preparadas sin sobre-ingeniería).
    * Sistema de rachas diarias (*Streaks*) y sugerencias de horarios mediante Machine Learning local.
    * Tutorías en línea, repositorios de archivos PDF o funciones de red social entre usuarios.

---

## 2. Arquitectura de Software y Stack Tecnológico
El proyecto debe implementarse estrictamente bajo el patrón arquitectónico **MVVM (Model-View-ViewModel)** recomendado por Android Jetpack, con estrategia **Offline-First** (Room Database como única fuente de la verdad para la UI y sincronización diferencial en segundo plano).

| Capa Arquitectónica | Responsabilidad en StudyPlan | Componentes / Librerías Obligatorias |
| :--- | :--- | :--- |
| **View (Vista)** | Renderiza la interfaz gráfica, captura eventos táctiles del usuario y observa cambios reactivos sin contener lógica de negocio. | `Activities`, `Fragments`, Layouts `XML`, `ViewBinding`, `Material Design 3`, `MPAndroidChart` (gráfico tipo Donut). |
| **ViewModel** | Mantiene el estado de la UI ante cambios de configuración (rotación), ejecuta validaciones de entrada y expone datos observables. | `androidx.lifecycle.ViewModel`, `LiveData`. |
| **Model & Sync (Datos)** | Única fuente de la verdad (*Single Source of Truth*). Gestiona persistencia local SQLite, autenticación OAuth y respaldo remoto[cite: 2]. | `Room Database` (`SQLite`), `DAO`, `Repository`, `Firebase Auth` + `Android Credential Manager` (Google & Apple/iCloud OAuth) + `Cloud Firestore`[cite: 2]. |

### 2.1. Estructura de Paquetes (Android Studio)
```text
com.upds.studyplan/
├── data/
│   ├── database/       # AppDatabase.java (Singleton de Room)
│   ├── dao/            # EstudianteDao, MateriaDao, SesionDao, MetaDao
│   ├── entity/         # Entidades anotadas con @Entity
│   ├── remote/         # AuthManager.java (Google/Apple OAuth) & CloudSyncManager.java (Firestore)
│   └── repository/     # StudyRepository.java (Coordina Room + CloudSync + ExecutorService)
├── ui/
│   ├── auth/           # LoginFragment, AuthViewModel
│   ├── home/           # HomeFragment, HomeViewModel, SesionAdapter
│   ├── registro/       # RegistroSesionFragment, RegistroViewModel
│   ├── calendario/     # CalendarioFragment, CalendarioViewModel
│   ├── estadisticas/   # EstadisticasFragment, EstadisticasViewModel, LogroDialogFragment
│   ├── perfil/         # MasPerfilFragment (Materias, Metas, Estado de Sincronización y Cerrar Sesión)
│   └── main/           # MainActivity (Contenedor del BottomNavigationView)
└── utils/              # DateUtils, TimeValidator, ColorUtils, SessionManager

3. Modelo Conceptual de Dominio y Base de Datos (3FN)La base de datos local consta de 4 entidades normalizadas. No deben crearse tablas redundantes para vistas como "Calendario" o "Gráficos", ya que estas se construyen dinámicamente mediante consultas SQL filtradas[cite: 1, 3].3.1. Relaciones y CardinalidadEstudiante (1) $\longrightarrow$ (N) Materia[cite: 1, 3]Estudiante (1) $\longrightarrow$ (N) MetaSemanal[cite: 1, 3]Materia (1) $\longrightarrow$ (N) SesionEstudio[cite: 1, 3]3.2. Diccionario de Datos (Esquema Room / SQLite)Tabla 1: estudianteCampoTipo SQLiteTipo JavaRestriccionesDescripciónid_estudianteINTEGERintPK, AutoIncrementIdentificador local único del perfil.uid_remotoTEXTStringNull, UniqueUID entregado por Firebase Auth (null si es modo invitado local).nombreTEXTStringNot NullNombre mostrado en el saludo del dashboard (ej. "Ana").correoTEXTStringNullCorreo electrónico asociado a la cuenta Google/Apple o local.avatar_uriTEXTStringNullURL de foto de perfil (Google/Apple) o recurso local mostrado en esquina superior derecha.proveedor_authTEXTStringNot Null, Default 'LOCAL'Valores permitidos: 'GOOGLE', 'APPLE_ICLOUD', 'LOCAL'.ultima_sincronizacionINTEGERlongDefault 0Marca de tiempo (epoch millis) del último respaldo exitoso en la nube.Tabla 2: materiaCampoTipo SQLiteTipo JavaRestriccionesDescripciónid_materiaINTEGERintPK, AutoIncrementIdentificador único de la asignatura[cite: 1, 2].id_estudianteINTEGERintFK -> estudiante(id_estudiante)Propietario de la materia (ON DELETE CASCADE).nombreTEXTStringNot NullNombre de la materia (ej. "Matemáticas", "Física")[cite: 1, 2].color_etiquetaTEXTStringNot NullCódigo Hexadecimal para badges y gráficos (ej. #3498DB)[cite: 1, 2].icono_nombreTEXTStringNot NullNombre del recurso drawable asociado a la materia (ej. "ic_calculate").pendiente_syncINTEGERbooleanDefault 1Bandera (1/0) que indica si el registro local debe subirse a la nube.Tabla 3: sesion_estudioCampoTipo SQLiteTipo JavaRestriccionesDescripciónid_sesionINTEGERintPK, AutoIncrementIdentificador único de la sesión[cite: 1, 2].id_materiaINTEGERintFK -> materia(id_materia)Relación con la materia estudiada (ON DELETE CASCADE)[cite: 1, 2].fechaTEXTStringNot NullFecha en formato ISO-8601 (YYYY-MM-DD) para ordenamiento y filtrado[cite: 2].hora_inicioTEXTStringNot NullHora de inicio en formato 24h (HH:mm)[cite: 2].hora_finTEXTStringNot NullHora de finalización en formato 24h (HH:mm)[cite: 2].estadoTEXTStringNot Null, Default 'Pendiente'Valores permitidos: 'Completada', 'Pendiente', 'Reprogramada'[cite: 1, 2].notasTEXTStringNullTexto libre multilínea para apuntes de la sesión[cite: 1, 2].pendiente_syncINTEGERbooleanDefault 1Bandera (1/0) para sincronización diferencial con la nube.Tabla 4: meta_semanalCampoTipo SQLiteTipo JavaRestriccionesDescripciónid_metaINTEGERintPK, AutoIncrementIdentificador de la meta semanal.id_estudianteINTEGERintFK -> estudiante(id_estudiante)Propietario de la meta (ON DELETE CASCADE).horas_objetivoREALdoubleNot NullCantidad de horas meta (ej. 20.0).horas_completadasREALdoubleNot Null, Default 0.0Horas acumuladas calculadas de sesiones en estado 'Completada'.fecha_inicioTEXTStringNot NullLunes de la semana activa (YYYY-MM-DD).fecha_finTEXTStringNot NullDomingo de la semana activa (YYYY-MM-DD).pendiente_syncINTEGERbooleanDefault 1Bandera (1/0) para sincronización diferencial con la nube.4. Requisitos No Funcionales y Restricciones TécnicasRendimiento y Concurrencia: Todas las operaciones de lectura/escritura en Room Database deben ejecutarse fuera del hilo principal (UI Thread) utilizando ExecutorService para garantizar tiempos de respuesta inferiores a 500 ms y evitar bloqueos (ANR)[cite: 2].Seguridad y Autenticación: Las comunicaciones de autenticación con Google / Apple (iCloud) y respaldo en Cloud Firestore deben operar estrictamente sobre HTTPS/TLS utilizando tokens OAuth 2.0 validados por Firebase Auth, sin almacenar contraseñas en texto plano en el dispositivo.Integridad de Datos: El sistema debe impedir a nivel de ViewModel el registro de sesiones cuya hora_fin sea menor o igual a la hora_inicio[cite: 1, 2].Usabilidad (UI/UX): Cumplimiento de guías Material Design 3, áreas táctiles mínimas de 48dp, y manejo explícito de estados vacíos (Empty States)[cite: 1, 2].Mantenibilidad: Prohibido instanciar bases de datos o clientes de Firebase directamente dentro de Activities o Fragments[cite: 2].