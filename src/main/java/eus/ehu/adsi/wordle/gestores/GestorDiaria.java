package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorDiaria {
    public static LocalDate diaDeJuego = LocalDate.now();

    public GestorDiaria() {
    }

public Boolean comprobarVictoria(int idUsuario) throws SQLException {
    String sql = "SELECT ganada FROM Partida "
            + "WHERE id = ? AND tipo = 'DIARIA' AND substr(FechaHora, 1, 10) = ?";

    try (Connection con = BaseDatos.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ps.setString(2, diaDeJuego.toString().toString());
        ResultSet rs = ps.executeQuery();
        if (rs.next() && rs.getObject("ganada") != null) {
            return rs.getInt("ganada") == 1;
        }
    }
    return null;
}

public String obtenerPalabraDiaria() throws SQLException {
    String hoy = diaDeJuego.toString();

    try (Connection con = BaseDatos.conectar()) {
        // Paso 3: ¿hoy ya hay palabra?
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT texto FROM Diaria WHERE fecha = ?")) {
            ps.setString(1, hoy);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("texto");
            }
        }

        // Paso 4: elegir una al azar
        String nueva;
        try (Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(
                    "SELECT palabra FROM Palabra WHERE longitudPalabra = 5 ORDER BY RANDOM() LIMIT 1");
            if (!rs.next()) {
                return null; // no hay palabras de 5 letras
            }
            nueva = rs.getString("palabra");
        }

        // ...y apuntarla
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Diaria (texto, fecha) VALUES (?, ?)")) {
            ps.setString(1, nueva); // primer ?
            ps.setString(2, hoy);   // segundo ?
            ps.executeUpdate();     // Update porque escribe
        }
        return nueva;
    }
}


public Boolean calcularResultado(String secreta, String intento, int numIntentos) {
    if (secreta.equals(intento)) {
        return true;
    }
    if (numIntentos == 6) {
        return false;
    }
    return null; // sigue jugando
}

public GestorPalabra.Color[] jugarIntento(int idUsuario, String intento) throws SQLException {
    if (comprobarVictoria(idUsuario) != null) {
    return null; // la partida de hoy ya ha terminado
    }
    GestorPalabra palabras = new GestorPalabra();
    GestorPartida partidas = new GestorPartida();

    String progreso = partidas.obtenerProgresoDiaria(idUsuario);                       // F
    if (!palabras.esValida(intento)) {                                    // B
        return null; // ! significa "no": la palabra no vale
    }
    String secreta = obtenerPalabraDiaria();                                          // E
    GestorPalabra.Color[] colores = palabras.comprobarPalabra(secreta, intento);  // C

    // Añadir el intento a la lista y contar cuántos van
    String nuevo = progreso.isEmpty() ? intento : progreso + "," + intento;
    int numIntentos = nuevo.split(",").length;

    Boolean ganada = calcularResultado(secreta, intento, numIntentos);    // D
    partidas.guardarPartidaDiaria(secreta, "DIARIA", idUsuario, ganada, nuevo); // A

    return colores;
}



    // Cada partida terminada: {fecha, "1" o "0", número de intentos}
public List<String[]> obtenerPartidas(int idUsuario) throws SQLException {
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



}

