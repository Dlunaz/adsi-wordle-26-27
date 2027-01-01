package eus.ehu.adsi.wordle.F3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import eus.ehu.adsi.wordle.interfaz.PanelDiaria;
import eus.ehu.adsi.wordle.interfaz.TableroWordle;
import eus.ehu.adsi.wordle.interfaz.VentanaPrincipal;
import eus.ehu.adsi.wordle.sqlite.BaseDatos;
import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.Wordle;

// Base común de las pruebas de la funcionalidad 3.
// Usa su propia base de datos (target/pruebas_f3.db) para no tocar wordle.db
abstract class F3_Base {

    static final int USUARIO = 900;
    static final Color VERDE = new Color(0x26CF78);
    static final Color AMARILLO = new Color(0xFFD63D);
    static final Color GRIS_OSCURO = new Color(0x535B5B);
    private static final Path BASE = Path.of("wordle.db");
    private static final Path COPIA = Path.of("wordle.db.copia-f3");

    final String hoy = LocalDate.now().toString();
    VentanaPrincipal ventana;
    PanelDiaria panel;

    @BeforeEach
    void preparar() throws Exception {
        Sesion.cerrar();
        Files.deleteIfExists(BASE);
        System.setProperty("wordle.db", "jdbc:sqlite:target/pruebas_f3.db");
        BaseDatos.inicializar();
        for (String p : List.of("CLAVE", "CALLE", "LLAMA", "MUNDO", "PERRO")) {
            ejecutar("INSERT OR IGNORE INTO Palabra VALUES ('" + p + "', 5)");
        }
        ejecutar("INSERT INTO Diaria (texto, fecha) VALUES ('CLAVE', '" + hoy + "')");
        ejecutar("INSERT INTO Usuario (id, nombreusuario, mail, contraseña) "
                + "VALUES (900, 'prueba_f3', 'f3@prueba.test', 'x')");
    }

    @AfterEach
    void limpiar() throws Exception {
        if (ventana != null) {
            SwingUtilities.invokeAndWait(ventana::dispose);
        }
        Sesion.cerrar();
        Files.deleteIfExists(BASE);
        if (Files.exists(COPIA)) {
            Files.move(COPIA, BASE); // la devuelve
        }
    }

    void identificar() {
        Sesion.iniciar(USUARIO, "prueba_f3", false);
    }

    // Abre la aplicación (sin mostrarla) y entra en "Palabra diaria"
    void abrir() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ventana = new VentanaPrincipal(new Wordle());
            ventana.mostrar(VentanaPrincipal.DIARIA);
            panel = buscar(ventana, PanelDiaria.class).get(0);
        });
    }

    void irA(String pantalla) throws Exception {
        SwingUtilities.invokeAndWait(() -> ventana.mostrar(pantalla));
    }

    // Escribe con el teclado y pulsa ENTER
    void escribir(String palabra) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (char letra : palabra.toCharArray()) {
                accion("letra-diaria-" + letra);
            }
            accion("comprobar-diaria");
        });
    }

    private void accion(String nombre) {
        panel.getActionMap().get(nombre).actionPerformed(new ActionEvent(panel, 0, nombre));
    }

    void pulsar(String boton) throws Exception {
        SwingUtilities.invokeAndWait(() -> buscar(panel, AbstractButton.class).stream()
                .filter(b -> boton.equals(b.getText())).findFirst().orElseThrow().doClick());
    }

    List<String> textos() {
        List<String> textos = new ArrayList<>();
        buscar(panel, JLabel.class).forEach(l -> textos.add(l.getText()));
        buscar(panel, AbstractButton.class).forEach(b -> textos.add(b.getText()));
        return textos;
    }

    JLabel casilla(int fila, int columna) {
        TableroWordle tablero = buscar(panel, TableroWordle.class).get(0);
        return (JLabel) tablero.getComponent(fila * 5 + columna);
    }

    String palabraDeFila(int fila) {
        StringBuilder texto = new StringBuilder();
        for (int c = 0; c < 5; c++) {
            texto.append(casilla(fila, c).getText());
        }
        return texto.toString();
    }

    void assertColor(Color esperado, int fila, int columna) {
        assertEquals(esperado, casilla(fila, columna).getBackground(), "Casilla " + fila + "," + columna);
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

    void ejecutar(String sql) throws SQLException {
        try (Connection con = BaseDatos.conectar(); Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    // {fecha, ganada, resumenIntentos} de la partida diaria del usuario en esa fecha
    String[] partida(String fecha) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT FechaHora, ganada, resumenIntentos "
                     + "FROM Partida WHERE id = 900 AND tipo = 'DIARIA' AND substr(FechaHora,1,10) = ?")) {
            ps.setString(1, fecha);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return new String[] { rs.getString(1).substring(0, 10), rs.getString(2), rs.getString(3) };
        }
    }
}
