# 09 - Bitácora de Pulido, Corrección de Bugs y Preparación MVP

**Proyecto:** StudyPlan (`com.upds.studyplan`)  
**Objetivo:** Limpiar cualquier bug funcional, de ciclo de vida, de navegación, de interfaz Edge-to-Edge y advertencias de Android Lint para dejar la aplicación lista para presentación como MVP.

---

## 1. Bugs Funcionales, Ciclo de Vida y Navegación Corregidos

1. **Doble inflación del grafo y advertencias `NavController: Ignoring popBackStack`:**
   - Se eliminó `app:navGraph` redundante en `app/src/main/res/layout/activity_main.xml` porque `MainActivity` infla el grafo dinámicamente según `SessionManager.haySesionActiva()`.
   - En `MainActivity.java`, se sincroniza `controller.getGraph().setStartDestination(...)` al entrar a `nav_inicio` o volver a `loginFragment`, eliminando el warning de `NavigationUI` en Logcat y garantizando un comportamiento correcto del botón Atrás.
2. **Protección contra doble toque (double-tap) en navegación y persistencia:**
   - Guardas de destino actual (`navController.getCurrentDestination()`) en `LoginFragment`, `HomeFragment`, `CalendarioFragment` y `MasPerfilFragment`.
   - Bandera reactiva `guardando` en `RegistroViewModel` y `cargando` en `AuthViewModel` que bloquean envíos duplicados al pulsar repetidamente Guardar o Iniciar sesión.
3. **Eventos one-shot y seguridad ante rotación de pantalla (`LogroDialogFragment`):**
   - Se añadieron consumidores explícitos (`consumirAutenticacionExitosa()`, `consumirResultadoGuardado()`, `consumirSesionEliminada()`, `consumirSesionCerrada()`) para evitar redisparos tras recomposiciones o cambios de configuración.
   - `LogroDialogFragment` migró del callback en memoria (no parcelable) a `FragmentResult` API (`REQUEST_KEY_VOLVER_INICIO`), preservando la acción **"Volver al inicio"** incluso tras rotar el dispositivo.
4. **Re-evaluación del logro semanal (`HU-16`) al subir la meta:**
   - `SessionManager.limpiarLogroSemana()` se invoca desde `StudyRepository.actualizarHorasObjetivoSemanal(...)` si la nueva meta objetivo supera las horas ya completadas, permitiendo celebrar nuevamente al alcanzar la meta más alta.
5. **Selector desplegable de materias (`HU-05`) sin filtrado restrictivo:**
   - En `RegistroSesionFragment`, `NoFilterMateriaAdapter` evita que `AutoCompleteTextView` filtre el resto de materias después de haber seleccionado una previamente.
6. **Validaciones y unidades correctas en Perfil (`MasPerfilFragment`):**
   - Se corrigió `editText.setMinHeight(48)` (que estaba en píxeles en lugar de `dp`) a `48dp` convertidos con `DisplayMetrics.density`.
   - Se agregó validación de nombre vacío en el diálogo de editar nombre del perfil y detección de nombres duplicados (case-insensitive) al crear o editar materias.
   - Se externalizaron cadenas codificadas (`sync_completado_ahora`, `meta_horas_semana_formato`, etiquetas de chips en `dialog_materia.xml`) y se añadió `<plurals name="confirmar_cerrar_sesion_pendientes">` con formas `one`, `many` y `other` para español (`tools:locale="es"`).
7. **Vigencia de rango semanal en Estadísticas:**
   - `EstadisticasViewModel` ahora usa un `fechaHoyTrigger` reactivo con `refrescarPeriodo()` invocado en `EstadisticasFragment.onResume()`.

---

## 2. Pulido Visual, Edge-to-Edge y Rendimiento

- **Insets de barra de gestos y teclado (IME):**
  - `RegistroSesionFragment` aplica padding inferior dinámico (`systemBars | ime`) a `containerBotonGuardar` para que el botón **Guardar** nunca quede cubierto por la barra de gestos ni por el teclado virtual.
  - `LoginFragment` aplica `systemBars.bottom` al contenedor raíz para despegar **Continuar sin cuenta (Modo Local)** de la barra de gestos.
- **Material 3 `TextInputLayout` en Notas (`fragment_registro_sesion.xml`):**
  - Se reemplazó `android:hint` duplicado en `etNotas` por `app:placeholderText="@string/hint_notas"` en `tilNotas`.
- **Atajo al perfil desde el Dashboard e íconos vectoriales:**
  - Pulsar el avatar circular en `HomeFragment` cambia a la pestaña **Más**.
  - Los botones **Nueva sesión** y **Nueva materia** utilizan el ícono vectorial `@drawable/ic_add`.
- **Eliminación de Overdraw y `notifyDataSetChanged()`:**
  - Se configuró `android:windowBackground="@color/colorBackground"` en `themes.xml` y se retiraron los fondos redundantes en los 7 layouts raíz.
  - `CalendarioAdapter` y `LeyendaMateriaAdapter` migraron a `ListAdapter` + `DiffUtil.ItemCallback`.

---

## 3. Evidencia de Verificación

| Verificación | Resultado |
|---|---|
| `:app:testDebugUnitTest` | **22 passed, 0 failed, 0 skipped** |
| `:app:assembleDebug` | **BUILD SUCCESSFUL** |
| `:app:lintDebug` | Reducido de **31 warnings** a **1 warning residual** de plantilla (`ObsoleteSdkInt` en carpeta `mipmap-anydpi-v26`) y **0 errores** |
| Smoke test en emulador (`Pixel_10_Pro` / `emulator-5554`) | Dashboard, Nueva sesión (insets y dropdown), Calendario (`ListAdapter`), Estadísticas (Donut + `LeyendaMateriaAdapter`) y Más (Perfil y materias) verificados sin errores |
| Logcat (`com.upds.studyplan`) | **0 excepciones** y **0 warnings de `NavController`** |
