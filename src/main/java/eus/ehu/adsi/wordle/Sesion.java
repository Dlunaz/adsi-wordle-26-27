package eus.ehu.adsi.wordle;

// Usuario identificado en la aplicación. Solo hay uno a la vez, por eso es estática
public class Sesion {

    private static Integer idUsuario; // null = invitado
    private static String nombreUsuario;
    private static boolean admin;
    private static Integer idCambioPendiente;

    private Sesion() {
    }

    // La llama el login cuando usuario y contraseña son correctos
    public static void iniciar(int id, String nombre, boolean esAdmin) {
        idUsuario = id;
        nombreUsuario = nombre;
        admin = esAdmin;
        idCambioPendiente = null;
    }

    public static void cerrar() {
        idUsuario = null;
        nombreUsuario = null;
        admin = false;
        idCambioPendiente = null;
    }

    public static void prepararCambio(int id) {
        cerrar();
        idCambioPendiente = id;
    }

    public static Integer getIdCambioPendiente() {
        return idCambioPendiente;
    }

    public static boolean estaIdentificado() {
        return idUsuario != null;
    }

    // Comprobar antes estaIdentificado()
    public static int getIdUsuario() {
        if (idUsuario == null) {
            throw new IllegalStateException("No hay ningún usuario identificado");
        }
        return idUsuario;
    }

    public static String getNombreUsuario() {
        return nombreUsuario;
    }

    public static boolean esAdmin() {
        return admin;
    }
}
