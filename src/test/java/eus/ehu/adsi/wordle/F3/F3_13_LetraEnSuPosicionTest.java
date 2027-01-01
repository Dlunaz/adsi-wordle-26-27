package eus.ehu.adsi.wordle.F3;



import org.junit.jupiter.api.Test;

class F3_13_LetraEnSuPosicionTest extends F3_Base {

    @Test
    void f3_13_letraEnSuPosicion() throws Exception {
        identificar(); abrir();
        escribir("CALLE");
        assertColor(VERDE, 0, 0);
        assertColor(VERDE, 0, 4);
    }
}
