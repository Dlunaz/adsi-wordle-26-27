package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_15_DestinatarioRecibeRetoTest extends F4_Base {

    // El aviso al destinatario es que el reto aparece en sus pendientes, con el número de la pestaña
    @Test
    void f4_15_destinatarioRecibeReto() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "CLAVE", enPantalla(limite));
        entrar(JON);
        pulsar("Pendientes");
        assertSeVe("1");
        assertRetosEnLista(1);
        assertSeVe("ana_f4 te reta");
    }
}
