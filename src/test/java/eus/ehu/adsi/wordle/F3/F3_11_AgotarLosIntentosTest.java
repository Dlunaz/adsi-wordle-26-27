package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class F3_11_AgotarLosIntentosTest extends F3_Base {

    @Test
    void f3_11_agotarLosIntentos() throws Exception {
        identificar(); abrir();
        for (int i = 0; i < 6; i++) {
            escribir("PERRO");
        }
        String[] p = partida(hoy);
        assertEquals(hoy, p[0]);
        assertEquals("0", p[1]);
        assertEquals(6, p[2].split(",").length);
        assertTrue(textos().contains("La palabra secreta era: CLAVE"));
    }
}
