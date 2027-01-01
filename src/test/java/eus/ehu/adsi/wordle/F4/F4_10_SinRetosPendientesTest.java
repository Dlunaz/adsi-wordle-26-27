package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_10_SinRetosPendientesTest extends F4_Base {

    @Test
    void f4_10_sinRetosPendientes() throws Exception {
        entrar(JON);
        pulsar("Pendientes");
        assertSeVe("No hay ningún reto pendiente");
        assertRetosEnLista(0);
    }
}
