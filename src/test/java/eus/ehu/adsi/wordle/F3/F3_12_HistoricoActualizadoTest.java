package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.swing.JTable;
import org.junit.jupiter.api.Test;

class F3_12_HistoricoActualizadoTest extends F3_Base {

    @Test
    void f3_12_historicoActualizado() throws Exception {
        identificar(); abrir();
        escribir("CLAVE");
        pulsar("Histórico");
        JTable tabla = buscar(panel, JTable.class).get(0);
        assertEquals(1, tabla.getRowCount());
        assertEquals(hoy, tabla.getValueAt(0, 0));
        assertEquals("Acertada", tabla.getValueAt(0, 1));
        assertEquals("1", String.valueOf(tabla.getValueAt(0, 2)));
    }
}
