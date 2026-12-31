package eus.ehu.adsi.wordle;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.gestores.GestorLogros;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;

abstract class F6_Base {

    static final String PRIMERA_VICTORIA = "Primera Victoria";
    static final String RACHA_DE_FUEGO = "Racha de Fuego";
    static final String A_LA_PRIMERA = "A la Primera";
    static final String CENTENARIO = "Centenario";
    private static final List<String> NOMBRES_LOGROS = List.of(
            PRIMERA_VICTORIA, RACHA_DE_FUEGO, A_LA_PRIMERA, CENTENARIO);

    final GestorLogros gestor = new GestorLogros();
    private int siguienteIdUsuario;
    private final Path baseDatos = Path.of("wordle.db");

    @BeforeEach
    void prepararBaseDeDatos() throws Exception {
        Sesion.cerrar();
        borrarBaseDatos();
        siguienteIdUsuario = 1;

        try (Connection con = BaseDatos.conectar();
             Statement st = con.createStatement()) {
            st.execute("""
                    CREATE TABLE Usuario (
                        id INTEGER PRIMARY KEY,
                        nombreusuario TEXT NOT NULL UNIQUE
                    )
                    """);
            st.execute("""
                    CREATE TABLE Logro (
                        nombre TEXT PRIMARY KEY,
                        descripcion TEXT NOT NULL
                    )
                    """);
            st.execute("""
                    CREATE TABLE Partida (
                        texto TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        id INTEGER NOT NULL REFERENCES Usuario(id),
                        FechaHora TEXT NOT NULL,
                        resumenIntentos TEXT,
                        ganada INTEGER,
                        PRIMARY KEY (texto, tipo, id, FechaHora)
                    )
                    """);
            st.execute("""
                    CREATE TABLE Consigue (
                        id INTEGER NOT NULL REFERENCES Usuario(id),
                        nombre TEXT NOT NULL REFERENCES Logro(nombre),
                        fechaObtencion TEXT NOT NULL,
                        PRIMARY KEY (id, nombre)
                    )
                    """);
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Logro (nombre, descripcion) VALUES (?, ?)")) {
                for (String nombre : NOMBRES_LOGROS) {
                    ps.setString(1, nombre);
                    ps.setString(2, "Descripción de " + nombre);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    @AfterEach
    void limpiarBaseDeDatosYSesion() throws Exception {
        Sesion.cerrar();
        borrarBaseDatos();
    }

    int crearUsuario(String nombre) throws SQLException {
        int id = siguienteIdUsuario++;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Usuario (id, nombreusuario) VALUES (?, ?)")) {
            ps.setInt(1, id);
            ps.setString(2, nombre);
            ps.executeUpdate();
        }
        return id;
    }

    int crearUsuariosConLogro(int cantidad) throws SQLException {
        int idUsuarioAutenticado = crearUsuario("usuario_autenticado");
        for (int i = 0; i < cantidad; i++) {
            int id = crearUsuario(String.format("jugador_%03d", i));
            insertarLogro(id, PRIMERA_VICTORIA, "2026-12-30T12:00:00");
        }
        return idUsuarioAutenticado;
    }

    void insertarPartida(int idUsuario, int indice, boolean ganada, String resumenIntentos)
            throws SQLException {
        String fecha = LocalDateTime.of(2026, 1, 1, 0, 0).plusMinutes(indice).toString();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("""
                     INSERT INTO Partida (texto, tipo, id, FechaHora, resumenIntentos, ganada)
                     VALUES (?, 'Clasico', ?, ?, ?, ?)
                     """)) {
            ps.setString(1, "PALAB");
            ps.setInt(2, idUsuario);
            ps.setString(3, fecha);
            ps.setString(4, resumenIntentos);
            ps.setInt(5, ganada ? 1 : 0);
            ps.executeUpdate();
        }
    }

    void insertarLogro(int idUsuario, String nombre, String fecha) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Consigue (id, nombre, fechaObtencion) VALUES (?, ?, ?)")) {
            ps.setInt(1, idUsuario);
            ps.setString(2, nombre);
            ps.setString(3, fecha);
            ps.executeUpdate();
        }
    }

    Set<String> logrosObtenidos(int idUsuario) throws SQLException {
        Set<String> obtenidos = new HashSet<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT nombre FROM Consigue WHERE id = ?")) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    obtenidos.add(rs.getString("nombre"));
                }
            }
        }
        return obtenidos;
    }

    JsonObject buscarLogro(JsonArray logros, String nombre) {
        for (int i = 0; i < logros.size(); i++) {
            JsonObject logro = logros.get(i).getAsJsonObject();
            if (nombre.equals(logro.get("nombre").getAsString())) {
                return logro;
            }
        }
        throw new AssertionError("No se encontró el logro: " + nombre);
    }

    List<String> nombresDeLogros(JsonArray logros) {
        List<String> nombres = new ArrayList<>();
        for (int i = 0; i < logros.size(); i++) {
            nombres.add(logros.get(i).getAsJsonObject().get("nombre").getAsString());
        }
        return nombres;
    }

    private void borrarBaseDatos() throws Exception {
        Files.deleteIfExists(baseDatos);
        Files.deleteIfExists(Path.of("wordle.db-wal"));
        Files.deleteIfExists(Path.of("wordle.db-shm"));
        Files.deleteIfExists(Path.of("wordle.db-journal"));
    }
}
