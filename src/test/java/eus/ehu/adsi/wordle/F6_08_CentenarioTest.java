package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_08_CentenarioTest extends F6_Base {

    @Test
    void cienPartidasCompletadasOtorganCentenario() throws SQLException {
        int idUsuario = crearUsuario("centenario");
        Sesion.iniciar(idUsuario, "centenario", false);
        for (int i = 0; i < 100; i++) {
            insertarPartida(idUsuario, i, false, "INTENTO1,INTENTO2");
        }

        gestor.comprobarLogrosConseguidos();

        assertTrue(logrosObtenidos(idUsuario).contains(CENTENARIO));
    }
}
