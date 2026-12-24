package eus.ehu.adsi.wordle;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.gestores.GestorRetos;
import eus.ehu.adsi.wordle.interfaz.Estilo;
import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;

// TODO: revisar los tipos Object usados como sustituto de JSON y los parámetros sin tipo del diagrama.
public class Wordle {

    public Wordle() {
    }

    // Arranque de la aplicación
    public static void main(String[] args) throws SQLException {
        // Inicializa la base de datos
        BaseDatos.inicializar();

        //------------PROBANDO-----------
        try (var con = BaseDatos.conectar(); var st = con.createStatement()) {
            st.executeUpdate("INSERT OR IGNORE INTO Usuario (id, nombreusuario, mail, contraseña) "
                    + "VALUES (1, 'dani', 'dani@ejemplo.com', '123'), (2, 'oskar', 'oskar@ejemplo.com', '123')");
            st.executeUpdate("INSERT OR IGNORE INTO Palabra VALUES ('PERRO', 5), ('CLAVE', 5)");
        }
        Sesion.iniciar(2, "jon", false);

        // Swing exige crear y modificar la interfaz desde su propio hilo: invokeLater se lo encarga a él.
        // Primero se aplica el estilo (colores y fuentes), después se crea la ventana y se muestra.
        SwingUtilities.invokeLater(() -> {
            Estilo.aplicar();
            new VentanaPrincipal(new Wordle()).setVisible(true);
        });
    }

    public String obtenerPalabra() {
        return null;
    }

    public String obtenerPalabraDiaria() {
        return null;
    }

    public String obtenerPalabra7letras() {
        return null;
    }

    public Object jugarPartida(String palabra, String intento) {
        return null;
    }

    public void inicializarTimer() {
    }

    public int guardarPartida(String palabra, String modoDeJuego, int idUsuario, boolean ganada) {
        return 0;
    }

    public Object mostrarLogros() {
        return null;
    }

    public String[] mostrarUsuariosConLogro(String nombre) {
        return null;
    }

    public Object mostrarLogrosPersonales(int id) {
        return null;
    }

    public Object comprobarLogrosConseguidos(int id) {
        return null;
    }

    public Object comprobarDiaria(int idUsuario) {
        return null;
    }

    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) {
        return 0;
    }

    public int[][] obtenerResumen(int idUsuario) {
        return null;
    }

    public void guardarPartidaDiaria(String palabra, String modoDeJuego, int idUsuario, boolean ganada,
            String resumenIntentos) {
    }

    public void datosEstadisticasDiarias(int idUsuario) {
    }

    public void calcularEstadisticasDiaria(Object json) {
    }

    public Object obtenerRankingGlobal(String orden) {
        return null;
    }

    public Object obtenerRankingPorModo(String tipoModo, String orden) {
        return null;
    }

    public Object obtenerEstadisticasDetalladas(int idUsuario, String tipoModo) {
        return null;
    }

    public Object obtenerInfoResumen(int idUsuario, int idPartida) {
        return null;
    }

    public int obtenerInfoResumenInfinito(int idUsuario, int idPartida) {
        return 0;
    }

    public int identificar(String username, String pwd) {
        return 0;
    }

    public int recordarContrasena(String mail) {
        return 0;
    }

    public int registrarUsuario(String username, String mail, String nombre, String apellidos, String pwd) {
        return 0;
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

    // ---------- Funcionalidad 4: retos (la explicación de cada método está en GestorRetos) ----------

    public void crearReto(int idCreador, String destinatario, String palabra, int nMaxIntentos,
            String fechaLimite) throws SQLException {
        new GestorRetos().crearReto(idCreador, destinatario, palabra, nMaxIntentos, fechaLimite);
    }

    public JsonObject consultarRetosPendientes(int idUsuario, int pagina) throws SQLException {
        return new GestorRetos().consultarRetosPendientes(idUsuario, pagina);
    }

    public void responderReto(JsonObject reto, boolean aceptar) throws SQLException {
        new GestorRetos().responderReto(reto, aceptar);
    }

    public JsonObject jugarIntentoReto(JsonObject reto, String intento) throws SQLException {
        return new GestorRetos().jugarIntento(reto, intento);
    }

    public JsonObject consultarPartidaReto(JsonObject reto) throws SQLException {
        return new GestorRetos().consultarPartida(reto);
    }

    public JsonObject consultarRetosFinalizados(int idUsuario) throws SQLException {
        return new GestorRetos().consultarRetosFinalizados(idUsuario);
    }

    public JsonObject consultarResultados(JsonObject reto, int idUsuario) throws SQLException {
        return new GestorRetos().consultarResultados(reto, idUsuario);
    }
}
