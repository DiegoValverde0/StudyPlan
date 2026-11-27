package com.upds.studyplan.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.upds.studyplan.data.dao.EstudianteDao;
import com.upds.studyplan.data.dao.MateriaDao;
import com.upds.studyplan.data.dao.MetaDao;
import com.upds.studyplan.data.dao.SesionDao;
import com.upds.studyplan.data.database.AppDatabase;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.entity.model.HorasPorMateria;
import com.upds.studyplan.data.entity.model.SesionConMateria;
import com.upds.studyplan.data.remote.AuthManager;
import com.upds.studyplan.data.remote.CloudSyncManager;
import com.upds.studyplan.utils.DateUtils;
import com.upds.studyplan.utils.SessionManager;

import java.util.List;

/**
 * Repositorio central (Single Source of Truth) que coordina Room, ExecutorService,
 * SessionManager, AuthManager y CloudSyncManager siguiendo la arquitectura Offline-First.
 * // Implementa arquitectura MVVM + Offline-First del Documento 01 y HU-00A a HU-16
 */
public class StudyRepository {

    public interface OnEstudianteReadyCallback {
        void onReady(@NonNull Estudiante estudiante);
    }

    public interface OnSesionGuardadaCallback {
        void onGuardada(long idSesion, boolean logroAlcanzadoPorPrimeraVez);
    }

    public interface OnPendientesCountCallback {
        void onCount(int totalPendientes);
    }

    private static volatile StudyRepository INSTANCE;

    private final EstudianteDao estudianteDao;
    private final MateriaDao materiaDao;
    private final SesionDao sesionDao;
    private final MetaDao metaDao;
    private final SessionManager sessionManager;
    private final AuthManager authManager;
    private final CloudSyncManager cloudSyncManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private StudyRepository(@NonNull Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.estudianteDao = db.estudianteDao();
        this.materiaDao = db.materiaDao();
        this.sesionDao = db.sesionDao();
        this.metaDao = db.metaDao();
        this.sessionManager = new SessionManager(context);
        this.authManager = new AuthManager();
        this.cloudSyncManager = new CloudSyncManager();
    }

    @NonNull
    public static StudyRepository getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (StudyRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new StudyRepository(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AuthManager getAuthManager() {
        return authManager;
    }

    public CloudSyncManager getCloudSyncManager() {
        return cloudSyncManager;
    }

    // ==================== AUTENTICACIÓN Y PERFIL (HU-00A, HU-00B, HU-00C) ====================

    /**
     * Registra o recupera el perfil del estudiante, siembra materias iniciales y crea la meta semanal.
     * // Implementa HU-00A: Acceso en Modo Local y preparación de cuenta
     */
    public void registrarPerfilYPrepararDatos(
            @NonNull Estudiante estudiante,
            @Nullable OnEstudianteReadyCallback callback
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Estudiante existente = null;
            if (estudiante.getUidRemoto() != null) {
                existente = estudianteDao.getEstudianteByUidSync(estudiante.getUidRemoto());
            } else if (sessionManager.haySesionActiva()) {
                existente = estudianteDao.getEstudianteByIdSync(sessionManager.getIdEstudianteActivo());
            }

            int idEstudiante;
            if (existente != null) {
                estudiante.setIdEstudiante(existente.getIdEstudiante());
                estudianteDao.update(estudiante);
                idEstudiante = existente.getIdEstudiante();
            } else {
                idEstudiante = (int) estudianteDao.insert(estudiante);
                estudiante.setIdEstudiante(idEstudiante);
            }

            if (materiaDao.contarMateriasPorEstudianteSync(idEstudiante) == 0) {
                materiaDao.insertAll(AppDatabase.crearMateriasSemilla(idEstudiante));
            }

            asegurarMetaSemanalActivaSync(idEstudiante);
            sessionManager.guardarSesion(idEstudiante, estudiante.getProveedorAuth());
            cloudSyncManager.sincronizarEnSegundoPlano(idEstudiante, null);

            if (callback != null) {
                mainHandler.post(() -> callback.onReady(estudiante));
            }
        });
    }

    /**
     * Obtiene reactivamente el perfil del estudiante activo.
     * // Implementa HU-00C y HU-01
     */
    public LiveData<Estudiante> getEstudianteActivo() {
        int idActivo = sessionManager.getIdEstudianteActivo();
        if (idActivo != SessionManager.SIN_SESION) {
            return estudianteDao.getEstudianteById(idActivo);
        }
        return estudianteDao.getEstudianteActivo();
    }

    /**
     * Actualiza el nombre visible del perfil del estudiante activo.
     * // Implementa HU-00C / HU-01
     */
    public void actualizarNombreEstudiante(
            @NonNull Estudiante estudiante,
            @NonNull String nuevoNombre,
            @Nullable Runnable onComplete
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String limpio = nuevoNombre.trim();
            if (!limpio.isEmpty()) {
                estudiante.setNombre(limpio);
                estudianteDao.update(estudiante);
            }
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    /**
     * Cuenta los registros con cambios pendientes de sincronizar.
     * // Implementa HU-00C
     */
    public void contarCambiosPendientesSync(@NonNull OnPendientesCountCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int total = materiaDao.contarPendientesSync()
                    + sesionDao.contarPendientesSync()
                    + metaDao.contarPendientesSync();
            mainHandler.post(() -> callback.onCount(total));
        });
    }

    /**
     * Cierra la sesión activa y purga los datos locales si el usuario lo confirma.
     * // Implementa HU-00C: Gestión de Sesión Activa y Cierre de Sesión
     */
    public void cerrarSesion(boolean purgarDatosLocales, @Nullable Runnable onComplete) {
        authManager.cerrarSesion(() -> AppDatabase.databaseWriteExecutor.execute(() -> {
            if (purgarDatosLocales) {
                estudianteDao.deleteAll();
            }
            sessionManager.limpiarSesion();
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        }));
    }

    // ==================== MATERIAS (HU-05) ====================

    /**
     * Obtiene todas las materias ordenadas alfabéticamente para dropdowns y gestión.
     * // Implementa HU-05: Selección de Materia
     */
    public LiveData<List<Materia>> getTodasLasMaterias() {
        return materiaDao.getTodasLasMaterias();
    }

    public void insertarMateria(@NonNull Materia materia, @Nullable Runnable onComplete) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            materia.setPendienteSync(true);
            materiaDao.insert(materia);
            cloudSyncManager.sincronizarEnSegundoPlano(materia.getIdEstudiante(), null);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void actualizarMateria(@NonNull Materia materia, @Nullable Runnable onComplete) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            materia.setPendienteSync(true);
            materiaDao.update(materia);
            cloudSyncManager.sincronizarEnSegundoPlano(materia.getIdEstudiante(), null);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public void eliminarMateria(@NonNull Materia materia, @Nullable Runnable onComplete) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            materiaDao.delete(materia);
            recalcularMetaSemanalActivaSync();
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    // ==================== SESIONES DE ESTUDIO (HU-02, HU-03, HU-09, HU-11, HU-12) ====================

    public LiveData<SesionEstudio> getSesionById(int idSesion) {
        return sesionDao.getSesionById(idSesion);
    }

    /**
     * Obtiene la próxima sesión pendiente más cercana.
     * // Implementa HU-02
     */
    public LiveData<SesionConMateria> getProximaSesion() {
        return sesionDao.getProximaSesion(DateUtils.hoyIso(), DateUtils.horaActual24());
    }

    /**
     * Obtiene las sesiones programadas para una fecha ISO específica (YYYY-MM-DD).
     * // Implementa HU-03 y HU-12
     */
    public LiveData<List<SesionConMateria>> getSesionesPorFecha(@NonNull String fechaIso) {
        return sesionDao.getSesionesPorFecha(fechaIso);
    }

    /**
     * Obtiene las fechas del mes que contienen al menos una sesión.
     * // Implementa HU-11
     */
    public LiveData<List<String>> getFechasConSesionesEnMes(@NonNull String inicioMes, @NonNull String finMes) {
        return sesionDao.getFechasConSesionesEnMes(inicioMes, finMes);
    }

    /**
     * Guarda o actualiza una sesión en hilo secundario, recalcula la meta semanal y verifica logro.
     * // Implementa HU-09 y HU-16
     */
    public void guardarSesion(
            @NonNull SesionEstudio sesion,
            @Nullable OnSesionGuardadaCallback callback
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            sesion.setPendienteSync(true);
            long idSesion;
            if (sesion.getIdSesion() > 0) {
                sesionDao.update(sesion);
                idSesion = sesion.getIdSesion();
            } else {
                idSesion = sesionDao.insert(sesion);
            }

            boolean logroAlcanzado = recalcularMetaSemanalActivaSync()
                    && SesionEstudio.ESTADO_COMPLETADA.equals(sesion.getEstado());

            int idEstudiante = sessionManager.getIdEstudianteActivo();
            if (idEstudiante != SessionManager.SIN_SESION) {
                cloudSyncManager.sincronizarEnSegundoPlano(idEstudiante, null);
            }

            if (callback != null) {
                mainHandler.post(() -> callback.onGuardada(idSesion, logroAlcanzado));
            }
        });
    }

    public void eliminarSesion(@NonNull SesionEstudio sesion, @Nullable Runnable onComplete) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            sesionDao.delete(sesion);
            recalcularMetaSemanalActivaSync();
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    // ==================== METAS Y ESTADÍSTICAS (HU-01, HU-13, HU-14, HU-15, HU-16) ====================

    /**
     * Obtiene la meta semanal de la semana activa (Lunes - Domingo).
     * // Implementa HU-01 y HU-14
     */
    public LiveData<MetaSemanal> getMetaSemanalActiva(int idEstudiante) {
        String[] rango = DateUtils.obtenerRangoSemanaActual();
        return metaDao.getMetaActiva(idEstudiante, rango[0], rango[1]);
    }

    /**
     * Actualiza las horas objetivo de la meta semanal activa del estudiante.
     * // Implementa HU-01 y HU-14
     */
    public void actualizarHorasObjetivoSemanal(int idEstudiante, double horasObjetivo, @Nullable Runnable onComplete) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            MetaSemanal meta = asegurarMetaSemanalActivaSync(idEstudiante);
            String[] rango = DateUtils.obtenerRangoSemanaActual();
            double horasCompletadasActuales = sesionDao.getHorasCompletadasEnRangoSync(rango[0], rango[1]);
            meta.setHorasObjetivo(horasObjetivo);
            meta.setHorasCompletadas(horasCompletadasActuales);
            meta.setPendienteSync(true);
            metaDao.update(meta);
            if (horasObjetivo > horasCompletadasActuales) {
                sessionManager.limpiarLogroSemana();
            }
            cloudSyncManager.sincronizarEnSegundoPlano(idEstudiante, null);
            if (onComplete != null) {
                mainHandler.post(onComplete);
            }
        });
    }

    public LiveData<Double> getHorasCompletadasEnRango(@NonNull String fechaInicio, @NonNull String fechaFin) {
        return sesionDao.getHorasCompletadasEnRango(fechaInicio, fechaFin);
    }

    public LiveData<List<HorasPorMateria>> getHorasPorMateriaEnRango(
            @NonNull String fechaInicio,
            @NonNull String fechaFin
    ) {
        return sesionDao.getHorasPorMateriaEnRango(fechaInicio, fechaFin);
    }

    public LiveData<List<HorasPorMateria>> getHorasPorMateriaTotal() {
        return sesionDao.getHorasPorMateriaTotal();
    }

    @NonNull
    private MetaSemanal asegurarMetaSemanalActivaSync(int idEstudiante) {
        String[] rango = DateUtils.obtenerRangoSemanaActual();
        MetaSemanal meta = metaDao.getMetaActivaSync(idEstudiante, rango[0], rango[1]);
        if (meta == null) {
            double horasActuales = sesionDao.getHorasCompletadasEnRangoSync(rango[0], rango[1]);
            meta = new MetaSemanal(
                    idEstudiante,
                    MetaSemanal.HORAS_OBJETIVO_DEFAULT,
                    horasActuales,
                    rango[0],
                    rango[1],
                    true
            );
            long id = metaDao.insert(meta);
            meta.setIdMeta((int) id);
        }
        return meta;
    }

    /**
     * Recalcula horas completadas de la semana activa y determina si se alcanzó la meta
     * por primera vez en la semana.
     * // Implementa HU-09 y HU-16
     */
    private boolean recalcularMetaSemanalActivaSync() {
        int idEstudiante = sessionManager.getIdEstudianteActivo();
        if (idEstudiante == SessionManager.SIN_SESION) {
            return false;
        }
        String[] rango = DateUtils.obtenerRangoSemanaActual();
        MetaSemanal meta = asegurarMetaSemanalActivaSync(idEstudiante);
        double totalCompletadas = sesionDao.getHorasCompletadasEnRangoSync(rango[0], rango[1]);
        metaDao.actualizarHorasCompletadas(meta.getIdMeta(), totalCompletadas);

        if (meta.getHorasObjetivo() > 0
                && totalCompletadas >= meta.getHorasObjetivo()
                && !sessionManager.fueLogroMostradoSemana(rango[0])) {
            sessionManager.marcarLogroMostradoSemana(rango[0]);
            return true;
        }
        return false;
    }
}
