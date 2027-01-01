package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import org.junit.jupiter.api.Test;

class F3_04_PartidaYaResueltaTest extends F3_Base {

    @Test
    void f3_04_partidaYaResuelta() throws Exception {
        identificar(); abrir();
        escribir("CLAVE");
        irA(VentanaPrincipal.INICIO);
        irA(VentanaPrincipal.DIARIA);
        assertTrue(textos().contains("¡Enhorabuena! Has acertado la palabra"));
        assertEquals("CLAVE", palabraDeFila(0));
    }
}
