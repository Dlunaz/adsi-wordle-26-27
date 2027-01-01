package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F4_12_RechazarRetoTest extends F4_Base {

    @Test
    void f4_12_rechazarReto() throws Exception {
        crearReto(LEO, 6);
        crearReto(ANA, 6); // el más nuevo sale el primero
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        assertSeVe("ana_f4 te reta");
        pulsar("RECHAZAR");
        assertSeVe("Retos pendientes");
        assertRetosEnLista(1);
        assertSeVe("leo_f4 te reta");
        assertEquals("RECHAZADO", estado(ANA));
    }
}
