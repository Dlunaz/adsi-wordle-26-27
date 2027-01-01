package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class F4_19_CreadorVeResultadoTest extends F4_Base {

    @Test
    void f4_19_creadorVeResultado() throws Exception {
        abrirResultadoComoCreador();
        assertSeVe("Resultado del reto");
        assertEquals("jon_f4", dato("GANADOR"));
        assertEquals("ana_f4", dato("PERDEDOR"));
        assertEquals("2", dato("INTENTOS UTILIZADOS"));
    }

    // El reto se termina hoy, aunque su fecha límite sea dentro de una semana
    @Test
    void f4_19_creadorVeFechaDeFinalizacion() throws Exception {
        abrirResultadoComoCreador();
        assertEquals(enPantalla(hoy), dato("FECHA DE FINALIZACIÓN"));
    }

    // Jon juega el reto y después Ana, que lo creó, abre el resultado
    private void abrirResultadoComoCreador() throws Exception {
        crearReto(ANA, 6);
        entrar(JON);
        pulsar("Pendientes");
        pulsar(">");
        pulsar("ACEPTAR");
        jugar("PERRO");
        jugar("CLAVE");
        entrar(ANA);
        pulsar("Finalizados");
        pulsar(">");
    }
}
