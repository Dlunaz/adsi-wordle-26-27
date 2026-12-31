package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_03_ListadoReducidoParaInvitadoTest extends F6_Base {

    @Test
    void invitadoVeComoMaximoDiezUsuariosQueConsiguieronElLogro() throws SQLException {
        crearUsuariosConLogro(12);

        String[] usuarios = gestor.mostrarUsuarios(PRIMERA_VICTORIA);

        assertEquals(10, usuarios.length);
        assertEquals("jugador_000", usuarios[0]);
        assertEquals("jugador_009", usuarios[9]);
    }
}
