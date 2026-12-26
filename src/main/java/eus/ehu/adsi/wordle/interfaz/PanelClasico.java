package eus.ehu.adsi.wordle.interfaz;

import java.awt.GridBagLayout;

import javax.swing.JPanel;

// Funcionalidad 2
public class PanelClasico extends PanelBase {

    private final TableroWordle tablero = new TableroWordle(6, 5);

    public PanelClasico(VentanaPrincipal ventana) {
        super(ventana, "Modo clásico");

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(tablero);
        contenido.setLayout(new GridBagLayout());
        contenido.setOpaque(false);
        contenido.add(centro);
    }
}
