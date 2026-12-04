package eus.ehu.adsi.wordle.gestores;

public class GestorUsuarios {

    public GestorUsuarios() {
    }

    public Object obtenerDatosIdentificacion(String username, String pwd) {
        return null;
    }

    public Object recordarContrasena(String mail) {
        return null;
    }

    public Object registrarUsuario(String username, String mail, String nombre, String apellidos, String pwd) {
        return null;
    }

    public int cambiarContrasenaTemporal(int idUsuario, String pwdNueva) {
        return 0;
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
        return false;
    }

    private String hashSeguro(String pwd) {
        return null;
    }
}
