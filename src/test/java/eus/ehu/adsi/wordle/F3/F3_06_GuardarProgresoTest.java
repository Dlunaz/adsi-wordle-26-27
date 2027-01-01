package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F3_06_GuardarProgresoTest extends F3_Base {

    @Test
    void f3_06_guardarProgreso() throws Exception {
        identificar(); abrir();
        escribir("PERRO");
        assertEquals("PERRO", partida(hoy)[2]);
    }
}
