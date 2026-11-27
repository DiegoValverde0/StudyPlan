package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad Room que representa la meta semanal SMART de horas de estudio del estudiante.
 * Implementa el esquema 3FN del Documento 01 y soporte para HU-01, HU-14 y HU-16.
 */
@Entity(
        tableName = "meta_semanal",
        foreignKeys = @ForeignKey(
                entity = Estudiante.class,
                parentColumns = "id_estudiante",
                childColumns = "id_estudiante",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index(value = {"id_estudiante"})}
)
public class MetaSemanal {

    public static final double HORAS_OBJETIVO_DEFAULT = 20.0;

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_meta")
    private int idMeta;

    @ColumnInfo(name = "id_estudiante")
    private int idEstudiante;

    @ColumnInfo(name = "horas_objetivo")
    private double horasObjetivo;

    @ColumnInfo(name = "horas_completadas", defaultValue = "0.0")
    private double horasCompletadas;

    @NonNull
    @ColumnInfo(name = "fecha_inicio")
    private String fechaInicio;

    @NonNull
    @ColumnInfo(name = "fecha_fin")
    private String fechaFin;

    @ColumnInfo(name = "pendiente_sync", defaultValue = "1")
    private boolean pendienteSync;

    public MetaSemanal(
            int idEstudiante,
            double horasObjetivo,
            double horasCompletadas,
            @NonNull String fechaInicio,
            @NonNull String fechaFin,
            boolean pendienteSync
    ) {
        this.idEstudiante = idEstudiante;
        this.horasObjetivo = horasObjetivo;
        this.horasCompletadas = horasCompletadas;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.pendienteSync = pendienteSync;
    }

    public int getIdMeta() {
        return idMeta;
    }

    public void setIdMeta(int idMeta) {
        this.idMeta = idMeta;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public double getHorasObjetivo() {
        return horasObjetivo;
    }

    public void setHorasObjetivo(double horasObjetivo) {
        this.horasObjetivo = horasObjetivo;
    }

    public double getHorasCompletadas() {
        return horasCompletadas;
    }

    public void setHorasCompletadas(double horasCompletadas) {
        this.horasCompletadas = horasCompletadas;
    }

    @NonNull
    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(@NonNull String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    @NonNull
    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(@NonNull String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public boolean isPendienteSync() {
        return pendienteSync;
    }

    public void setPendienteSync(boolean pendienteSync) {
        this.pendienteSync = pendienteSync;
    }
}
