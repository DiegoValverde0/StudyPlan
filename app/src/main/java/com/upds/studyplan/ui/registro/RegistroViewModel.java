package com.upds.studyplan.ui.registro;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.repository.StudyRepository;
import com.upds.studyplan.utils.DateUtils;
import com.upds.studyplan.utils.TimeValidator;

import java.util.List;

/**
 * ViewModel para el registro, validación y edición de sesiones de estudio.
 * // Implementa HU-05, HU-06, HU-07, HU-08, HU-09 y detección de logro HU-16
 */
public class RegistroViewModel extends AndroidViewModel {

    public static class ResultadoGuardado {
        public final boolean exitoso;
        public final boolean logroAlcanzado;

        public ResultadoGuardado(boolean exitoso, boolean logroAlcanzado) {
            this.exitoso = exitoso;
            this.logroAlcanzado = logroAlcanzado;
        }
    }

    private final StudyRepository repository;
    private final LiveData<List<Materia>> materias;

    private final MutableLiveData<String> errorMateria = new MutableLiveData<>(null);
    private final MutableLiveData<String> errorHoraFin = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> rangoHorarioValido = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> guardando = new MutableLiveData<>(false);
    private final MutableLiveData<ResultadoGuardado> resultadoGuardado = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> sesionEliminada = new MutableLiveData<>(false);

    private int idSesionEditando = -1;
    private int idMateriaSeleccionada = -1;
    private String fechaSeleccionada = DateUtils.hoyIso();
    private String horaInicioSeleccionada = "10:00";
    private String horaFinSeleccionada = "11:00";
    private String estadoSeleccionado = SesionEstudio.ESTADO_PENDIENTE;
    @Nullable
    private SesionEstudio sesionOriginal;

    public RegistroViewModel(@NonNull Application application) {
        super(application);
        this.repository = StudyRepository.getInstance(application);
        this.materias = repository.getTodasLasMaterias();
    }

    public LiveData<List<Materia>> getMaterias() {
        return materias;
    }

    public LiveData<SesionEstudio> getSesionPorId(int idSesion) {
        this.idSesionEditando = idSesion;
        return repository.getSesionById(idSesion);
    }

    public LiveData<String> getErrorMateria() {
        return errorMateria;
    }

    public LiveData<String> getErrorHoraFin() {
        return errorHoraFin;
    }

    public LiveData<Boolean> getRangoHorarioValido() {
        return rangoHorarioValido;
    }

    public LiveData<Boolean> getGuardando() {
        return guardando;
    }

    public LiveData<ResultadoGuardado> getResultadoGuardado() {
        return resultadoGuardado;
    }

    public void consumirResultadoGuardado() {
        resultadoGuardado.setValue(null);
    }

    public LiveData<Boolean> getSesionEliminada() {
        return sesionEliminada;
    }

    public void consumirSesionEliminada() {
        sesionEliminada.setValue(false);
    }

    public boolean esModoEdicion() {
        return idSesionEditando > 0;
    }

    public int getIdMateriaSeleccionada() {
        return idMateriaSeleccionada;
    }

    public void setIdMateriaSeleccionada(int idMateria) {
        this.idMateriaSeleccionada = idMateria;
        if (idMateria > 0) {
            errorMateria.setValue(null);
        }
    }

    @NonNull
    public String getFechaSeleccionada() {
        return fechaSeleccionada;
    }

    public void setFechaSeleccionada(@NonNull String fechaIso) {
        this.fechaSeleccionada = fechaIso;
    }

    @NonNull
    public String getHoraInicioSeleccionada() {
        return horaInicioSeleccionada;
    }

    public void setHoraInicioSeleccionada(@NonNull String horaInicio) {
        this.horaInicioSeleccionada = horaInicio;
        validarRangoHorario();
    }

    @NonNull
    public String getHoraFinSeleccionada() {
        return horaFinSeleccionada;
    }

    public void setHoraFinSeleccionada(@NonNull String horaFin) {
        this.horaFinSeleccionada = horaFin;
        validarRangoHorario();
    }

    @NonNull
    public String getEstadoSeleccionado() {
        return estadoSeleccionado;
    }

    public void setEstadoSeleccionado(@NonNull String estado) {
        this.estadoSeleccionado = estado;
    }

    public void cargarDatosSesionExistente(@NonNull SesionEstudio sesion) {
        this.sesionOriginal = sesion;
        this.idSesionEditando = sesion.getIdSesion();
        this.idMateriaSeleccionada = sesion.getIdMateria();
        this.fechaSeleccionada = sesion.getFecha();
        this.horaInicioSeleccionada = sesion.getHoraInicio();
        this.horaFinSeleccionada = sesion.getHoraFin();
        this.estadoSeleccionado = sesion.getEstado();
        validarRangoHorario();
    }

    /**
     * Valida en tiempo real que hora_fin sea estrictamente posterior a hora_inicio.
     * // Implementa HU-06 / QA-02
     */
    public boolean validarRangoHorario() {
        boolean valido = TimeValidator.esRangoValido(horaInicioSeleccionada, horaFinSeleccionada);
        rangoHorarioValido.setValue(valido);
        if (!valido) {
            errorHoraFin.setValue(getApplication().getString(R.string.error_hora_fin_invalida));
        } else {
            errorHoraFin.setValue(null);
        }
        return valido;
    }

    /**
     * Valida los campos obligatorios (materia, fecha y horario) y persiste la sesión en Room.
     * // Implementa HU-05, HU-06, HU-07, HU-08, HU-09 y QA-01 / QA-02 / QA-03
     */
    public void guardarSesion(@Nullable String notasRaw) {
        if (Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }
        if (idMateriaSeleccionada <= 0) {
            errorMateria.setValue(getApplication().getString(R.string.error_seleccione_materia));
            return;
        }
        if (!validarRangoHorario()) {
            return;
        }
        if (fechaSeleccionada == null || fechaSeleccionada.trim().isEmpty()) {
            return;
        }

        guardando.setValue(true);
        String notasSanitizadas = sanitizarNotas(notasRaw);

        SesionEstudio sesion = new SesionEstudio(
                idMateriaSeleccionada,
                fechaSeleccionada.trim(),
                horaInicioSeleccionada.trim(),
                horaFinSeleccionada.trim(),
                estadoSeleccionado,
                notasSanitizadas,
                true
        );
        if (idSesionEditando > 0) {
            sesion.setIdSesion(idSesionEditando);
        }

        repository.guardarSesion(sesion, (idGuardado, logroAlcanzado) -> {
            guardando.setValue(false);
            resultadoGuardado.setValue(new ResultadoGuardado(true, logroAlcanzado));
        });
    }

    public void eliminarSesionActual() {
        if (sesionOriginal == null || Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }
        guardando.setValue(true);
        repository.eliminarSesion(sesionOriginal, () -> {
            guardando.setValue(false);
            sesionEliminada.setValue(true);
        });
    }

    /**
     * Sanea espacios extremos de las notas opcionales sin provocar NullPointerException.
     * // Implementa HU-08 / QA-03
     */
    @Nullable
    public static String sanitizarNotas(@Nullable String notasRaw) {
        if (notasRaw == null) {
            return null;
        }
        String trimmed = notasRaw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
