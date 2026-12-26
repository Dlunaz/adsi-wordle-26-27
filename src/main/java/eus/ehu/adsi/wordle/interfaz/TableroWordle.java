package eus.ehu.adsi.wordle.interfaz;

import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Rejilla de casillas donde se van mostrando las palabras intentadas
public class TableroWordle extends JPanel {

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

    public void vaciar() {
        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 0; columna < columnas; columna++) {
                casillas[fila][columna].setText("");
            }
        }
    }
}
