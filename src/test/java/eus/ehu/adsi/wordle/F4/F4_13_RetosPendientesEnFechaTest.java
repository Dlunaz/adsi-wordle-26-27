package eus.ehu.adsi.wordle.F4;

import org.junit.jupiter.api.Test;

class F4_13_RetosPendientesEnFechaTest extends F4_Base {

    @Test
    void f4_13_retosPendientesEnFecha() throws Exception {
        crearReto(ANA, 6);
        crearReto(LEO, 6);
        ejecutar("UPDATE Reto SET fecha_limite = '" + hoy + "' WHERE idCreador = 903"); // último día
        entrar(JON);
        pulsar("Pendientes");
        assertRetosEnLista(2);
        assertSeVe("ana_f4 te reta");
        assertSeVe("leo_f4 te reta");
    }
}
