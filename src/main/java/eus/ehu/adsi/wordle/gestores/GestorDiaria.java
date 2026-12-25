package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.sql.Statement;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorDiaria {

    public GestorDiaria() {
    }

public Boolean comprobarVictoria(int idUsuario) throws SQLException {
    String sql = "SELECT ganada FROM Partida "
            + "WHERE id = ? AND tipo = 'DIARIA' AND substr(FechaHora, 1, 10) = ?";

    try (Connection con = BaseDatos.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ps.setString(2, LocalDate.now().toString());
        ResultSet rs = ps.executeQuery();
        if (rs.next() && rs.getObject("ganada") != null) {
            return rs.getInt("ganada") == 1;
        }
    }
    return null;
}

public String obtenerPalabraDiaria() throws SQLException {
    String hoy = LocalDate.now().toString();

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

public void mostrarEstadisticas(int idUsuario) throws SQLException {
    String sql = "SELECT COUNT(*), SUM(ganada) FROM Partida "
            + "WHERE id = ? AND tipo = 'DIARIA' AND ganada IS NOT NULL";

    try (Connection con = BaseDatos.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ResultSet rs = ps.executeQuery();
        rs.next();
        int jugadas = rs.getInt(1); // primer dato del SELECT
        int ganadas = rs.getInt(2); // segundo dato

        int perdidas = jugadas - ganadas;
        int porcentaje = jugadas == 0 ? 0 : ganadas * 100 / jugadas;

        System.out.println("Jugadas: " + jugadas + ", ganadas: " + ganadas
                + ", perdidas: " + perdidas + ", victorias: " + porcentaje + "%");
    }
}

public void mostrarHistorico(int idUsuario) throws SQLException {
    String sql = "SELECT FechaHora, ganada, resumenIntentos FROM Partida "
            + "WHERE id = ? AND tipo = 'DIARIA' AND ganada IS NOT NULL "
            + "ORDER BY FechaHora DESC"; // las más recientes primero

    try (Connection con = BaseDatos.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String fecha = rs.getString("FechaHora").substring(0, 10);
            String resultado = rs.getInt("ganada") == 1 ? "acertada" : "fallada";
            int intentos = rs.getString("resumenIntentos").split(",").length;

            System.out.println(fecha + " - " + resultado + " - intentos: " + intentos);
        }
    }
}

// Solo para probar; bórralo después
public static void main(String[] args) throws SQLException {
    // Borrar las partidas de prueba
    try (Connection con = BaseDatos.conectar();
         Statement st = con.createStatement()) {
        st.executeUpdate("DELETE FROM Partida WHERE id = 999");
    }
    eus.ehu.adsi.wordle.Wordle w = new eus.ehu.adsi.wordle.Wordle();

    // Usuario identificado
    eus.ehu.adsi.wordle.Sesion.iniciar(999, "prueba", false);
    System.out.println(java.util.Arrays.toString(w.jugarIntentoDiaria("perro")));

    // Invitado
    eus.ehu.adsi.wordle.Sesion.cerrar();
    System.out.println(java.util.Arrays.toString(w.jugarIntentoDiaria("perro")));
}
}
