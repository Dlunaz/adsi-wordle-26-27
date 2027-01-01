package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class F3_07_PalabraInexistenteTest extends F3_Base {

    @Test
    void f3_07_palabraInexistente() throws Exception {
        identificar(); abrir();
        escribir("XQZPT");
        assertTrue(textos().contains("Palabra no válida"));
        assertEquals("", partida(hoy)[2]);
    }
}
