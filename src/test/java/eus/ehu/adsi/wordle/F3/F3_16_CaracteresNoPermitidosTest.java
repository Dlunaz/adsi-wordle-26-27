package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

class F3_16_CaracteresNoPermitidosTest extends F3_Base {

    @Test
    void f3_16_caracteresNoPermitidos() throws Exception {
        identificar(); abrir();
        for (char c : new char[] { '1', '*', ' ', '?' }) {
            assertNull(panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(c)));
        }
        assertEquals("", palabraDeFila(0));
    }
}
