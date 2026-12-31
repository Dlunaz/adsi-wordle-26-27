package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class F6_12_LogroSinUsuariosTest extends F6_Base {

    @Test
    void logroQueNadieHaConseguidoDevuelveListaVacia() throws SQLException {
        assertEquals(0, gestor.mostrarUsuarios(CENTENARIO).length);
    }
}
