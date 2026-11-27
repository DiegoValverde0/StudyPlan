package com.upds.studyplan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.upds.studyplan.utils.TimeValidator;

import org.junit.Test;

/**
 * Pruebas unitarias de validación horaria y cálculo de duración.
 * // Verifica HU-06 y caso QA-02 del Documento 04
 */
public class TimeValidatorTest {

    @Test
    public void esRangoValido_horaFinMayorQueInicio_retornaTrue() {
        assertTrue(TimeValidator.esRangoValido("10:00", "11:30"));
        assertTrue(TimeValidator.esRangoValido("00:00", "23:59"));
    }

    @Test
    public void esRangoValido_horaFinMenorQueInicio_retornaFalse_QA02() {
        assertFalse(TimeValidator.esRangoValido("14:00", "13:30"));
    }

    @Test
    public void esRangoValido_horaFinIgualAInicio_retornaFalse() {
        assertFalse(TimeValidator.esRangoValido("10:00", "10:00"));
    }

    @Test
    public void esRangoValido_formatosInvalidosONulos_retornaFalse() {
        assertFalse(TimeValidator.esRangoValido(null, "12:00"));
        assertFalse(TimeValidator.esRangoValido("10:00", null));
        assertFalse(TimeValidator.esRangoValido("25:00", "26:00"));
        assertFalse(TimeValidator.esRangoValido("10:60", "11:00"));
        assertFalse(TimeValidator.esRangoValido("abc", "11:00"));
    }

    @Test
    public void calcularDuracionHoras_rangoValido_retornaFraccionExacta() {
        assertEquals(1.5, TimeValidator.calcularDuracionHoras("10:00", "11:30"), 0.0001);
        assertEquals(2.5, TimeValidator.calcularDuracionHoras("08:15", "10:45"), 0.0001);
        assertEquals(0.0, TimeValidator.calcularDuracionHoras("14:00", "13:30"), 0.0001);
    }

    @Test
    public void formatearHora24_agregaCerosALaIzquierda() {
        assertEquals("08:05", TimeValidator.formatearHora24(8, 5));
        assertEquals("23:59", TimeValidator.formatearHora24(23, 59));
    }
}
