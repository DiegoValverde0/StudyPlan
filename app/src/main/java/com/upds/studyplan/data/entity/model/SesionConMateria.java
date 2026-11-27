package com.upds.studyplan.data.entity.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Embedded;

import com.upds.studyplan.data.entity.SesionEstudio;

/**
 * Proyección SQL JOIN entre sesion_estudio y materia para tarjetas de Dashboard y Calendario.
 * // Implementa HU-02, HU-03 y HU-12
 */
public class SesionConMateria {

    @Embedded
    private SesionEstudio sesion;

    @NonNull
    @ColumnInfo(name = "nombre_materia")
    private String nombreMateria;

    @NonNull
    @ColumnInfo(name = "color_etiqueta")
    private String colorEtiqueta;

    @NonNull
    @ColumnInfo(name = "icono_nombre")
    private String iconoNombre;

    public SesionConMateria(
            @NonNull SesionEstudio sesion,
            @NonNull String nombreMateria,
            @NonNull String colorEtiqueta,
            @NonNull String iconoNombre
    ) {
        this.sesion = sesion;
        this.nombreMateria = nombreMateria;
        this.colorEtiqueta = colorEtiqueta;
        this.iconoNombre = iconoNombre;
    }

    public SesionEstudio getSesion() {
        return sesion;
    }

    public void setSesion(SesionEstudio sesion) {
        this.sesion = sesion;
    }

    @NonNull
    public String getNombreMateria() {
        return nombreMateria;
    }

    public void setNombreMateria(@NonNull String nombreMateria) {
        this.nombreMateria = nombreMateria;
    }

    @NonNull
    public String getColorEtiqueta() {
        return colorEtiqueta;
    }

    public void setColorEtiqueta(@NonNull String colorEtiqueta) {
        this.colorEtiqueta = colorEtiqueta;
    }

    @NonNull
    public String getIconoNombre() {
        return iconoNombre;
    }

    public void setIconoNombre(@NonNull String iconoNombre) {
        this.iconoNombre = iconoNombre;
    }
}
