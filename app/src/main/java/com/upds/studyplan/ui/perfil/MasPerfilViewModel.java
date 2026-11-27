package com.upds.studyplan.ui.perfil;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.remote.CloudSyncManager;
import com.upds.studyplan.data.repository.StudyRepository;

import java.util.List;

/**
 * ViewModel para Perfil, estado de sincronización, CRUD de Materias, Meta Semanal y Logout.
 * // Implementa HU-00B, HU-00C y administración de materias/metas
 */
public class MasPerfilViewModel extends AndroidViewModel {

    private final StudyRepository repository;
    private final LiveData<Estudiante> estudianteActivo;
    private final LiveData<MetaSemanal> metaSemanalActiva;
    private final LiveData<List<Materia>> materias;

    private final MutableLiveData<String> mensajeUi = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> sesionCerrada = new MutableLiveData<>(false);

    public MasPerfilViewModel(@NonNull Application application) {
        super(application);
        this.repository = StudyRepository.getInstance(application);

        this.estudianteActivo = repository.getEstudianteActivo();
        this.metaSemanalActiva = Transformations.switchMap(estudianteActivo, estudiante -> {
            if (estudiante == null) {
                return new MutableLiveData<>(null);
            }
            return repository.getMetaSemanalActiva(estudiante.getIdEstudiante());
        });
        this.materias = repository.getTodasLasMaterias();
    }

    public LiveData<Estudiante> getEstudianteActivo() {
        return estudianteActivo;
    }

    public LiveData<MetaSemanal> getMetaSemanalActiva() {
        return metaSemanalActiva;
    }

    public LiveData<List<Materia>> getMaterias() {
        return materias;
    }

    public LiveData<String> getMensajeUi() {
        return mensajeUi;
    }

    public LiveData<Boolean> getSesionCerrada() {
        return sesionCerrada;
    }

    public void limpiarMensajeUi() {
        mensajeUi.setValue(null);
    }

    public void consumirSesionCerrada() {
        sesionCerrada.setValue(false);
    }

    public void actualizarNombre(@NonNull Estudiante estudiante, @NonNull String nuevoNombre) {
        repository.actualizarNombreEstudiante(estudiante, nuevoNombre, null);
    }

    public void actualizarMetaSemanal(int idEstudiante, double horasObjetivo) {
        repository.actualizarHorasObjetivoSemanal(idEstudiante, horasObjetivo, null);
    }

    public void crearMateria(
            int idEstudiante,
            @NonNull String nombre,
            @NonNull String colorHex,
            @NonNull String iconoNombre
    ) {
        Materia nueva = new Materia(idEstudiante, nombre.trim(), colorHex, iconoNombre, true);
        repository.insertarMateria(nueva, null);
    }

    public void actualizarMateria(
            @NonNull Materia materia,
            @NonNull String nuevoNombre,
            @NonNull String nuevoColorHex,
            @NonNull String nuevoIconoNombre
    ) {
        materia.setNombre(nuevoNombre.trim());
        materia.setColorEtiqueta(nuevoColorHex);
        materia.setIconoNombre(nuevoIconoNombre);
        repository.actualizarMateria(materia, null);
    }

    public void eliminarMateria(@NonNull Materia materia) {
        repository.eliminarMateria(materia, null);
    }

    /**
     * Dispara sincronización manual o informa que Firebase aún no está conectado.
     * // Implementa HU-00B
     */
    public void sincronizarAhora(int idEstudiante) {
        repository.getCloudSyncManager().sincronizarEnSegundoPlano(
                idEstudiante,
                new CloudSyncManager.SyncCallback() {
                    @Override
                    public void onSyncCompleted(long timestampMillis) {
                        mensajeUi.postValue(getApplication().getString(R.string.sync_completado_ahora));
                    }

                    @Override
                    public void onSyncSkippedOffline(@NonNull String razon) {
                        mensajeUi.postValue(getApplication().getString(R.string.sync_no_configurado));
                    }

                    @Override
                    public void onSyncError(@NonNull String mensaje) {
                        mensajeUi.postValue(mensaje);
                    }
                }
        );
    }

    public void solicitarVincularCuenta() {
        mensajeUi.setValue(getApplication().getString(R.string.auth_cloud_no_configurado));
    }

    /**
     * Consulta cambios pendientes de sincronizar antes de mostrar confirmación de logout.
     * // Implementa HU-00C
     */
    public void consultarPendientesSync(@NonNull StudyRepository.OnPendientesCountCallback callback) {
        repository.contarCambiosPendientesSync(callback);
    }

    /**
     * Ejecuta el cierre de sesión seguro limpiando preferencias y datos locales.
     * // Implementa HU-00C / QA-00C
     */
    public void confirmarCerrarSesion() {
        repository.cerrarSesion(true, () -> sesionCerrada.setValue(true));
    }
}
