package eus.ehu.adsi.wordle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;

class F6_09_FechaDeObtencionTest extends F6_Base {

    @Test
    void logroConseguidoMuestraLaFechaYHoraDeObtencion() throws SQLException {
        int idUsuario = crearUsuario("fecha_obtencion");
        Sesion.iniciar(idUsuario, "fecha_obtencion", false);
        insertarPartida(idUsuario, 0, true, "INTENTO1,INTENTO2");
        LocalDateTime antes = LocalDateTime.now();

        gestor.comprobarLogrosConseguidos();

        LocalDateTime despues = LocalDateTime.now();
        JsonObject logro = buscarLogro(gestor.mostrarLogrosPersonales(idUsuario), PRIMERA_VICTORIA);
        assertTrue(logro.has("fechaObtencion"));
        LocalDateTime fecha = LocalDateTime.parse(logro.get("fechaObtencion").getAsString());
        assertFalse(fecha.isBefore(antes));
        assertFalse(fecha.isAfter(despues));
    }
}
