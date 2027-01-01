package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import org.junit.jupiter.api.Test;

class F3_09_ConservarProgresoAlSalirTest extends F3_Base {

    @Test
    void f3_09_conservarProgresoAlSalir() throws Exception {
        identificar(); abrir();
        escribir("PERRO");
        irA(VentanaPrincipal.INICIO);
        irA(VentanaPrincipal.DIARIA);
        assertEquals("PERRO", palabraDeFila(0));
    }
}
