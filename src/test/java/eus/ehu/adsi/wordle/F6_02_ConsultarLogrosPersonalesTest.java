package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

class F6_02_ConsultarLogrosPersonalesTest extends F6_Base {

    @Test
    void usuarioVeLogrosObtenidosConFechaYLogrosPendientes() throws SQLException {
        int idUsuario = crearUsuario("usuario_personal");
        String fechaObtencion = "2026-12-30T15:30:00";
        insertarLogro(idUsuario, PRIMERA_VICTORIA, fechaObtencion);

        JsonArray logros = gestor.mostrarLogrosPersonales(idUsuario);
        JsonObject obtenido = buscarLogro(logros, PRIMERA_VICTORIA);
        JsonObject pendiente = buscarLogro(logros, CENTENARIO);

        assertEquals(4, logros.size());
        assertEquals(fechaObtencion, obtenido.get("fechaObtencion").getAsString());
        assertFalse(pendiente.has("fechaObtencion"));
    }
}
