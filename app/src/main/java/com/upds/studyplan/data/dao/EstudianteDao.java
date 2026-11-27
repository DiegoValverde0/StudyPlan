package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.Estudiante;

/**
 * DAO para la gestión del perfil del estudiante y estado de cuenta.
 * // Implementa HU-00A, HU-00B, HU-00C y HU-01
 */
@Dao
public interface EstudianteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Estudiante estudiante);

    @Update
    void update(Estudiante estudiante);

    @Query("SELECT * FROM estudiante ORDER BY id_estudiante ASC LIMIT 1")
    LiveData<Estudiante> getEstudianteActivo();

    @Query("SELECT * FROM estudiante WHERE id_estudiante = :idEstudiante LIMIT 1")
    LiveData<Estudiante> getEstudianteById(int idEstudiante);

    @Query("SELECT * FROM estudiante WHERE id_estudiante = :idEstudiante LIMIT 1")
    Estudiante getEstudianteByIdSync(int idEstudiante);

    @Query("SELECT * FROM estudiante WHERE uid_remoto = :uidRemoto LIMIT 1")
    Estudiante getEstudianteByUidSync(String uidRemoto);

    @Query("DELETE FROM estudiante")
    void deleteAll();
}
