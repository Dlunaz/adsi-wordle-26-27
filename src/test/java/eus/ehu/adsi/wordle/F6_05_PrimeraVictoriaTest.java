package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_05_PrimeraVictoriaTest extends F6_Base {

    @Test
    void ganarUnaPartidaOtorgaPrimeraVictoria() throws SQLException {
        int idUsuario = crearUsuario("primera_victoria");
        Sesion.iniciar(idUsuario, "primera_victoria", false);
        insertarPartida(idUsuario, 0, true, "INTENTO1,INTENTO2");

        gestor.comprobarLogrosConseguidos();

        assertTrue(logrosObtenidos(idUsuario).contains(PRIMERA_VICTORIA));
    }
}
