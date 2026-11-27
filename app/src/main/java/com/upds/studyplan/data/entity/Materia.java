package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad Room que representa una asignatura académica del estudiante.
 * Implementa el esquema 3FN del Documento 01 y soporte para HU-05 y HU-15.
 */
@Entity(
        tableName = "materia",
        foreignKeys = @ForeignKey(
                entity = Estudiante.class,
                parentColumns = "id_estudiante",
                childColumns = "id_estudiante",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index(value = {"id_estudiante"})}
)
public class Materia {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_materia")
    private int idMateria;

    @ColumnInfo(name = "id_estudiante")
    private int idEstudiante;

    @NonNull
    @ColumnInfo(name = "nombre")
    private String nombre;

    @NonNull
    @ColumnInfo(name = "color_etiqueta")
    private String colorEtiqueta;

    @NonNull
    @ColumnInfo(name = "icono_nombre")
    private String iconoNombre;

    @ColumnInfo(name = "pendiente_sync", defaultValue = "1")
    private boolean pendienteSync;

    public Materia(
            int idEstudiante,
            @NonNull String nombre,
            @NonNull String colorEtiqueta,
            @NonNull String iconoNombre,
            boolean pendienteSync
    ) {
        this.idEstudiante = idEstudiante;
        this.nombre = nombre;
        this.colorEtiqueta = colorEtiqueta;
        this.iconoNombre = iconoNombre;
        this.pendienteSync = pendienteSync;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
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

    @NonNull
    public String getIconoNombre() {
        return iconoNombre;
    }

    public void setIconoNombre(@NonNull String iconoNombre) {
        this.iconoNombre = iconoNombre;
    }

    public boolean isPendienteSync() {
        return pendienteSync;
    }

    public void setPendienteSync(boolean pendienteSync) {
        this.pendienteSync = pendienteSync;
    }

    @NonNull
    @Override
    public String toString() {
        return nombre;
    }
}
