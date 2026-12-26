package eus.ehu.adsi.wordle.interfaz;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

import java.util.function.Consumer;

// Teclado en pantalla debajo del tablero (de momento solo visual)
public class TecladoWordle extends JPanel {

    private Consumer<String> accionTecla = tecla -> {
    };

    private static final String[][] FILAS = {
            { "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P" },
            { "A", "S", "D", "F", "G", "H", "J", "K", "L", "Ñ" },
            { "ENTER", "Z", "X", "C", "V", "B", "N", "M", "BORRAR" }
    };

    public TecladoWordle() {
        super(new GridLayout(FILAS.length, 1, 0, 6));
        setOpaque(false);

        for (String[] fila : FILAS) {
            JPanel panelFila = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            panelFila.setOpaque(false);
            for (String tecla : fila) {
                panelFila.add(crearTecla(tecla));
            }
            add(panelFila);
        }
    }

    public void setAccionTecla(Consumer<String> accionTecla) {
        this.accionTecla = accionTecla;
    }

    private JButton crearTecla(String texto) {
        boolean ancha = texto.length() > 1;
        JButton tecla = new JButton(texto);
        tecla.setFocusable(false);
        tecla.setFocusPainted(false);
        tecla.addActionListener(e -> accionTecla.accept(texto));
        tecla.setFont(Estilo.negrita(ancha ? 10 : 14));
        tecla.setForeground(Estilo.TINTA);
        tecla.setBackground(Estilo.TARJETA);
        tecla.setPreferredSize(new Dimension(ancha ? 60 : 40, 40));
        tecla.setMinimumSize(new Dimension(ancha ? 60 : 40, 40));
        tecla.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tecla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 2),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        return tecla;
    }
}
