package com.upds.studyplan;

import static org.junit.Assert.assertEquals;

import com.upds.studyplan.utils.DateUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Pruebas unitarias de cálculo de semanas Lunes-Domingo, rangos de mes y variación semanal.
 * // Verifica HU-01, HU-10, HU-11 y HU-13
 */
public class DateUtilsTest {

    @Test
    public void obtenerRangoSemana_miercoles_retornaLunesADomingo() {
        LocalDate miercoles = LocalDate.of(2025, 4, 16);
        String[] rango = DateUtils.obtenerRangoSemana(miercoles);
        assertEquals("2025-04-14", rango[0]);
        assertEquals("2025-04-20", rango[1]);
    }

    @Test
    public void obtenerRangoSemanaAnterior_retornaSemanaPreviaExacta() {
        LocalDate miercoles = LocalDate.of(2025, 4, 16);
        String[] rangoPrevio = DateUtils.obtenerRangoSemanaAnterior(miercoles);
        assertEquals("2025-04-07", rangoPrevio[0]);
        assertEquals("2025-04-13", rangoPrevio[1]);
    }

    @Test
    public void obtenerRangoMes_febreroBisiestoYComun_retornaExtremosCorrectos() {
        String[] feb2024 = DateUtils.obtenerRangoMes(YearMonth.of(2024, 2));
        assertEquals("2024-02-01", feb2024[0]);
        assertEquals("2024-02-29", feb2024[1]);

        String[] abr2025 = DateUtils.obtenerRangoMes(YearMonth.of(2025, 4));
        assertEquals("2025-04-01", abr2025[0]);
        assertEquals("2025-04-30", abr2025[1]);
    }

    @Test
    public void formatearMesAnioEs_capitalizaMesEnEspanol() {
        assertEquals("Abril 2025", DateUtils.formatearMesAnioEs(YearMonth.of(2025, 4)));
    }

    @Test
    public void calcularVariacionPorcentual_casosPositivoNegativoYCero() {
        assertEquals(25.0, DateUtils.calcularVariacionPorcentual(15.0, 12.0), 0.0001);
        assertEquals(-50.0, DateUtils.calcularVariacionPorcentual(5.0, 10.0), 0.0001);
        assertEquals(100.0, DateUtils.calcularVariacionPorcentual(4.0, 0.0), 0.0001);
        assertEquals(0.0, DateUtils.calcularVariacionPorcentual(0.0, 0.0), 0.0001);
    }
}
