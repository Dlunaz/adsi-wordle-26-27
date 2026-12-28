package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import eus.ehu.adsi.wordle.Sesion;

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
        ventana.getWordle().fijarDiaDeJuego();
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
        ventana.getWordle().crearPartida(secreta, id, "DIARIA");
        String progreso = ventana.getWordle().obtenerResumen(id);
        if (!progreso.isEmpty()) {
            for (String intento : progreso.split(",")) {
                pintarFila(intento, ventana.getWordle().jugarPartida(secreta, intento));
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
        var partidas = ventana.getWordle().datosEstadisticasDiarias(id);
pestanas.addTab("Histórico",
        new PanelHistorico(partidas, ventana.getWordle().calcularEstadisticasDiaria(partidas)));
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

    private List<?> coloresDe(Object resultado) {
        if (resultado instanceof Map) {
            Object colores = ((Map<?, ?>) resultado).get("resumenIntentoColor");
            if (colores instanceof List) {
                return (List<?>) colores;
            }
        }
        return null;
    }

    private void pintarFila(String intento, Object resultado) {
        List<?> colores = coloresDe(resultado);
        for (int col = 0; col < 5; col++) {
            JLabel casilla = casillas[fila][col];
            casilla.setText(String.valueOf(intento.charAt(col)));

            Object valor = colores != null && col < colores.size() ? colores.get(col) : null;
            int color = valor instanceof Number ? ((Number) valor).intValue() : 0;
            if (color == 2) {
                casilla.setBackground(Estilo.VERDE);
            } else if (color == 1) {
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
        int id = Sesion.getIdUsuario();
        String secreta = ventana.getWordle().obtenerPalabraDiaria();

        Object resultado = ventana.getWordle().jugarPartida(secreta, intento); // 5.1
        Map<?, ?> datos = resultado instanceof Map ? (Map<?, ?>) resultado : null;
        if (datos == null || !Boolean.TRUE.equals(datos.get("valida"))) {
            mensaje.setText("La palabra no es válida");
            mensaje.setForeground(Estilo.ROJO);
            return;
        }
        mensaje.setText(" ");

        String anterior = ventana.getWordle().obtenerResumen(id); // 5.2
        String resumen = anterior.isEmpty() ? intento : anterior + "," + intento;

        Boolean ganada = null; // sigue jugando
        if (Boolean.TRUE.equals(datos.get("ganado"))) {
            ganada = true;
        } else if (fila == 5) { // era la sexta fila
            ganada = false;
        }
        ventana.getWordle().guardarPartidaDiaria(secreta, "DIARIA", id, ganada, resumen); // 5.3

        pintarFila(intento, resultado);
        caja.setText("");
        if (ganada != null) {
            dibujar();
        }
    } catch (SQLException e) {
        mensaje.setText("Error al leer la base de datos");
    }
}
}