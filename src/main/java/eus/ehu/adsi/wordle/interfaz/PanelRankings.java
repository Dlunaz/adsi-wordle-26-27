package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Funcionalidad 5
public class PanelRankings extends PanelBase {

    public PanelRankings(VentanaPrincipal ventana) {
        super(ventana, "Rankings");

        contenido.setLayout(new BorderLayout(0, 18));
        contenido.setOpaque(false);
        contenido.add(crearTarjetaRanking(), BorderLayout.CENTER);
    }

    private JPanel crearTarjetaRanking() {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(Estilo.TINTA);
        cabecera.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel titulo = new JLabel("Ranking Global");
        titulo.setFont(Estilo.negrita(18));
        titulo.setForeground(Estilo.TARJETA);
        cabecera.add(titulo, BorderLayout.WEST);

        tarjeta.add(cabecera, BorderLayout.NORTH);
        return tarjeta;
    }
}
