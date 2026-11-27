package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.entity.model.HorasPorMateria;
import com.upds.studyplan.data.entity.model.SesionConMateria;

import java.util.List;

/**
 * DAO para planificación, filtrado por fecha, estadísticas agregadas y sincronización de sesiones.
 * // Implementa HU-01, HU-02, HU-03, HU-09, HU-11, HU-12, HU-13 y HU-15
 */
@Dao
public interface SesionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SesionEstudio sesion);

    @Update
    void update(SesionEstudio sesion);

    @Delete
    void delete(SesionEstudio sesion);

    @Query("SELECT * FROM sesion_estudio WHERE id_sesion = :idSesion LIMIT 1")
    LiveData<SesionEstudio> getSesionById(int idSesion);

    /**
     * Obtiene la próxima sesión pendiente más cercana a partir de la fecha y hora actuales.
     * // Implementa HU-02: Visualización de Próxima Sesión de Estudio
     */
    @Query("SELECT s.*, m.nombre AS nombre_materia, m.color_etiqueta AS color_etiqueta, "
            + "m.icono_nombre AS icono_nombre "
            + "FROM sesion_estudio s "
            + "INNER JOIN materia m ON s.id_materia = m.id_materia "
            + "WHERE s.estado = 'Pendiente' "
            + "AND (s.fecha > :hoy OR (s.fecha = :hoy AND s.hora_inicio >= :horaActual)) "
            + "ORDER BY s.fecha ASC, s.hora_inicio ASC LIMIT 1")
    LiveData<SesionConMateria> getProximaSesion(String hoy, String horaActual);

    /**
     * Lista las sesiones programadas para una fecha ISO específica (YYYY-MM-DD).
     * // Implementa HU-03 (Sesiones de Hoy) y HU-12 (Sesiones por Día Seleccionado)
     */
    @Query("SELECT s.*, m.nombre AS nombre_materia, m.color_etiqueta AS color_etiqueta, "
            + "m.icono_nombre AS icono_nombre "
            + "FROM sesion_estudio s "
            + "INNER JOIN materia m ON s.id_materia = m.id_materia "
            + "WHERE s.fecha = :fecha "
            + "ORDER BY s.hora_inicio ASC")
    LiveData<List<SesionConMateria>> getSesionesPorFecha(String fecha);

    /**
     * Obtiene las fechas distintas dentro de un rango mensual que tienen al menos una sesión.
     * // Implementa HU-11: Visualización de Días con Sesiones
     */
    @Query("SELECT DISTINCT fecha FROM sesion_estudio "
            + "WHERE fecha BETWEEN :inicioMes AND :finMes "
            + "ORDER BY fecha ASC")
    LiveData<List<String>> getFechasConSesionesEnMes(String inicioMes, String finMes);

    /**
     * Suma reactiva de horas de estudio completadas en un rango de fechas ISO.
     * // Implementa HU-01, HU-13 y HU-14
     */
    @Query("SELECT COALESCE(SUM((strftime('%s', '2000-01-01 ' || hora_fin) "
            + "- strftime('%s', '2000-01-01 ' || hora_inicio)) / 3600.0), 0.0) "
            + "FROM sesion_estudio "
            + "WHERE estado = 'Completada' AND fecha BETWEEN :fechaInicio AND :fechaFin")
    LiveData<Double> getHorasCompletadasEnRango(String fechaInicio, String fechaFin);

    /**
     * Suma síncrona de horas completadas en un rango de fechas (para recálculo en hilo secundario).
     * // Implementa HU-09 y HU-16
     */
    @Query("SELECT COALESCE(SUM((strftime('%s', '2000-01-01 ' || hora_fin) "
            + "- strftime('%s', '2000-01-01 ' || hora_inicio)) / 3600.0), 0.0) "
            + "FROM sesion_estudio "
            + "WHERE estado = 'Completada' AND fecha BETWEEN :fechaInicio AND :fechaFin")
    double getHorasCompletadasEnRangoSync(String fechaInicio, String fechaFin);

    /**
     * Distribución de horas completadas agrupadas por materia para gráfico Donut en un rango.
     * // Implementa HU-15: Gráfico de Distribución por Materia
     */
    @Query("SELECT m.id_materia AS id_materia, m.nombre AS nombre, "
            + "m.color_etiqueta AS color_etiqueta, "
            + "COALESCE(SUM((strftime('%s', '2000-01-01 ' || s.hora_fin) "
            + "- strftime('%s', '2000-01-01 ' || s.hora_inicio)) / 3600.0), 0.0) AS total_horas "
            + "FROM sesion_estudio s "
            + "INNER JOIN materia m ON s.id_materia = m.id_materia "
            + "WHERE s.estado = 'Completada' AND s.fecha BETWEEN :fechaInicio AND :fechaFin "
            + "GROUP BY m.id_materia "
            + "ORDER BY total_horas DESC")
    LiveData<List<HorasPorMateria>> getHorasPorMateriaEnRango(String fechaInicio, String fechaFin);

    /**
     * Distribución histórica de horas completadas agrupadas por materia.
     * // Implementa HU-15: Gráfico de Distribución por Materia
     */
    @Query("SELECT m.id_materia AS id_materia, m.nombre AS nombre, "
            + "m.color_etiqueta AS color_etiqueta, "
            + "COALESCE(SUM((strftime('%s', '2000-01-01 ' || s.hora_fin) "
            + "- strftime('%s', '2000-01-01 ' || s.hora_inicio)) / 3600.0), 0.0) AS total_horas "
            + "FROM sesion_estudio s "
            + "INNER JOIN materia m ON s.id_materia = m.id_materia "
            + "WHERE s.estado = 'Completada' "
            + "GROUP BY m.id_materia "
            + "ORDER BY total_horas DESC")
    LiveData<List<HorasPorMateria>> getHorasPorMateriaTotal();

    @Query("SELECT COUNT(*) FROM sesion_estudio WHERE pendiente_sync = 1")
    int contarPendientesSync();
}
