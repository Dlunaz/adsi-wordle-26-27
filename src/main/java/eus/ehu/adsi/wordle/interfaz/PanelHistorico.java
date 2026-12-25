package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PanelHistorico extends JPanel {

    public PanelHistorico(List<String[]> partidas) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Contar, y preparar las filas de la tabla
        int ganadas = 0;
        int[] porIntentos = new int[6];
        DefaultTableModel datos = new DefaultTableModel(
                new String[] { "Fecha", "Resultado", "Intentos" }, 0);

        for (String[] p : partidas) {
            boolean gano = p[1].equals("1");
            if (gano) {
                ganadas++;
                porIntentos[Integer.parseInt(p[2]) - 1]++;
            }
            datos.addRow(new Object[] { p[0], gano ? "Acertada" : "Fallada", p[2] });
        }
        int jugadas = partidas.size();
        int porcentaje = jugadas == 0 ? 0 : ganadas * 100 / jugadas;

        // Tarjetas
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 12, 0));
        tarjetas.add(tarjeta(jugadas, "Jugadas"));
        tarjetas.add(tarjeta(ganadas, "Ganadas"));
        tarjetas.add(tarjeta(jugadas - ganadas, "Perdidas"));

        JLabel tasa = new JLabel("Tasa de victorias: " + porcentaje + "%", SwingConstants.CENTER);
        tasa.setOpaque(true);
        tasa.setBackground(Estilo.TINTA);
        tasa.setForeground(Estilo.AMARILLO);
        tasa.setFont(Estilo.negrita(18));
        tasa.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Barras: en cuántos intentos se ha acertado
        JPanel barras = new JPanel(new GridLayout(6, 1, 0, 4));
        for (int i = 0; i < 6; i++) {
            JProgressBar barra = new JProgressBar(0, Math.max(ganadas, 1));
            barra.setValue(porIntentos[i]);
            barra.setString(String.valueOf(porIntentos[i]));
            barra.setStringPainted(true);
            barra.setForeground(Estilo.VERDE);

            JPanel linea = new JPanel(new BorderLayout(8, 0));
            linea.add(new JLabel(String.valueOf(i + 1)), BorderLayout.WEST);
            linea.add(barra, BorderLayout.CENTER);
            barras.add(linea);
        }

        JPanel arriba = new JPanel(new BorderLayout(0, 10));
        arriba.add(tarjetas, BorderLayout.NORTH);
        arriba.add(tasa, BorderLayout.CENTER);
        arriba.add(barras, BorderLayout.SOUTH);

        // Tabla
        JTable tabla = new JTable(datos);
        tabla.setEnabled(false); // solo lectura
        tabla.setRowHeight(28);
        tabla.setBackground(Estilo.TARJETA);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor,
                    boolean sel, boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                Color color = Estilo.TINTA;
                if ("Acertada".equals(valor)) {
                    color = Estilo.VERDE_OSCURO;
                } else if ("Fallada".equals(valor)) {
                    color = Estilo.ROJO;
                }
                setForeground(color);
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(Estilo.TARJETA);

        add(arriba, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel tarjeta(int numero, String texto) {
        JPanel caja = new JPanel(new GridLayout(2, 1));
        caja.setBackground(Estilo.TARJETA);
        caja.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));

        JLabel cifra = new JLabel(String.valueOf(numero), SwingConstants.CENTER);
        cifra.setFont(Estilo.negrita(28));
        caja.add(cifra);
        caja.add(new JLabel(texto, SwingConstants.CENTER));
        return caja;
    }
}