# 04. Skills de Agentes IA y Gobernanza de Desarrollo en Android Studio

Este documento define las **Skills (habilidades especializadas)**, protocolos de cotrabajo Humano-IA y criterios de validación de calidad (QA) que todo agente de inteligencia artificial debe asumir al generar, refactorizar o auditar código para **StudyPlan**[cite: 1, 2].

---

## 1. Protocolo General de Cotrabajo (Reglas de Oro para Agentes)
1. **Contexto Único (Single Source of Truth):** Antes de escribir cualquier clase o archivo XML, el agente debe consultar los contratos definidos en los documentos `01_SRS_ARQUITECTURA_Y_ESTRUCTURA.md`, `02_SRS_HISTORIAS_FLUJOS_Y_EVENTOS.md` y `03_UI_UX_Y_COMPONENTES_ANDROID.md`.
2. **Restricción de Lenguaje y Stack:** Todo el código fuente debe escribirse en **Java** (compatible con SDK 26+), utilizando **Android Jetpack (Room, ViewModel, LiveData)**, **ViewBinding** y **Firebase Auth / Credential Manager**[cite: 1, 2]. Está estrictamente prohibido mezclar archivos en Kotlin o usar librerías obsoletas (`AsyncTask`, `GoogleSignInClient` deprecado).
3. **Estrategia Offline-First:** La interfaz de usuario jamás debe leer directamente desde Firestore. Siempre lee de `Room` (`LiveData`), mientras `CloudSyncManager` sincroniza los cambios en segundo plano.
4. **Prohibición de "God Classes":** Ningún `Activity` o `Fragment` debe contener consultas SQL, lógica de cálculo de horas ni llamadas directas a APIs de autenticación[cite: 1, 2].
5. **Trazabilidad Obligatoria:** En el comentario Javadoc de cada método público creado, se debe indicar el código de la Historia de Usuario que implementa (ej. `// Implementa HU-00A: Inicio de sesión federado`).

---

## 2. Catálogo de Skills para Agentes en Android Studio

### Skill 1: `@skill-arquitecto-room` (Persistencia Local y Sincronización)
* **Rol:** Especialista en modelado relacional SQLite mediante Android Room (3FN), concurrencia asíncrona y sincronización diferencial[cite: 1, 2].
* **Responsabilidades:**
    * Crear las 4 entidades anotadas con `@Entity` (`Estudiante`, `Materia`, `SesionEstudio`, `MetaSemanal`) respetando exactamente los nombres de columnas, tipos (`avatar_uri`, `icono_nombre`, `uid_remoto`, `proveedor_auth`, `pendiente_sync`) y llaves foráneas (`ON DELETE CASCADE`) del Documento 01[cite: 1].
    * Implementar los DAOs (`@Dao`) con consultas `@Query` optimizadas para filtros por fecha ISO (`YYYY-MM-DD`), registros pendientes de sincronizar (`WHERE pendiente_sync = 1`) y cálculos agregados (`SUM`)[cite: 1, 2].
    * Construir `AppDatabase` como patrón Singleton seguro para hilos (`volatile` + `synchronized`) e incluir datos semilla iniciales (3 materias base: Matemáticas, Física, Programación)[cite: 1].
    * Encapsular todas las escrituras (`insert`, `update`, `delete`) en `StudyRepository` utilizando `ExecutorService` (pool de 4 hilos) para garantizar ejecución fuera del hilo principal (`< 500 ms`)[cite: 1, 2].

### Skill 2: `@skill-auth-sync` (Autenticación Google / Apple-iCloud y Respaldo Cloud)
* **Rol:** Especialista en identidad federada OAuth 2.0 / OIDC en Android y sincronización de cuentas.
* **Responsabilidades:**
    * Implementar `AuthManager.java` encapsulando **Android Credential Manager** para inicio de sesión con Google y `OAuthProvider` (`apple.com`) de Firebase Auth para inicio de sesión con Apple / iCloud.
    * Implementar `CloudSyncManager.java` para sincronizar bidireccionalmente (`Push` y `Pull`) las entidades `Materia`, `SesionEstudio` y `MetaSemanal` vinculadas al `uid_remoto` del estudiante en Cloud Firestore.
    * Garantizar la migración limpia de datos cuando un usuario pasa de `'LOCAL'` a `'GOOGLE'` o `'APPLE_ICLOUD'` sin duplicar registros.

### Skill 3: `@skill-logica-mvvm` (ViewModels, LiveData y Reglas de Negocio)
* **Rol:** Ingeniero de lógica de presentación y gestión reactiva de estado en Java[cite: 1, 2].
* **Responsabilidades:**
    * Implementar `AuthViewModel`, `HomeViewModel`, `RegistroViewModel`, `CalendarioViewModel` y `EstadisticasViewModel`[cite: 2].
    * Programar validaciones críticas: `hora_fin > hora_inicio` (HU-06), cálculo de variación porcentual semanal (HU-13) y detección de logro cumplido (`horas_completadas >= horas_objetivo`) para activar `LogroDialogFragment` (HU-16)[cite: 1, 2].

### Skill 4: `@skill-constructor-ui` (Layouts XML, ViewBinding y Gráficos)
* **Rol:** Desarrollador Frontend Android especialista en Material Design 3 y visualización de datos[cite: 1, 2].
* **Responsabilidades:**
    * Construir los XML (`fragment_login.xml`, `fragment_home.xml`, `fragment_registro_sesion.xml`, `fragment_calendario.xml`, `fragment_estadisticas.xml`, `fragment_mas_perfil.xml`, `dialog_logro.xml` e `item_sesion_estudio.xml`) respetando estrictamente los **IDs XML** definidos en el Documento 03.
    * Garantizar áreas táctiles mínimas de `48dp x 48dp` y manejo explícito de `Empty States`[cite: 1, 2].
    * Configurar `MPAndroidChart` (`PieChart`) en modo **Donut** (`setDrawHoleEnabled(true)`), aplicando los colores hexadecimales dinámicos y agrupando el excedente en `"Otras"` (`#95A5A6`) (HU-15)[cite: 1, 2].

### Skill 5: `@skill-auditor-qa` (Pruebas Unitarias, Funcionales y Bitácora)
* **Rol:** Ingeniero de Aseguramiento de Calidad (QA) y Auditor de Trazabilidad[cite: 1, 2].
* **Responsabilidades:**
    * Verificar que cada funcionalidad supere la **Matriz de Casos de Prueba** (Sección 3) antes de dar por cerrado un Sprint[cite: 1, 2].
    * Documentar cada iteración en la bitácora de auditoría de prompts (Prompt $\rightarrow$ Estado $\rightarrow$ Corrección aplicada)[cite: 1].

---

## 3. Matriz de Validación QA (Criterios de Aceptación Obligatorios)
Todo código generado por los agentes debe superar estas pruebas antes de integrarse a la rama principal[cite: 1, 2]:

| ID Prueba | Módulo / HU | Escenario de Prueba | Resultado Esperado del Sistema |
| :--- | :--- | :--- | :--- |
| **QA-00A** | Auth (HU-00A) | Iniciar sesión con cuenta Google o Apple/iCloud válida por primera vez. | Crea el perfil en tabla `estudiante` con `proveedor_auth`, descarga avatar/nombre y redirige a `HomeFragment`. |
| **QA-00B** | Sync (HU-00B) | Crear 2 sesiones en Modo Local y luego vincular/iniciar sesión con Google o Apple/iCloud. | Las 2 sesiones locales conservan sus datos, marcan `pendiente_sync = 0` y quedan respaldadas en Firestore. |
| **QA-00C** | Logout (HU-00C) | Cerrar sesión activa desde `MasPerfilFragment`. | Solicita confirmación, cierra sesión en Firebase, limpia datos locales y redirige a `LoginFragment`. |
| **QA-01** | Registro (HU-05 / HU-09) | Intentar guardar una sesión sin haber seleccionado una materia[cite: 1, 2]. | El sistema bloquea la inserción en Room y muestra mensaje: *"Seleccione una materia"*[cite: 1, 2]. |
| **QA-02** | Registro (HU-06) | Configurar `hora_inicio = "14:00"` y `hora_fin = "13:30"`[cite: 1, 2]. | `tilHoraFin` marca error en rojo (*"La hora de fin debe ser posterior a la de inicio"*) e inhabilita `btnGuardarSesion`[cite: 1, 2]. |
| **QA-03** | Registro (HU-08) | Dejar el campo `etNotas` vacío y guardar una sesión válida[cite: 1]. | La sesión se guarda correctamente con `notas = null` o `""` sin lanzar `NullPointerException`[cite: 1]. |
| **QA-04** | Calendario (HU-12) | Tocar un día del mes que no tiene ninguna sesión registrada[cite: 1, 2]. | `rvSesionesDiaSeleccionado` se oculta (`GONE`) y `tvEmptyDiaSeleccionado` muestra `"No hay sesiones programadas para este día"`[cite: 1, 2]. |
| **QA-05** | Inicio / Metas (HU-01 / HU-16) | Tener meta de `10.0 h`, haber completado `8.5 h` y registrar sesión `'Completada'` de `2.5 h`[cite: 1, 2]. | `progressMetaSemanal` se llena al `100%` sin desbordarse, muestra `"11.0 / 10.0 h"` y despliega `LogroDialogFragment`[cite: 1, 2]. |
| **QA-06** | Estadísticas (HU-15) | Tener 6 materias distintas con sesiones completadas en la semana[cite: 1]. | El gráfico Donut muestra las 4 materias principales y agrupa las 2 restantes bajo `"Otras"` (`#95A5A6`)[cite: 1]. |

---

## 4. Plantilla de Prompt Maestro para Invocar a tus Agentes
```text
Actúa bajo las reglas de los documentos SRS (/docs/01 a /docs/04) del proyecto StudyPlan.
Activa la skill: [@skill-arquitecto-room | @skill-auth-sync | @skill-logica-mvvm | @skill-constructor-ui | @skill-auditor-qa].
Tarea: Implementa [Nombre de la clase o vista] cumpliendo estrictamente con [HU-XX].
Restricciones: Usa Java puro, ViewBinding, Room/LiveData y respeta los IDs XML definidos en el Documento 03. Mantén la arquitectura Offline-First y no omitas validaciones de hilo secundario ni estados vacíos.
