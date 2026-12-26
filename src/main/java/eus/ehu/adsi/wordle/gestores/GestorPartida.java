package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorPartida {

    private final GestorPalabra gestorPalabra = new GestorPalabra();

    public GestorPartida() {
    }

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

    public Object comprobarPalabra(String palabra, String intento) {
        return gestorPalabra.comprobarPalabra(palabra, intento);
    }

    public void iniciarTimer() {
    }

    public int[][] obtener(int idUsuario) {
        return null;
    }

    public void guardarPartidaDiaria(String palabra, String modoDeJuego, int idUsuario, boolean ganada,
            String resumenIntentos) {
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
