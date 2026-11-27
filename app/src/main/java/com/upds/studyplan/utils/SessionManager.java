package com.upds.studyplan.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.upds.studyplan.data.entity.Estudiante;

/**
 * Gestor ligero de estado de sesión activa y control de logro semanal en SharedPreferences.
 * // Implementa HU-00A, HU-00C y HU-16
 */
public class SessionManager {

    private static final String PREFS_NAME = "studyplan_session_prefs";
    private static final String KEY_ID_ESTUDIANTE = "id_estudiante_activo";
    private static final String KEY_PROVEEDOR_AUTH = "proveedor_auth";
    private static final String KEY_LOGRO_SEMANA = "logro_mostrado_semana_lunes";

    public static final int SIN_SESION = -1;

    private final SharedPreferences prefs;

    public SessionManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Guarda el identificador local y proveedor del estudiante autenticado.
     * // Implementa HU-00A
     */
    public void guardarSesion(int idEstudiante, @NonNull String proveedorAuth) {
        prefs.edit()
                .putInt(KEY_ID_ESTUDIANTE, idEstudiante)
                .putString(KEY_PROVEEDOR_AUTH, proveedorAuth)
                .apply();
    }

    public boolean haySesionActiva() {
        return getIdEstudianteActivo() != SIN_SESION;
    }

    public int getIdEstudianteActivo() {
        return prefs.getInt(KEY_ID_ESTUDIANTE, SIN_SESION);
    }

    @NonNull
    public String getProveedorAuth() {
        return prefs.getString(KEY_PROVEEDOR_AUTH, Estudiante.PROVEEDOR_LOCAL);
    }

    /**
     * Registra que el diálogo de logro semanal ya fue mostrado para la semana indicada.
     * // Implementa HU-16
     */
    public void marcarLogroMostradoSemana(@NonNull String lunesSemanaIso) {
        prefs.edit().putString(KEY_LOGRO_SEMANA, lunesSemanaIso).apply();
    }

    public boolean fueLogroMostradoSemana(@Nullable String lunesSemanaIso) {
        if (lunesSemanaIso == null) {
            return false;
        }
        String ultimaMostrada = prefs.getString(KEY_LOGRO_SEMANA, "");
        return lunesSemanaIso.equals(ultimaMostrada);
    }

    /**
     * Reinicia la marca de logro semanal (por ejemplo, si el estudiante eleva su meta objetivo).
     * // Implementa HU-16
     */
    public void limpiarLogroSemana() {
        prefs.edit().remove(KEY_LOGRO_SEMANA).apply();
    }

    /**
     * Limpia las preferencias de sesión al cerrar sesión.
     * // Implementa HU-00C
     */
    public void limpiarSesion() {
        prefs.edit().clear().apply();
    }
}
