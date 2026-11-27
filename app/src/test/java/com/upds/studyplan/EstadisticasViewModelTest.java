package com.upds.studyplan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.upds.studyplan.data.entity.model.HorasPorMateria;
import com.upds.studyplan.ui.estadisticas.EstadisticasViewModel;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Pruebas unitarias de distribución de horas por materia y agrupación "Otras".
 * // Verifica HU-15 y caso QA-06 (6 materias -> 4 principales + "Otras" en #95A5A6)
 */
public class EstadisticasViewModelTest {

    @Test
    public void agruparDistribucionMaterias_seisMaterias_agrupaDosMenoresEnOtras_QA06() {
        List<HorasPorMateria> entrada = Arrays.asList(
                new HorasPorMateria(1, "Matemáticas", "#3498DB", 8.0),
                new HorasPorMateria(2, "Programación", "#2ECC71", 5.0),
                new HorasPorMateria(3, "Física", "#E67E22", 3.0),
                new HorasPorMateria(4, "Base de Datos", "#9B59B6", 2.0),
                new HorasPorMateria(5, "Inglés", "#E74C3C", 1.5),
                new HorasPorMateria(6, "Historia", "#1ABC9C", 0.5)
        );

        List<EstadisticasViewModel.SegmentoMateria> segmentos =
                EstadisticasViewModel.agruparDistribucionMaterias(entrada, "Otras");

        assertEquals(5, segmentos.size());
        assertEquals("Matemáticas", segmentos.get(0).nombre);
        assertEquals(40.0, segmentos.get(0).porcentaje, 0.001);
        assertEquals("Programación", segmentos.get(1).nombre);
        assertEquals("Física", segmentos.get(2).nombre);
        assertEquals("Base de Datos", segmentos.get(3).nombre);

        EstadisticasViewModel.SegmentoMateria otras = segmentos.get(4);
        assertEquals("Otras", otras.nombre);
        assertEquals("#95A5A6", otras.colorHex);
        assertEquals(2.0, otras.horas, 0.001);
        assertEquals(10.0, otras.porcentaje, 0.001);
    }

    @Test
    public void agruparDistribucionMaterias_cuatroOMenos_noCreaOtras() {
        List<HorasPorMateria> entrada = Arrays.asList(
                new HorasPorMateria(1, "Matemáticas", "#3498DB", 6.0),
                new HorasPorMateria(2, "Física", "#E67E22", 4.0)
        );

        List<EstadisticasViewModel.SegmentoMateria> segmentos =
                EstadisticasViewModel.agruparDistribucionMaterias(entrada, "Otras");

        assertEquals(2, segmentos.size());
        assertEquals(60.0, segmentos.get(0).porcentaje, 0.001);
        assertEquals(40.0, segmentos.get(1).porcentaje, 0.001);
    }

    @Test
    public void agruparDistribucionMaterias_vaciaONula_retornaListaVacia() {
        assertTrue(EstadisticasViewModel.agruparDistribucionMaterias(null, "Otras").isEmpty());
        assertTrue(EstadisticasViewModel.agruparDistribucionMaterias(Collections.emptyList(), "Otras").isEmpty());
    }
}
