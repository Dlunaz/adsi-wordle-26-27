package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class F3_08_LongitudIncorrectaTest extends F3_Base {

    @Test
    void f3_08_longitudIncorrecta() throws Exception {
        identificar(); abrir();
        escribir("SOL");
        assertEquals("", partida(hoy)[2]);
        assertTrue(textos().contains("Palabra no válida"), "No se muestra ningún mensaje de error");
    }
}
