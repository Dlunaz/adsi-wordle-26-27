package eus.ehu.adsi.wordle.interfaz;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import java.awt.Component;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

import eus.ehu.adsi.wordle.gestores.GestorDiaria;
import eus.ehu.adsi.wordle.gestores.GestorPalabra;
import eus.ehu.adsi.wordle.Sesion;
import org.sqlite.SQLiteException;

// Funcionalidad 3
public class PanelDiaria extends PanelBase {
    private final JLabel[][] casillas = new JLabel[6][5];
    private int fila = 0;
    private final JLabel mensaje = new JLabel();

    public PanelDiaria(VentanaPrincipal ventana) {
    super(ventana, "Palabra diaria");
}


@Override
public void alMostrar() {
    GestorDiaria.diaDeJuego = java.time.LocalDate.now().minusDays(1); // apunto el día al entrar
    dibujar();
}


private void dibujar() {
    contenido.removeAll();

    if (!Sesion.estaIdentificado()) {
        contenido.add(new JLabel("Acceso denegado: inicia sesión"));
        JButton login = new JButton("Ir al login");
        login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));
        contenido.add(login);
    } else {
        try {
            int id = Sesion.getIdUsuario();
            crearCuadricula();
            fila = 0;

            String secreta = ventana.getWordle().obtenerPalabraDiaria();
            String progreso = ventana.getWordle().obtenerProgresoDiaria(id);
            if (!progreso.isEmpty()) {
                for (String intento : progreso.split(",")) {
                    pintarFila(intento, new GestorPalabra().comprobarPalabra(secreta, intento));
                }
            }

            mensaje.setText("");
            Object resultado = ventana.getWordle().comprobarDiaria(id);

            if (resultado == null) {
                JTextField caja = new JTextField(8);
                caja.addActionListener(e -> enviar(caja));
                contenido.add(caja);
            } else if (Boolean.TRUE.equals(resultado)) {
                mensaje.setText("¡Enhorabuena! Has acertado la palabra secreta del día.");
            } else {
                mensaje.setText("La palabra secreta del dia era:" + secreta);
        }
        contenido.add(mensaje);
        crearPestanas(ventana.getWordle().obtenerHistoricoDiaria(id));
        } catch (SQLException e) {
            contenido.add(new JLabel("Error al leer la base de datos"));
        }
        }

        contenido.revalidate();
        contenido.repaint();
    }

    private void crearCuadricula() {
    JPanel cuadricula = new JPanel(new GridLayout(6, 5, 8, 8)); // filas, columnas

    for (int fila = 0; fila < 6; fila++) {
        for (int col = 0; col < 5; col++) {
            JLabel casilla = new JLabel("", SwingConstants.CENTER);
            casilla.setPreferredSize(new Dimension(60, 60));
            casilla.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
            casilla.setFont(Estilo.negrita(24));
            casilla.setOpaque(true); // para poder ponerle color de fondo

            casillas[fila][col] = casilla;
            cuadricula.add(casilla);
        }
    }
    contenido.add(cuadricula);
}


private void enviar(JTextField caja) {
    String intento = caja.getText().toUpperCase();
    try {
        GestorPalabra.Color[] colores = ventana.getWordle().jugarIntentoDiaria(intento);
        if (colores == null) {
            mensaje.setText("La palabra no es válida");
            return;
        }
        mensaje.setText("");
        pintarFila(intento, colores); // la ÚNICA línea que pinta
        caja.setText("");

        if (ventana.getWordle().comprobarDiaria(Sesion.getIdUsuario()) != null) {
            dibujar(); // ha terminado: redibuja sin la caja
        }
    } catch (SQLException e) {
        mensaje.setText("Error al leer la base de datos");
    }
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

private void crearPestanas(String textoHistorico) {
    // Pasa a "juego" todo lo que ya habíamos puesto en la pantalla
    JPanel juego = new JPanel();
    for (Component c : contenido.getComponents()) {
        juego.add(c);
    }

    JTextArea historico = new JTextArea(textoHistorico);
    historico.setEditable(false); // solo para leer

    JTabbedPane pestanas = new JTabbedPane();
    pestanas.addTab("Juego", juego);
    pestanas.addTab("Histórico", new JScrollPane(historico));
    pestanas.setPreferredSize(new Dimension(700, 500));
    juego.setBackground(Estilo.FONDO);
    historico.setBackground(Estilo.FONDO);
    pestanas.setBackground(Estilo.FONDO);
    historico.setFont(Estilo.normal(16));
    historico.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    contenido.add(pestanas);
}


}
