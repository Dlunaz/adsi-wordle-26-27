package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.interfaz.PanelRetos;

import org.junit.jupiter.api.Test;

class F4_09_AccederARetoRecienCaducadoTest extends F4_Base {

    private static final String AVISO = "El reto ya no está disponible";

    // Caduca con la lista abierta y el usuario lo intenta abrir
    @Test
    void f4_09_caducaConLaListaAbierta() throws Exception {
        crearReto(ANA, 6);
        entrar(JON);
        pulsar("Pendientes");
        // Se simula la medianoche: la fecha límite pasa a ser la de ayer, también en la lista ya cargada
        caducar(ANA);
        Field lista = PanelRetos.class.getDeclaredField("pendientesVisibles");
        lista.setAccessible(true);
        ((JsonObject) lista.get(panel)).getAsJsonArray("retosPendientes").get(0).getAsJsonObject()
                .addProperty("fechaLimite", ayer.toString());
        assertEquals(AVISO, pulsarYLeerDialogo(">"));
        assertRetosEnLista(0);
    }

    // Caduca mientras el usuario ve los detalles y lo intenta aceptar
    @Test
    void f4_09_caducaConLosDetallesAbiertos() throws Exception {
        crearReto(ANA, 6);
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        caducar(ANA);
        assertEquals(AVISO, pulsarYLeerDialogo("ACEPTAR"));
        assertRetosEnLista(0);
        assertEquals("PENDIENTE", estado(ANA)); // no se ha llegado a aceptar
    }
}
