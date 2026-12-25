package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorPartida {

    public GestorPartida() {
    }

    // TODO: el diagrama declara crearPartida(...) con retorno void e int; se conserva la versión int.
    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) {
        return 0;
    }

    public GestorPalabra.Color[] comprobarPalabra(String palabra, String intento) throws SQLException {
        return new GestorPalabra().comprobarPalabra(palabra, intento);
    }

    public void iniciarTimer() {
    }

    public void guardarPartida(String palabra, String modoDeJuego, int idUsuario, Boolean ganada,
        String resumenIntentos) throws SQLException {
    // null = sigue jugando, 1 = ganada, 0 = perdida
    Integer resultado = ganada == null ? null : (ganada ? 1 : 0);

    try (Connection con = BaseDatos.conectar()) {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Partida SET resumenIntentos = ?, ganada = ? "
        + "WHERE id = ? AND tipo = ? AND texto = ? AND ganada IS NULL "
        + "AND substr(FechaHora, 1, 10) = ?")) {
            ps.setString(6, GestorDiaria.diaDeJuego.toString());
            ps.setString(1, resumenIntentos);
            ps.setObject(2, resultado);
            ps.setInt(3, idUsuario);
            ps.setString(4, modoDeJuego);
            ps.setString(5, palabra);
            if (ps.executeUpdate() > 0) {
                return; // ya había una partida a medias y la he cambiado
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Partida (texto, tipo, id, FechaHora, resumenIntentos, ganada) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, palabra);
            ps.setString(2, modoDeJuego);
            ps.setInt(3, idUsuario);
            ps.setString(4, GestorDiaria.diaDeJuego.atTime(java.time.LocalTime.now()).toString());
            ps.setString(5, resumenIntentos);
            ps.setObject(6, resultado);
            ps.executeUpdate();
        }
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

    public Object buscarPartidasUsuario() {
        return null;
    }

    public Object obtenerInfoPartida(int idUsuario, int idPartida) {
        return null;
    }

    public int obtenerInfoInfinito(int idUsuario, int idPartida) {
        return 0;
    }
}

