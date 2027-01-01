package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.swing.JTable;
import org.junit.jupiter.api.Test;

class F3_03_EntrarEnHistoricoTest extends F3_Base {

    @Test
    void f3_03_entrarEnHistorico() throws Exception {
        identificar(); abrir();
        pulsar("Histórico");
        assertEquals(1, buscar(panel, JTable.class).size());
    }
}
