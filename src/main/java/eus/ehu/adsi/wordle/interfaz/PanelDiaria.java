package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.gestores.GestorDiaria;
import eus.ehu.adsi.wordle.gestores.GestorPalabra;

// Funcionalidad 3
public class PanelDiaria extends PanelBase {

    private final JLabel[][] casillas = new JLabel[6][5];
    private final JLabel mensaje = new JLabel();
    private int fila = 0;

    public PanelDiaria(VentanaPrincipal ventana) {
        super(ventana, "Palabra diaria");
        contenido.setLayout(new BorderLayout());
    }

    @Override
    public void alMostrar() {
        GestorDiaria.diaDeJuego = java.time.LocalDate.now();
        dibujar();
    }

    private void dibujar() {
        contenido.removeAll();
        mensaje.setText(" ");
        mensaje.setFont(Estilo.negrita(18));
        mensaje.setForeground(Estilo.TINTA);

        if (!Sesion.estaIdentificado()) {
            JPanel aviso = new JPanel(new GridBagLayout());
            JButton login = new JButton("Ir al login");
            login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));
            anadirDebajo(aviso, new JLabel("Acceso denegado: inicia sesión"));
            anadirDebajo(aviso, login);
            contenido.add(aviso);
        } else {
            try {
                crearPestanas(Sesion.getIdUsuario());
            } catch (SQLException e) {
                contenido.add(new JLabel("Error al leer la base de datos"));
            }
        }

        contenido.revalidate();
        contenido.repaint();
    }

    private void crearPestanas(int id) throws SQLException {
        JPanel juego = new JPanel(new GridBagLayout());
        anadirDebajo(juego, crearCuadricula());
        fila = 0;

        String secreta = ventana.getWordle().obtenerPalabraDiaria();
        String progreso = ventana.getWordle().obtenerProgresoDiaria(id);
        if (!progreso.isEmpty()) {
            for (String intento : progreso.split(",")) {
                pintarFila(intento, new GestorPalabra().comprobarPalabra(secreta, intento));
            }
        }

        Object resultado = ventana.getWordle().comprobarDiaria(id);
        if (resultado == null) {
            JTextField caja = crearCaja();
            anadirDebajo(juego, caja);
            SwingUtilities.invokeLater(caja::requestFocusInWindow); // cursor listo
        } else if (Boolean.TRUE.equals(resultado)) {
            mensaje.setText("¡Enhorabuena! Has acertado la palabra");
            mensaje.setForeground(Estilo.VERDE_OSCURO);
        } else {
            mensaje.setText("La palabra secreta era: " + secreta);
            mensaje.setForeground(Estilo.ROJO);
        }
        anadirDebajo(juego, mensaje); // si no hay caja, ocupa su sitio

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(Estilo.FONDO);
        pestanas.addTab("Jugar", juego);
        pestanas.addTab("Histórico", new PanelHistorico(ventana.getWordle().obtenerPartidasDiarias(id)));
        contenido.add(pestanas);
    }
    

    // Coloca cada componente debajo del anterior, centrado
    private void anadirDebajo(JPanel panel, java.awt.Component componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; // siempre en la misma columna
        c.insets = new Insets(6, 0, 6, 0); // espacio arriba y abajo
        panel.add(componente, c);
    }

    private JPanel crearCuadricula() {
        JPanel cuadricula = new JPanel(new GridLayout(6, 5, 6, 6));
        for (int f = 0; f < 6; f++) {
            for (int col = 0; col < 5; col++) {
                JLabel casilla = new JLabel("", SwingConstants.CENTER);
                casilla.setPreferredSize(new Dimension(52, 52));
                casilla.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
                casilla.setFont(Estilo.negrita(24));
                casilla.setOpaque(true);
                casilla.setBackground(Estilo.TARJETA);
                casillas[f][col] = casilla;
                cuadricula.add(casilla);
            }
        }
        return cuadricula;
    }

    private JTextField crearCaja() {
        JTextField caja = new JTextField();
        caja.setPreferredSize(new Dimension(284, 46)); // igual de ancha que la matriz
        caja.setHorizontalAlignment(SwingConstants.CENTER);
        caja.setFont(Estilo.negrita(22));
        caja.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
        caja.putClientProperty("JTextField.placeholderText", "Escribe y pulsa ENTER");
        caja.addActionListener(e -> enviar(caja));
        return caja;
    }

    private void pintarFila(String intento, GestorPalabra.Color[] colores) {
        for (int col = 0; col < 5; col++) {
            JLabel casilla = casillas[fila][col];
            casilla.setText(String.valueOf(intento.charAt(col)));

            if (colores[col] == GestorPalabra.Color.VERDE) {
                casilla.setBackground(Estilo.VERDE);
            } else if (colores[col] == GestorPalabra.Color.AMARILLO) {
                casilla.setBackground(Estilo.AMARILLO);
            } else {
                casilla.setBackground(java.awt.Color.LIGHT_GRAY);
            }
        }
        fila++;
    }

    private void enviar(JTextField caja) {
        String intento = caja.getText().toUpperCase();
        try {
            GestorPalabra.Color[] colores = ventana.getWordle().jugarIntentoDiaria(intento);
            if (colores == null) {
                mensaje.setText("La palabra no es válida");
                mensaje.setForeground(Estilo.ROJO);
                return;
            }
            mensaje.setText(" ");
            pintarFila(intento, colores);
            caja.setText("");

            if (ventana.getWordle().comprobarDiaria(Sesion.getIdUsuario()) != null) {
                dibujar();
            }
        } catch (SQLException e) {
            mensaje.setText("Error al leer la base de datos");
        }
    }
}