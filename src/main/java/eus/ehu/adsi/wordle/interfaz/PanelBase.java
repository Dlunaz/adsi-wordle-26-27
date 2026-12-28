package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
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

    // Tarjeta común para las pantallas que requieren iniciar sesión
    protected JPanel mostrarAccesoDenegado(String seccion) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 3, 6, 6, Estilo.TINTA),
                BorderFactory.createEmptyBorder(24, 32, 12, 32)));

        JLabel titulo = new JLabel("Acceso denegado");
        titulo.setFont(Estilo.negrita(20));
        titulo.setForeground(Estilo.TINTA);
        agregarTarjeta(tarjeta, titulo, 24);

        JLabel subtitulo = new JLabel("Debes iniciar sesión para acceder a " + seccion);
        subtitulo.setFont(Estilo.normal(13));
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);
        agregarTarjeta(tarjeta, subtitulo, 18);

        JButton login = new JButton("IR A LOGIN");
        login.setFont(Estilo.negrita(16));
        login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));
        agregarTarjeta(tarjeta, login, 44);

        JPanel centrado = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centrado.setOpaque(false);
        centrado.add(tarjeta);
        return centrado;
    }

    private void agregarTarjeta(JPanel tarjeta, JComponent pieza, int alto) {
        Dimension tamano = new Dimension(720, alto);
        pieza.setPreferredSize(tamano);
        pieza.setMaximumSize(tamano);
        pieza.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.add(pieza);
        tarjeta.add(Box.createVerticalStrut(12));
    }
}
