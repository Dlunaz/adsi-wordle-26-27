package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorLogros {

    public GestorLogros() {
    }

    public Object comprobarLogrosConseguidos(int id) {
        return null;
    }

    public Object mostrarLogrosPersonales(int id) {
        return null;
    }

    public String[] mostrarUsuarios(String nombre) throws SQLException {
        List<String> usuarios = new ArrayList<>();
        String sql = """
                SELECT u.nombreusuario
                FROM Usuario u
                JOIN Consigue c ON c.id = u.id
                WHERE c.nombre = ?
                ORDER BY u.nombreusuario COLLATE NOCASE
                """;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(rs.getString("nombreusuario"));
                }
            }
        }
        return usuarios.toArray(String[]::new);
    }

    public JsonArray mostrarLogros() throws SQLException {
        JsonArray logros = new JsonArray();
        String sql = "SELECT nombre, descripcion FROM Logro ORDER BY rowid";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JsonObject logro = new JsonObject();
                logro.addProperty("nombre", rs.getString("nombre"));
                logro.addProperty("descripcion", rs.getString("descripcion"));
                logros.add(logro);
            }
        }
        return logros;
    }
}
