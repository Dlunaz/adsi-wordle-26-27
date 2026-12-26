package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Cabecera del juego con el nombre WORDLE en casillas de colores
public class TituloWordle extends JPanel {

    private static final Color AMARILLO = new Color(0xFFD63D);
    private static final String[] COLORES = { "verde", "oscuro", "oscuro", "oscuro", "amarillo", "verde" };

    public TituloWordle() {
        super(new BorderLayout(0, 6));
        setOpaque(false);

        JPanel letras = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0));
        letras.setOpaque(false);
        String palabra = "WORDLE";
        for (int i = 0; i < palabra.length(); i++) {
            letras.add(crearLetra(String.valueOf(palabra.charAt(i)), COLORES[i]));
        }
        add(letras, BorderLayout.NORTH);

        JLabel subtitulo = new JLabel("ADIVINA LA PALABRA EN 6 INTENTOS");
        subtitulo.setFont(Estilo.negrita(10));
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(subtitulo, BorderLayout.SOUTH);
    }

    private JLabel crearLetra(String letra, String color) {
        JLabel casilla = new JLabel(letra, SwingConstants.CENTER);
        casilla.setPreferredSize(new Dimension(38, 40));
        casilla.setOpaque(true);
        casilla.setFont(Estilo.negrita(22));
        casilla.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 3));

        if ("verde".equals(color)) {
            casilla.setBackground(Estilo.VERDE);
            casilla.setForeground(Estilo.TINTA);
        } else if ("amarillo".equals(color)) {
            casilla.setBackground(AMARILLO);
            casilla.setForeground(Estilo.TINTA);
        } else {
            casilla.setBackground(Estilo.TINTA);
            casilla.setForeground(Estilo.TARJETA);
        }
        return casilla;
    }
}
