package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

// Genera el resumen compartible de una partida terminada y lo copia al portapapeles
public final class CompartirResultado {

    private static final String VERDE = "\uD83D\uDFE9";
    private static final String AMARILLO = "\uD83D\uDFE8";
    private static final String GRIS = "\u2B1B";

    private CompartirResultado() {
    }

    public static String generar(String modo, boolean ganada, List<List<Integer>> colores, String detalle) {
        StringBuilder resumen = new StringBuilder();
        resumen.append("Wordle ADSI - ").append(modo).append("\n");
        resumen.append(ganada ? "Resultado: ¡Ganada!" : "Resultado: Perdida").append("\n");
        resumen.append("Intentos: ").append(colores.size()).append("\n");
        if (detalle != null && !detalle.isBlank()) {
            resumen.append(detalle).append("\n");
        }
        for (List<Integer> fila : colores) {
            resumen.append(cuadrados(fila)).append("\n");
        }
        return resumen.toString().stripTrailing();
    }

    private static String cuadrados(List<Integer> colores) {
        StringBuilder fila = new StringBuilder();
        if (colores == null) {
            return fila.toString();
        }
        for (Integer color : colores) {
            if (color != null && color == 2) {
                fila.append(VERDE);
            } else if (color != null && color == 1) {
                fila.append(AMARILLO);
            } else {
                fila.append(GRIS);
            }
        }
        return fila.toString();
    }

    public static void copiar(String resumen) {
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(resumen), null);
    }

    // Copia el resumen y muestra una vista previa modal
    public static void mostrar(Component padre, String resumen) {
        copiar(resumen);

        JDialog dialogo = new JDialog(
                SwingUtilities.getWindowAncestor(padre),
                "Compartir resultado",
                Dialog.ModalityType.APPLICATION_MODAL);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Estilo.TARJETA);
        raiz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 2),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel titulo = new JLabel("RESULTADO DE LA PARTIDA");
        titulo.setFont(Estilo.negrita(18));
        titulo.setForeground(Estilo.TINTA);
        raiz.add(titulo, BorderLayout.NORTH);

        JTextArea area = new JTextArea(resumen);
        area.setEditable(false);
        area.setFocusable(false);
        area.setFont(fuenteEmoji(14));
        area.setBackground(Estilo.CAMPO);
        area.setForeground(Estilo.TINTA);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        int lineas = Math.min(14, resumen.split("\n", -1).length + 1);
        area.setRows(lineas);
        area.setColumns(32);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
        scroll.setPreferredSize(new Dimension(380, Math.min(280, 26 + lineas * 20)));
        raiz.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);

        JLabel copiado = new JLabel("Resumen copiado al portapapeles");
        copiado.setFont(Estilo.negrita(13));
        copiado.setForeground(Estilo.VERDE_OSCURO);
        pie.add(copiado, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);

        JButton copiar = new JButton("COPIAR DE NUEVO");
        Estilo.primario(copiar);
        copiar.addActionListener(e -> copiar(resumen));

        JButton cerrar = new JButton("CERRAR");
        Estilo.primario(cerrar);
        cerrar.addActionListener(e -> dialogo.dispose());

        botones.add(copiar);
        botones.add(cerrar);
        pie.add(botones, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(raiz);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
    }

    // Consolas no tiene glifos de emoji; buscamos una fuente que sí los muestre
    private static Font fuenteEmoji(int tamano) {
        String[] preferidas = {
                "Segoe UI Emoji", "Segoe UI Symbol", "Apple Color Emoji",
                "Noto Color Emoji", Font.DIALOG
        };
        Set<String> disponibles = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String nombre : preferidas) {
            if (disponibles.contains(nombre)) {
                Font fuente = new Font(nombre, Font.PLAIN, tamano);
                if (fuente.canDisplayUpTo("\uD83D\uDFE9\uD83D\uDFE8\u2B1B") == -1) {
                    return fuente;
                }
            }
        }
        return Estilo.normal(tamano);
    }
}
