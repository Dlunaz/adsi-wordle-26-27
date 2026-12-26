package eus.ehu.adsi.wordle.interfaz;

import java.awt.Component;
import java.awt.Dimension;

import javax.swing.Box;
import javax.swing.BoxLayout;

// Funcionalidad 2
public class PanelClasico extends PanelBase {

    private final TituloWordle titulo = new TituloWordle();
    private final TableroWordle tablero = new TableroWordle(6, 5);
    private final TecladoWordle teclado = new TecladoWordle();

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
    }
}
