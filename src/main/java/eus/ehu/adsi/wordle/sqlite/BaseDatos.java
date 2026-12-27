package eus.ehu.adsi.wordle.sqlite;

import java.sql.*;

public class BaseDatos {

    private static final String URL = "jdbc:sqlite:wordle.db";

    // Abre una conexión. Quien la pide debe cerrarla (try-with-resources)
    public static Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }

    // Se llama al arrancar la aplicación. Solo crea las tablas que no existan
   public static void inicializar() throws SQLException {
        try (Connection con = conectar();
             Statement st = con.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS Usuario (
                    id                     INTEGER PRIMARY KEY,
                    admin                  INTEGER NOT NULL DEFAULT 0 CHECK (admin IN (0, 1)),
                    nombreusuario          TEXT NOT NULL UNIQUE,
                    mail                   TEXT NOT NULL,
                    nombre                 TEXT,
                    apellidos              TEXT,
                    contraseña             TEXT NOT NULL,
                    debeCambiarContraseña  INTEGER NOT NULL DEFAULT 0 CHECK (debeCambiarContraseña IN (0, 1)),
                    activo                 INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)),
                    rachaAct               INTEGER NOT NULL DEFAULT 0,
                    rachaMax               INTEGER NOT NULL DEFAULT 0
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS ModoJuego (
                    tipo            TEXT PRIMARY KEY,
                    longitudPalabra INTEGER NOT NULL,
                    numIntentosMax  INTEGER NOT NULL
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Palabra (
                    palabra         TEXT PRIMARY KEY,
                    longitudPalabra INTEGER NOT NULL
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Logro (
                    nombre      TEXT PRIMARY KEY,
                    descripcion TEXT NOT NULL
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Partida (
                    texto           TEXT    NOT NULL REFERENCES Palabra(palabra),
                    tipo            TEXT    NOT NULL REFERENCES ModoJuego(tipo),
                    id              INTEGER NOT NULL REFERENCES Usuario(id),
                    FechaHora       TEXT    NOT NULL,
                    resumenIntentos TEXT,
                    ganada          INTEGER CHECK (ganada IN (0, 1)),
                    idPartida       INTEGER,
                    PRIMARY KEY (texto, tipo, id, FechaHora)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Diaria (
                    texto TEXT NOT NULL REFERENCES Palabra(palabra),
                    fecha TEXT NOT NULL UNIQUE,
                    PRIMARY KEY (texto, fecha)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Consigue (
                    id             INTEGER NOT NULL REFERENCES Usuario(id),
                    nombre         TEXT    NOT NULL REFERENCES Logro(nombre),
                    fechaObtencion TEXT    NOT NULL,
                    PRIMARY KEY (id, nombre)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Reto (
                    idDestinatario  INTEGER NOT NULL REFERENCES Usuario(id),
                    idCreador       INTEGER NOT NULL REFERENCES Usuario(id),
                    FechaHora       TEXT    NOT NULL,
                    resumenIntentos TEXT,
                    ganada          INTEGER CHECK (ganada IN (0, 1)),
                    numIntentosMax  INTEGER NOT NULL CHECK (numIntentosMax > 0),
                    longitudPalabra INTEGER NOT NULL,
                    palabra_cifrada TEXT    NOT NULL,
                    fecha_limite    TEXT    NOT NULL,
                    estado          TEXT    NOT NULL DEFAULT 'PENDIENTE',
                    PRIMARY KEY (idDestinatario, idCreador, FechaHora),
                    CHECK (idCreador <> idDestinatario)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS ContraseñaAntigua (
                    idContraseña INTEGER PRIMARY KEY,
                    fechaCambio  TEXT    NOT NULL,
                    idUsuario    INTEGER NOT NULL REFERENCES Usuario(id),
                    contraseña   TEXT    NOT NULL
                )""");

            // Usuarios de prueba para el CU Identificarse
            // TODO: eliminar cuando finalicen las pruebas
            st.execute("""
                INSERT OR IGNORE INTO Usuario
                    (nombreusuario, mail, contraseña, admin,
                    activo, debeCambiarContraseña)
                VALUES
                    ('prueba_usuario', 'usuario@example.invalid',
                    'pbkdf2-sha256$600000$/TbTYbeyppH/ZqcwTtt1yg==$CtEFA83DdSNWTPV2az5u9jwpTfXnS5UvsTlLuN4lbyQ=',
                    0, 1, 0),

                    ('prueba_admin', 'admin@example.invalid',
                    'pbkdf2-sha256$600000$/TbTYbeyppH/ZqcwTtt1yg==$CtEFA83DdSNWTPV2az5u9jwpTfXnS5UvsTlLuN4lbyQ=',
                    1, 1, 0),

                    ('prueba_inactivo', 'inactivo@example.invalid',
                    'pbkdf2-sha256$600000$/TbTYbeyppH/ZqcwTtt1yg==$CtEFA83DdSNWTPV2az5u9jwpTfXnS5UvsTlLuN4lbyQ=',
                    0, 0, 0),

                    ('prueba_temporal', 'temporal@example.invalid',
                    'pbkdf2-sha256$600000$/TbTYbeyppH/ZqcwTtt1yg==$CtEFA83DdSNWTPV2az5u9jwpTfXnS5UvsTlLuN4lbyQ=',
                    0, 1, 1)
                """);
        }
    }
}