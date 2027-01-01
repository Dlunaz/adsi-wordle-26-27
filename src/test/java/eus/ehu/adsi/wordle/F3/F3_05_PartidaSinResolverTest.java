package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class F3_05_PartidaSinResolverTest extends F3_Base {

    @Test
    void f3_05_partidaSinResolver() throws Exception {
        identificar(); abrir();
        assertEquals("", palabraDeFila(0));
        escribir("PERRO");
        assertEquals("PERRO", palabraDeFila(0));
        assertNull(partida(hoy)[1]);
        assertTrue(textos().contains("No coincide"));
    }
}
