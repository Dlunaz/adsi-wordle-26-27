package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;

class F6_01_ConsultarLogrosTest extends F6_Base {

    @Test
    void invitadoVeElCatalogoGeneralDeLogros() throws SQLException {
        JsonArray logros = gestor.mostrarLogros();

        assertEquals(4, logros.size());
        assertEquals(List.of(PRIMERA_VICTORIA, RACHA_DE_FUEGO, A_LA_PRIMERA, CENTENARIO),
                nombresDeLogros(logros));
        assertTrue(logros.get(0).getAsJsonObject().has("descripcion"));
    }
}
