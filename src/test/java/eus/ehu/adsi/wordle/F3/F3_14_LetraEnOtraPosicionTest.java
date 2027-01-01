package eus.ehu.adsi.wordle.F3;



import org.junit.jupiter.api.Test;

class F3_14_LetraEnOtraPosicionTest extends F3_Base {

    @Test
    void f3_14_letraEnOtraPosicion() throws Exception {
        identificar(); abrir();
        escribir("CALLE");
        assertColor(AMARILLO, 0, 1);
        assertColor(AMARILLO, 0, 2);
        assertColor(GRIS_OSCURO, 0, 3); // la segunda L sobra
    }
}
