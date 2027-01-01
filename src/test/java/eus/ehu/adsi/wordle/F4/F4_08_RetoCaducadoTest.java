package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class F4_08_RetoCaducadoTest extends F4_Base {

    @Test
    void f4_08_retoCaducado() throws Exception {
        crearReto(ANA, 6);
        crearReto(LEO, 6);
        entrar(JON);
        pulsar("Pendientes");
        assertRetosEnLista(2);
        caducar(ANA);
        pulsar("Pendientes");
        assertRetosEnLista(1);
        assertSeVe("leo_f4 te reta");
        assertFalse(textos().contains("ana_f4 te reta"));
    }
}
