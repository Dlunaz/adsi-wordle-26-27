package eus.ehu.adsi.wordle.interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

// Teclado en pantalla debajo del tablero
public class TecladoWordle extends JPanel {

    private static final Color COLOR_VERDE = Estilo.VERDE;
    private static final Color COLOR_AMARILLO = new Color(0xFFD63D);
    private static final Color COLOR_GRIS = new Color(0x535B5B);
    private static final Color COLOR_HOVER = new Color(0xDEDDD5);
    private static final Color COLOR_PULSADO = new Color(0xD0CFC7);

    private final Map<String, JButton> botones = new HashMap<>();
    private final Map<String, Integer> estados = new HashMap<>();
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

    // Colores: 2 verde, 1 amarillo, 0 gris. Cada letra conserva su mejor estado.
    public void pintarIntento(String intento, List<Integer> colores) {
        if (intento == null || colores == null) {
            return;
        }
        String normalizado = intento.toUpperCase(Locale.ROOT);
        int total = Math.min(normalizado.length(), colores.size());
        for (int i = 0; i < total; i++) {
            Integer color = colores.get(i);
            if (color != null) {
                aplicarColor(String.valueOf(normalizado.charAt(i)), color);
            }
        }
    }

    private void aplicarColor(String letra, int color) {
        Integer anterior = estados.get(letra);
        if (anterior != null && anterior >= color) {
            return;
        }
        JButton boton = botones.get(letra);
        if (boton == null) {
            return;
        }
        estados.put(letra, color);
        if (color == 2) {
            boton.setBackground(COLOR_VERDE);
            boton.setForeground(Estilo.TINTA);
            aplicarHover(boton, COLOR_VERDE, COLOR_VERDE);
        } else if (color == 1) {
            boton.setBackground(COLOR_AMARILLO);
            boton.setForeground(Estilo.TINTA);
            aplicarHover(boton, COLOR_AMARILLO, COLOR_AMARILLO);
        } else if (color == 0) {
            boton.setBackground(COLOR_GRIS);
            boton.setForeground(Estilo.TARJETA);
            aplicarHover(boton, COLOR_GRIS, COLOR_GRIS);
        }
    }

    public void reiniciar() {
        estados.clear();
        for (JButton boton : botones.values()) {
            boton.setBackground(Estilo.TARJETA);
            boton.setForeground(Estilo.TINTA);
            aplicarHover(boton, COLOR_HOVER, COLOR_PULSADO);
        }
    }

    private void aplicarHover(JButton boton, Color hover, Color pulsado) {
        boton.putClientProperty("FlatLaf.style",
                "hoverBackground: " + hex(hover) + "; pressedBackground: " + hex(pulsado)
                        + "; focusedBackground: " + hex(Estilo.TARJETA));
    }

    private String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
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
        aplicarHover(tecla, COLOR_HOVER, COLOR_PULSADO);
        tecla.setPreferredSize(new Dimension(ancha ? 60 : 40, 40));
        tecla.setMinimumSize(new Dimension(ancha ? 60 : 40, 40));
        tecla.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tecla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 2),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        if (texto.length() == 1) {
            botones.put(texto, tecla);
        }
        return tecla;
    }
}
