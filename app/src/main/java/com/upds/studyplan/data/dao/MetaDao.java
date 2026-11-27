package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.MetaSemanal;

/**
 * DAO para el seguimiento y persistencia de las metas semanales SMART.
 * // Implementa HU-01, HU-09, HU-14 y HU-16
 */
@Dao
public interface MetaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MetaSemanal metaSemanal);

    @Update
    void update(MetaSemanal metaSemanal);

    @Query("SELECT * FROM meta_semanal "
            + "WHERE id_estudiante = :idEstudiante "
            + "AND fecha_inicio = :fechaInicio AND fecha_fin = :fechaFin LIMIT 1")
    LiveData<MetaSemanal> getMetaActiva(int idEstudiante, String fechaInicio, String fechaFin);

    @Query("SELECT * FROM meta_semanal "
            + "WHERE id_estudiante = :idEstudiante "
            + "AND fecha_inicio = :fechaInicio AND fecha_fin = :fechaFin LIMIT 1")
    MetaSemanal getMetaActivaSync(int idEstudiante, String fechaInicio, String fechaFin);

    @Query("UPDATE meta_semanal SET horas_completadas = :horasCompletadas, pendiente_sync = 1 "
            + "WHERE id_meta = :idMeta")
    void actualizarHorasCompletadas(int idMeta, double horasCompletadas);

    @Query("SELECT COUNT(*) FROM meta_semanal WHERE pendiente_sync = 1")
    int contarPendientesSync();
}
