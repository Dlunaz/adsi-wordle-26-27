package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertTrue;
import eus.ehu.adsi.wordle.Sesion;
import org.junit.jupiter.api.Test;

class F3_01_InvitadoAccesoDenegadoTest extends F3_Base {

    @Test
    void f3_01_invitadoAccesoDenegado() throws Exception {
        identificar(); Sesion.cerrar(); abrir();
        assertTrue(textos().contains("Acceso denegado"));
        assertTrue(textos().contains("IR A LOGIN"));
    }
}
