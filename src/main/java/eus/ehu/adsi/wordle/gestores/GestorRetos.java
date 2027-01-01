package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

// Funcionalidad 4: retos entre usuarios.
//
// Un reto se identifica por idCreador + idDestinatario + fechaHora (clave primaria de la tabla).
// Los métodos que reciben un "reto" esperan un JSON con esos tres campos, que es lo que devuelven
// consultarRetosPendientes y consultarRetosFinalizados.
//
// Vida de un reto: PENDIENTE -> ACEPTADO -> FINALIZADO, o bien PENDIENTE -> RECHAZADO.
// Un reto está caducado si no se ha terminado y su fecha límite ya ha pasado.
//
// Errores: IllegalArgumentException (datos mal introducidos) e IllegalStateException (el reto no está
// disponible) llevan un mensaje pensado para mostrárselo al usuario.
public class GestorRetos {

    public static final int MIN_INTENTOS = 1;
    public static final int MAX_INTENTOS = 10;
    public static final int RETOS_POR_PAGINA = 20;

    private static final String PENDIENTE = "PENDIENTE";
    public static final String ACEPTADO = "ACEPTADO"; // la pantalla lo usa para ofrecer continuar
    private static final String RECHAZADO = "RECHAZADO";
    private static final String FINALIZADO = "FINALIZADO";

    public GestorRetos() {
    }

    // ------------------------------- CREAR RETO -------------------------------

    // Comprueba los datos, guarda el reto y avisa al destinatario.
    // destinatario: nombre de usuario. fechaLimite: formato aaaa-mm-dd
    public void crearReto(int idCreador, String destinatario, String palabra, int nMaxIntentos, String fechaLimite) throws SQLException {
        
        // 1. Comprobamos que es posibe crear el reto
        comprobarDatos(idCreador, destinatario, palabra, nMaxIntentos, fechaLimite);
        // 2. 
        String nombre = limpiarNombre(destinatario);
        // 3. Guardamos el reto, normalizar -->
        JsonObject reto = guardarReto(idCreador, buscarUsuario(nombre), normalizar(palabra), nMaxIntentos, fechaLimite);
        //3. Notificamos al destinatario
        new GestorNotificaciones().notificarDestinatario(nombre, reto);
    }

    // Devuelve true si todo es correcto. Si no, lanza una excepción que indica qué dato está mal,
    // porque cada error tiene su propio mensaje (pruebas F4-01 a F4-06)
    public boolean comprobarDatos(int idCreador, String destinatario, String palabra, int nMaxIntentos, String fechaLimite) throws SQLException {

        // Lanzamos errores para cada caso

        if (estaVacio(destinatario) || estaVacio(palabra) || estaVacio(fechaLimite)) {
            throw new IllegalArgumentException("Debes rellenar todos los campos para poder crear el reto");
        }

        Integer idDestinatario = buscarUsuario(limpiarNombre(destinatario));
        if (idDestinatario == null) {
            throw new IllegalArgumentException("El destinatario introducido no existe");
        }

        if (idDestinatario == idCreador) {
            throw new IllegalArgumentException("El destinatario no es válido: no puedes retarte a ti mismo");
        }

        if (nMaxIntentos < MIN_INTENTOS || nMaxIntentos > MAX_INTENTOS) {
            throw new IllegalArgumentException("El número de intentos no es válido: debe estar entre "
                    + MIN_INTENTOS + " y " + MAX_INTENTOS);
        }

        if (!esFechaValida(fechaLimite)) {
            throw new IllegalArgumentException("La fecha es incorrecta");
        }

        if (!existePalabra(normalizar(palabra))) {
            throw new IllegalArgumentException("La palabra introducida no es una palabra válida");
        }

        return true;
    }

    // Inserta el reto como PENDIENTE, con la palabra cifrada, y devuelve los datos que lo identifican
    private JsonObject guardarReto(int idCreador, int idDestinatario, String palabra, int nMaxIntentos, String fechaLimite) throws SQLException {

        String fechaHora = LocalDateTime.now().toString(); // momento en que se crea
        
        String sql = """
                INSERT INTO Reto (idDestinatario, idCreador, FechaHora, numIntentosMax, longitudPalabra,
                                  palabra_cifrada, fecha_limite, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDestinatario);
            ps.setInt(2, idCreador);
            ps.setString(3, fechaHora);
            ps.setInt(4, nMaxIntentos);
            ps.setInt(5, palabra.length());
            ps.setString(6, CifradorPalabra.cifrar(palabra));
            ps.setString(7, fechaLimite);
            ps.setString(8, PENDIENTE);
            ps.executeUpdate();
        }

                JsonObject reto = new JsonObject();
                reto.addProperty("idCreador", idCreador);
                reto.addProperty("idDestinatario", idDestinatario);
                reto.addProperty("fechaHora", fechaHora);
                return reto;
            }

    // ----------------------- CONSULTAR RETOS PENDIENTES -----------------------

    // Retos recibidos por el usuario que no han caducado y están sin responder o a medio jugar,
    // del más nuevo al más antiguo.
    // Se devuelven de 20 en 20; la primera página es la 1. "total" cuenta los de todas las páginas
    public JsonObject consultarRetosPendientes(int idUsuario, int pagina) throws SQLException {
        
        String condicion = " WHERE r.idDestinatario = ? AND r.estado IN (?, ?) AND r.fecha_limite >= ?";
        String hoy = LocalDate.now().toString();

        try (Connection con = BaseDatos.conectar()) {
            int total;
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Reto r" + condicion)) {
                ps.setInt(1, idUsuario);
                ps.setString(2, PENDIENTE);
                ps.setString(3, ACEPTADO);
                ps.setString(4, hoy);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }

            String sql = """
                    SELECT r.idCreador, r.idDestinatario, r.FechaHora, r.numIntentosMax, r.longitudPalabra,
                           r.fecha_limite, r.estado, u.nombreusuario
                    FROM Reto r JOIN Usuario u ON u.id = r.idCreador
                    """ + condicion + " ORDER BY r.FechaHora DESC LIMIT ? OFFSET ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                ps.setString(2, PENDIENTE);
                ps.setString(3, ACEPTADO);
                ps.setString(4, hoy);
                ps.setInt(5, RETOS_POR_PAGINA);
                ps.setInt(6, (pagina - 1) * RETOS_POR_PAGINA); // retos de las páginas anteriores
                try (ResultSet rs = ps.executeQuery()) {
                    return construirJSON2(rs, total);
                }
            }
        }
    }

    // Convierte el resultado de la consulta en el JSON2 del diagrama. La palabra nunca se incluye
    private JsonObject construirJSON2(ResultSet rs, int total) throws SQLException {
        JsonArray retos = new JsonArray();
        while (rs.next()) {
            JsonObject reto = new JsonObject();
            reto.addProperty("idCreador", rs.getInt("idCreador"));
            reto.addProperty("idDestinatario", rs.getInt("idDestinatario"));
            reto.addProperty("fechaHora", rs.getString("FechaHora"));
            reto.addProperty("numIntentosMax", rs.getInt("numIntentosMax"));
            reto.addProperty("longitudPalabra", rs.getInt("longitudPalabra"));
            // Estos tres no están en el diagrama, pero la pantalla los necesita
            reto.addProperty("nombreCreador", rs.getString("nombreusuario"));
            reto.addProperty("fechaLimite", rs.getString("fecha_limite"));
            reto.addProperty("estado", rs.getString("estado"));
            retos.add(reto);
        }

        JsonObject json = new JsonObject();
        json.add("retosPendientes", retos);
        json.addProperty("total", total);
        return json;
    }

    // Acepta o rechaza un reto pendiente
    public void responderReto(JsonObject reto, boolean aceptar) throws SQLException {
        // Solo cambia si sigue pendiente y en fecha: puede haber caducado con la lista abierta (F4-09)
        String sql = """
                UPDATE Reto SET estado = ?
                WHERE idCreador = ? AND idDestinatario = ? AND FechaHora = ?
                  AND estado = ? AND fecha_limite >= ?
                """;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, aceptar ? ACEPTADO : RECHAZADO);
            ponerClave(ps, 2, reto);
            ps.setString(5, PENDIENTE);
            ps.setString(6, LocalDate.now().toString());
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("El reto ya no está disponible");
            }
        }
    }

    // --------------------------------- JUGAR ----------------------------------

    // Juega un intento, lo guarda y devuelve cómo queda la partida (ver consultarPartida).
    // Si es el último o acierta, el reto pasa a FINALIZADO
    public JsonObject jugarIntento(JsonObject reto, String intento) throws SQLException {
        String sql = """
                SELECT palabra_cifrada, resumenIntentos, numIntentosMax FROM Reto
                WHERE idCreador = ? AND idDestinatario = ? AND FechaHora = ? AND estado = ?
                """;
        String secreta;
        String resumen;
        int maximo;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ponerClave(ps, 1, reto);
            ps.setString(4, ACEPTADO);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("El reto ya no está disponible");
                }
                secreta = CifradorPalabra.descifrar(rs.getString("palabra_cifrada"));
                System.out.println("[DEBUG] Palabra secreta (RETO): " + secreta);
                resumen = rs.getString("resumenIntentos");
                maximo = rs.getInt("numIntentosMax");
            }
        }

        // Un intento no válido da error y no se gasta
        String palabra = normalizar(intento);
        if (palabra.length() != secreta.length()) {
            throw new IllegalArgumentException("La palabra debe tener " + secreta.length() + " letras");
        }
        if (!existePalabra(palabra)) {
            throw new IllegalArgumentException("Palabra no válida");
        }

        String nuevoResumen = estaVacio(resumen) ? palabra : resumen + "," + palabra;
        boolean acierto = palabra.equals(secreta);
        boolean terminado = acierto || contarIntentos(nuevoResumen) >= maximo;
        guardarIntentos(reto, nuevoResumen, terminado, acierto);
        return consultarPartida(reto);
    }

    // Estado de la partida de un reto aceptado:
    //   intentos: lista de { palabra, colores }, con una letra por casilla (ver calcularColores)
    //   terminada, ganada
    //   palabraSecreta: solo cuando la partida ha terminado
    public JsonObject consultarPartida(JsonObject reto) throws SQLException {
        String sql = """
                SELECT palabra_cifrada, resumenIntentos, estado, ganada FROM Reto
                WHERE idCreador = ? AND idDestinatario = ? AND FechaHora = ? AND estado IN (?, ?)
                """;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ponerClave(ps, 1, reto);
            ps.setString(4, ACEPTADO);
            ps.setString(5, FINALIZADO);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("El reto ya no está disponible");
                }
                String secreta = CifradorPalabra.descifrar(rs.getString("palabra_cifrada"));
                System.out.println("[DEBUG] Palabra secreta (RETO): " + secreta);
                String resumen = rs.getString("resumenIntentos");
                boolean terminada = rs.getString("estado").equals(FINALIZADO);

                JsonArray intentos = new JsonArray();
                if (!estaVacio(resumen)) {
                    for (String palabra : resumen.split(",")) {
                        JsonObject intento = new JsonObject();
                        intento.addProperty("palabra", palabra);
                        intento.addProperty("colores", calcularColores(secreta, palabra));
                        intentos.add(intento);
                    }
                }

                JsonObject partida = new JsonObject();
                partida.add("intentos", intentos);
                partida.addProperty("terminada", terminada);
                partida.addProperty("ganada", rs.getInt("ganada") == 1);
                if (terminada) {
                    partida.addProperty("palabraSecreta", secreta);
                }
                return partida;
            }
        }
    }

    // Guarda las palabras probadas, separadas por comas (CALLE,LLAMA), como en la palabra diaria.
    // Mientras no se termina, el reto sigue ACEPTADO y se puede continuar más tarde
    private void guardarIntentos(JsonObject reto, String resumenIntentos, boolean terminado, boolean ganada)
            throws SQLException {
        String sql = """
                UPDATE Reto SET resumenIntentos = ?, estado = ?, ganada = ?, fecha_finalizacion = ?
                WHERE idCreador = ? AND idDestinatario = ? AND FechaHora = ? AND estado = ?
                """;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, resumenIntentos);
            ps.setString(2, terminado ? FINALIZADO : ACEPTADO);
            ps.setObject(3, terminado ? (ganada ? 1 : 0) : null); // null = todavía sin resultado
            ps.setString(4, terminado ? LocalDate.now().toString() : null);
            ponerClave(ps, 5, reto);
            ps.setString(8, ACEPTADO);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("El reto ya no está disponible");
            }
        }
    }

    // Una letra por casilla: V (verde, en su sitio), A (amarilla, en otro sitio) o G (gris, no está).
    // TODO: usar GestorPalabra.comprobarPalabra cuando esté en develop (Lucía lo tiene en su rama)
    private String calcularColores(String secreta, String intento) {
        char[] colores = new char[secreta.length()];
        StringBuilder libres = new StringBuilder(); // letras de la secreta que no se han acertado

        // Primero las verdes, para que una letra repetida no gaste la que ya está en su sitio
        for (int i = 0; i < colores.length; i++) {
            if (secreta.charAt(i) == intento.charAt(i)) {
                colores[i] = 'V';
            } else {
                libres.append(secreta.charAt(i));
            }
        }
        for (int i = 0; i < colores.length; i++) {
            if (colores[i] != 'V') {
                int posicion = libres.indexOf(String.valueOf(intento.charAt(i)));
                colores[i] = posicion >= 0 ? 'A' : 'G';
                if (posicion >= 0) {
                    libres.deleteCharAt(posicion); // cada letra solo se puede usar una vez
                }
            }
        }
        return new String(colores);
    }

    // -------------------------- CONSULTAR RESULTADOS --------------------------

    // Lista de retos terminados en los que el usuario participó, como creador o como destinatario
    public JsonObject consultarRetosFinalizados(int idUsuario) throws SQLException {
        String sql = """
                SELECT r.idCreador, r.idDestinatario, r.FechaHora,
                       c.nombreusuario AS nombreCreador, d.nombreusuario AS nombreDestinatario
                FROM Reto r
                JOIN Usuario c ON c.id = r.idCreador
                JOIN Usuario d ON d.id = r.idDestinatario
                WHERE r.estado = ? AND (r.idCreador = ? OR r.idDestinatario = ?)
                ORDER BY r.FechaHora DESC
                """;
        JsonArray retos = new JsonArray();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, FINALIZADO);
            ps.setInt(2, idUsuario);
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JsonObject reto = new JsonObject();
                    reto.addProperty("idCreador", rs.getInt("idCreador"));
                    reto.addProperty("idDestinatario", rs.getInt("idDestinatario"));
                    reto.addProperty("fechaHora", rs.getString("FechaHora"));
                    reto.addProperty("nombreCreador", rs.getString("nombreCreador"));
                    reto.addProperty("nombreDestinatario", rs.getString("nombreDestinatario"));
                    retos.add(reto);
                }
            }
        }
        JsonObject json = new JsonObject();
        json.add("retosFinalizados", retos);
        return json;
    }

    // Resultado de un reto terminado (JSON1 del diagrama). Solo lo pueden ver sus dos participantes
    public JsonObject consultarResultados(JsonObject reto, int idUsuario) throws SQLException {
        String sql = """
                SELECT r.ganada, r.resumenIntentos, r.fecha_finalizacion,
                       c.nombreusuario AS nombreCreador, d.nombreusuario AS nombreDestinatario
                FROM Reto r
                JOIN Usuario c ON c.id = r.idCreador
                JOIN Usuario d ON d.id = r.idDestinatario
                WHERE r.idCreador = ? AND r.idDestinatario = ? AND r.FechaHora = ? AND r.estado = ?
                  AND (r.idCreador = ? OR r.idDestinatario = ?)
                """;
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ponerClave(ps, 1, reto);
            ps.setString(4, FINALIZADO);
            ps.setInt(5, idUsuario);
            ps.setInt(6, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("El resultado de este reto no está disponible");
                }
                JsonObject json = calcularGanador(rs.getInt("ganada") == 1, rs.getString("nombreCreador"),
                        rs.getString("nombreDestinatario"));
                json.addProperty("Intentos_utilizados", contarIntentos(rs.getString("resumenIntentos")));
                // null en los retos terminados antes de que se guardara esta fecha
                json.addProperty("Fecha_de_finalizacion", rs.getString("fecha_finalizacion"));
                return json;
            }
        }
    }

    // Solo juega el destinatario: si acierta la palabra gana él, y si no, gana el creador
    private JsonObject calcularGanador(boolean ganada, String creador, String destinatario) {
        JsonObject json = new JsonObject();
        json.addProperty("Ganador", ganada ? destinatario : creador);
        json.addProperty("Perdedor", ganada ? creador : destinatario);
        return json;
    }

    // ---------------------------- MÉTODOS AUXILIARES --------------------------

    // Rellena los tres ? que identifican el reto, en este orden: idCreador, idDestinatario, FechaHora
    private void ponerClave(PreparedStatement ps, int posicion, JsonObject reto) throws SQLException {
        ps.setInt(posicion, reto.get("idCreador").getAsInt());
        ps.setInt(posicion + 1, reto.get("idDestinatario").getAsInt());
        ps.setString(posicion + 2, reto.get("fechaHora").getAsString());
    }

    // Devuelve el id del usuario, o null si no existe o su cuenta está desactivada
    private Integer buscarUsuario(String nombre) throws SQLException {
        String sql = "SELECT id FROM Usuario WHERE nombreusuario = ? AND activo = 1";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        }
    }

    private boolean existePalabra(String palabra) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT palabra FROM Palabra WHERE palabra = ?")) {
            ps.setString(1, palabra);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Debe tener formato aaaa-mm-dd y no ser anterior a hoy
    private boolean esFechaValida(String fecha) {
        try {
            return !LocalDate.parse(fecha).isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private int contarIntentos(String resumenIntentos) {
        return estaVacio(resumenIntentos) ? 0 : resumenIntentos.split(",").length;
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Permite escribir el nombre con la @ delante, como sugiere el formulario
    private String limpiarNombre(String nombre) {
        String limpio = nombre.trim();
        return limpio.startsWith("@") ? limpio.substring(1) : limpio;
    }

    // Las palabras se guardan en mayúsculas en la tabla Palabra
    private String normalizar(String palabra) {
        return palabra.trim().toUpperCase(Locale.ROOT);
    }
}
