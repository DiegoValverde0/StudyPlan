package com.upds.studyplan.ui.calendario;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.upds.studyplan.data.entity.model.SesionConMateria;
import com.upds.studyplan.data.repository.StudyRepository;
import com.upds.studyplan.utils.DateUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel del Calendario mensual con carga reactiva de días ocupados y sesiones por día.
 * // Implementa HU-10, HU-11 y HU-12
 */
public class CalendarioViewModel extends AndroidViewModel {

    private final MutableLiveData<YearMonth> mesActivo = new MutableLiveData<>(YearMonth.now());
    private final MutableLiveData<String> fechaSeleccionada = new MutableLiveData<>(DateUtils.hoyIso());

    private final LiveData<List<String>> fechasConSesionesMes;
    private final LiveData<List<SesionConMateria>> sesionesDiaSeleccionado;

    public CalendarioViewModel(@NonNull Application application) {
        super(application);
        StudyRepository repository = StudyRepository.getInstance(application);

        this.fechasConSesionesMes = Transformations.switchMap(mesActivo, ym -> {
            String[] rango = DateUtils.obtenerRangoMes(ym);
            return repository.getFechasConSesionesEnMes(rango[0], rango[1]);
        });

        this.sesionesDiaSeleccionado = Transformations.switchMap(
                fechaSeleccionada,
                repository::getSesionesPorFecha
        );
    }

    public LiveData<YearMonth> getMesActivo() {
        return mesActivo;
    }

    public LiveData<String> getFechaSeleccionada() {
        return fechaSeleccionada;
    }

    public LiveData<List<String>> getFechasConSesionesMes() {
        return fechasConSesionesMes;
    }

    public LiveData<List<SesionConMateria>> getSesionesDiaSeleccionado() {
        return sesionesDiaSeleccionado;
    }

    /**
     * Retrocede 1 mes en el calendario activo.
     * // Implementa HU-10: Navegación Mensual en Calendario
     */
    public void irMesAnterior() {
        YearMonth actual = mesActivo.getValue();
        if (actual != null) {
            mesActivo.setValue(actual.minusMonths(1));
        }
    }

    /**
     * Avanza 1 mes en el calendario activo.
     * // Implementa HU-10: Navegación Mensual en Calendario
     */
    public void irMesSiguiente() {
        YearMonth actual = mesActivo.getValue();
        if (actual != null) {
            mesActivo.setValue(actual.plusMonths(1));
        }
    }

    /**
     * Selecciona un día específico para consultar sus sesiones vía switchMap.
     * // Implementa HU-12: Lista de Sesiones por Día Seleccionado
     */
    public void seleccionarFecha(@NonNull String fechaIso) {
        fechaSeleccionada.setValue(fechaIso);
    }

    /**
     * Genera la lista de celdas (múltiplo de 7, alineadas de Lunes a Domingo) para un YearMonth.
     * Las celdas vacías antes del día 1 o después del último día se representan como null.
     * // Implementa HU-10 y HU-11
     */
    @NonNull
    public static List<LocalDate> generarCeldasMes(@NonNull YearMonth yearMonth) {
        List<LocalDate> celdas = new ArrayList<>();
        LocalDate primerDia = yearMonth.atDay(1);
        int desplazamientoLunes = primerDia.getDayOfWeek().getValue() - 1; // Lunes = 1 -> 0

        for (int i = 0; i < desplazamientoLunes; i++) {
            celdas.add(null);
        }

        int diasEnMes = yearMonth.lengthOfMonth();
        for (int dia = 1; dia <= diasEnMes; dia++) {
            celdas.add(yearMonth.atDay(dia));
        }

        while (celdas.size() % 7 != 0) {
            celdas.add(null);
        }

        return celdas;
    }
}
