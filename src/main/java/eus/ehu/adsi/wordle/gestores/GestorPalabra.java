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

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("valida", valida);
        resultado.put("ganado", false);
        resultado.put("resumenIntentoColor", new ArrayList<Integer>());
        return resultado;
    }
}
