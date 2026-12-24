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

    public Object comprobarVictoria(int idUsuario) {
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


// Solo para probar; bórralo después
public static void main(String[] args) throws SQLException {
    BaseDatos.inicializar();
    try (Connection con = BaseDatos.conectar();
         Statement st = con.createStatement()) {
        st.executeUpdate("INSERT OR IGNORE INTO Palabra VALUES ('CLAVE', 5), ('LAGAR', 5), ('PERRO', 5)");
    }
    System.out.println(new GestorDiaria().obtenerPalabraDiaria());
    GestorDiaria g = new GestorDiaria();
System.out.println(g.calcularResultado("CLAVE", "CLAVE", 2));
System.out.println(g.calcularResultado("CLAVE", "PERRO", 6));
System.out.println(g.calcularResultado("CLAVE", "PERRO", 3));
}
}
