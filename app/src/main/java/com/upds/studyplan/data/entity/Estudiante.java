package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad Room que representa al perfil del estudiante propietario de materias, sesiones y metas.
 * Implementa el modelo de datos 3FN del Documento 01 y soporte para HU-00A, HU-00B, HU-00C y HU-01.
 */
@Entity(
        tableName = "estudiante",
        indices = {@Index(value = {"uid_remoto"}, unique = true)}
)
public class Estudiante {

    public static final String PROVEEDOR_LOCAL = "LOCAL";
    public static final String PROVEEDOR_GOOGLE = "GOOGLE";
    public static final String PROVEEDOR_APPLE = "APPLE_ICLOUD";

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_estudiante")
    private int idEstudiante;

    @Nullable
    @ColumnInfo(name = "uid_remoto")
    private String uidRemoto;

    @NonNull
    @ColumnInfo(name = "nombre")
    private String nombre;

    @Nullable
    @ColumnInfo(name = "correo")
    private String correo;

    @Nullable
    @ColumnInfo(name = "avatar_uri")
    private String avatarUri;

    @NonNull
    @ColumnInfo(name = "proveedor_auth", defaultValue = "'LOCAL'")
    private String proveedorAuth;

    @ColumnInfo(name = "ultima_sincronizacion", defaultValue = "0")
    private long ultimaSincronizacion;

    public Estudiante(
            @Nullable String uidRemoto,
            @NonNull String nombre,
            @Nullable String correo,
            @Nullable String avatarUri,
            @NonNull String proveedorAuth,
            long ultimaSincronizacion
    ) {
        this.uidRemoto = uidRemoto;
        this.nombre = nombre;
        this.correo = correo;
        this.avatarUri = avatarUri;
        this.proveedorAuth = proveedorAuth;
        this.ultimaSincronizacion = ultimaSincronizacion;
    }

    /**
     * Crea un perfil local por defecto para el Modo Invitado.
     * // Implementa HU-00A: Acceso inmediato en Modo Local
     */
    @Ignore
    public static Estudiante crearLocal(@NonNull String nombre) {
        return new Estudiante(null, nombre, null, null, PROVEEDOR_LOCAL, 0L);
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    @Nullable
    public String getUidRemoto() {
        return uidRemoto;
    }

    public void setUidRemoto(@Nullable String uidRemoto) {
        this.uidRemoto = uidRemoto;
    }

    @NonNull
    public String getNombre() {
        return nombre;
    }

    public void setNombre(@NonNull String nombre) {
        this.nombre = nombre;
    }

    @Nullable
    public String getCorreo() {
        return correo;
    }

    public void setCorreo(@Nullable String correo) {
        this.correo = correo;
    }

    @Nullable
    public String getAvatarUri() {
        return avatarUri;
    }

    public void setAvatarUri(@Nullable String avatarUri) {
        this.avatarUri = avatarUri;
    }

    @NonNull
    public String getProveedorAuth() {
        return proveedorAuth;
    }

    public void setProveedorAuth(@NonNull String proveedorAuth) {
        this.proveedorAuth = proveedorAuth;
    }

    public long getUltimaSincronizacion() {
        return ultimaSincronizacion;
    }

    public void setUltimaSincronizacion(long ultimaSincronizacion) {
        this.ultimaSincronizacion = ultimaSincronizacion;
    }
}
