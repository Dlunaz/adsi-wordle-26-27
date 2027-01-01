package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class F4_05_IntentosFueraDeLimitesTest extends F4_Base {

    // La pantalla no deja salirse de los límites: los botones - y + se paran en 1 y en 10
    @Test
    void f4_05_laPantallaNoPasaDeLosLimites() throws Exception {
        entrar(ANA);
        for (int i = 0; i < 15; i++) {
            pulsar("+");
        }
        assertSeVe("10");
        for (int i = 0; i < 15; i++) {
            pulsar("-");
        }
        assertSeVe("1");
        assertRetosGuardados(0);
    }

    // Si aun así llega un número no permitido, el sistema lo rechaza con un mensaje
    @Test
    void f4_05_elSistemaRechazaIntentosNoPermitidos() throws Exception {
        for (int intentos : new int[] {0, 11}) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> crearReto(ANA, intentos));
            assertEquals("El número de intentos no es válido: debe estar entre 1 y 10", error.getMessage());
        }
        assertRetosGuardados(0);
    }
}
