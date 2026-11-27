package com.upds.studyplan.data.entity.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;

/**
 * Proyección agregada de horas completadas por materia para el gráfico circular tipo Donut.
 * // Implementa HU-15: Gráfico de Distribución por Materia
 */
public class HorasPorMateria {

    @ColumnInfo(name = "id_materia")
    private int idMateria;

    @NonNull
    @ColumnInfo(name = "nombre")
    private String nombre;

    @NonNull
    @ColumnInfo(name = "color_etiqueta")
    private String colorEtiqueta;

    @ColumnInfo(name = "total_horas")
    private double totalHoras;

    public HorasPorMateria(
            int idMateria,
            @NonNull String nombre,
            @NonNull String colorEtiqueta,
            double totalHoras
    ) {
        this.idMateria = idMateria;
        this.nombre = nombre;
        this.colorEtiqueta = colorEtiqueta;
        this.totalHoras = totalHoras;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    @NonNull
    public String getNombre() {
        return nombre;
    }

    public void setNombre(@NonNull String nombre) {
        this.nombre = nombre;
    }

    @NonNull
    public String getColorEtiqueta() {
        return colorEtiqueta;
    }

    public void setColorEtiqueta(@NonNull String colorEtiqueta) {
        this.colorEtiqueta = colorEtiqueta;
    }

    public double getTotalHoras() {
        return totalHoras;
    }

    public void setTotalHoras(double totalHoras) {
        this.totalHoras = totalHoras;
    }
}
