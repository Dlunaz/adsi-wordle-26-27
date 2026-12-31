package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_06_RachaDeFuegoTest extends F6_Base {

    @Test
    void diezVictoriasConsecutivasOtorganRachaDeFuego() throws SQLException {
        int idUsuario = crearUsuario("racha_de_fuego");
        Sesion.iniciar(idUsuario, "racha_de_fuego", false);
        insertarPartida(idUsuario, 0, false, "INTENTO1,INTENTO2");
        for (int i = 1; i <= 10; i++) {
            insertarPartida(idUsuario, i, true, "INTENTO1,INTENTO2");
        }

        gestor.comprobarLogrosConseguidos();

        assertTrue(logrosObtenidos(idUsuario).contains(RACHA_DE_FUEGO));
    }
}
