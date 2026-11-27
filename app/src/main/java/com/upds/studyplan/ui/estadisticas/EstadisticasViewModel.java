package com.upds.studyplan.ui.estadisticas;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.model.HorasPorMateria;
import com.upds.studyplan.data.repository.StudyRepository;
import com.upds.studyplan.utils.DateUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ViewModel de Estadísticas: resumen semanal con tendencia, meta sincronizada y gráfico Donut.
 * // Implementa HU-13, HU-14 y HU-15 (incluyendo agrupación QA-06)
 */
public class EstadisticasViewModel extends AndroidViewModel {

    public static final int MAX_MATERIAS_PRINCIPALES = 4;
    public static final String COLOR_OTRAS_HEX = "#95A5A6";

    /**
     * Modelo inmutable para un segmento del gráfico Donut y su fila en la leyenda.
     */
    public static class SegmentoMateria {
        @NonNull
        public final String nombre;
        @NonNull
        public final String colorHex;
        public final double horas;
        public final double porcentaje;

        public SegmentoMateria(
                @NonNull String nombre,
                @NonNull String colorHex,
                double horas,
                double porcentaje
        ) {
            this.nombre = nombre;
            this.colorHex = colorHex;
            this.horas = horas;
            this.porcentaje = porcentaje;
        }
    }

    private final MutableLiveData<String> fechaHoyTrigger = new MutableLiveData<>(DateUtils.hoyIso());
    private final MutableLiveData<Boolean> soloSemanaActual = new MutableLiveData<>(true);
    private final LiveData<Double> horasSemanaActual;
    private final LiveData<Double> horasSemanaAnterior;
    private final LiveData<MetaSemanal> metaSemanalActiva;
    private final LiveData<List<HorasPorMateria>> horasPorMateria;

    public EstadisticasViewModel(@NonNull Application application) {
        super(application);
        StudyRepository repository = StudyRepository.getInstance(application);

        this.horasSemanaActual = Transformations.switchMap(fechaHoyTrigger, hoy -> {
            String[] semanaActual = DateUtils.obtenerRangoSemanaActual();
            return repository.getHorasCompletadasEnRango(semanaActual[0], semanaActual[1]);
        });
        this.horasSemanaAnterior = Transformations.switchMap(fechaHoyTrigger, hoy -> {
            String[] semanaAnterior = DateUtils.obtenerRangoSemanaAnterior();
            return repository.getHorasCompletadasEnRango(semanaAnterior[0], semanaAnterior[1]);
        });

        LiveData<Estudiante> estudianteActivo = repository.getEstudianteActivo();
        this.metaSemanalActiva = Transformations.switchMap(estudianteActivo, estudiante -> {
            if (estudiante == null) {
                return new MutableLiveData<>(null);
            }
            return repository.getMetaSemanalActiva(estudiante.getIdEstudiante());
        });

        this.horasPorMateria = Transformations.switchMap(soloSemanaActual, semanal -> {
            if (Boolean.TRUE.equals(semanal)) {
                String[] rango = DateUtils.obtenerRangoSemanaActual();
                return repository.getHorasPorMateriaEnRango(rango[0], rango[1]);
            }
            return repository.getHorasPorMateriaTotal();
        });
    }

    public LiveData<Double> getHorasSemanaActual() {
        return horasSemanaActual;
    }

    public LiveData<Double> getHorasSemanaAnterior() {
        return horasSemanaAnterior;
    }

    public LiveData<MetaSemanal> getMetaSemanalActiva() {
        return metaSemanalActiva;
    }

    public LiveData<List<HorasPorMateria>> getHorasPorMateria() {
        return horasPorMateria;
    }

    public void setSoloSemanaActual(boolean soloSemana) {
        if (!Boolean.valueOf(soloSemana).equals(soloSemanaActual.getValue())) {
            soloSemanaActual.setValue(soloSemana);
        }
    }

    /**
     * Refresca los rangos semanales si cambió el día desde la creación del ViewModel.
     * // Implementa HU-13 y HU-15
     */
    public void refrescarPeriodo() {
        String hoy = DateUtils.hoyIso();
        if (!hoy.equals(fechaHoyTrigger.getValue())) {
            fechaHoyTrigger.setValue(hoy);
            if (Boolean.TRUE.equals(soloSemanaActual.getValue())) {
                soloSemanaActual.setValue(true);
            }
        }
    }

    /**
     * Agrupa la distribución de horas por materia manteniendo las 4 principales y consolidando
     * el excedente bajo la categoría "Otras" (#95A5A6) con porcentajes exactos.
     * // Implementa HU-15 y caso QA-06
     */
    @NonNull
    public static List<SegmentoMateria> agruparDistribucionMaterias(
            @Nullable List<HorasPorMateria> origen,
            @NonNull String etiquetaOtras
    ) {
        if (origen == null || origen.isEmpty()) {
            return Collections.emptyList();
        }

        List<HorasPorMateria> validas = new ArrayList<>();
        double totalHoras = 0.0;
        for (HorasPorMateria item : origen) {
            if (item != null && item.getTotalHoras() > 0.0) {
                validas.add(item);
                totalHoras += item.getTotalHoras();
            }
        }

        if (validas.isEmpty() || totalHoras <= 0.0) {
            return Collections.emptyList();
        }

        validas.sort((a, b) -> Double.compare(b.getTotalHoras(), a.getTotalHoras()));

        List<SegmentoMateria> resultado = new ArrayList<>();
        if (validas.size() <= MAX_MATERIAS_PRINCIPALES) {
            for (HorasPorMateria item : validas) {
                double pct = (item.getTotalHoras() / totalHoras) * 100.0;
                resultado.add(new SegmentoMateria(
                        item.getNombre(),
                        item.getColorEtiqueta(),
                        item.getTotalHoras(),
                        pct
                ));
            }
            return resultado;
        }

        for (int i = 0; i < MAX_MATERIAS_PRINCIPALES; i++) {
            HorasPorMateria item = validas.get(i);
            double pct = (item.getTotalHoras() / totalHoras) * 100.0;
            resultado.add(new SegmentoMateria(
                    item.getNombre(),
                    item.getColorEtiqueta(),
                    item.getTotalHoras(),
                    pct
            ));
        }

        double horasOtras = 0.0;
        for (int i = MAX_MATERIAS_PRINCIPALES; i < validas.size(); i++) {
            horasOtras += validas.get(i).getTotalHoras();
        }
        double pctOtras = (horasOtras / totalHoras) * 100.0;
        resultado.add(new SegmentoMateria(
                etiquetaOtras,
                COLOR_OTRAS_HEX,
                horasOtras,
                pctOtras
        ));

        return resultado;
    }
}
