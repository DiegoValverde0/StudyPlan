package com.upds.studyplan;

import static org.junit.Assert.assertEquals;

import com.upds.studyplan.ui.home.HomeViewModel;

import org.junit.Test;

/**
 * Pruebas unitarias de cálculo y formato de progreso de meta semanal.
 * // Verifica HU-01 y caso QA-05 (11.0 / 10.0 h -> 100% sin desbordar)
 */
public class HomeViewModelTest {

    @Test
    public void calcularPorcentajeProgreso_parcial_retornaPorcentajeExacto() {
        assertEquals(60, HomeViewModel.calcularPorcentajeProgreso(12.0, 20.0));
        assertEquals(85, HomeViewModel.calcularPorcentajeProgreso(8.5, 10.0));
    }

    @Test
    public void calcularPorcentajeProgreso_superaMeta_seMantieneEn100_QA05() {
        assertEquals(100, HomeViewModel.calcularPorcentajeProgreso(11.0, 10.0));
        assertEquals(100, HomeViewModel.calcularPorcentajeProgreso(25.0, 10.0));
    }

    @Test
    public void calcularPorcentajeProgreso_objetivoOCero_retornaCero() {
        assertEquals(0, HomeViewModel.calcularPorcentajeProgreso(0.0, 20.0));
        assertEquals(0, HomeViewModel.calcularPorcentajeProgreso(5.0, 0.0));
        assertEquals(0, HomeViewModel.calcularPorcentajeProgreso(-2.0, 10.0));
    }

    @Test
    public void formatearProgresoHoras_formatoEsperado_QA05() {
        assertEquals("11.0 / 10.0 h", HomeViewModel.formatearProgresoHoras(11.0, 10.0));
        assertEquals("12.0 / 20.0 h", HomeViewModel.formatearProgresoHoras(12.0, 20.0));
    }
}
