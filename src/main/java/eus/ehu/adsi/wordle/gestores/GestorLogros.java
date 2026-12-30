package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorLogros {

    public GestorLogros() {
    }

    public void comprobarLogrosConseguidos() throws SQLException {
        int idUsuario = Sesion.getIdUsuario();
        int partidasJugadas = 0;
        int rachaActual = 0;
        boolean haGanadoPartida = false;
        boolean aciertoALaPrimera = false;
        List<String> logrosPorOtorgar = new ArrayList<>();
        List<String> logrosNuevos = new ArrayList<>();

        try (Connection con = BaseDatos.conectar()) {
            String sqlPartidas = """
                    SELECT ganada, resumenIntentos
                    FROM Partida
                    WHERE id = ? AND ganada IS NOT NULL
                    ORDER BY FechaHora
                    """;
            try (PreparedStatement ps = con.prepareStatement(sqlPartidas)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        boolean ganada = rs.getInt("ganada") == 1;
                        haGanadoPartida |= ganada;
                        String resumenIntentos = rs.getString("resumenIntentos");
                        if (ganada && resumenIntentos != null && !resumenIntentos.isBlank()
                                && resumenIntentos.trim().split(",", -1).length == 1) {
                            aciertoALaPrimera = true;
                        }
                        partidasJugadas++;
                        rachaActual = ganada ? rachaActual + 1 : 0;
                    }
                }
            }

            if (haGanadoPartida) {
                logrosPorOtorgar.add("Primera Victoria");
            }
            if (aciertoALaPrimera) {
                logrosPorOtorgar.add("A la Primera");
            }
            if (rachaActual >= 10) {
                logrosPorOtorgar.add("Racha de Fuego");
            }
            if (partidasJugadas >= 100) {
                logrosPorOtorgar.add("Centenario");
            }

            if (!logrosPorOtorgar.isEmpty()) {
                Set<String> logrosExistentes = new HashSet<>();
                String sqlLogrosExistentes = "SELECT nombre FROM Consigue WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlLogrosExistentes)) {
                    ps.setInt(1, idUsuario);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            logrosExistentes.add(rs.getString("nombre"));
                        }
                    }
                }
                logrosPorOtorgar.removeIf(logrosExistentes::contains);
            }

            if (!logrosPorOtorgar.isEmpty()) {
                con.setAutoCommit(false);
                try {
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
                                logrosNuevos.add(nombreLogro);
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
        }

        if (!logrosNuevos.isEmpty()) {
            System.out.println("¡Logro conseguido! " + String.join(", ", logrosNuevos));
        }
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
                """ + (Sesion.estaIdentificado() ? "" : " LIMIT 10");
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
