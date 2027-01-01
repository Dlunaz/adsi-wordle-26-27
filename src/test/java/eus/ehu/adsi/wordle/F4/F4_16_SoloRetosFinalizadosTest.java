package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F4_16_SoloRetosFinalizadosTest extends F4_Base {

    @Test
    void f4_16_soloRetosFinalizados() throws Exception {
        crearReto(LEO, 6); // se queda pendiente
        crearReto(ANA, 6);
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        pulsar("ACEPTAR");
        jugar("CLAVE");
        pulsar("Finalizados");
        assertRetosEnLista(1);
        assertSeVe("ana_f4 retó a jon_f4");
        assertEquals("FINALIZADO", estado(ANA));
        assertEquals("PENDIENTE", estado(LEO));
    }
}
