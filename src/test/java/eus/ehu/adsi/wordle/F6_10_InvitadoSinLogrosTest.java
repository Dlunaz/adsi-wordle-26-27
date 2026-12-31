package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_10_InvitadoSinLogrosTest extends F6_Base {

    @Test
    void invitadoNoRecibeLogrosNiFechaDeObtencion() throws SQLException {
        int idUsuario = crearUsuario("usuario_no_identificado");
        insertarPartida(idUsuario, 0, true, "INTENTO1");

        assertThrows(IllegalStateException.class, gestor::comprobarLogrosConseguidos);

        Sesion.cerrar();
        assertTrue(logrosObtenidos(idUsuario).isEmpty());
    }
}
