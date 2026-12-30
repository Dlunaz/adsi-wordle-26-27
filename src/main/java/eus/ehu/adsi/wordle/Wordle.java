package eus.ehu.adsi.wordle;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.gestores.GestorRetos;
import com.google.gson.JsonArray;
import eus.ehu.adsi.wordle.gestores.GestorLogros;
import eus.ehu.adsi.wordle.gestores.GestorPartida;
import eus.ehu.adsi.wordle.gestores.GestorRankings;
import eus.ehu.adsi.wordle.interfaz.Estilo;
import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;
import eus.ehu.adsi.wordle.gestores.GestorDiaria;
import eus.ehu.adsi.wordle.gestores.GestorPalabra;
import eus.ehu.adsi.wordle.gestores.GestorPartida;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import eus.ehu.adsi.wordle.gestores.GestorUsuarios;

// TODO: revisar los tipos Object usados como sustituto de JSON y los parámetros sin tipo del diagrama.
// TODO: plantearse alinear el retorno de rankings/estadísticas con el JSON del documento de comunicación
// ({codigo, ...}), usar claves cerradas para "orden" y, si se adopta JSON, DTO/records con Gson en vez de List<Map>.
public class Wordle {

    private final GestorRankings gestorRankings = new GestorRankings();
    private final GestorPartida gestorPartida = new GestorPartida();

    public Wordle() {
    }

    // Arranque de la aplicación
    public static void main(String[] args) throws SQLException {
        // Inicializa la base de datos
// System.setProperty("wordle.correoPruebas", "true"); // Línea clave para la simulación de envío de correos en pruebas.
        BaseDatos.inicializar();
        //Sesion.iniciar(999, "prueba", false);
        //try (var con = BaseDatos.conectar(); var st = con.createStatement()) {
        //st.executeUpdate("DELETE FROM Partida WHERE id = 999");
        //} 

        //------------PROBANDO-----------
        // Swing exige crear y modificar la interfaz desde su propio hilo: invokeLater se lo encarga a él.
        // Primero se aplica el estilo (colores y fuentes), después se crea la ventana y se muestra.
        SwingUtilities.invokeLater(() -> {
            Estilo.aplicar();
            new VentanaPrincipal(new Wordle()).setVisible(true);
        });
    }

    public String obtenerPalabra() {
        return gestorPartida.obtenerPalabra();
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
        return gestorPartida.obtenerPalabra7letras();
    }

    public Object jugarPartida(String palabra, String intento) {
        return gestorPartida.comprobarPalabra(palabra, intento);
    }

    public void inicializarTimer() {
    }

    public void guardarPartida(String palabra, String modoDeJuego, int idUsuario, Boolean ganada,
            String resumenIntentos) throws SQLException {
        gestorPartida.guardarPartida(palabra, modoDeJuego, idUsuario, ganada, resumenIntentos);
        if (ganada != null) {
            comprobarLogrosConseguidos();
        }
    }

    public void guardarPartida(int idPartida, String palabra, String modoDeJuego, int idUsuario,
            Boolean ganada, String resumenIntentos) throws SQLException {
        gestorPartida.guardarPartida(idPartida, palabra, modoDeJuego, idUsuario, ganada, resumenIntentos);
        if (ganada != null) {
            comprobarLogrosConseguidos();
        }
    }

    public void guardarPartidaExtra(int idUsuario, int idPartida, String palabra, String modoDeJuego,
            Boolean ganada, String resumenIntentos, Integer tiempoEmpleado, Integer rachaFinal,
            Double promedioIntentos) throws SQLException {
        gestorPartida.guardarPartidaExtra(idUsuario, idPartida, palabra, modoDeJuego, ganada, resumenIntentos,
                tiempoEmpleado, rachaFinal, promedioIntentos);
        if (ganada != null) {
            comprobarLogrosConseguidos();
        }
    }

    public JsonArray mostrarLogros() throws SQLException {
        return new GestorLogros().mostrarLogros();
    }

    public String[] mostrarUsuariosConLogro(String nombre) throws SQLException {
        return new GestorLogros().mostrarUsuarios(nombre);
    }

    public JsonArray mostrarLogrosPersonales(int id) throws SQLException {
        return new GestorLogros().mostrarLogrosPersonales(id);
    }

    public void comprobarLogrosConseguidos() throws SQLException {
        new GestorLogros().comprobarLogrosConseguidos();
    }

    public Object comprobarDiaria(int idUsuario) throws SQLException {
        return new GestorDiaria().comprobarVictoria(idUsuario);
    }

    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) {
        return gestorPartida.crearPartida(palabra, idUsuario, modoDeJuego);
    }



    public void fijarDiaDeJuego() {
        GestorDiaria.diaDeJuego = java.time.LocalDate.now();
    }

    public String obtenerResumen(int idUsuario) throws SQLException {
        return new GestorPartida().obtener(idUsuario);
    }

    public void guardarPartidaDiaria(String palabra, String modoDeJuego, int idUsuario, Boolean ganada,
        String resumenIntentos) throws SQLException {
         new GestorPartida().guardarPartida(palabra, modoDeJuego, idUsuario, ganada, resumenIntentos);
         if (ganada != null) {
             comprobarLogrosConseguidos();
         }
        }

    public void calcularEstadisticasDiaria(Object json) {
    }

    public Object obtenerRankingGlobal(String orden) {
        return gestorRankings.obtenerRankingGlobal(orden);
    }

    public Object obtenerRankingPorModo(String tipoModo, String orden) {
        return gestorRankings.obtenerRankingPorModo(tipoModo, orden);
    }

    public Object obtenerEstadisticasDetalladas(int idUsuario, String tipoModo) {
        return gestorRankings.obtenerEstadisticasDetalladas(idUsuario, tipoModo);
    }

    public Object obtenerInfoResumen(int idUsuario, int idPartida) {
        return gestorPartida.obtenerInfoPartida(idUsuario, idPartida);
    }

    public int obtenerInfoResumenInfinito(int idUsuario, int idPartida) {
        return gestorPartida.obtenerInfoInfinito(idUsuario, idPartida);
    }

    public int identificar(String username, String pwd) {

        Sesion.cerrar();

        GestorUsuarios gestor = new GestorUsuarios();

        JsonObject datosLogin =
                gestor.obtenerDatosIdentificacion(username, pwd);

        int codigo = datosLogin.get("codigo").getAsInt();

        if (codigo == 1 || codigo == 2) {

            Sesion.iniciar(
                    datosLogin.get("idUsuario").getAsInt(),
                    username,
                    datosLogin.get("admin").getAsBoolean()
            );

        } else if (codigo == 3) {

            Sesion.prepararCambio(
                    datosLogin.get("idUsuario").getAsInt()
            );
        }

        return codigo;
    }

    public int recordarContrasena(String mail) {

        GestorUsuarios gestor = new GestorUsuarios();

        JsonObject resultado = gestor.recordarContrasena(mail);

        System.out.println("Resultado de recuperación: " + resultado);

        if (resultado.get("errorTecnico").getAsBoolean()) {
            return 0;
        }

        return 1;
    }

    public int registrarUsuario(String username, String mail, String nombre, String apellidos, String pwd) {

        if (Sesion.estaIdentificado()) {
            return 0;
        }

        GestorUsuarios gestor = new GestorUsuarios();

        JsonObject resultado = gestor.registrarUsuario(
                username, mail, nombre, apellidos, pwd);

        int codigo = resultado.get("codigo").getAsInt();

        if (codigo == 1) {

            Sesion.iniciar(
                    resultado.get("id").getAsInt(),
                    username.trim(),
                    false
            );
        }

        return codigo;
    }

    public int cambiarContrasenaTemporal(int idUsuario, String pwdNueva) {

        Integer pendiente = Sesion.getIdCambioPendiente();

        if (pendiente == null || pendiente != idUsuario) {
            return 0;
        }

        GestorUsuarios gestor = new GestorUsuarios();

        int codigo = gestor.cambiarContrasenaTemporal(idUsuario, pwdNueva);

        if (codigo == 1) {
            Sesion.cerrar();
        }

        return codigo;
    }

    public JsonObject obtenerPerfil(int idUsuario) {

        // Comprobar que el usuario está consultando su propio perfil

        if (!Sesion.estaIdentificado()
                || Sesion.getIdUsuario() != idUsuario) {

            JsonObject resultado = new JsonObject();
            resultado.addProperty("codigo", 0);
            return resultado;
        }

        GestorUsuarios gestor = new GestorUsuarios();

        return gestor.obtenerPerfil(idUsuario);
    }

    public int cambiarContrasena(int idUsuario, String pwdActual, String pwdNueva) {

        if (!Sesion.estaIdentificado()
                || Sesion.getIdUsuario() != idUsuario) {

            return 0;
        }

        GestorUsuarios gestor = new GestorUsuarios();

        return gestor.cambiarContrasena(idUsuario, pwdActual, pwdNueva);
    }

    public int modificarDatosPersonales(int idUsuario, String username, String mail, String nombre, String apellidos) {

        if (!Sesion.estaIdentificado()
                || Sesion.getIdUsuario() != idUsuario) {

            return 0;
        }

        GestorUsuarios gestor = new GestorUsuarios();

        int codigo = gestor.modificarDatosPersonales(
                idUsuario, username, mail, nombre, apellidos);

        if (codigo == 1) {

            // Actualizar el nombre de usuario sin cambiar el id ni el rol

            Sesion.iniciar(idUsuario, username.trim(), Sesion.esAdmin());
        }

        return codigo;
    }

    public JsonObject obtenerUsuarios() {

            if (!Sesion.estaIdentificado() || !Sesion.esAdmin()) {

                JsonObject resultado = new JsonObject();
                resultado.addProperty("codigo", 0);
                resultado.add("usuarios", new JsonArray());

                return resultado;
            }

            GestorUsuarios gestor = new GestorUsuarios();

            return gestor.obtenerUsuarios();
        }

        public int desactivarUsuario(int idObjetivo) {

        if (!Sesion.estaIdentificado() || !Sesion.esAdmin()) {
            return 0;
        }

        GestorUsuarios gestor = new GestorUsuarios();

        return gestor.desactivarUsuario(idObjetivo);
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
