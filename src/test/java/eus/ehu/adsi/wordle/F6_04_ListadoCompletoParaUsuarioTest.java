package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_04_ListadoCompletoParaUsuarioTest extends F6_Base {

    @Test
    void usuarioIdentificadoVeLaListaCompletaDeQuienesConsiguieronElLogro() throws SQLException {
        int idUsuario = crearUsuariosConLogro(12);
        Sesion.iniciar(idUsuario, "usuario_autenticado", false);

        String[] usuarios = gestor.mostrarUsuarios(PRIMERA_VICTORIA);

        assertEquals(12, usuarios.length);
        assertEquals("jugador_000", usuarios[0]);
        assertEquals("jugador_011", usuarios[11]);
    }
}
