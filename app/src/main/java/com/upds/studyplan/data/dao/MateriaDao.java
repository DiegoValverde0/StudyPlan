package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.Materia;

import java.util.List;

/**
 * DAO para el CRUD de materias académicas y soporte de sincronización diferencial.
 * // Implementa HU-05, HU-00B y HU-15
 */
@Dao
public interface MateriaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Materia materia);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Materia> materias);

    @Update
    void update(Materia materia);

    @Delete
    void delete(Materia materia);

    @Query("SELECT * FROM materia ORDER BY nombre ASC")
    LiveData<List<Materia>> getTodasLasMaterias();

    @Query("SELECT COUNT(*) FROM materia WHERE id_estudiante = :idEstudiante")
    int contarMateriasPorEstudianteSync(int idEstudiante);

    @Query("SELECT COUNT(*) FROM materia WHERE pendiente_sync = 1")
    int contarPendientesSync();
}
