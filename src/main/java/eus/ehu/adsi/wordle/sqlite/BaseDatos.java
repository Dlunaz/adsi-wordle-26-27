package eus.ehu.adsi.wordle.sqlite;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.Locale;

public class BaseDatos {

    private static final String URL = "jdbc:sqlite:wordle.db";
    // Por ahora se carga solo la fuente RLA-ES; las demás listas quedan como alternativas.
    private static final String[] ARCHIVOS_PALABRAS = { "palabras_5_rla-es.txt", "palabras_7_rla-es.txt" };
    private static final int[] LONGITUDES_PALABRAS = { 5, 7 };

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
                    tiempoEmpleado  INTEGER,
                    rachaFinal      INTEGER,
                    promedioIntentos REAL,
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
                    fecha_finalizacion TEXT,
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
            
            st.execute("""
                INSERT OR IGNORE INTO ModoJuego (tipo, longitudPalabra, numIntentosMax) VALUES
                    ('Clasico', 5, 6),
                    ('DIARIA', 5, 6),
                    ('Contrarreloj', 5, 6),
                    ('7 Letras', 7, 6),
                    ('Infinito', 5, 6)
                """);
            st.execute("""
                UPDATE ModoJuego SET numIntentosMax = 6 WHERE tipo = '7 Letras'
                """);

            st.execute("""
                INSERT OR IGNORE INTO Logro (nombre, descripcion) VALUES
                    ('Primera Victoria', 'Gana tu primera partida'),
                    ('Racha de Fuego', 'Consigue una racha de 10 victorias'),
                    ('A la Primera', 'Acierta la palabra en el primer intento'),
                    ('Centenario', 'Juega 100 partidas')
                """);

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
            cargarPalabras(con);
            migrarPartida(con);
            migrarReto(con);
        }
    }

    // Añade a Partida las columnas de los modos extra en bases de datos ya creadas
    private static void migrarPartida(Connection con) throws SQLException {
        java.util.Set<String> columnas = new java.util.HashSet<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(Partida)")) {
            while (rs.next()) {
                columnas.add(rs.getString("name"));
            }
        }
        String[][] nuevas = {
                { "tiempoEmpleado", "INTEGER" },
                { "rachaFinal", "INTEGER" },
                { "promedioIntentos", "REAL" }
        };
        try (Statement st = con.createStatement()) {
            for (String[] columna : nuevas) {
                if (!columnas.contains(columna[0])) {
                    st.execute("ALTER TABLE Partida ADD COLUMN " + columna[0] + " " + columna[1]);
                }
            }
        }
    }

    // Añade a Reto la fecha en que se terminó, en bases de datos ya creadas
    private static void migrarReto(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(Reto)")) {
                while (rs.next()) {
                    if (rs.getString("name").equals("fecha_finalizacion")) {
                        return;
                    }
                }
            }
            st.execute("ALTER TABLE Reto ADD COLUMN fecha_finalizacion TEXT");
        }
    }

    // Rellena la tabla Palabra con el diccionario de 5 y 7 letras sin borrar las que ya existan.
    private static void cargarPalabras(Connection con) throws SQLException {
        boolean autoCommit = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT OR IGNORE INTO Palabra (palabra, longitudPalabra) VALUES (?, ?)")) {
                for (int i = 0; i < ARCHIVOS_PALABRAS.length; i++) {
                    int longitud = LONGITUDES_PALABRAS[i];
                    int enLote = 0;
                    try (BufferedReader lector = abrirDiccionario(ARCHIVOS_PALABRAS[i])) {
                        String linea;
                        while ((linea = lector.readLine()) != null) {
                            String palabra = linea.trim().toUpperCase(Locale.ROOT);
                            if (palabra.isEmpty()) {
                                continue;
                            }
                            ps.setString(1, palabra);
                            ps.setInt(2, longitud);
                            ps.addBatch();
                            enLote++;
                            if (enLote >= 1000) {
                                ps.executeBatch();
                                enLote = 0;
                            }
                        }
                    }
                    if (enLote > 0) {
                        ps.executeBatch();
                    }
                }
            }
            con.commit();
        } catch (SQLException | IOException e) {
            con.rollback();
            throw new SQLException("No se pudo cargar el diccionario de palabras", e);
        } finally {
            con.setAutoCommit(autoCommit);
        }
    }

    private static BufferedReader abrirDiccionario(String archivo) throws IOException {
        InputStream entrada = BaseDatos.class.getResourceAsStream("/" + archivo);
        if (entrada == null) {
            // Permite ejecutar compilando a mano con javac sin copiar resources a target/classes.
            Path ruta = Paths.get("src", "main", "resources", archivo);
            if (Files.exists(ruta)) {
                entrada = Files.newInputStream(ruta);
            }
        }
        if (entrada == null) {
            throw new IOException("No se encuentra el recurso " + archivo);
        }
        return new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
    }
}