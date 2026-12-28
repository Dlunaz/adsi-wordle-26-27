package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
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
    public String obtenerPalabra() {
        String sql = "SELECT palabra FROM Palabra WHERE longitudPalabra = 5 ORDER BY RANDOM() LIMIT 1";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("palabra");
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener una palabra", e);
        }
        return null;
    }

    public Object comprobarPalabra(String palabra, String intento) {
        String intentoNormalizado = intento == null ? "" : intento.trim().toUpperCase(Locale.ROOT);
        boolean valida = false;
        if (!intentoNormalizado.isEmpty()) {
            String sql = "SELECT 1 FROM Palabra WHERE palabra = ? AND longitudPalabra = ? LIMIT 1";
            try (Connection con = BaseDatos.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, intentoNormalizado);
                ps.setInt(2, intentoNormalizado.length());
                try (ResultSet rs = ps.executeQuery()) {
                    valida = rs.next();
                }
            } catch (SQLException e) {
                throw new RuntimeException("No se pudo comprobar la palabra", e);
            }
        }

        String secretaNormalizada = palabra == null ? "" : palabra.trim().toUpperCase(Locale.ROOT);
        boolean ganado = valida && !secretaNormalizada.isEmpty()
                && secretaNormalizada.equals(intentoNormalizado);
        ArrayList<Integer> colores = new ArrayList<>();
        if (valida && !secretaNormalizada.isEmpty()
                && secretaNormalizada.length() == intentoNormalizado.length()) {
            colores = calcularColores(secretaNormalizada, intentoNormalizado);
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("valida", valida);
        resultado.put("ganado", ganado);
        resultado.put("resumenIntentoColor", colores);
        return resultado;
    }

    // 0 = gris (no está), 1 = amarillo (está en otra posición), 2 = verde (misma posición)
    private ArrayList<Integer> calcularColores(String secreta, String intento) {
        int longitud = secreta.length();
        ArrayList<Integer> colores = new ArrayList<>();
        boolean[] verde = new boolean[longitud];
        for (int i = 0; i < longitud; i++) {
            colores.add(0);
            if (secreta.charAt(i) == intento.charAt(i)) {
                colores.set(i, 2);
                verde[i] = true;
            }
        }

        // Letras de la secreta que aún no son verdes y quedan disponibles para amarillos.
        Map<Character, Integer> restantes = new LinkedHashMap<>();
        for (int i = 0; i < longitud; i++) {
            if (!verde[i]) {
                char letra = secreta.charAt(i);
                restantes.put(letra, restantes.getOrDefault(letra, 0) + 1);
            }
        }

        for (int i = 0; i < longitud; i++) {
            if (verde[i]) {
                continue;
            }
            char letra = intento.charAt(i);
            int disponibles = restantes.getOrDefault(letra, 0);
            if (disponibles > 0) {
                colores.set(i, 1);
                restantes.put(letra, disponibles - 1);
            }
        }
        return colores;
    }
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

