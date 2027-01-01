package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_03_CamposObligatoriosTest extends F4_Base {

    private static final String AVISO = "Debes rellenar todos los campos para poder crear el reto";

    @Test
    void f4_03_sinDestinatario() throws Exception {
        entrar(ANA);
        enviarReto("", "CLAVE", enPantalla(limite));
        assertSeVe(AVISO);
        assertRetosGuardados(0);
    }

    @Test
    void f4_03_sinPalabra() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "", enPantalla(limite));
        assertSeVe(AVISO);
        assertRetosGuardados(0);
    }

    @Test
    void f4_03_sinFecha() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "CLAVE", "");
        assertSeVe(AVISO);
        assertRetosGuardados(0);
    }
}
