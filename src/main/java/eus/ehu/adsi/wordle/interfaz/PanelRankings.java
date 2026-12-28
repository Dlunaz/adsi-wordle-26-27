package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import eus.ehu.adsi.wordle.Sesion;

// Funcionalidad 5
public class PanelRankings extends PanelBase {

    private static final String GLOBAL = "Global";
    private static final String PERSONAL = "Mis estadísticas detalladas";

    private final JPanel cuerpo = new JPanel(new BorderLayout());
    private final JPanel filaColumnas = crearFilaColumnas();
    private final JPanel panelSegundoSelector = new JPanel(new CardLayout());
    private final SelectorVisual selectorClasificacion;
    private final SelectorVisual selectorOrden;
    private final SelectorVisual selectorAmbito;
    private final JLabel tituloRanking = new JLabel("Ranking Global");
    private final JLabel etiquetaOrden = new JLabel("");
    private final JLabel pieRanking = new JLabel("");
    private boolean actualizandoControles;

    public PanelRankings(VentanaPrincipal ventana) {
        super(ventana, "Rankings");

        // El modo diario (tipo 'DIARIA') no tiene opción propia: sus partidas cuentan en el ranking global.
        selectorClasificacion = new SelectorVisual("CLASIFICACIÓN", opcionesClasificacion());
        selectorOrden = new SelectorVisual("ORDENAR POR", new String[] {
                "% Victorias", "Racha máxima", "Media intentos", "Victorias totales"
        });
        selectorAmbito = new SelectorVisual("ÁMBITO", new String[] {
                GLOBAL, "Clásico", "Contrarreloj", "7 Letras", "Infinito"
        });

        panelSegundoSelector.setOpaque(false);
        panelSegundoSelector.add(selectorOrden, "orden");
        panelSegundoSelector.add(selectorAmbito, "ambito");

        contenido.setLayout(new BorderLayout(0, 18));
        contenido.setOpaque(false);
        contenido.add(crearBarraFiltros(), BorderLayout.NORTH);
        contenido.add(crearTarjetaRanking(), BorderLayout.CENTER);

        selectorClasificacion.combo.addActionListener(e -> {
            if (!actualizandoControles) {
                actualizarVista();
            }
        });
        selectorOrden.combo.addActionListener(e -> {
            if (!actualizandoControles) {
                actualizarVista();
            }
        });
        selectorAmbito.combo.addActionListener(e -> {
            if (!actualizandoControles) {
                actualizarVista();
            }
        });
    }

    @Override
    public void alMostrar() {
        actualizarOpcionesClasificacion();
        actualizarVista();
    }

    private String[] opcionesClasificacion() {
        // TODO: F5-10 pide ocultar la opción al invitado y mostrarle un mensaje de que debe
        // registrarse; ahora solo se oculta. Valorar si dejarlo así o mostrar además un aviso.
        if (Sesion.estaIdentificado()) {
            return new String[] {
                    GLOBAL, "Clásico", "Contrarreloj", "7 Letras", "Infinito", PERSONAL
            };
        }
        return new String[] {
                GLOBAL, "Clásico", "Contrarreloj", "7 Letras", "Infinito"
        };
    }

    private void actualizarOpcionesClasificacion() {
        actualizandoControles = true;
        selectorClasificacion.actualizarOpciones(opcionesClasificacion());
        actualizandoControles = false;
    }

    private JPanel crearBarraFiltros() {
        JPanel barra = new JPanel(new BorderLayout(14, 0));
        barra.setOpaque(false);

        JPanel selectores = new JPanel(new GridLayout(1, 2, 14, 0));
        selectores.setOpaque(false);
        selectores.add(selectorClasificacion);
        selectores.add(panelSegundoSelector);
        barra.add(selectores, BorderLayout.CENTER);

        JButton botonRecargar = new JButton("RECARGAR");
        botonRecargar.setFont(Estilo.negrita(10));
        botonRecargar.setForeground(Estilo.VERDE_OSCURO);
        botonRecargar.setBackground(Estilo.TARJETA);
        botonRecargar.setFocusPainted(false);
        botonRecargar.setMargin(new Insets(0, 0, 0, 0));
        botonRecargar.setToolTipText("Volver a consultar los datos del ranking");
        botonRecargar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.VERDE_OSCURO, 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        botonRecargar.addActionListener(e -> actualizarVista());

        JPanel contenedorAcciones = new JPanel(new GridBagLayout());
        contenedorAcciones.setOpaque(false);
        contenedorAcciones.add(botonRecargar);
        barra.add(contenedorAcciones, BorderLayout.EAST);

        return barra;
    }

    private void actualizarVista() {
        String clasificacion = selectorClasificacion.seleccion();
        CardLayout cartasSelector = (CardLayout) panelSegundoSelector.getLayout();
        if (PERSONAL.equals(clasificacion)) {
            cartasSelector.show(panelSegundoSelector, "ambito");
            mostrarEstadisticasPersonales(selectorAmbito.seleccion());
        } else {
            actualizarOpcionesOrden(clasificacion);
            cartasSelector.show(panelSegundoSelector, "orden");
            mostrarRanking(clasificacion, selectorOrden.seleccion());
        }
    }

    private void actualizarOpcionesOrden(String clasificacion) {
        List<String> opciones = new ArrayList<>(Arrays.asList(
                "% Victorias", "Racha máxima", "Media intentos", "Victorias totales"));
        if ("Clásico".equals(clasificacion) || "7 Letras".equals(clasificacion)) {
            opciones.add("Partidas jugadas");
            opciones.add("Aciertos 1.º");
        } else if ("Contrarreloj".equals(clasificacion)) {
            opciones.add("Tiempo medio");
            opciones.add("Mejor tiempo");
        } else if ("Infinito".equals(clasificacion)) {
            opciones.add("Mejor racha");
            opciones.add("Palabras acertadas");
        }
        actualizandoControles = true;
        selectorOrden.actualizarOpciones(opciones.toArray(new String[0]));
        actualizandoControles = false;
    }

    // TODO: capturar las excepciones al consultar Wordle (GestorRankings lanza RuntimeException)
    // en mostrarRanking y mostrarEstadisticasPersonales, y mostrar un mensaje de error en la tarjeta
    // en vez de dejar que falle el hilo de la interfaz.
    private void mostrarRanking(String clasificacion, String orden) {
        tituloRanking.setText("Ranking " + clasificacion);
        etiquetaOrden.setText("ORDEN: " + orden.toUpperCase(Locale.ROOT));
        actualizarColumnas(clasificacion);
        filaColumnas.setVisible(true);
        pieRanking.setVisible(false);
        cuerpo.removeAll();

        Object resultado;
        if (GLOBAL.equals(clasificacion)) {
            resultado = ventana.getWordle().obtenerRankingGlobal(orden);
        } else {
            resultado = ventana.getWordle().obtenerRankingPorModo(tipoModoDe(clasificacion), orden);
        }

        if (!(resultado instanceof List<?>) || ((List<?>) resultado).isEmpty()) {
            if (GLOBAL.equals(clasificacion)) {
                mostrarMensaje("El ranking global no está disponible",
                        "Todavía no hay partidas registradas.");
            } else {
                mostrarMensaje("El ranking " + clasificacion + " no está disponible",
                        "Todavía no hay partidas registradas en este modo.");
            }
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
        int posicionUsuario = -1;
        for (Map<String, Object> datos : filas) {
            if (Sesion.estaIdentificado() && datos.get("idUsuario") instanceof Number
                    && ((Number) datos.get("idUsuario")).intValue() == Sesion.getIdUsuario()) {
                posicionUsuario = posicion;
            }
            JPanel fila = crearFila(posicion++, datos, clasificacion);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
            lista.add(fila);
        }

        actualizarPieRanking(clasificacion, posicionUsuario);
        cuerpo.add(lista, BorderLayout.NORTH);
        cuerpo.revalidate();
        cuerpo.repaint();
    }

    private void actualizarPieRanking(String clasificacion, int posicionUsuario) {
        String ambito = clasificacion.toUpperCase(Locale.ROOT);
        if (!Sesion.estaIdentificado()) {
            pieRanking.setText("INICIA SESIÓN PARA VER TU POSICIÓN");
        } else if (posicionUsuario > 0) {
            pieRanking.setText("TU POSICIÓN EN " + ambito + ": # " + posicionUsuario);
        } else {
            pieRanking.setText("SIN PARTIDAS EN " + ambito);
        }
        pieRanking.setVisible(true);
    }

    private void mostrarEstadisticasPersonales(String ambito) {
        tituloRanking.setText(PERSONAL);
        String usuario = Sesion.estaIdentificado()
                ? Sesion.getNombreUsuario().toUpperCase(Locale.ROOT)
                : "INVITADO";
        etiquetaOrden.setText("SESIÓN: " + usuario);
        filaColumnas.setVisible(false);
        pieRanking.setVisible(false);
        cuerpo.removeAll();

        if (!Sesion.estaIdentificado()) {
            mostrarMensaje("Inicia sesión para ver tus estadísticas",
                    "Regístrate o inicia sesión para consultar tus estadísticas personales.");
            cuerpo.revalidate();
            cuerpo.repaint();
            return;
        }

        Object resultado = ventana.getWordle().obtenerEstadisticasDetalladas(
                Sesion.getIdUsuario(), tipoModoDe(ambito));
        if (!(resultado instanceof Map<?, ?>)) {
            mostrarMensaje("No se pudieron cargar tus estadísticas",
                    "Inténtalo de nuevo más tarde.");
            cuerpo.revalidate();
            cuerpo.repaint();
            return;
        }

        Map<?, ?> datos = (Map<?, ?>) resultado;
        int partidas = ((Number) datos.get("partidasJugadas")).intValue();
        if (partidas == 0) {
            mostrarMensaje("Todavía no tienes estadísticas",
                    "Juega tu primera partida para empezar a ver tus datos.");
            cuerpo.revalidate();
            cuerpo.repaint();
            return;
        }

        cuerpo.add(crearResumenEstadisticas(datos, ambito), BorderLayout.NORTH);
        cuerpo.revalidate();
        cuerpo.repaint();
    }

    // TODO: centralizar los identificadores de modo (p. ej. "Clásico" -> "Clasico") para no depender
    // de textos escritos a mano; revisar también mayúsculas y tildes. El modo diario ('DIARIA')
    // se queda como está: cuenta en el ranking global y no tiene clasificación propia.
    private String tipoModoDe(String clasificacion) {
        if (clasificacion == null || GLOBAL.equals(clasificacion)) {
            return null;
        }
        if ("Clásico".equals(clasificacion)) {
            return "Clasico";
        }
        return clasificacion;
    }

    private JPanel crearTarjetaRanking() {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(Estilo.TINTA);
        cabecera.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        tituloRanking.setFont(Estilo.negrita(18));
        tituloRanking.setForeground(Estilo.TARJETA);
        cabecera.add(tituloRanking, BorderLayout.WEST);

        etiquetaOrden.setFont(Estilo.negrita(10));
        etiquetaOrden.setForeground(Estilo.VERDE);
        etiquetaOrden.setHorizontalAlignment(SwingConstants.RIGHT);
        cabecera.add(etiquetaOrden, BorderLayout.EAST);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(filaColumnas, BorderLayout.SOUTH);

        cuerpo.setBackground(Estilo.TARJETA);

        pieRanking.setFont(Estilo.negrita(10));
        pieRanking.setForeground(Estilo.TEXTO_SUAVE);
        pieRanking.setHorizontalAlignment(SwingConstants.CENTER);
        pieRanking.setOpaque(true);
        pieRanking.setBackground(Estilo.CAMPO);
        pieRanking.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.TINTA),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        pieRanking.setVisible(false);

        tarjeta.add(norte, BorderLayout.NORTH);
        tarjeta.add(cuerpo, BorderLayout.CENTER);
        tarjeta.add(pieRanking, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearFilaColumnas() {
        JPanel fila = new JPanel(new BorderLayout());
        pintarColumnas(fila, GLOBAL);
        return fila;
    }

    private void actualizarColumnas(String clasificacion) {
        pintarColumnas(filaColumnas, clasificacion);
        filaColumnas.revalidate();
        filaColumnas.repaint();
    }

    private void pintarColumnas(JPanel fila, String clasificacion) {
        fila.removeAll();
        fila.setLayout(new BorderLayout());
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

        String[] columnas = columnasDe(clasificacion);
        JPanel metricas = new JPanel(new GridLayout(1, columnas.length));
        metricas.setOpaque(false);
        metricas.setPreferredSize(new Dimension(anchoMetricas(columnas.length), 0));
        for (String columna : columnas) {
            metricas.add(etiquetaColumnaCentrada(columna));
        }
        fila.add(metricas, BorderLayout.EAST);
    }

    private String[] columnasDe(String clasificacion) {
        List<String> columnas = new ArrayList<>(Arrays.asList(
                "% VICTORIAS", "RACHA MÁX.", "MEDIA INTENTOS", "VICTORIAS"));
        if ("Clásico".equals(clasificacion) || "7 Letras".equals(clasificacion)) {
            columnas.add("PARTIDAS");
            columnas.add("ACIERTOS 1.º");
        } else if ("Contrarreloj".equals(clasificacion)) {
            columnas.add("TIEMPO MEDIO");
            columnas.add("MEJOR TIEMPO");
        } else if ("Infinito".equals(clasificacion)) {
            columnas.add("MEJOR RACHA");
            columnas.add("PALABRAS ACERTADAS");
        }
        return columnas.toArray(new String[0]);
    }

    private int anchoMetricas(int numColumnas) {
        return numColumnas <= 4 ? 460 : 660;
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

    private JPanel crearFila(int posicion, Map<String, Object> datos, String clasificacion) {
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

        String[] valores = valoresMetricas(datos, clasificacion);
        JPanel metricas = new JPanel(new GridLayout(1, valores.length));
        metricas.setOpaque(false);
        metricas.setPreferredSize(new Dimension(anchoMetricas(valores.length), 0));
        for (int i = 0; i < valores.length; i++) {
            metricas.add(valorMetrica(valores[i], i == 0));
        }
        fila.add(metricas, BorderLayout.EAST);

        return fila;
    }

    private String[] valoresMetricas(Map<String, Object> datos, String clasificacion) {
        List<String> valores = new ArrayList<>();
        double porcentaje = ((Number) datos.get("porcentajeVictorias")).doubleValue();
        Object media = datos.get("mediaIntentos");
        valores.add(String.format(Locale.ROOT, "%.2f%%", porcentaje));
        valores.add(String.valueOf(datos.get("rachaMaxima")));
        valores.add(media == null
                ? "—"
                : String.format(Locale.ROOT, "%.2f", ((Number) media).doubleValue()));
        valores.add(String.valueOf(datos.get("victorias")));

        if ("Clásico".equals(clasificacion) || "7 Letras".equals(clasificacion)) {
            valores.add(String.valueOf(datos.get("partidasJugadas")));
            valores.add(String.valueOf(datos.get("aciertosPrimera")));
        } else if ("Contrarreloj".equals(clasificacion)) {
            valores.add(formatearTiempo(datos.get("tiempoMedio")));
            valores.add(formatearTiempo(datos.get("mejorTiempo")));
        } else if ("Infinito".equals(clasificacion)) {
            valores.add(String.valueOf(datos.get("mejorRacha")));
            valores.add(String.valueOf(datos.get("palabrasAcertadas")));
        }
        return valores.toArray(new String[0]);
    }

    private String formatearTiempo(Object segundos) {
        if (segundos == null) {
            return "—";
        }
        long total = Math.round(((Number) segundos).doubleValue());
        return String.format(Locale.ROOT, "%02d:%02d", total / 60, total % 60);
    }

    private JLabel valorMetrica(String texto, boolean destacado) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Estilo.negrita(14));
        etiqueta.setForeground(destacado ? Estilo.VERDE_OSCURO : Estilo.TINTA);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        return etiqueta;
    }

    private JPanel crearResumenEstadisticas(Map<?, ?> datos, String ambito) {
        JPanel resumen = new JPanel(new BorderLayout());
        resumen.setBackground(Estilo.TARJETA);

        List<String[]> extras = new ArrayList<>();
        if (!GLOBAL.equals(ambito)) {
            String modo = tipoModoDe(ambito);
            if ("Contrarreloj".equals(modo)) {
                extras.add(new String[] { "TIEMPO MEDIO", formatearTiempo(datos.get("tiempoMedio")) });
                extras.add(new String[] { "MEJOR TIEMPO", formatearTiempo(datos.get("mejorTiempo")) });
            } else if ("Infinito".equals(modo)) {
                extras.add(new String[] { "MEJOR RACHA",
                        String.valueOf(datos.get("mejorRacha")) });
                extras.add(new String[] { "PALABRAS ACERTADAS",
                        String.valueOf(datos.get("palabrasAcertadas")) });
            } else {
                extras.add(new String[] { "ACIERTOS 1.º",
                        String.valueOf(datos.get("aciertosPrimera")) });
            }
        }

        int columnas = extras.isEmpty() ? 3 : 4;
        JPanel rejilla = new JPanel(new GridLayout(0, columnas, 1, 1));
        rejilla.setBackground(Estilo.CAMPO);

        double porcentaje = ((Number) datos.get("porcentajeVictorias")).doubleValue();
        Object media = datos.get("mediaIntentos");
        rejilla.add(crearCeldaEstadistica("PARTIDAS JUGADAS",
                String.valueOf(datos.get("partidasJugadas"))));
        rejilla.add(crearCeldaEstadistica("VICTORIAS",
                String.valueOf(datos.get("victorias"))));
        rejilla.add(crearCeldaEstadistica("% VICTORIAS",
                String.format(Locale.ROOT, "%.2f%%", porcentaje)));
        rejilla.add(crearCeldaEstadistica("RACHA ACTUAL",
                String.valueOf(datos.get("rachaActual"))));
        rejilla.add(crearCeldaEstadistica("RACHA MÁXIMA",
                String.valueOf(datos.get("rachaMaxima"))));
        rejilla.add(crearCeldaEstadistica("MEDIA INTENTOS", media == null ? "—"
                : String.format(Locale.ROOT, "%.2f", ((Number) media).doubleValue())));
        for (String[] extra : extras) {
            rejilla.add(crearCeldaEstadistica(extra[0], extra[1]));
        }
        resumen.add(rejilla, BorderLayout.NORTH);

        JLabel pie = new JLabel(String.valueOf(datos.get("nombreUsuario")) + " · ÁMBITO "
                + ambito.toUpperCase(Locale.ROOT));
        pie.setFont(Estilo.negrita(10));
        pie.setForeground(Estilo.TEXTO_SUAVE);
        pie.setHorizontalAlignment(SwingConstants.CENTER);
        pie.setOpaque(true);
        pie.setBackground(Estilo.CAMPO);
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.TINTA),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        resumen.add(pie, BorderLayout.SOUTH);

        return resumen;
    }

    private JPanel crearCeldaEstadistica(String titulo, String valor) {
        JPanel celda = new JPanel(new BorderLayout(0, 4));
        celda.setBackground(Estilo.TARJETA);
        celda.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(Estilo.negrita(10));
        etiqueta.setForeground(Estilo.TEXTO_SUAVE);
        celda.add(etiqueta, BorderLayout.NORTH);

        JLabel numero = new JLabel(valor);
        numero.setFont(Estilo.negrita(20));
        numero.setForeground(Estilo.VERDE_OSCURO);
        celda.add(numero, BorderLayout.CENTER);
        return celda;
    }

    private void mostrarMensaje(String principalTexto, String secundariaTexto) {
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Estilo.TARJETA);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);

        JLabel principal = new JLabel(principalTexto);
        principal.setFont(Estilo.negrita(18));
        principal.setForeground(Estilo.TINTA);
        centro.add(principal, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel secundaria = new JLabel(secundariaTexto);
        secundaria.setFont(Estilo.normal(13));
        secundaria.setForeground(Estilo.TEXTO_SUAVE);
        centro.add(secundaria, gbc);

        cuerpo.add(centro, BorderLayout.CENTER);
    }

    private static class SelectorVisual extends JPanel {

        private final JComboBox<String> combo;

        SelectorVisual(String titulo, String[] opciones) {
            super(new BorderLayout(0, 2));
            setBackground(Estilo.TARJETA);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Estilo.TINTA, 2),
                    BorderFactory.createEmptyBorder(7, 12, 5, 8)));

            JLabel etiqueta = new JLabel(titulo);
            etiqueta.setFont(Estilo.negrita(10));
            etiqueta.setForeground(Estilo.TEXTO_SUAVE);
            add(etiqueta, BorderLayout.NORTH);

            combo = new JComboBox<>(opciones);
            combo.setFont(Estilo.negrita(14));
            combo.setForeground(Estilo.TINTA);
            combo.setBackground(Estilo.TARJETA);
            combo.setFocusable(false);
            combo.setBorder(BorderFactory.createEmptyBorder());
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    JLabel celda = (JLabel) super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                    celda.setFont(Estilo.negrita(14));
                    celda.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                    if (isSelected && index >= 0) {
                        celda.setBackground(Estilo.VERDE);
                        celda.setForeground(Estilo.TINTA);
                    } else {
                        celda.setBackground(Estilo.TARJETA);
                        celda.setForeground(Estilo.TINTA);
                    }
                    return celda;
                }
            });
            add(combo, BorderLayout.CENTER);
        }

        String seleccion() {
            return (String) combo.getSelectedItem();
        }

        void actualizarOpciones(String[] opciones) {
            String actual = seleccion();
            combo.setModel(new DefaultComboBoxModel<>(opciones));
            if (actual != null) {
                for (String opcion : opciones) {
                    if (opcion.equals(actual)) {
                        combo.setSelectedItem(actual);
                        break;
                    }
                }
            }
        }
    }
}
