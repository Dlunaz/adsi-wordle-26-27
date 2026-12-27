package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorLogros {

    public GestorLogros() {
    }

    public JsonArray comprobarLogrosConseguidos() throws SQLException {
        int idUsuario = Sesion.getIdUsuario();
        int partidasJugadas = 0;
        int rachaActual = 0;
        boolean primeraPartidaGanada = false;
        List<String> logrosPorOtorgar = new ArrayList<>();
        JsonArray logrosNuevos = new JsonArray();

        try (Connection con = BaseDatos.conectar()) {
            con.setAutoCommit(false);
            try {
                String sqlPartidas = """
                        SELECT ganada
                        FROM Partida
                        WHERE id = ?
                        ORDER BY FechaHora
                        """;
                try (PreparedStatement ps = con.prepareStatement(sqlPartidas)) {
                    ps.setInt(1, idUsuario);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            boolean ganada = rs.getInt("ganada") == 1 && !rs.wasNull();
                            if (partidasJugadas == 0) {
                                primeraPartidaGanada = ganada;
                            }
                            partidasJugadas++;
                            rachaActual = ganada ? rachaActual + 1 : 0;
                        }
                    }
                }

                if (primeraPartidaGanada) {
                    logrosPorOtorgar.add("Primera Victoria");
                }
                if (rachaActual >= 10) {
                    logrosPorOtorgar.add("Racha de Fuego");
                }
                if (partidasJugadas >= 100) {
                    logrosPorOtorgar.add("Centenario");
                }

                String fechaObtencion = LocalDateTime.now()
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                String sqlLogro = """
                        INSERT OR IGNORE INTO Consigue (id, nombre, fechaObtencion)
                        SELECT ?, nombre, ?
                        FROM Logro
                        WHERE nombre = ?
                        """;
                try (PreparedStatement ps = con.prepareStatement(sqlLogro)) {
                    for (String nombreLogro : logrosPorOtorgar) {
                        ps.setInt(1, idUsuario);
                        ps.setString(2, fechaObtencion);
                        ps.setString(3, nombreLogro);
                        if (ps.executeUpdate() > 0) {
                            JsonObject logro = new JsonObject();
                            logro.addProperty("nombre", nombreLogro);
                            logro.addProperty("fechaObtencion", fechaObtencion);
                            logrosNuevos.add(logro);
                        }
                    }
                }
                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }
        }

        if (!logrosNuevos.isEmpty()) {
            List<String> nombres = new ArrayList<>();
            for (int i = 0; i < logrosNuevos.size(); i++) {
                nombres.add(logrosNuevos.get(i).getAsJsonObject().get("nombre").getAsString());
            }
            JOptionPane.showMessageDialog(null, String.join("\n", nombres),
                    "¡Logro conseguido!", JOptionPane.INFORMATION_MESSAGE);
        }
        return logrosNuevos;
    }

    public JsonArray mostrarLogrosPersonales(int id) throws SQLException {
        JsonArray logros = new JsonArray();
        String sql = """
                SELECT l.nombre, l.descripcion, c.fechaObtencion
                FROM Logro l
                LEFT JOIN Consigue c ON c.nombre = l.nombre AND c.id = ?
                ORDER BY CASE WHEN c.fechaObtencion IS NULL THEN 1 ELSE 0 END,
                         c.fechaObtencion, l.rowid
                """;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JsonObject logro = new JsonObject();
                    logro.addProperty("nombre", rs.getString("nombre"));
                    logro.addProperty("descripcion", rs.getString("descripcion"));
                    String fechaObtencion = rs.getString("fechaObtencion");
                    if (fechaObtencion != null) {
                        logro.addProperty("fechaObtencion", fechaObtencion);
                    }
                    logros.add(logro);
                }
            }
        }
        return logros;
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
