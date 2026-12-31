package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_07_AciertoALaPrimeraTest extends F6_Base {

    @Test
    void ganarEnUnIntentoOtorgaALaPrimera() throws SQLException {
        int idUsuario = crearUsuario("acierto_primero");
        Sesion.iniciar(idUsuario, "acierto_primero", false);
        insertarPartida(idUsuario, 0, true, "INTENTO1");

        gestor.comprobarLogrosConseguidos();

        assertTrue(logrosObtenidos(idUsuario).contains(A_LA_PRIMERA));
    }
}
