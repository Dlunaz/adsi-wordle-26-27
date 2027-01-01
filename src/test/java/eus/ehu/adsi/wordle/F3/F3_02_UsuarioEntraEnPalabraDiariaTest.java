package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import eus.ehu.adsi.wordle.interfaz.TableroWordle;
import org.junit.jupiter.api.Test;

class F3_02_UsuarioEntraEnPalabraDiariaTest extends F3_Base {

    @Test
    void f3_02_usuarioEntraEnPalabraDiaria() throws Exception {
        identificar(); abrir();
        assertFalse(textos().contains("Acceso denegado"));
        assertEquals(1, buscar(panel, TableroWordle.class).size());
    }
}
