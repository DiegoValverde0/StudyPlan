package com.upds.studyplan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.upds.studyplan.ui.calendario.CalendarioViewModel;

import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Pruebas unitarias de generación de cuadrícula mensual (7 columnas Lun-Dom).
 * // Verifica HU-10 y HU-11
 */
public class CalendarioViewModelTest {

    @Test
    public void generarCeldasMes_abril2025_alineadoLunesADomingo() {
        // 1 de abril de 2025 es martes -> 1 celda vacía antes del día 1
        List<LocalDate> celdas = CalendarioViewModel.generarCeldasMes(YearMonth.of(2025, 4));
        assertEquals(0, celdas.size() % 7);
        assertNull(celdas.get(0));
        assertEquals(LocalDate.of(2025, 4, 1), celdas.get(1));
        assertEquals(LocalDate.of(2025, 4, 30), celdas.get(30));
    }

    @Test
    public void generarCeldasMes_febrero2024Bisiesto_contiene29Dias() {
        List<LocalDate> celdas = CalendarioViewModel.generarCeldasMes(YearMonth.of(2024, 2));
        assertEquals(0, celdas.size() % 7);
        long diasValidos = celdas.stream().filter(d -> d != null).count();
        assertEquals(29L, diasValidos);
        LocalDate ultimo = celdas.stream().filter(d -> d != null).reduce((a, b) -> b).orElse(null);
        assertNotNull(ultimo);
        assertEquals(LocalDate.of(2024, 2, 29), ultimo);
    }
}
