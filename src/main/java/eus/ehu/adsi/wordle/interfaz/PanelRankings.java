package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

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

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(crearFilaColumnas(), BorderLayout.SOUTH);

        tarjeta.add(norte, BorderLayout.NORTH);
        return tarjeta;
    }

    private JPanel crearFilaColumnas() {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setBackground(Estilo.CAMPO);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.TINTA),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        JLabel rank = etiquetaColumna("RANK");
        rank.setPreferredSize(new Dimension(56, 0));
        fila.add(rank, BorderLayout.WEST);

        JLabel jugador = etiquetaColumna("JUGADOR");
        jugador.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        fila.add(jugador, BorderLayout.CENTER);

        JPanel metricas = new JPanel(new GridLayout(1, 4));
        metricas.setOpaque(false);
        metricas.setPreferredSize(new Dimension(460, 0));
        metricas.add(etiquetaColumnaCentrada("% VICTORIAS"));
        metricas.add(etiquetaColumnaCentrada("RACHA MÁX."));
        metricas.add(etiquetaColumnaCentrada("MEDIA INTENTOS"));
        metricas.add(etiquetaColumnaCentrada("VICTORIAS"));
        fila.add(metricas, BorderLayout.EAST);

        return fila;
    }

    private JLabel etiquetaColumna(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Estilo.negrita(10));
        etiqueta.setForeground(Estilo.TEXTO_SUAVE);
        return etiqueta;
    }

    private JLabel etiquetaColumnaCentrada(String texto) {
        JLabel etiqueta = etiquetaColumna(texto);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        return etiqueta;
    }
}
