package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_01_DestinatarioInexistenteTest extends F4_Base {

    @Test
    void f4_01_destinatarioInexistente() throws Exception {
        entrar(ANA);
        enviarReto("no_existe_f4", "CLAVE", enPantalla(limite));
        assertSeVe("El destinatario introducido no existe");
        assertRetosGuardados(0);
    }
}
