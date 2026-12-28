package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorPartida {

    private final GestorPalabra gestorPalabra = new GestorPalabra();

    public GestorPartida() {
    }

public int crearPartida(String palabra, int idUsuario, String modoDeJuego) throws SQLException {
    String fecha = GestorDiaria.diaDeJuego.toString();

    try (Connection con = BaseDatos.conectar()) {
        // Si ya hay partida de ese día, no se crea otra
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
    public String obtenerPalabra() {
        return gestorPalabra.obtenerPalabra();
    }

    // TODO: el diagrama declara crearPartida(...) con retorno void e int; se conserva la versión int.
    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) {
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (Connection con = BaseDatos.conectar()) {
            int nuevoId;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COALESCE(MAX(idPartida), 0) + 1 FROM Partida WHERE id = ?")) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    nuevoId = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Partida (texto, tipo, id, FechaHora, resumenIntentos, ganada, idPartida) "
                            + "VALUES (?, ?, ?, ?, '', NULL, ?)")) {
                ps.setString(1, palabra);
                ps.setString(2, modoDeJuego);
                ps.setInt(3, idUsuario);
                ps.setString(4, fechaHora);
                ps.setInt(5, nuevoId);
                ps.executeUpdate();
            }
            return nuevoId;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo crear la partida", e);
        }
    }
}

    public GestorPalabra.Color[] comprobarPalabra(String palabra, String intento) throws SQLException {
        return new GestorPalabra().comprobarPalabra(palabra, intento);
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

    public Object obtenerInfoPartida(int idUsuario, int idPartida) {
        return null;
    }

    public int obtenerInfoInfinito(int idUsuario, int idPartida) {
        return 0;
    }
}

