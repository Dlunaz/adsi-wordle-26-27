package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Funcionalidad 5
public class PanelRankings extends PanelBase {

    private final JPanel cuerpo = new JPanel(new BorderLayout());

    public PanelRankings(VentanaPrincipal ventana) {
        super(ventana, "Rankings");

        contenido.setLayout(new BorderLayout(0, 18));
        contenido.setOpaque(false);
        contenido.add(crearTarjetaRanking(), BorderLayout.CENTER);
    }

    @Override
    public void alMostrar() {
        cargarRankingGlobal();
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

        cuerpo.setBackground(Estilo.TARJETA);

        tarjeta.add(norte, BorderLayout.NORTH);
        tarjeta.add(cuerpo, BorderLayout.CENTER);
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

    private void cargarRankingGlobal() {
        cuerpo.removeAll();

        Object resultado = ventana.getWordle().obtenerRankingGlobal("% Victorias");
        if (!(resultado instanceof List<?>) || ((List<?>) resultado).isEmpty()) {
            mostrarSinDatos();
            cuerpo.revalidate();
            cuerpo.repaint();
            return;
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> filas = (List<Map<String, Object>>) resultado;

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(Estilo.TARJETA);

        int posicion = 1;
        for (Map<String, Object> datos : filas) {
            JPanel fila = crearFila(posicion++, datos);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
            lista.add(fila);
        }

        cuerpo.add(lista, BorderLayout.NORTH);
        cuerpo.revalidate();
        cuerpo.repaint();
    }

    private JPanel crearFila(int posicion, Map<String, Object> datos) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setBackground(Estilo.TARJETA);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.CAMPO),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        JLabel rank = new JLabel(posicion + "º");
        rank.setFont(Estilo.negrita(14));
        rank.setForeground(posicion <= 3 ? Estilo.VERDE_OSCURO : Estilo.TINTA);
        rank.setPreferredSize(new Dimension(56, 0));
        fila.add(rank, BorderLayout.WEST);

        JLabel jugador = new JLabel(String.valueOf(datos.get("nombreUsuario")));
        jugador.setFont(Estilo.negrita(14));
        jugador.setForeground(Estilo.TINTA);
        jugador.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        fila.add(jugador, BorderLayout.CENTER);

        JPanel metricas = new JPanel(new GridLayout(1, 4));
        metricas.setOpaque(false);
        metricas.setPreferredSize(new Dimension(460, 0));

        double porcentaje = ((Number) datos.get("porcentajeVictorias")).doubleValue();
        Object media = datos.get("mediaIntentos");

        metricas.add(valorMetrica(String.format(Locale.ROOT, "%.2f%%", porcentaje), true));
        metricas.add(valorMetrica(String.valueOf(datos.get("rachaMaxima")), false));
        metricas.add(valorMetrica(
                media == null ? "—" : String.format(Locale.ROOT, "%.2f", ((Number) media).doubleValue()),
                false));
        metricas.add(valorMetrica(String.valueOf(datos.get("victorias")), false));
        fila.add(metricas, BorderLayout.EAST);

        return fila;
    }

    private JLabel valorMetrica(String texto, boolean destacado) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Estilo.negrita(14));
        etiqueta.setForeground(destacado ? Estilo.VERDE_OSCURO : Estilo.TINTA);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        return etiqueta;
    }

    private void mostrarSinDatos() {
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Estilo.TARJETA);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);

        JLabel principal = new JLabel("El ranking global no está disponible");
        principal.setFont(Estilo.negrita(18));
        principal.setForeground(Estilo.TINTA);
        centro.add(principal, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel secundaria = new JLabel("Todavía no hay partidas registradas.");
        secundaria.setFont(Estilo.normal(13));
        secundaria.setForeground(Estilo.TEXTO_SUAVE);
        centro.add(secundaria, gbc);

        cuerpo.add(centro, BorderLayout.CENTER);
    }
}
