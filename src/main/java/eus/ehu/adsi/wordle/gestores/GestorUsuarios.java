package eus.ehu.adsi.wordle.gestores;

import java.sql.*;
import java.security.*;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import eus.ehu.adsi.wordle.Sesion;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorUsuarios {

    public GestorUsuarios() {
    }

    public JsonObject obtenerDatosIdentificacion(String username, String pwd) {

        JsonObject datosLogin = new JsonObject();
        datosLogin.addProperty("codigo", 0);

        if (username == null || username.isBlank()
                || pwd == null || pwd.isEmpty()) {
            return datosLogin;
        }

        String sql = """
            SELECT id, contraseña, admin, activo, debeCambiarContraseña
            FROM Usuario
            WHERE nombreusuario = ?""";

        try (Connection con = BaseDatos.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    // Comprobar la contraseña
                    if (!verificarHash(pwd, rs.getString("contraseña"))) {
                        return datosLogin;
                    }

                    // Comprobar si la cuenta está activa
                    if (!rs.getBoolean("activo")) {
                        datosLogin.addProperty("codigo", 4);
                        return datosLogin;
                    }

                    boolean admin = rs.getBoolean("admin");
                    boolean temporal = rs.getBoolean("debeCambiarContraseña");

                    int codigo;

                    if (temporal) {
                        codigo = 3;
                    } else if (admin) {
                        codigo = 2;
                    } else {
                        codigo = 1;
                    }

                    datosLogin.addProperty("codigo", codigo);
                    datosLogin.addProperty("idUsuario", rs.getInt("id"));
                    datosLogin.addProperty("admin", admin);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al identificar: " + e.getMessage());

            datosLogin = new JsonObject();
            datosLogin.addProperty("codigo", 0);
        }

        return datosLogin;
    }

    public JsonObject recordarContrasena(String mail) {

        JsonObject resultado = new JsonObject();
        resultado.addProperty("correoEnviado", false);
        resultado.addProperty("errorTecnico", false);

        if (mail == null || mail.isBlank()) {
            return resultado;
        }

        try (Connection con = BaseDatos.conectar()) {

            con.setAutoCommit(false);

            try {

                // Buscar el usuario por su correo electrónico

                String sql = """
                    SELECT id, activo, contraseña
                    FROM Usuario
                    WHERE mail = ?""";

                int idUsuario;
                String hashActual;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, mail);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next() || !rs.getBoolean("activo")) {
                            con.rollback();
                            return resultado;
                        }

                        idUsuario = rs.getInt("id");
                        hashActual = rs.getString("contraseña");

                        // Comprobar que el correo no corresponde a varias cuentas

                        if (rs.next()) {
                            con.rollback();
                            return resultado;
                        }
                    }
                }

                // Generar una contraseña temporal aleatoria

                byte[] aleatorio = new byte[16];
                new SecureRandom().nextBytes(aleatorio);

                String pwdTemporal = Base64.getUrlEncoder()
                        .withoutPadding().encodeToString(aleatorio);

                String hashTemporal = hashSeguro(pwdTemporal);

                // Guardar la contraseña actual en el historial

                sql = """
                    INSERT INTO ContraseñaAntigua
                        (fechaCambio, idUsuario, contraseña)
                    VALUES (datetime('now', 'localtime'), ?, ?)""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);
                    ps.setString(2, hashActual);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo guardar el historial");
                    }
                }

                // Actualizar la contraseña temporal

                sql = """
                    UPDATE Usuario
                    SET contraseña = ?, debeCambiarContraseña = 1
                    WHERE id = ? AND activo = 1 AND contraseña = ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, hashTemporal);
                    ps.setInt(2, idUsuario);
                    ps.setString(3, hashActual);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar la contraseña");
                    }
                }

                // Enviar el correo con la contraseña temporal

                if (!enviarContrasenaTemporal(mail, pwdTemporal)) {

                    con.rollback();

                    resultado.addProperty("errorTecnico", true);

                    return resultado;
                }

                // Confirmar las operaciones

                con.commit();

                resultado.addProperty("correoEnviado", true);

            } catch (SQLException | IllegalStateException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException | IllegalStateException e) {

            System.err.println(
                    "Error al recuperar la contraseña: " + e.getMessage());

            resultado.addProperty("correoEnviado", false);
            resultado.addProperty("errorTecnico", true);
        }

        return resultado;
    }

    public JsonObject registrarUsuario(String username, String mail, String nombre, String apellidos, String pwd) {

        JsonObject resultado = new JsonObject();
        resultado.addProperty("codigo", 0);

        // Comprobar que los datos son válidos

        if (username == null || username.isBlank()
                || mail == null || !mail.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || nombre == null || nombre.isBlank()
                || apellidos == null || apellidos.isBlank()
                || pwd == null || pwd.isBlank()) {

            return resultado;
        }

        username = username.trim();
        mail = mail.trim();
        nombre = nombre.trim();
        apellidos = apellidos.trim();

        try (Connection con = BaseDatos.conectar()) {

            con.setAutoCommit(false);

            try {

                // Comprobar si el nombre de usuario ya existe

                String sql = """
                    SELECT id FROM Usuario
                    WHERE nombreusuario = ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            con.rollback();
                            resultado.addProperty("codigo", 2);

                            return resultado;
                        }
                    }
                }

                // Comprobar si el correo electrónico ya existe

                sql = """
                    SELECT id FROM Usuario
                    WHERE mail = ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, mail);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            con.rollback();
                            resultado.addProperty("codigo", 3);

                            return resultado;
                        }
                    }
                }

                // Generar el hash de la contraseña

                String hashPwd = hashSeguro(pwd);

                // Crear el nuevo usuario

                sql = """
                    INSERT INTO Usuario
                        (nombreusuario, mail, nombre, apellidos, contraseña,
                        admin, activo, debeCambiarContraseña, rachaAct, rachaMax)
                    VALUES (?, ?, ?, ?, ?, 0, 1, 0, 0, 0)""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);
                    ps.setString(2, mail);
                    ps.setString(3, nombre);
                    ps.setString(4, apellidos);
                    ps.setString(5, hashPwd);

                    if (ps.executeUpdate() != 1) {

                        throw new SQLException(
                                "No se pudo registrar el usuario");
                    }
                }

                // Recuperar el identificador generado

                sql = """
                    SELECT id FROM Usuario
                    WHERE nombreusuario = ?""";

                int idNuevo;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                    "No se pudo recuperar el id del usuario");
                        }

                        idNuevo = rs.getInt("id");
                    }
                }

                // Confirmar el registro

                con.commit();

                resultado.addProperty("codigo", 1);
                resultado.addProperty("id", idNuevo);

            } catch (SQLException | IllegalStateException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException | IllegalStateException e) {

            System.err.println(
                    "Error al registrar el usuario: " + e.getMessage());

            resultado = new JsonObject();
            resultado.addProperty("codigo", 0);
        }

        return resultado;
    }

    public int cambiarContrasenaTemporal(int idUsuario, String pwdNueva) {

        if (pwdNueva == null || pwdNueva.isBlank()) {
            return 0;
        }

        try (Connection con = BaseDatos.conectar()) {

            con.setAutoCommit(false);

            try {
                // Obtener la contraseña temporal

                String sql = """
                    SELECT contraseña FROM Usuario
                    WHERE id = ? AND activo = 1
                    AND debeCambiarContraseña = 1""";

                String hashTemporal;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return 0;
                        }

                        hashTemporal = rs.getString("contraseña");
                    }
                }

                // Comprobar que la nueva contraseña no es la temporal

                if (verificarHash(pwdNueva, hashTemporal)) {
                    con.rollback();
                    return 0;
                }

                // Comprobar el historial de contraseñas

                sql = """
                    SELECT contraseña FROM ContraseñaAntigua
                    WHERE idUsuario = ?
                    ORDER BY fechaCambio DESC""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            if (verificarHash(pwdNueva,
                                    rs.getString("contraseña"))) {

                                con.rollback();
                                return 0;
                            }
                        }
                    }
                }

                // Generar el hash de la nueva contraseña

                String hashNueva = hashSeguro(pwdNueva);

                // Guardar la contraseña temporal en el historial

                sql = """
                    INSERT INTO ContraseñaAntigua
                        (fechaCambio, idUsuario, contraseña)
                    VALUES (datetime('now', 'localtime'), ?, ?)""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);
                    ps.setString(2, hashTemporal);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                // Actualizar la contraseña del usuario

                sql = """
                    UPDATE Usuario
                    SET contraseña = ?, debeCambiarContraseña = 0
                    WHERE id = ? AND activo = 1
                    AND debeCambiarContraseña = 1
                    AND contraseña = ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, hashNueva);
                    ps.setInt(2, idUsuario);
                    ps.setString(3, hashTemporal);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                // Confirmar las operaciones

                con.commit();
                return 1;

            } catch (SQLException | IllegalStateException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException | IllegalStateException e) {
            System.err.println("Error al cambiar la contraseña: " + e.getMessage());
            return 0;
        }
    }

    public JsonObject obtenerPerfil(int idUsuario) {

        JsonObject datosPerfil = new JsonObject();
        datosPerfil.addProperty("codigo", 0);

        String sql = """
            SELECT u.id, u.nombreusuario, u.mail,
                COALESCE(u.nombre, '') AS nombre,
                COALESCE(u.apellidos, '') AS apellidos,
                u.rachaAct, u.rachaMax,
                (SELECT COUNT(*) FROM Partida p
                    WHERE p.id = u.id AND p.ganada IN (0, 1)) AS partidasJugadas,
                (SELECT COUNT(*) FROM Partida p
                    WHERE p.id = u.id AND p.ganada = 1) AS partidasGanadas
            FROM Usuario u
            WHERE u.id = ? AND u.activo = 1""";

        try (Connection con = BaseDatos.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int partidasJugadas = rs.getInt("partidasJugadas");
                    int partidasGanadas = rs.getInt("partidasGanadas");

                    // Calcular el porcentaje de victorias

                    double pctVictorias = 0.0;

                    if (partidasJugadas > 0) {
                        pctVictorias = 100.0 * partidasGanadas / partidasJugadas;
                    }

                    // Recuperar los datos personales

                    datosPerfil.addProperty("id", rs.getInt("id"));
                    datosPerfil.addProperty("username", rs.getString("nombreusuario"));
                    datosPerfil.addProperty("mail", rs.getString("mail"));
                    datosPerfil.addProperty("nombre", rs.getString("nombre"));
                    datosPerfil.addProperty("apellidos", rs.getString("apellidos"));

                    // Recuperar las estadísticas personales

                    datosPerfil.addProperty("partidasJugadas", partidasJugadas);
                    datosPerfil.addProperty("partidasGanadas", partidasGanadas);
                    datosPerfil.addProperty("rachaActual", rs.getInt("rachaAct"));
                    datosPerfil.addProperty("rachaMaxima", rs.getInt("rachaMax"));
                    datosPerfil.addProperty("pctVictorias", pctVictorias);

                    datosPerfil.addProperty("codigo", 1);
                }
            }

        } catch (SQLException e) {

            System.err.println("Error al consultar el perfil: " + e.getMessage());

            datosPerfil = new JsonObject();
            datosPerfil.addProperty("codigo", 0);
        }

        return datosPerfil;
    }

    public int cambiarContrasena(int idUsuario, String pwdActual, String pwdNueva) {

        if (pwdNueva == null || pwdNueva.isBlank()) {
            return 0;
        }

        try (Connection con = BaseDatos.conectar()) {

            con.setAutoCommit(false);

            try {

                // Recuperar la contraseña actual y comprobar la cuenta

                String sql = """
                    SELECT contraseña, activo, debeCambiarContraseña
                    FROM Usuario
                    WHERE id = ?""";

                String hashActual;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next() || !rs.getBoolean("activo")
                                || rs.getBoolean("debeCambiarContraseña")) {

                            con.rollback();
                            return 0;
                        }

                        hashActual = rs.getString("contraseña");
                    }
                }

                // Comprobar la contraseña actual

                if (!verificarHash(pwdActual, hashActual)) {
                    con.rollback();
                    return 2;
                }

                // La nueva contraseña no puede ser igual a la actual

                if (verificarHash(pwdNueva, hashActual)) {
                    con.rollback();
                    return 3;
                }

                // Comprobar las contraseñas utilizadas anteriormente

                sql = """
                    SELECT contraseña FROM ContraseñaAntigua
                    WHERE idUsuario = ?
                    ORDER BY fechaCambio DESC""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            if (verificarHash(pwdNueva,
                                    rs.getString("contraseña"))) {

                                con.rollback();
                                return 4;
                            }
                        }
                    }
                }

                // Generar el hash de la nueva contraseña

                String hashNueva = hashSeguro(pwdNueva);

                // Guardar el hash actual en el historial

                sql = """
                    INSERT INTO ContraseñaAntigua
                        (fechaCambio, idUsuario, contraseña)
                    VALUES (datetime('now', 'localtime'), ?, ?)""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idUsuario);
                    ps.setString(2, hashActual);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                // Actualizar la contraseña del usuario

                sql = """
                    UPDATE Usuario
                    SET contraseña = ?, debeCambiarContraseña = 0
                    WHERE id = ? AND activo = 1
                    AND debeCambiarContraseña = 0
                    AND contraseña = ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, hashNueva);
                    ps.setInt(2, idUsuario);
                    ps.setString(3, hashActual);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                // Confirmar las dos escrituras

                con.commit();
                return 1;

            } catch (SQLException | IllegalStateException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException | IllegalStateException e) {

            System.err.println("Error al cambiar la contraseña: " + e.getMessage());
            return 0;
        }
    }

    public int modificarDatosPersonales(int idUsuario, String username, String mail, String nombre, String apellidos) {

        // Aplicar las mismas validaciones que en Registrarse

        if (username == null || username.isBlank()
                || mail == null || !mail.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || nombre == null || nombre.isBlank()
                || apellidos == null || apellidos.isBlank()) {

            return 0;
        }

        username = username.trim();
        mail = mail.trim();
        nombre = nombre.trim();
        apellidos = apellidos.trim();

        try (Connection con = BaseDatos.conectar()) {

            con.setAutoCommit(false);

            try {

                // Comprobar si el nombre de usuario pertenece a otra cuenta

                String sql = """
                    SELECT id FROM Usuario
                    WHERE nombreusuario = ? AND id <> ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);
                    ps.setInt(2, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            con.rollback();
                            return 2;
                        }
                    }
                }

                // Comprobar si el correo pertenece a otra cuenta

                sql = """
                    SELECT id FROM Usuario
                    WHERE mail = ? AND id <> ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, mail);
                    ps.setInt(2, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            con.rollback();
                            return 3;
                        }
                    }
                }

                // Actualizar únicamente los datos personales

                sql = """
                    UPDATE Usuario
                    SET nombreusuario = ?, mail = ?, nombre = ?, apellidos = ?
                    WHERE id = ? AND activo = 1
                    AND debeCambiarContraseña = 0""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);
                    ps.setString(2, mail);
                    ps.setString(3, nombre);
                    ps.setString(4, apellidos);
                    ps.setInt(5, idUsuario);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                con.commit();
                return 1;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.err.println("Error al modificar los datos personales: " + e.getMessage());
            return 0;
        }
    }

    public JsonObject obtenerUsuarios() {

        JsonObject resultado = new JsonObject();
        JsonArray usuarios = new JsonArray();

        resultado.addProperty("codigo", 0);
        resultado.add("usuarios", usuarios);

        if (!Sesion.estaIdentificado() || !Sesion.esAdmin()) {
            return resultado;
        }

        // La lista solo se obtiene si la cuenta administradora sigue activa

        String sql = """
            SELECT id, nombreusuario, mail, admin, activo
            FROM Usuario
            WHERE EXISTS (
                SELECT 1 FROM Usuario
                WHERE id = ? AND admin = 1 AND activo = 1
                AND debeCambiarContraseña = 0
            )
            ORDER BY nombreusuario""";

        try (Connection con = BaseDatos.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Sesion.getIdUsuario());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    JsonObject usuario = new JsonObject();

                    usuario.addProperty("id", rs.getInt("id"));
                    usuario.addProperty("username", rs.getString("nombreusuario"));
                    usuario.addProperty("mail", rs.getString("mail"));
                    usuario.addProperty("admin", rs.getBoolean("admin"));
                    usuario.addProperty("activo", rs.getBoolean("activo"));

                    usuarios.add(usuario);
                }
            }

            // Si el administrador es válido, al menos estará su propia cuenta

            if (usuarios.size() > 0) {
                resultado.addProperty("codigo", 1);
            }

        } catch (SQLException e) {

            System.err.println("Error al obtener los usuarios: " + e.getMessage());

            resultado = new JsonObject();
            resultado.addProperty("codigo", 0);
            resultado.add("usuarios", new JsonArray());
        }

        return resultado;
    }

    public int desactivarUsuario(int idObjetivo) {

        if (!Sesion.estaIdentificado() || !Sesion.esAdmin()) {
            return 0;
        }

        try (Connection con = BaseDatos.conectar()) {

            con.setAutoCommit(false);

            try {

                // Comprobar que el administrador sigue teniendo permiso

                String sql = """
                    SELECT id FROM Usuario
                    WHERE id = ? AND admin = 1 AND activo = 1
                    AND debeCambiarContraseña = 0""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, Sesion.getIdUsuario());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return 0;
                        }
                    }
                }

                // Consultar el usuario que se quiere desactivar

                sql = """
                    SELECT admin, activo FROM Usuario
                    WHERE id = ?""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idObjetivo);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return 2;
                        }

                        if (rs.getBoolean("admin")) {
                            con.rollback();
                            return 3;
                        }

                        if (!rs.getBoolean("activo")) {
                            con.rollback();
                            return 4;
                        }
                    }
                }

                // Desactivar la cuenta sin eliminar sus datos

                sql = """
                    UPDATE Usuario
                    SET activo = 0
                    WHERE id = ? AND admin = 0 AND activo = 1""";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, idObjetivo);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                con.commit();
                return 1;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.err.println("Error al desactivar el usuario: " + e.getMessage());
            return 0;
        }
    }

    private boolean verificarHash(String pwd, String hash) {

        if (pwd == null || hash == null) {
            return false;
        }

        String[] partes = hash.split("\\$");

        if (partes.length != 4
                || !partes[0].equals("pbkdf2-sha256")
                || !partes[1].equals("600000")) {
            return false;
        }

        try {
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] hashGuardado = Base64.getDecoder().decode(partes[3]);

            if (sal.length != 16 || hashGuardado.length != 32) {
                return false;
            }

            PBEKeySpec spec = new PBEKeySpec(
                    pwd.toCharArray(), sal, 600000, 256);

            try {
                byte[] hashIntroducido = SecretKeyFactory
                        .getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec)
                        .getEncoded();

                return MessageDigest.isEqual(hashGuardado, hashIntroducido);

            } finally {
                spec.clearPassword();
            }

        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    private String hashSeguro(String pwd) {

        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);

        PBEKeySpec spec = new PBEKeySpec(
                pwd.toCharArray(), sal, 600000, 256);

        try {
            byte[] hash = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            return "pbkdf2-sha256$600000$"
                    + Base64.getEncoder().encodeToString(sal) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al generar el hash", e);
        } finally {
            spec.clearPassword();
        }
    }

    private boolean enviarContrasenaTemporal(String mail, String pwdTemporal) {
        
        // Envío simulado (muestra la contraseña temporal en la terminal)

        if (!Boolean.getBoolean("wordle.correoPruebas")
                || !mail.endsWith("@example.invalid")) {

            return false;
        }

        System.out.println("----- CORREO SIMULADO (PRUEBAS) -----");
        System.out.println("Destinatario: " + mail);
        System.out.println("Contraseña temporal: " + pwdTemporal);
        System.out.println("------------------------------------");

        return true;
    }
}