package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.gestores.GestorDiaria;

// Funcionalidad 3
public class PanelDiaria extends PanelBase {

    private final TituloWordle titulo = new TituloWordle();
    private final TableroWordle tablero = new TableroWordle(6, 5);
    private final TecladoWordle teclado = new TecladoWordle();
    private final JLabel aviso = new JLabel(" ");
    private final StringBuilder intentoActual = new StringBuilder();
    private String palabraSecreta;
    private int filaActual;
    private boolean partidaTerminada;
    private final List<List<Integer>> coloresIntentos = new ArrayList<>();
    private final JButton compartir = new JButton("Compartir resultado");
    private boolean partidaGanada;

    public PanelDiaria(VentanaPrincipal ventana) {
        super(ventana, "Palabra diaria");
        contenido.setLayout(new BorderLayout(0, 12));

        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        tablero.setAlignmentX(Component.CENTER_ALIGNMENT);
        aviso.setAlignmentX(Component.CENTER_ALIGNMENT);
        teclado.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setMaximumSize(titulo.getPreferredSize());
        tablero.setMaximumSize(tablero.getPreferredSize());
        aviso.setFont(Estilo.negrita(12));
        aviso.setForeground(Estilo.TEXTO_SUAVE);
        aviso.setHorizontalAlignment(SwingConstants.CENTER);
        aviso.setPreferredSize(new Dimension(320, 18));
        aviso.setMaximumSize(aviso.getPreferredSize());
        teclado.setMaximumSize(teclado.getPreferredSize());
        compartir.setAlignmentX(Component.CENTER_ALIGNMENT);
        Estilo.primario(compartir);
        compartir.addActionListener(e -> compartirResultado());

        setFocusable(true);
        registrarTeclado();
        teclado.setAccionTecla(this::pulsarTecla);
    }

    @Override
    public void alMostrar() {
        ventana.getWordle().fijarDiaDeJuego();
        dibujar();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void dibujar() {
        contenido.removeAll();
        palabraSecreta = null;
        partidaTerminada = true;
        intentoActual.setLength(0);
        filaActual = 0;
        aviso.setText(" ");
        aviso.setForeground(Estilo.TEXTO_SUAVE);

        if (!Sesion.estaIdentificado()) {
            mostrarAccesoDenegado();
        } else {
            try {
                crearPestanas(Sesion.getIdUsuario());
            } catch (SQLException e) {
                contenido.add(new JLabel("Error al leer la base de datos"));
            }
        }

        contenido.revalidate();
        contenido.repaint();
    }

    private void mostrarAccesoDenegado() {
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

        JLabel subtitulo = new JLabel("Debes iniciar sesión para acceder a la palabra diaria");
        subtitulo.setFont(Estilo.normal(13));
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);
        agregarTarjeta(tarjeta, subtitulo, 18);

        JButton login = new JButton("IR A LOGIN");
        login.setFont(Estilo.negrita(16));
        login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));
        agregarTarjeta(tarjeta, login, 44);

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        arriba.setOpaque(false);
        arriba.add(tarjeta);
        contenido.add(arriba, BorderLayout.CENTER);
    }

    private void agregarTarjeta(JPanel tarjeta, JComponent pieza, int alto) {
        Dimension tamano = new Dimension(720, alto);
        pieza.setPreferredSize(tamano);
        pieza.setMaximumSize(tamano);
        pieza.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.add(pieza);
        tarjeta.add(Box.createVerticalStrut(12));
    }

    private void crearPestanas(int id) throws SQLException {
        JPanel juego = new JPanel();
        juego.setLayout(new BoxLayout(juego, BoxLayout.Y_AXIS));
        juego.setOpaque(false);
        juego.add(Box.createVerticalGlue());
        juego.add(titulo);
        juego.add(Box.createRigidArea(new Dimension(0, 12)));
        juego.add(tablero);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(aviso);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(compartir);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(teclado);
        juego.add(Box.createVerticalGlue());
        // Compensa la altura de las pestañas para que el tablero quede a la altura del clásico
        juego.add(Box.createRigidArea(new Dimension(0, 52)));

        filaActual = 0;
        partidaTerminada = false;
        coloresIntentos.clear();
        partidaGanada = false;
        intentoActual.setLength(0);
        aviso.setText(" ");
        aviso.setForeground(Estilo.TEXTO_SUAVE);
        tablero.vaciar();
        teclado.reiniciar();

        palabraSecreta = ventana.getWordle().obtenerPalabraDiaria();
        if (palabraSecreta != null) {
            System.out.println("[DEBUG] Palabra secreta (DIARIA): " + palabraSecreta);
        }
        if (palabraSecreta == null) {
            partidaTerminada = true;
            aviso.setForeground(Estilo.ROJO);
            aviso.setText("No se pudo cargar la palabra");
        } else {
            ventana.getWordle().crearPartida(palabraSecreta, id, "DIARIA");
            String progreso = ventana.getWordle().obtenerResumen(id);
            if (!progreso.isEmpty()) {
                for (String intento : progreso.split(",")) {
                    Object resultadoRestaurar = ventana.getWordle()
                            .jugarPartida(palabraSecreta, intento);
                    pintarFila(intento, resultadoRestaurar);
                    if (resultadoRestaurar instanceof Map) {
                        Object coloresObj = ((Map<?, ?>) resultadoRestaurar).get("resumenIntentoColor");
                        if (coloresObj instanceof List) {
                            coloresIntentos.add((List<Integer>) coloresObj);
                        }
                    }
                }
            }

            Object resultado = ventana.getWordle().comprobarDiaria(id);
            if (resultado != null) {
                partidaTerminada = true;
                partidaGanada = Boolean.TRUE.equals(resultado);
                if (partidaGanada) {
                    aviso.setForeground(Estilo.VERDE_OSCURO);
                    aviso.setText("¡Enhorabuena! Has acertado la palabra");
                } else {
                    aviso.setForeground(Estilo.ROJO);
                    aviso.setText("La palabra secreta era: " + palabraSecreta);
                }
            }
        }

        actualizarCompartir();

        JButton pestanaJugar = crearPestana("Jugar");
        JButton pestanaHistorico = crearPestana("Histórico");
        JPanel botonesPestanas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesPestanas.setOpaque(false);
        botonesPestanas.add(pestanaJugar);
        botonesPestanas.add(pestanaHistorico);

        // Línea que separa las pestañas del contenido, sin dibujarse debajo de los botones
        JPanel linea = new JPanel();
        linea.setOpaque(false);
        linea.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Estilo.TINTA));

        JPanel pestanas = new JPanel(new BorderLayout());
        pestanas.setOpaque(false);
        pestanas.add(botonesPestanas, BorderLayout.WEST);
        pestanas.add(linea, BorderLayout.CENTER);

        var partidas = ventana.getWordle().datosEstadisticasDiarias(id);
        JPanel historico = new PanelHistorico(partidas,
                ventana.getWordle().calcularEstadisticasDiaria(partidas));
        JPanel zona = new JPanel(new BorderLayout());
        zona.setOpaque(false);

        pestanaJugar.addActionListener(e -> mostrarVista(zona, juego, pestanaJugar, pestanaHistorico));
        pestanaHistorico.addActionListener(e -> mostrarVista(zona, historico, pestanaHistorico, pestanaJugar));

        contenido.add(pestanas, BorderLayout.NORTH);
        contenido.add(zona, BorderLayout.CENTER);
        mostrarVista(zona, juego, pestanaJugar, pestanaHistorico);
    }

    private JButton crearPestana(String texto) {
        JButton pestana = new JButton(texto);
        pestana.setPreferredSize(new Dimension(150, 40));
        pestana.setFocusPainted(false);
        pestana.setFocusable(false);
        pestana.setForeground(Estilo.TINTA);
        return pestana;
    }

    private void mostrarVista(JPanel zona, JPanel vista, JButton activa, JButton inactiva) {
        for (JButton pestana : new JButton[] {activa, inactiva}) {
            pestana.setBackground(pestana == activa ? Estilo.VERDE : Estilo.CAMPO);
            pestana.setFont(pestana == activa ? Estilo.negrita(14) : Estilo.normal(14));
        }
        zona.removeAll();
        zona.add(vista, BorderLayout.CENTER);
        zona.revalidate();
        zona.repaint();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void registrarTeclado() {
        InputMap entrada = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getActionMap();

        for (char letra = 'A'; letra <= 'Z'; letra++) {
            registrarLetra(entrada, acciones, letra);
        }
        registrarLetra(entrada, acciones, 'Ñ');

        String borrar = "borrar-diaria";
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), borrar);
        acciones.put(borrar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                borrarLetra();
            }
        });

        String comprobar = "comprobar-diaria";
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), comprobar);
        acciones.put(comprobar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                comprobarIntento();
            }
        });
    }

    private void registrarLetra(InputMap entrada, ActionMap acciones, char letra) {
        String nombre = "letra-diaria-" + letra;
        entrada.put(KeyStroke.getKeyStroke(Character.toLowerCase(letra)), nombre);
        entrada.put(KeyStroke.getKeyStroke(letra), nombre);
        acciones.put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                escribirLetra(letra);
            }
        });
    }

    private void pulsarTecla(String tecla) {
        if ("ENTER".equals(tecla)) {
            comprobarIntento();
            return;
        }
        if ("BORRAR".equals(tecla)) {
            borrarLetra();
            return;
        }
        if (tecla == null || tecla.length() != 1) {
            return;
        }
        char letra = Character.toUpperCase(tecla.charAt(0));
        if ((letra >= 'A' && letra <= 'Z') || letra == 'Ñ') {
            escribirLetra(letra);
        }
    }

    private void escribirLetra(char letra) {
        if (partidaTerminada || palabraSecreta == null || filaActual >= tablero.getFilas()
                || intentoActual.length() >= tablero.getColumnas()) {
            return;
        }
        aviso.setText(" ");
        tablero.ponerLetra(filaActual, intentoActual.length(), String.valueOf(letra));
        intentoActual.append(letra);
    }

    private void borrarLetra() {
        if (partidaTerminada || palabraSecreta == null || intentoActual.length() == 0) {
            return;
        }
        aviso.setText(" ");
        intentoActual.deleteCharAt(intentoActual.length() - 1);
        if (filaActual < tablero.getFilas()) {
            tablero.ponerLetra(filaActual, intentoActual.length(), "");
        }
    }

    @SuppressWarnings("unchecked")
    private void comprobarIntento() {
        if (partidaTerminada || palabraSecreta == null) {
            return;
        }
        if (intentoActual.length() != tablero.getColumnas()) {
            return;
        }

        String intento = intentoActual.toString();
        Map<String, Object> resultado = (Map<String, Object>) ventana.getWordle()
                .jugarPartida(palabraSecreta, intento);
        if (resultado == null || !Boolean.TRUE.equals(resultado.get("valida"))) {
            aviso.setForeground(Estilo.ROJO);
            aviso.setText("Palabra no válida");
            return;
        }

        List<Integer> colores = (List<Integer>) resultado.get("resumenIntentoColor");
        if (colores != null) {
            coloresIntentos.add(colores);
        }
        boolean ganado = Boolean.TRUE.equals(resultado.get("ganado"));
        Boolean ganada = ganado ? Boolean.TRUE
                : (filaActual == tablero.getFilas() - 1 ? Boolean.FALSE : null);

        try {
            int id = Sesion.getIdUsuario();
            String anterior = ventana.getWordle().obtenerResumen(id);
            String resumen = anterior.isEmpty() ? intento : anterior + "," + intento;
            ventana.getWordle().guardarPartidaDiaria(palabraSecreta, "DIARIA", id, ganada, resumen);
        } catch (SQLException e) {
            aviso.setForeground(Estilo.ROJO);
            aviso.setText("Error al leer la base de datos");
            return;
        }

        tablero.pintarFila(filaActual, colores);
        teclado.pintarIntento(intento, colores);
        intentoActual.setLength(0);

        if (ganado) {
            partidaTerminada = true;
            partidaGanada = true;
        } else {
            filaActual++;
            if (filaActual >= tablero.getFilas()) {
                partidaTerminada = true;
            }
        }

        if (ganada != null) {
            dibujar();
        } else {
            aviso.setForeground(Estilo.TEXTO_SUAVE);
            aviso.setText("No coincide");
        }
    }

    // F7-01/F7-02: solo se comparte una partida terminada y con sesión iniciada
    private void actualizarCompartir() {
        compartir.setEnabled(partidaTerminada && Sesion.estaIdentificado());
    }

    private void compartirResultado() {
        if (!partidaTerminada || !Sesion.estaIdentificado()) {
            return;
        }
        String detalle = "Fecha: " + GestorDiaria.diaDeJuego.toString();
        String resumen = CompartirResultado.generar("Diaria", partidaGanada,
                coloresIntentos, detalle);
        CompartirResultado.mostrar(this, resumen);
    }

    @SuppressWarnings("unchecked")
    private List<Integer> coloresDe(Object resultado) {
        if (resultado instanceof Map) {
            Object colores = ((Map<?, ?>) resultado).get("resumenIntentoColor");
            if (colores instanceof List) {
                return (List<Integer>) colores;
            }
        }
        return null;
    }

    private void pintarFila(String intento, Object resultado) {
        List<Integer> colores = coloresDe(resultado);
        if (colores == null || filaActual >= tablero.getFilas()) {
            return;
        }
        for (int col = 0; col < tablero.getColumnas() && col < intento.length(); col++) {
            tablero.ponerLetra(filaActual, col, String.valueOf(intento.charAt(col)));
        }
        tablero.pintarFila(filaActual, colores);
        teclado.pintarIntento(intento, colores);
        filaActual++;
    }
}
