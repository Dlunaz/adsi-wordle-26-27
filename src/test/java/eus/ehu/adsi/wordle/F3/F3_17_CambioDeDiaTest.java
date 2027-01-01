package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import eus.ehu.adsi.wordle.gestores.GestorDiaria;
import org.junit.jupiter.api.Test;

class F3_17_CambioDeDiaTest extends F3_Base {

    @Test
    void f3_17_cambioDeDia() throws Exception {
        identificar(); abrir();
        escribir("PERRO");
        // Se simula la medianoche: la partida en curso pasa a ser de ayer y hoy hay otra palabra
        String ayer = LocalDate.now().minusDays(1).toString();
        ejecutar("UPDATE Diaria SET fecha = '" + ayer + "'");
        ejecutar("UPDATE Partida SET FechaHora = '" + ayer + "T23:59:00' WHERE id = 900");
        ejecutar("INSERT INTO Diaria (texto, fecha) VALUES ('MUNDO', '" + hoy + "')");
        GestorDiaria.diaDeJuego = LocalDate.parse(ayer);
        escribir("CLAVE");
        assertEquals("1", partida(ayer)[1]);
        irA(VentanaPrincipal.INICIO);
        irA(VentanaPrincipal.DIARIA);
        assertEquals("", palabraDeFila(0));
        assertEquals("", partida(hoy)[2]);
    }
}
