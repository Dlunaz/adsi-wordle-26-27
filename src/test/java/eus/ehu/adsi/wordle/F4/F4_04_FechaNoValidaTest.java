package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_04_FechaNoValidaTest extends F4_Base {

    @Test
    void f4_04_fechaPasada() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "CLAVE", enPantalla(ayer));
        assertSeVe("La fecha es incorrecta");
        assertRetosGuardados(0);
    }

    @Test
    void f4_04_fechaQueNoExiste() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "CLAVE", "31/02/2099");
        assertSeVe("La fecha es incorrecta: usa el formato dd/mm/aaaa");
        assertRetosGuardados(0);
    }
}
