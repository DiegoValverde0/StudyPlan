package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad Room que representa un bloque de tiempo de estudio (Time Blocking).
 * Implementa el esquema 3FN del Documento 01 y soporte para HU-02, HU-03, HU-06 a HU-12.
 */
@Entity(
        tableName = "sesion_estudio",
        foreignKeys = @ForeignKey(
                entity = Materia.class,
                parentColumns = "id_materia",
                childColumns = "id_materia",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = {"id_materia"}),
                @Index(value = {"fecha"})
        }
)
public class SesionEstudio {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_COMPLETADA = "Completada";
    public static final String ESTADO_REPROGRAMADA = "Reprogramada";

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_sesion")
    private int idSesion;

    @ColumnInfo(name = "id_materia")
    private int idMateria;

    @NonNull
    @ColumnInfo(name = "fecha")
    private String fecha;

    @NonNull
    @ColumnInfo(name = "hora_inicio")
    private String horaInicio;

    @NonNull
    @ColumnInfo(name = "hora_fin")
    private String horaFin;

    @NonNull
    @ColumnInfo(name = "estado", defaultValue = "'Pendiente'")
    private String estado;

    @Nullable
    @ColumnInfo(name = "notas")
    private String notas;

    @ColumnInfo(name = "pendiente_sync", defaultValue = "1")
    private boolean pendienteSync;

    public SesionEstudio(
            int idMateria,
            @NonNull String fecha,
            @NonNull String horaInicio,
            @NonNull String horaFin,
            @NonNull String estado,
            @Nullable String notas,
            boolean pendienteSync
    ) {
        this.idMateria = idMateria;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.notas = notas;
        this.pendienteSync = pendienteSync;
    }

    public int getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    @NonNull
    public String getFecha() {
        return fecha;
    }

    public void setFecha(@NonNull String fecha) {
        this.fecha = fecha;
    }

    @NonNull
    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(@NonNull String horaInicio) {
        this.horaInicio = horaInicio;
    }

    @NonNull
    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(@NonNull String horaFin) {
        this.horaFin = horaFin;
    }

    @NonNull
    public String getEstado() {
        return estado;
    }

    public void setEstado(@NonNull String estado) {
        this.estado = estado;
    }

    @Nullable
    public String getNotas() {
        return notas;
    }

    public void setNotas(@Nullable String notas) {
        this.notas = notas;
    }

    public boolean isPendienteSync() {
        return pendienteSync;
    }

    public void setPendienteSync(boolean pendienteSync) {
        this.pendienteSync = pendienteSync;
    }
}
