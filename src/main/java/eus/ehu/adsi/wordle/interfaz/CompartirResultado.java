package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

// Genera el resumen compartible de una partida terminada y lo copia al portapapeles
public final class CompartirResultado {

    private static final String VERDE = "\uD83D\uDFE9";
    private static final String AMARILLO = "\uD83D\uDFE8";
    private static final String GRIS = "\u2B1B";
    private static final int CUADRADO_VERDE = 0x1F7E9;
    private static final int CUADRADO_AMARILLO = 0x1F7E8;
    private static final int CUADRADO_GRIS = 0x2B1B;
    private static final Color COLOR_VERDE = Estilo.VERDE;
    private static final Color COLOR_AMARILLO = new Color(0xFFD63D);
    private static final Color COLOR_GRIS = new Color(0x535B5B);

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

        JPanel vista = new JPanel();
        vista.setLayout(new BoxLayout(vista, BoxLayout.Y_AXIS));
        vista.setBackground(Estilo.CAMPO);
        vista.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] lineas = resumen.split("\n", -1);
        int alto = 24;
        boolean primeraFila = true;
        for (String linea : lineas) {
            if (esFilaCuadrados(linea)) {
                if (primeraFila) {
                    vista.add(Box.createRigidArea(new Dimension(0, 6)));
                    alto += 6;
                    primeraFila = false;
                }
                vista.add(filaCuadrados(linea));
                vista.add(Box.createRigidArea(new Dimension(0, 6)));
                alto += 38;
            } else {
                JLabel etiqueta = new JLabel(linea);
                etiqueta.setFont(Estilo.normal(14));
                etiqueta.setForeground(Estilo.TINTA);
                etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
                vista.add(etiqueta);
                alto += 22;
            }
        }

        JScrollPane scroll = new JScrollPane(vista);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
        scroll.getViewport().setBackground(Estilo.CAMPO);
        scroll.setPreferredSize(new Dimension(400, Math.min(300, alto)));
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

    private static boolean esFilaCuadrados(String linea) {
        if (linea.isEmpty()) {
            return false;
        }
        for (int i = 0; i < linea.length(); ) {
            int punto = linea.codePointAt(i);
            if (punto != CUADRADO_VERDE && punto != CUADRADO_AMARILLO && punto != CUADRADO_GRIS) {
                return false;
            }
            i += Character.charCount(punto);
        }
        return true;
    }

    private static JComponent filaCuadrados(String linea) {
        JPanel fila = new JPanel();
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        boolean primera = true;
        for (int i = 0; i < linea.length(); ) {
            int punto = linea.codePointAt(i);
            Color color = punto == CUADRADO_VERDE ? COLOR_VERDE
                    : (punto == CUADRADO_AMARILLO ? COLOR_AMARILLO : COLOR_GRIS);
            if (!primera) {
                fila.add(Box.createRigidArea(new Dimension(6, 0)));
            }
            primera = false;
            JLabel cuadrado = new JLabel();
            cuadrado.setOpaque(true);
            cuadrado.setBackground(color);
            cuadrado.setPreferredSize(new Dimension(32, 32));
            cuadrado.setMinimumSize(new Dimension(32, 32));
            cuadrado.setMaximumSize(new Dimension(32, 32));
            cuadrado.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Estilo.TINTA, 2),
                    BorderFactory.createEmptyBorder(2, 2, 2, 2)));
            fila.add(cuadrado);
            i += Character.charCount(punto);
        }
        fila.add(Box.createHorizontalGlue());
        return fila;
    }
}
