package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class F4_14_DetallesDelRetoTest extends F4_Base {

    @Test
    void f4_14_detallesDelReto() throws Exception {
        crearReto(ANA, 4);
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        assertSeVe("ana_f4 te reta");
        assertEquals("5 letras", dato("LONGITUD"));
        assertEquals("4", dato("INTENTOS MÁX."));
        assertEquals(enPantalla(limite), dato("FECHA LÍMITE"));
        assertSeVe("ACEPTAR");
        assertSeVe("RECHAZAR");
        assertFalse(textos().contains("CLAVE"));
    }
}
