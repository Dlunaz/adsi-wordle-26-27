package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorPalabra {

    public GestorPalabra() {
    }

    public enum Color { VERDE, AMARILLO, GRIS }

public Color[] comprobarPalabra(String palabra, String intento) throws SQLException {
    if (!esValida(intento)) {
        return null;
    }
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

private boolean esValida(String intento) throws SQLException {
    if (intento.length() != 5) {
        return false;
    }
    String sql = "SELECT palabra FROM Palabra WHERE palabra = ?";

    try (Connection con = BaseDatos.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, intento);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }
}


}

