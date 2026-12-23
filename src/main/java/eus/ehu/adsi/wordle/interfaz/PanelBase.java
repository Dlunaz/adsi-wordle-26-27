package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Pantalla con título. Cada funcionalidad añade sus componentes a "contenido"
public abstract class PanelBase extends JPanel {

    protected final VentanaPrincipal ventana;
    protected final JPanel contenido = new JPanel();

    protected PanelBase(VentanaPrincipal ventana, String titulo) {
        super(new BorderLayout(0, 24));
        this.ventana = ventana;
        setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

        JLabel cabecera = new JLabel(titulo.toUpperCase());
        cabecera.setFont(Estilo.negrita(32));
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Estilo.TINTA),
                BorderFactory.createEmptyBorder(0, 0, 16, 0)));

        add(cabecera, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
    }

    // Se ejecuta cada vez que se muestra la pantalla: sobrescribir para recargar datos
    public void alMostrar() {
    }
}
