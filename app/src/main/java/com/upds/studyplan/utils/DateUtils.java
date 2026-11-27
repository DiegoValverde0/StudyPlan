package com.upds.studyplan.utils;

import androidx.annotation.NonNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

/**
 * Utilidad de fechas ISO-8601 (YYYY-MM-DD), semanas Lunes-Domingo y formato de calendario.
 * // Implementa HU-01, HU-02, HU-03, HU-10, HU-11 y HU-13
 */
public final class DateUtils {

    private static final DateTimeFormatter ISO_DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_24H_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.US);
    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-ES");

    private DateUtils() {
        // Clase utilitaria no instanciable
    }

    @NonNull
    public static String hoyIso() {
        return LocalDate.now().format(ISO_DATE_FORMAT);
    }

    @NonNull
    public static String horaActual24() {
        return LocalTime.now().format(TIME_24H_FORMAT);
    }

    @NonNull
    public static String formatearIso(@NonNull LocalDate fecha) {
        return fecha.format(ISO_DATE_FORMAT);
    }

    /**
     * Obtiene el lunes de la semana correspondiente a la fecha dada.
     * // Implementa HU-01: Rango semanal Lunes a Domingo
     */
    @NonNull
    public static LocalDate obtenerLunesSemana(@NonNull LocalDate fecha) {
        return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * Obtiene el domingo de la semana correspondiente a la fecha dada.
     * // Implementa HU-01: Rango semanal Lunes a Domingo
     */
    @NonNull
    public static LocalDate obtenerDomingoSemana(@NonNull LocalDate fecha) {
        return fecha.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    /**
     * Devuelve [fechaInicioLunesIso, fechaFinDomingoIso] para la fecha indicada.
     */
    @NonNull
    public static String[] obtenerRangoSemana(@NonNull LocalDate referencia) {
        LocalDate lunes = obtenerLunesSemana(referencia);
        LocalDate domingo = obtenerDomingoSemana(referencia);
        return new String[]{formatearIso(lunes), formatearIso(domingo)};
    }

    @NonNull
    public static String[] obtenerRangoSemanaActual() {
        return obtenerRangoSemana(LocalDate.now());
    }

    /**
     * Devuelve [lunesSemanaAnteriorIso, domingoSemanaAnteriorIso].
     * // Implementa HU-13: Tendencia comparativa vs semana anterior
     */
    @NonNull
    public static String[] obtenerRangoSemanaAnterior(@NonNull LocalDate referencia) {
        return obtenerRangoSemana(referencia.minusWeeks(1));
    }

    @NonNull
    public static String[] obtenerRangoSemanaAnterior() {
        return obtenerRangoSemanaAnterior(LocalDate.now());
    }

    /**
     * Devuelve [primerDiaMesIso, ultimoDiaMesIso] para consultar días ocupados en Room.
     * // Implementa HU-11: Visualización de Días con Sesiones
     */
    @NonNull
    public static String[] obtenerRangoMes(@NonNull YearMonth yearMonth) {
        return new String[]{
                formatearIso(yearMonth.atDay(1)),
                formatearIso(yearMonth.atEndOfMonth())
        };
    }

    /**
     * Formatea mes y año capitalizado en español (ej. "Abril 2025").
     * // Implementa HU-10: Navegación Mensual en Calendario
     */
    @NonNull
    public static String formatearMesAnioEs(@NonNull YearMonth yearMonth) {
        String mes = yearMonth.getMonth().getDisplayName(TextStyle.FULL, LOCALE_ES);
        if (!mes.isEmpty()) {
            mes = mes.substring(0, 1).toUpperCase(LOCALE_ES) + mes.substring(1);
        }
        return mes + " " + yearMonth.getYear();
    }

    /**
     * Calcula la variación porcentual de horas estudiadas respecto a la semana previa.
     * // Implementa HU-13: ((H_actual - H_previa) / H_previa) * 100
     */
    public static double calcularVariacionPorcentual(double horasActual, double horasPrevias) {
        if (horasPrevias <= 0.0) {
            return horasActual > 0.0 ? 100.0 : 0.0;
        }
        return ((horasActual - horasPrevias) / horasPrevias) * 100.0;
    }
}
