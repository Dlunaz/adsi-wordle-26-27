package eus.ehu.adsi.wordle.gestores;

import java.sql.*;
import java.security.*;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.google.gson.JsonObject;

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

    public Object recordarContrasena(String mail) {
        return null;
    }

    public Object registrarUsuario(String username, String mail, String nombre, String apellidos, String pwd) {
        return null;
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

    public Object obtenerPerfil(int idUsuario) {
        return null;
    }

    public int cambiarContrasena(int idUsuario, String pwdActual, String pwdNueva) {
        return 0;
    }

    public int modificarDatosPersonales(int idUsuario, String username, String mail, String nombre,
            String apellidos) {
        return 0;
    }

    public Object obtenerUsuarios() {
        return null;
    }

    public int desactivarUsuario(int idObjetivo) {
        return 0;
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
}