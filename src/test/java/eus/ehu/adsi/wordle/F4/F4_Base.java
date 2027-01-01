package eus.ehu.adsi.wordle.F4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.Wordle;
import eus.ehu.adsi.wordle.interfaz.PanelRetos;
import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;

// Base común de las pruebas de la funcionalidad 4.
// Cada prueba usa una base de datos nueva: la wordle.db real se aparta antes y se devuelve al terminar
abstract class F4_Base {

    static final int ANA = 901; // la que reta
    static final int JON = 902; // el retado
    static final int LEO = 903; // otro usuario que también reta
    private static final Path BASE = Path.of("wordle.db");
    private static final Path COPIA = Path.of("wordle.db.copia-f4");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    final LocalDate hoy = LocalDate.now();
    final LocalDate ayer = hoy.minusDays(1);
    final LocalDate limite = hoy.plusDays(7);
    final Wordle wordle = new Wordle();
    VentanaPrincipal ventana;
    PanelRetos panel;

    @BeforeEach
    void preparar() throws Exception {
        Sesion.cerrar();
        // Si ya hay copia es de una ejecución interrumpida: la buena es la copia
        if (Files.exists(BASE) && !Files.exists(COPIA)) {
            Files.move(BASE, COPIA);
        }
        Files.deleteIfExists(BASE);
        BaseDatos.inicializar();
        ejecutar("INSERT INTO Usuario (id, nombreusuario, mail, contraseña) VALUES "
                + "(901, 'ana_f4', 'ana@prueba.test', 'x'), "
                + "(902, 'jon_f4', 'jon@prueba.test', 'x'), "
                + "(903, 'leo_f4', 'leo@prueba.test', 'x')");
    }

    @AfterEach
    void limpiar() throws Exception {
        if (ventana != null) {
            SwingUtilities.invokeAndWait(ventana::dispose);
        }
        Sesion.cerrar();
        Files.deleteIfExists(BASE);
        if (Files.exists(COPIA)) {
            Files.move(COPIA, BASE);
        }
    }

    // ------------------------------- INTERFAZ -------------------------------

    // Inicia sesión y entra en "Retos multijugador" (sin mostrar la ventana)
    void entrar(int usuario) throws Exception {
        String nombre = consultar("SELECT nombreusuario FROM Usuario WHERE id = " + usuario);
        SwingUtilities.invokeAndWait(() -> {
            if (ventana != null) {
                ventana.dispose();
            }
            Sesion.iniciar(usuario, nombre, false);
            ventana = new VentanaPrincipal(wordle);
            ventana.mostrar(VentanaPrincipal.RETOS);
            panel = buscar(ventana, PanelRetos.class).get(0);
        });
    }

    // Rellena el formulario de "Crear reto" y lo envía
    void enviarReto(String destinatario, String palabra, String fecha) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<JTextField> campos = buscar(panel, JTextField.class);
            campos.get(0).setText(destinatario);
            campos.get(1).setText(palabra);
            campos.get(2).setText(fecha);
        });
        pulsar("ENVIAR RETO");
    }

    // Escribe un intento en el tablero del reto y lo comprueba
    void jugar(String palabra) throws Exception {
        SwingUtilities.invokeAndWait(() -> buscar(panel, JTextField.class).get(0).setText(palabra));
        pulsar("COMPROBAR");
    }

    void pulsar(String boton) throws Exception {
        SwingUtilities.invokeAndWait(() -> boton(boton).doClick());
    }

    // Pulsa un botón que abre un diálogo, lo cierra y devuelve su mensaje
    String pulsarYLeerDialogo(String boton) throws Exception {
        CountDownLatch terminado = new CountDownLatch(1);
        SwingUtilities.invokeLater(() -> { // el diálogo bloquea a quien lo abre: no se puede esperar aquí
            try {
                boton(boton).doClick();
            } finally {
                terminado.countDown();
            }
        });
        String[] mensaje = new String[1];
        long fin = System.currentTimeMillis() + 10_000;
        while (mensaje[0] == null && terminado.getCount() > 0 && System.currentTimeMillis() < fin) {
            Thread.sleep(50);
            SwingUtilities.invokeAndWait(() -> {
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog dialogo && dialogo.isVisible()) {
                        mensaje[0] = buscar(dialogo, JOptionPane.class).get(0).getMessage().toString();
                        dialogo.dispose();
                    }
                }
            });
        }
        assertTrue(terminado.await(10, TimeUnit.SECONDS), "La pantalla no ha respondido");
        return mensaje[0];
    }

    private AbstractButton boton(String texto) {
        return buscar(panel, AbstractButton.class).stream()
                .filter(b -> texto.equals(b.getText())).findFirst().orElseThrow();
    }

    List<String> textos() {
        List<String> textos = new ArrayList<>();
        buscar(panel, JLabel.class).forEach(l -> textos.add(l.getText()));
        buscar(panel, AbstractButton.class).forEach(b -> textos.add(b.getText()));
        return textos;
    }

    void assertSeVe(String texto) {
        assertTrue(textos().contains(texto), "No aparece \"" + texto + "\" en " + textos());
    }

    // Cada reto de una lista tiene un botón ">" para abrirlo
    void assertRetosEnLista(int esperados) {
        assertEquals(esperados, textos().stream().filter(">"::equals).count(), "Retos en la lista");
    }

    // Valor que aparece debajo de una etiqueta (GANADOR, FECHA LÍMITE...)
    String dato(String etiqueta) {
        List<String> textos = textos();
        assertSeVe(etiqueta);
        return textos.get(textos.indexOf(etiqueta) + 1);
    }

    String enPantalla(LocalDate fecha) {
        return fecha.format(FORMATO);
    }

    static <T> List<T> buscar(Container raiz, Class<T> tipo) {
        List<T> encontrados = new ArrayList<>();
        for (Component c : raiz.getComponents()) {
            if (tipo.isInstance(c)) {
                encontrados.add(tipo.cast(c));
            }
            if (c instanceof Container hijo) {
                encontrados.addAll(buscar(hijo, tipo));
            }
        }
        return encontrados;
    }

    // ----------------------------- BASE DE DATOS -----------------------------

    // Reto para Jon con la palabra CLAVE
    void crearReto(int creador, int intentos) throws SQLException {
        wordle.crearReto(creador, "jon_f4", "CLAVE", intentos, limite.toString());
    }

    // Simula que pasa la fecha límite de los retos de un creador
    void caducar(int creador) throws SQLException {
        ejecutar("UPDATE Reto SET fecha_limite = '" + ayer + "' WHERE idCreador = " + creador);
    }

    String estado(int creador) throws SQLException {
        return consultar("SELECT estado FROM Reto WHERE idCreador = " + creador);
    }

    void assertRetosGuardados(int esperados) throws SQLException {
        assertEquals(String.valueOf(esperados), consultar("SELECT COUNT(*) FROM Reto"), "Retos guardados");
    }

    void ejecutar(String sql) throws SQLException {
        try (Connection con = BaseDatos.conectar(); Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    // Primera columna de la primera fila, o null si no hay ninguna
    String consultar(String sql) throws SQLException {
        try (Connection con = BaseDatos.conectar(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getString(1) : null;
        }
    }
}
