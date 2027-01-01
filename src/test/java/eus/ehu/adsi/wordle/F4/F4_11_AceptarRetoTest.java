package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F4_11_AceptarRetoTest extends F4_Base {

    @Test
    void f4_11_aceptarReto() throws Exception {
        crearReto(ANA, 6);
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        pulsar("ACEPTAR");
        assertSeVe("Reto de ana_f4");
        assertSeVe("COMPROBAR");
        assertEquals("ACEPTADO", estado(ANA));
    }
}
