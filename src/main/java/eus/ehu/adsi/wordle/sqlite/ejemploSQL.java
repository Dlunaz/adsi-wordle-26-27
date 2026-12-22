package eus.ehu.adsi.wordle.sqlite;

import java.sql.*;

    //¿De donde sacamos los atributos y lo que dyevuelve? --> DIAGRAMAS DE COMNUNICACION

class Demo {

    //EJEMPLO: Crear una entidad reto
    static int crearReto(Connection con, String creador, String destinatario,
                         String palabraCifrada, int maxIntentos, String fechaLimite) throws SQLException {
        String sql = """
            INSERT INTO reto (creador, destinatario, palabra_cifrada, max_intentos, fecha_limite)
            VALUES (?, ?, ?, ?, ?) RETURNING id""";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, creador);
            ps.setString(2, destinatario);
            ps.setString(3, palabraCifrada);
            ps.setInt(4, maxIntentos);
            ps.setString(5, fechaLimite);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        }
    }

    //EJEMPLO: Consultar datos de la BD
    static void listarPendientes(Connection con, String usuario) throws SQLException {
        String sql = """
            SELECT id, creador, max_intentos, fecha_limite FROM reto
            WHERE destinatario = ? AND estado = 'PENDIENTE'
              AND fecha_limite >= date('now', 'localtime')
            ORDER BY fecha_limite
            LIMIT 20 OFFSET 0""";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getInt("id") + " de " + rs.getString("creador")
                        + ", " + rs.getInt("max_intentos") + " intentos, hasta " + rs.getString("fecha_limite"));
                }
            }
        }
    }

    //EJEMPLO: Guardar datos en la BD
    static int guardarResultado(Connection con, int idReto, int intentos, boolean ganado) throws SQLException {
        String sql = """
            UPDATE reto SET estado = 'FINALIZADO', intentos_usados = ?, ganado = ?,
                   fecha_fin = datetime('now', 'localtime')
            WHERE id = ? AND estado = 'ACEPTADO'""";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, intentos);
            ps.setBoolean(2, ganado);
            ps.setInt(3, idReto);
            return ps.executeUpdate();
        }
    }

    //EJEMPLO: Modificar datos de la BD
    static void cambiarEstado(Connection con, int idReto, String estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE reto SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado);
            ps.setInt(2, idReto);
            ps.executeUpdate();
        }
    }

    //EJEMPLO: Modificar datos de la BD
    static void caducarRetos(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("""
                UPDATE reto SET estado = 'CADUCADO'
                WHERE estado IN ('PENDIENTE', 'ACEPTADO')
                  AND fecha_limite < date('now', 'localtime')""");
        }
    }

    //COMPROBAR: que tablas existen y que hay dentro de reto
    static void mostrarBD(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type = 'table'")) {
                while (rs.next()) {
                    System.out.println("Tabla: " + rs.getString("name"));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT id, creador, destinatario, estado FROM reto")) {
                while (rs.next()) {
                    System.out.println("Reto " + rs.getInt("id") + ": " + rs.getString("creador")
                        + " -> " + rs.getString("destinatario") + " (" + rs.getString("estado") + ")");
                }
            }
        }
    }

    //PRUEBA
    public static void main(String[] args) throws SQLException {
        BaseDatos.inicializar();

        try (Connection con = BaseDatos.conectar()) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate("INSERT OR IGNORE INTO usuario VALUES ('ana'), ('jon')");
            }
            int id = crearReto(con, "ana", "jon", "xxxx", 6, "2026-12-31");
            caducarRetos(con);
            listarPendientes(con, "jon");
            cambiarEstado(con, id, "ACEPTADO");
            System.out.println("filas guardadas: " + guardarResultado(con, id, 3, true));
            mostrarBD(con);
        }
    }
}