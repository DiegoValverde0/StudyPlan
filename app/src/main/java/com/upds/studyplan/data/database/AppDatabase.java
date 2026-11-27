package com.upds.studyplan.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.upds.studyplan.data.dao.EstudianteDao;
import com.upds.studyplan.data.dao.MateriaDao;
import com.upds.studyplan.data.dao.MetaDao;
import com.upds.studyplan.data.dao.SesionDao;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Base de datos Room Singleton (Offline-First) con pool dedicado de 4 hilos para operaciones E/S.
 * // Implementa arquitectura Offline-First del Documento 01 y @skill-arquitecto-room
 */
@Database(
        entities = {
                Estudiante.class,
                Materia.class,
                SesionEstudio.class,
                MetaSemanal.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "studyplan_db";
    private static final int NUMBER_OF_THREADS = 4;

    private static volatile AppDatabase INSTANCE;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract EstudianteDao estudianteDao();

    public abstract MateriaDao materiaDao();

    public abstract SesionDao sesionDao();

    public abstract MetaDao metaDao();

    /**
     * Obtiene la instancia Singleton thread-safe de la base de datos local.
     */
    @NonNull
    public static AppDatabase getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME
                            )
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Genera las 3 materias semilla iniciales obligatorias para un estudiante nuevo.
     * // Implementa @skill-arquitecto-room: Datos semilla iniciales (Matemáticas, Física, Programación)
     */
    @NonNull
    public static List<Materia> crearMateriasSemilla(int idEstudiante) {
        return Arrays.asList(
                new Materia(idEstudiante, "Matemáticas", "#3498DB", "ic_calculate", true),
                new Materia(idEstudiante, "Física", "#E67E22", "ic_science", true),
                new Materia(idEstudiante, "Programación", "#2ECC71", "ic_code", true)
        );
    }
}
