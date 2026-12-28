package eus.ehu.adsi.wordle.interfaz;

import java.awt.Component;

import javax.swing.JDialog;
import javax.swing.JOptionPane;

// Diálogos emergentes con los botones estilizados de forma común
public final class Dialogos {

    private Dialogos() {
    }

    public static void mostrarMensaje(Component padre, Object mensaje, String titulo, int tipoMensaje) {
        JOptionPane panel = new JOptionPane(mensaje, tipoMensaje, JOptionPane.DEFAULT_OPTION);
        JDialog dialogo = panel.createDialog(padre, titulo);
        Estilo.estilizarBotonesDialogo(dialogo);
        dialogo.setVisible(true);
        dialogo.dispose();
    }

    public static int mostrarOpciones(Component padre, Object mensaje, String titulo, int tipoMensaje,
            int opcionInicial, String... opciones) {
        JOptionPane panel = new JOptionPane(mensaje, tipoMensaje, JOptionPane.DEFAULT_OPTION,
                null, opciones, opciones[opcionInicial]);
        JDialog dialogo = panel.createDialog(padre, titulo);
        Estilo.estilizarBotonesDialogo(dialogo);
        dialogo.setVisible(true);
        dialogo.dispose();

        Object valor = panel.getValue();
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(valor)) {
                return i;
            }
        }
        return -1;
    }
}
