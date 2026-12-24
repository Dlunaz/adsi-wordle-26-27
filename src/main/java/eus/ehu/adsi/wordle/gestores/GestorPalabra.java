package eus.ehu.adsi.wordle.gestores;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.awt.color.*;

public class GestorPalabra {

    public GestorPalabra() {
    }

    public enum Color { VERDE, AMARILLO, GRIS }

public Color[] comprobarPalabra(String palabra, String intento) {
    Color[] colores = new Color[palabra.length()];
    Map<Character, Integer> libres = new HashMap<>(); // el papel

    // Pasada 1: verdes, y apuntar las demás letras de la secreta
    for (int i = 0; i < palabra.length(); i++) {
        if (palabra.charAt(i) == intento.charAt(i)) {
            colores[i] = Color.VERDE;
        } else {
            char letra = palabra.charAt(i);
            libres.put(letra, libres.getOrDefault(letra, 0) + 1);
        }
    }

    // Pasada 2: pintar los huecos
    for (int i = 0; i < palabra.length(); i++) {
        if (colores[i] != Color.VERDE) {
            char letra = intento.charAt(i); // ahora, la del intento
            if (libres.getOrDefault(letra, 0) > 0) {
                colores[i] = Color.AMARILLO;
                libres.put(letra, libres.get(letra) - 1); // gasto una
            } else {
                colores[i] = Color.GRIS;
            }
        }
    }

    return colores;
}

}

