package eus.ehu.adsi.wordle;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import eus.ehu.adsi.wordle.interfaz.Estilo;
import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;
import eus.ehu.adsi.wordle.gestores.GestorDiaria;
import eus.ehu.adsi.wordle.gestores.GestorPalabra;
import eus.ehu.adsi.wordle.gestores.GestorPartida;

// TODO: revisar los tipos Object usados como sustituto de JSON y los parámetros sin tipo del diagrama.
public class Wordle {

    public Wordle() {
    }

    // Arranque de la aplicación
    public static void main(String[] args) throws SQLException {
        // Inicializa la base de datos
        BaseDatos.inicializar();
        //Sesion.iniciar(999, "prueba", false);
        //try (var con = BaseDatos.conectar(); var st = con.createStatement()) {
        //st.executeUpdate("DELETE FROM Partida WHERE id = 999");
        //} 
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

    public String obtenerPalabraDiaria() throws SQLException {
        return new GestorDiaria().obtPalabraDiaria();
    }

    public java.util.List<String[]> datosEstadisticasDiarias(int idUsuario) throws SQLException {
    return new GestorPartida().buscarPartidasUsuario(idUsuario);
}

// Devuelve {total, ganadas, perdidas}
public int[] calcularEstadisticasDiaria(java.util.List<String[]> partidas) {
    int ganadas = 0;
    for (String[] p : partidas) {
        if (p[1].equals("1")) {
            ganadas++;
        }
    }
    return new int[] { partidas.size(), ganadas, partidas.size() - ganadas };
}

    public String obtenerPalabra7letras() {
        return null;
    }

    public GestorPalabra.Color[] jugarPartida(String palabra, String intento) throws SQLException {
    return new GestorPartida().comprobarPalabra(palabra, intento);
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

    public Object comprobarDiaria(int idUsuario) throws SQLException {
        return new GestorDiaria().comprobarVictoria(idUsuario);
    }




    public void fijarDiaDeJuego() {
        GestorDiaria.diaDeJuego = java.time.LocalDate.now();
    }

    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) throws SQLException {
        return new GestorPartida().crearPartida(palabra, idUsuario, modoDeJuego);
    }

    public String obtenerResumen(int idUsuario) throws SQLException {
        return new GestorPartida().obtener(idUsuario);
    }

    public void guardarPartidaDiaria(String palabra, String modoDeJuego, int idUsuario, Boolean ganada,
        String resumenIntentos) throws SQLException {
         new GestorPartida().guardarPartida(palabra, modoDeJuego, idUsuario, ganada, resumenIntentos);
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

    public void crearReto(int idCreador, String destinatario, String palabra, int nMaxIntentos,
            String fechaLimite) {
    }

    public Object consultarRetosPendientes(int idUsuario, int pagina) {
        return null;
    }

    public void responderReto(Object reto, boolean aceptar) {
    }

    public Object consultarRetosFinalizados(int idUsuario) {
        return null;
    }

    public Object consultarResultados(Object reto, int idUsuario) {
        return null;
    }
}
