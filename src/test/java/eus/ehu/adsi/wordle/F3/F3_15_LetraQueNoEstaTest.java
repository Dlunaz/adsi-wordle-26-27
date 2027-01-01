package eus.ehu.adsi.wordle.F3;



import org.junit.jupiter.api.Test;

class F3_15_LetraQueNoEstaTest extends F3_Base {

    @Test
    void f3_15_letraQueNoEsta() throws Exception {
        identificar(); abrir();
        escribir("MUNDO");
        for (int c = 0; c < 5; c++) {
            assertColor(GRIS_OSCURO, 0, c);
        }
    }
}
