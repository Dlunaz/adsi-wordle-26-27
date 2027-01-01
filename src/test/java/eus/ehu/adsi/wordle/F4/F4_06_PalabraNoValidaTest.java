package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_06_PalabraNoValidaTest extends F4_Base {

    @Test
    void f4_06_palabraNoValida() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "XQZPT", enPantalla(limite));
        assertSeVe("La palabra introducida no es una palabra válida");
        assertRetosGuardados(0);
    }
}
