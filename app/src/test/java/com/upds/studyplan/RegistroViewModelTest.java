package com.upds.studyplan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.upds.studyplan.ui.registro.RegistroViewModel;

import org.junit.Test;

/**
 * Pruebas unitarias de saneamiento de notas opcionales en el registro de sesiones.
 * // Verifica HU-08 y caso QA-03 (notas nulas o vacías sin NullPointerException)
 */
public class RegistroViewModelTest {

    @Test
    public void sanitizarNotas_nuloOVacio_retornaNull_QA03() {
        assertNull(RegistroViewModel.sanitizarNotas(null));
        assertNull(RegistroViewModel.sanitizarNotas(""));
        assertNull(RegistroViewModel.sanitizarNotas("    \n\t  "));
    }

    @Test
    public void sanitizarNotas_textoConEspaciosExtremos_recortaCorrectamente() {
        assertEquals(
                "Repasar ejercicios del capítulo 4",
                RegistroViewModel.sanitizarNotas("  Repasar ejercicios del capítulo 4  ")
        );
    }
}
