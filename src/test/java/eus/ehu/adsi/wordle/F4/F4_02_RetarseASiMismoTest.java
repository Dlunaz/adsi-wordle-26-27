package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_02_RetarseASiMismoTest extends F4_Base {

    @Test
    void f4_02_retarseASiMismo() throws Exception {
        entrar(ANA);
        enviarReto("ana_f4", "CLAVE", enPantalla(limite));
        assertSeVe("El destinatario no es válido: no puedes retarte a ti mismo");
        assertRetosGuardados(0);
    }
}
