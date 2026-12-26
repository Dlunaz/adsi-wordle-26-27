package eus.ehu.adsi.wordle.interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Rejilla de casillas donde se van mostrando las palabras intentadas
public class TableroWordle extends JPanel {

    private static final Color COLOR_VERDE = Estilo.VERDE;
    private static final Color COLOR_AMARILLO = new Color(0xFFD63D);
    private static final Color COLOR_GRIS = new Color(0x535B5B);

    private final JLabel[][] casillas;
    private final int filas;
    private final int columnas;

    public TableroWordle(int filas, int columnas) {
        super(new GridLayout(filas, columnas, 6, 6));
        this.filas = filas;
        this.columnas = columnas;
        this.casillas = new JLabel[filas][columnas];
        setOpaque(false);

        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 0; columna < columnas; columna++) {
                casillas[fila][columna] = crearCasilla();
                add(casillas[fila][columna]);
            }
        }
    }

    private JLabel crearCasilla() {
        JLabel casilla = new JLabel("", SwingConstants.CENTER);
        casilla.setPreferredSize(new Dimension(46, 46));
        casilla.setMinimumSize(new Dimension(46, 46));
        casilla.setOpaque(true);
        casilla.setBackground(Estilo.TARJETA);
        casilla.setForeground(Estilo.TINTA);
        casilla.setFont(Estilo.negrita(24));
        casilla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 3),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
        return casilla;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public void ponerLetra(int fila, int columna, String letra) {
        casillas[fila][columna].setText(letra == null ? "" : letra);
    }

    // Colores: 2 verde, 1 amarillo, 0 gris
    public void pintarFila(int fila, List<Integer> colores) {
        if (fila < 0 || fila >= filas || colores == null) {
            return;
        }
        int total = Math.min(columnas, colores.size());
        for (int columna = 0; columna < total; columna++) {
            Integer color = colores.get(columna);
            JLabel casilla = casillas[fila][columna];
            if (color != null && color == 2) {
                casilla.setBackground(COLOR_VERDE);
                casilla.setForeground(Estilo.TINTA);
            } else if (color != null && color == 1) {
                casilla.setBackground(COLOR_AMARILLO);
                casilla.setForeground(Estilo.TINTA);
            } else if (color != null && color == 0) {
                casilla.setBackground(COLOR_GRIS);
                casilla.setForeground(Estilo.TARJETA);
            }
        }
    }

    public void vaciar() {
        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 0; columna < columnas; columna++) {
                casillas[fila][columna].setText("");
                casillas[fila][columna].setBackground(Estilo.TARJETA);
                casillas[fila][columna].setForeground(Estilo.TINTA);
            }
        }
    }
}
