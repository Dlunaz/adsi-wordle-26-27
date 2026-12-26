package eus.ehu.adsi.wordle.interfaz;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;

// Funcionalidad 2
public class PanelClasico extends PanelBase {

    private final TituloWordle titulo = new TituloWordle();
    private final TableroWordle tablero = new TableroWordle(6, 5);
    private final TecladoWordle teclado = new TecladoWordle();
    private final StringBuilder intentoActual = new StringBuilder();

    public PanelClasico(VentanaPrincipal ventana) {
        super(ventana, "Modo clásico");

        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        tablero.setAlignmentX(Component.CENTER_ALIGNMENT);
        teclado.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setMaximumSize(titulo.getPreferredSize());
        tablero.setMaximumSize(tablero.getPreferredSize());
        teclado.setMaximumSize(teclado.getPreferredSize());

        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        contenido.add(Box.createVerticalGlue());
        contenido.add(titulo);
        contenido.add(Box.createRigidArea(new Dimension(0, 12)));
        contenido.add(tablero);
        contenido.add(Box.createRigidArea(new Dimension(0, 12)));
        contenido.add(teclado);
        contenido.add(Box.createVerticalGlue());

        teclado.setAccionTecla(this::pulsarTecla);

        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                pulsarTecla(String.valueOf(e.getKeyChar()));
                e.consume();
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    borrarLetra();
                    e.consume();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
            }
        });
    }

    @Override
    public void alMostrar() {
        requestFocusInWindow();
    }

    private void pulsarTecla(String tecla) {
        if ("BORRAR".equals(tecla)) {
            borrarLetra();
            return;
        }
        if (tecla == null || tecla.length() != 1 || intentoActual.length() >= tablero.getColumnas()) {
            return;
        }
        char letra = Character.toUpperCase(tecla.charAt(0));
        if ((letra >= 'A' && letra <= 'Z') || letra == 'Ñ') {
            tablero.ponerLetra(0, intentoActual.length(), String.valueOf(letra));
            intentoActual.append(letra);
        }
    }

    private void borrarLetra() {
        if (intentoActual.length() == 0) {
            return;
        }
        intentoActual.deleteCharAt(intentoActual.length() - 1);
        tablero.ponerLetra(0, intentoActual.length(), "");
    }
}
