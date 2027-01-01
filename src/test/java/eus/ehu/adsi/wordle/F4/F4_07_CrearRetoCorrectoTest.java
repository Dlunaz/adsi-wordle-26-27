package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class F4_07_CrearRetoCorrectoTest extends F4_Base {

    @Test
    void f4_07_crearRetoCorrecto() throws Exception {
        entrar(ANA);
        enviarReto("jon_f4", "CLAVE", enPantalla(limite));
        assertSeVe("El reto se ha creado correctamente");
        assertRetosGuardados(1);
        assertEquals("PENDIENTE", estado(ANA));
        assertNotEquals("CLAVE", consultar("SELECT palabra_cifrada FROM Reto"));
    }
}
