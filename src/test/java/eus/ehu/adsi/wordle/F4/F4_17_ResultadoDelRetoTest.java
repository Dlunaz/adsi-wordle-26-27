package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F4_17_ResultadoDelRetoTest extends F4_Base {

    @Test
    void f4_17_retoGanado() throws Exception {
        jugarReto(6, "PERRO", "CLAVE");
        assertEquals("jon_f4", dato("GANADOR"));
        assertEquals("ana_f4", dato("PERDEDOR"));
        assertEquals("2", dato("INTENTOS UTILIZADOS"));
    }

    @Test
    void f4_17_retoPerdido() throws Exception {
        jugarReto(3, "PERRO", "MUNDO", "CALLE");
        assertEquals("ana_f4", dato("GANADOR"));
        assertEquals("jon_f4", dato("PERDEDOR"));
        assertEquals("3", dato("INTENTOS UTILIZADOS"));
    }

    // El reto se termina hoy, aunque su fecha límite sea dentro de una semana
    @Test
    void f4_17_fechaDeFinalizacion() throws Exception {
        jugarReto(6, "CLAVE");
        assertEquals(enPantalla(hoy), dato("FECHA DE FINALIZACIÓN"));
    }

    // Jon acepta el reto de Ana, lo juega y abre el resultado
    private void jugarReto(int intentos, String... palabras) throws Exception {
        crearReto(ANA, intentos);
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        pulsar("ACEPTAR");
        for (String palabra : palabras) {
            jugar(palabra);
        }
        pulsar("VER RETOS FINALIZADOS");
        pulsar(">");
    }
}
