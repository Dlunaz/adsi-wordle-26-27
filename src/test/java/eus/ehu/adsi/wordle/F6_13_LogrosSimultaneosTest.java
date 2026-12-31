package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Set;

import org.junit.jupiter.api.Test;

class F6_13_LogrosSimultaneosTest extends F6_Base {

    @Test
    void unaVictoriaEnUnIntentoOtorgaDosLogrosSimultaneamente() throws SQLException {
        int idUsuario = crearUsuario("logros_simultaneos");
        Sesion.iniciar(idUsuario, "logros_simultaneos", false);
        insertarPartida(idUsuario, 0, true, "INTENTO1");

        gestor.comprobarLogrosConseguidos();

        Set<String> obtenidos = logrosObtenidos(idUsuario);
        assertTrue(obtenidos.contains(PRIMERA_VICTORIA));
        assertTrue(obtenidos.contains(A_LA_PRIMERA));
    }
}
