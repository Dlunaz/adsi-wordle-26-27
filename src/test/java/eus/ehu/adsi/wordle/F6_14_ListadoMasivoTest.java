package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_14_ListadoMasivoTest extends F6_Base {

    @Test
    void usuarioIdentificadoPuedeObtenerLaListaCompletaDeMasDeCienUsuarios() throws SQLException {
        int idUsuario = crearUsuariosConLogro(125);
        Sesion.iniciar(idUsuario, "usuario_autenticado", false);

        String[] usuarios = gestor.mostrarUsuarios(PRIMERA_VICTORIA);

        assertEquals(125, usuarios.length);
        assertEquals("jugador_000", usuarios[0]);
        assertEquals("jugador_124", usuarios[124]);
    }
}
