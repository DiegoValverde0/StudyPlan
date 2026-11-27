package com.upds.studyplan.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Utilidad para validación estricta de horarios en formato 24h (HH:mm) y cálculo de duración.
 * // Implementa HU-06: Configuración de Fecha y Horario (validación hora_fin > hora_inicio)
 */
public final class TimeValidator {

    private TimeValidator() {
        // Clase utilitaria no instanciable
    }

    /**
     * Convierte una cadena HH:mm a minutos transcurridos desde la medianoche (0..1439).
     *
     * @param hora24 Hora en formato 24h ("HH:mm").
     * @return Minutos desde medianoche, o -1 si el formato es inválido.
     */
    public static int parsearAMinutos(@Nullable String hora24) {
        if (hora24 == null) {
            return -1;
        }
        String trimmed = hora24.trim();
        if (!trimmed.matches("^\\d{2}:\\d{2}$")) {
            return -1;
        }
        String[] partes = trimmed.split(":");
        int horas = Integer.parseInt(partes[0]);
        int minutos = Integer.parseInt(partes[1]);
        if (horas < 0 || horas > 23 || minutos < 0 || minutos > 59) {
            return -1;
        }
        return horas * 60 + minutos;
    }

    /**
     * Valida que la hora de fin sea estrictamente posterior a la hora de inicio.
     * // Implementa HU-06 / QA-02
     */
    public static boolean esRangoValido(@Nullable String horaInicio, @Nullable String horaFin) {
        int minInicio = parsearAMinutos(horaInicio);
        int minFin = parsearAMinutos(horaFin);
        return minInicio >= 0 && minFin >= 0 && minFin > minInicio;
    }

    /**
     * Calcula la duración en horas decimales entre dos horarios válidos.
     * // Implementa HU-01 y HU-13
     */
    public static double calcularDuracionHoras(@Nullable String horaInicio, @Nullable String horaFin) {
        if (!esRangoValido(horaInicio, horaFin)) {
            return 0.0;
        }
        int minInicio = parsearAMinutos(horaInicio);
        int minFin = parsearAMinutos(horaFin);
        return (minFin - minInicio) / 60.0;
    }

    /**
     * Formatea hora y minuto enteros a cadena 24h estándar ("HH:mm").
     */
    @NonNull
    public static String formatearHora24(int hora, int minuto) {
        return String.format(Locale.US, "%02d:%02d", hora, minuto);
    }
}
