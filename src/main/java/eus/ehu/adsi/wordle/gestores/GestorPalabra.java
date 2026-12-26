package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorPalabra {

    public GestorPalabra() {
    }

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

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("valida", valida);
        resultado.put("ganado", ganado);
        resultado.put("resumenIntentoColor", new ArrayList<Integer>());
        return resultado;
    }
}
