package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F3_10_AcertarLaPalabraTest extends F3_Base {

    @Test
    void f3_10_acertarLaPalabra() throws Exception {
        identificar(); abrir();
        escribir("PERRO");
        escribir("CLAVE");
        String[] p = partida(hoy);
        assertEquals(hoy, p[0]);
        assertEquals("1", p[1]);
        assertEquals(2, p[2].split(",").length);
    }
}
