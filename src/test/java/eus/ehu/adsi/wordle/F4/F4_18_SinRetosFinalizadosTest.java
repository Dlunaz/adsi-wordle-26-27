package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_18_SinRetosFinalizadosTest extends F4_Base {

    @Test
    void f4_18_sinRetosFinalizados() throws Exception {
        entrar(JON);
        pulsar("Finalizados");
        assertSeVe("No hay ningún reto finalizado");
        assertRetosEnLista(0);
    }
}
