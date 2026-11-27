package com.upds.studyplan.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.model.SesionConMateria;
import com.upds.studyplan.data.repository.StudyRepository;
import com.upds.studyplan.utils.DateUtils;

import java.util.List;
import java.util.Locale;

/**
 * ViewModel del Dashboard principal que expone perfil, meta semanal, próxima sesión y agenda de hoy.
 * // Implementa HU-01, HU-02 y HU-03
 */
public class HomeViewModel extends AndroidViewModel {

    private final StudyRepository repository;
    private final MutableLiveData<String> fechaHoyTrigger = new MutableLiveData<>(DateUtils.hoyIso());
    private final MutableLiveData<Long> refreshProximaTrigger = new MutableLiveData<>(System.currentTimeMillis());

    private final LiveData<Estudiante> estudianteActivo;
    private final LiveData<MetaSemanal> metaSemanalActiva;
    private final LiveData<Double> horasCompletadasSemana;
    private final LiveData<SesionConMateria> proximaSesion;
    private final LiveData<List<SesionConMateria>> sesionesHoy;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        this.repository = StudyRepository.getInstance(application);

        this.estudianteActivo = repository.getEstudianteActivo();

        this.metaSemanalActiva = Transformations.switchMap(estudianteActivo, estudiante -> {
            if (estudiante == null) {
                return new MutableLiveData<>(null);
            }
            return repository.getMetaSemanalActiva(estudiante.getIdEstudiante());
        });

        this.horasCompletadasSemana = Transformations.switchMap(fechaHoyTrigger, hoy -> {
            String[] rango = DateUtils.obtenerRangoSemanaActual();
            return repository.getHorasCompletadasEnRango(rango[0], rango[1]);
        });

        this.proximaSesion = Transformations.switchMap(refreshProximaTrigger, tick ->
                repository.getProximaSesion()
        );

        this.sesionesHoy = Transformations.switchMap(fechaHoyTrigger, repository::getSesionesPorFecha);
    }

    public LiveData<Estudiante> getEstudianteActivo() {
        return estudianteActivo;
    }

    public LiveData<MetaSemanal> getMetaSemanalActiva() {
        return metaSemanalActiva;
    }

    public LiveData<Double> getHorasCompletadasSemana() {
        return horasCompletadasSemana;
    }

    public LiveData<SesionConMateria> getProximaSesion() {
        return proximaSesion;
    }

    public LiveData<List<SesionConMateria>> getSesionesHoy() {
        return sesionesHoy;
    }

    /**
     * Actualiza la fecha/hora de referencia al regresar al Dashboard.
     * // Implementa HU-02 y HU-03
     */
    public void refrescarDashboard() {
        String hoy = DateUtils.hoyIso();
        if (!hoy.equals(fechaHoyTrigger.getValue())) {
            fechaHoyTrigger.setValue(hoy);
        }
        refreshProximaTrigger.setValue(System.currentTimeMillis());
    }

    /**
     * Calcula el porcentaje visual de la barra de progreso acotado entre 0 y 100 sin desbordar.
     * // Implementa HU-01 / QA-05
     */
    public static int calcularPorcentajeProgreso(double horasCompletadas, double horasObjetivo) {
        if (horasObjetivo <= 0.0 || horasCompletadas <= 0.0) {
            return 0;
        }
        double porcentaje = (horasCompletadas / horasObjetivo) * 100.0;
        return (int) Math.min(100L, Math.round(porcentaje));
    }

    /**
     * Formatea el indicador textual de progreso de meta (ej. "12.0 / 20.0 h").
     * // Implementa HU-01 / QA-05
     */
    @NonNull
    public static String formatearProgresoHoras(double horasCompletadas, double horasObjetivo) {
        return String.format(Locale.US, "%.1f / %.1f h",
                Math.max(0.0, horasCompletadas),
                Math.max(0.0, horasObjetivo));
    }
}
