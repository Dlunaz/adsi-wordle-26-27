package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorPartida {

    private final GestorPalabra gestorPalabra = new GestorPalabra();

    public GestorPartida() {
    }

    public String obtenerPalabra() {
        return gestorPalabra.obtenerPalabra();
    }

    public String obtenerPalabra7letras() {
        return gestorPalabra.obtenerPalabra(7);
    }

    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) {
        String fecha = GestorDiaria.diaDeJuego.toString();

        try (Connection con = BaseDatos.conectar()) {
            // La diaria reutiliza la partida del día; clásico y extra crean una partida nueva cada vez
            if ("DIARIA".equals(modoDeJuego)) {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT idPartida FROM Partida WHERE id = ? AND tipo = ? AND substr(FechaHora, 1, 10) = ?")) {
                    ps.setInt(1, idUsuario);
                    ps.setString(2, modoDeJuego);
                    ps.setString(3, fecha);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        return rs.getInt("idPartida");
                    }
                }
            }

            int nuevoId;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COALESCE(MAX(idPartida), 0) + 1 FROM Partida WHERE id = ?")) {
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();
                rs.next();
                nuevoId = rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Partida (texto, tipo, id, FechaHora, resumenIntentos, idPartida) "
                            + "VALUES (?, ?, ?, ?, '', ?)")) {
                ps.setString(1, palabra);
                ps.setString(2, modoDeJuego);
                ps.setInt(3, idUsuario);
                ps.setString(4, GestorDiaria.diaDeJuego.atTime(java.time.LocalTime.now()).toString());
                ps.setInt(5, nuevoId);
                ps.executeUpdate();
            }
            return nuevoId;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo crear la partida", e);
        }
    }

    public Object comprobarPalabra(String palabra, String intento) {
        return gestorPalabra.comprobarPalabra(palabra, intento);
    }

    public void iniciarTimer() {
    }

    public void guardarPartida(String palabra, String modoDeJuego, int idUsuario, Boolean ganada,
            String resumenIntentos) throws SQLException {
        Integer resultado = ganada == null ? null : (ganada ? 1 : 0);

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE Partida SET resumenIntentos = ?, ganada = ? "
                             + "WHERE id = ? AND tipo = ? AND texto = ? AND ganada IS NULL "
                             + "AND substr(FechaHora, 1, 10) = ?")) {
            ps.setString(1, resumenIntentos);
            ps.setObject(2, resultado);
            ps.setInt(3, idUsuario);
            ps.setString(4, modoDeJuego);
            ps.setString(5, palabra);
            ps.setString(6, GestorDiaria.diaDeJuego.toString());
            ps.executeUpdate();
        }
    }

    public void guardarPartida(int idPartida, String palabra, String modoDeJuego, int idUsuario,
            Boolean ganada, String resumenIntentos) throws SQLException {
        Integer resultado = ganada == null ? null : (ganada ? 1 : 0);

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE Partida SET resumenIntentos = ?, ganada = ? "
                             + "WHERE id = ? AND idPartida = ? AND tipo = ? AND texto = ? "
                             + "AND ganada IS NULL")) {
            ps.setString(1, resumenIntentos);
            ps.setObject(2, resultado);
            ps.setInt(3, idUsuario);
            ps.setInt(4, idPartida);
            ps.setString(5, modoDeJuego);
            ps.setString(6, palabra);
            ps.executeUpdate();
        }
    }

    public String obtenerProgresoDiaria(int idUsuario) throws SQLException {
        String sql = "SELECT resumenIntentos FROM Partida "
                + "WHERE id = ? AND tipo = 'DIARIA' AND substr(FechaHora, 1, 10) = ?";

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, GestorDiaria.diaDeJuego.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("resumenIntentos");
            }
        }
        return ""; // hoy todavía no ha escrito nada
    }

    public String obtener(int idUsuario) throws SQLException {
        String sql = "SELECT resumenIntentos FROM Partida "
                + "WHERE id = ? AND tipo = 'DIARIA' AND substr(FechaHora, 1, 10) = ?";

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, GestorDiaria.diaDeJuego.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("resumenIntentos");
            }
        }
        return ""; // todavía no ha escrito nada
    }

    public List<String[]> buscarPartidasUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT FechaHora, ganada, resumenIntentos FROM Partida "
                + "WHERE id = ? AND tipo = 'DIARIA' AND ganada IS NOT NULL ORDER BY FechaHora DESC";
        List<String[]> partidas = new ArrayList<>();

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                partidas.add(new String[] {
                        rs.getString("FechaHora").substring(0, 10),
                        rs.getString("ganada"),
                        String.valueOf(rs.getString("resumenIntentos").split(",").length) });
            }
        }
        return partidas;
    }

    private boolean esModoExtra(String modoDeJuego) {
        return "Contrarreloj".equals(modoDeJuego)
                || "7 Letras".equals(modoDeJuego)
                || "Infinito".equals(modoDeJuego);
    }

    public void guardarPartidaExtra(int idUsuario, int idPartida, String palabra, String modoDeJuego,
            Boolean ganada, String resumenIntentos, Integer tiempoEmpleado, Integer rachaFinal,
            Double promedioIntentos) throws SQLException {
        Integer resultado = ganada == null ? null : (ganada ? 1 : 0);

        String sql = "UPDATE Partida SET texto = ?, resumenIntentos = ?, ganada = ?, tiempoEmpleado = ?, "
                + "rachaFinal = ?, promedioIntentos = ? WHERE id = ? AND idPartida = ? AND tipo = ? AND ganada IS NULL";

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, palabra);
            ps.setString(2, resumenIntentos);
            ps.setObject(3, resultado);
            ps.setObject(4, tiempoEmpleado);
            ps.setObject(5, rachaFinal);
            ps.setObject(6, promedioIntentos);
            ps.setInt(7, idUsuario);
            ps.setInt(8, idPartida);
            ps.setString(9, modoDeJuego);
            ps.executeUpdate();
        }
    }

    public Object obtenerInfoPartida(int idUsuario, int idPartida) {
        String sql = "SELECT texto, tipo, FechaHora, resumenIntentos, ganada, tiempoEmpleado, rachaFinal, "
                + "promedioIntentos FROM Partida WHERE id = ? AND idPartida = ? LIMIT 1";

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idPartida);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> info = new LinkedHashMap<>();
                    info.put("texto", rs.getString("texto"));
                    info.put("tipo", rs.getString("tipo"));
                    info.put("FechaHora", rs.getString("FechaHora"));
                    info.put("resumenIntentos", rs.getString("resumenIntentos"));
                    info.put("ganada", rs.getObject("ganada"));
                    info.put("tiempoEmpleado", rs.getObject("tiempoEmpleado"));
                    info.put("rachaFinal", rs.getObject("rachaFinal"));
                    info.put("promedioIntentos", rs.getObject("promedioIntentos"));
                    return info;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener la información de la partida", e);
        }
        return null;
    }

    public int obtenerInfoInfinito(int idUsuario, int idPartida) {
        String sql = "SELECT rachaFinal FROM Partida WHERE id = ? AND idPartida = ? AND tipo = 'Infinito' LIMIT 1";

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idPartida);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject("rachaFinal") != null) {
                    return rs.getInt("rachaFinal");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener la información de la partida infinita", e);
        }
        return 0;
    }
}
