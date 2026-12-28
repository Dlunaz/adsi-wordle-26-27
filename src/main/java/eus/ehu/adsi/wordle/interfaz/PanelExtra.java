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
import javax.swing.Timer;

import eus.ehu.adsi.wordle.Sesion;

// Funcionalidad 2
public class PanelExtra extends PanelBase {

    private static final String CONTRARRELOJ = "Contrarreloj";
    private static final String SIETE_LETRAS = "7 Letras";
    private static final String INFINITO = "Infinito";
    private static final int TIEMPO_INICIAL = 5 * 60;
    private static final int MAX_INTENTOS = 6;

    private final JButton pestanaContrarreloj = crearPestana(CONTRARRELOJ);
    private final JButton pestanaSiete = crearPestana(SIETE_LETRAS);
    private final JButton pestanaInfinito = crearPestana(INFINITO);

    private final TituloWordle titulo = new TituloWordle();
    private final TecladoWordle teclado = new TecladoWordle();
    private final JLabel info = new JLabel(" ");
    private final JLabel aviso = new JLabel(" ");
    private final StringBuilder intentoActual = new StringBuilder();
    private final List<String> resumenIntentos = new ArrayList<>();

    private JPanel zona;
    private TableroWordle tablero;
    private JButton nuevaPartida;
    private String modoActual;
    private String palabraSecreta;
    private int idPartida;
    private int filaActual;
    private int tiempoRestante;
    private int racha;
    private boolean partidaTerminada;
    private final List<List<Integer>> coloresIntentos = new ArrayList<>();
    private final JButton compartir = new JButton("Compartir resultado");
    private boolean partidaGanada;
    private Timer temporizador;

    public PanelExtra(VentanaPrincipal ventana) {
        super(ventana, "Modos extra");
        contenido.setLayout(new BorderLayout(0, 12));

        pestanaContrarreloj.addActionListener(e -> mostrarModo(CONTRARRELOJ));
        pestanaSiete.addActionListener(e -> mostrarModo(SIETE_LETRAS));
        pestanaInfinito.addActionListener(e -> mostrarModo(INFINITO));

        setFocusable(true);
        compartir.setFont(Estilo.negrita(12));
        compartir.setAlignmentX(Component.CENTER_ALIGNMENT);
        compartir.setPreferredSize(new Dimension(160, 30));
        compartir.setFocusPainted(false);
        compartir.setFocusable(false);
        Estilo.primario(compartir);
        compartir.addActionListener(e -> compartirResultado());

        registrarTeclado();
    }

    @Override
    public void alMostrar() {
        detenerTimer();
        contenido.removeAll();
        modoActual = null;
        tablero = null;
        nuevaPartida = null;
        partidaTerminada = true;
        contenido.setLayout(new BorderLayout(0, 12));

        if (!Sesion.estaIdentificado()) {
            contenido.add(mostrarAccesoDenegado(), BorderLayout.CENTER);
        } else {
            contenido.add(crearCabecera(), BorderLayout.NORTH);
            zona = new JPanel(new BorderLayout());
            zona.setOpaque(false);
            contenido.add(zona, BorderLayout.CENTER);
            mostrarModo(CONTRARRELOJ);
        }

        contenido.revalidate();
        contenido.repaint();
    }

    private JPanel crearCabecera() {
        JPanel botonesPestanas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesPestanas.setOpaque(false);
        botonesPestanas.add(pestanaContrarreloj);
        botonesPestanas.add(pestanaSiete);
        botonesPestanas.add(pestanaInfinito);

        JPanel linea = new JPanel();
        linea.setOpaque(false);
        linea.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Estilo.TINTA));

        JPanel cabecera = new JPanel(new BorderLayout(8, 0));
        cabecera.setOpaque(false);
        cabecera.add(botonesPestanas, BorderLayout.WEST);
        cabecera.add(linea, BorderLayout.CENTER);
        return cabecera;
    }

    private JButton crearPestana(String texto) {
        JButton pestana = new JButton(texto);
        pestana.setPreferredSize(new Dimension(150, 40));
        pestana.setFocusPainted(false);
        pestana.setFocusable(false);
        pestana.setForeground(Estilo.TINTA);
        return pestana;
    }

    private JPanel mostrarAccesoDenegado() {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 3, 6, 6, Estilo.TINTA),
                BorderFactory.createEmptyBorder(24, 32, 12, 32)));

        JLabel tituloAviso = new JLabel("Acceso denegado");
        tituloAviso.setFont(Estilo.negrita(20));
        tituloAviso.setForeground(Estilo.TINTA);
        JLabel subtitulo = new JLabel("Debes iniciar sesión para acceder a los modos extra");
        subtitulo.setFont(Estilo.normal(13));
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);
        JButton login = new JButton("IR A LOGIN");
        login.setFont(Estilo.negrita(16));
        login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));

        agregarTarjeta(tarjeta, tituloAviso, 24);
        agregarTarjeta(tarjeta, subtitulo, 18);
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

    private void mostrarModo(String modo) {
        detenerTimer();
        modoActual = modo;

        pestanaContrarreloj.setBackground(CONTRARRELOJ.equals(modo) ? Estilo.VERDE : Estilo.CAMPO);
        pestanaContrarreloj.setFont(CONTRARRELOJ.equals(modo) ? Estilo.negrita(14) : Estilo.normal(14));
        pestanaSiete.setBackground(SIETE_LETRAS.equals(modo) ? Estilo.VERDE : Estilo.CAMPO);
        pestanaSiete.setFont(SIETE_LETRAS.equals(modo) ? Estilo.negrita(14) : Estilo.normal(14));
        pestanaInfinito.setBackground(INFINITO.equals(modo) ? Estilo.VERDE : Estilo.CAMPO);
        pestanaInfinito.setFont(INFINITO.equals(modo) ? Estilo.negrita(14) : Estilo.normal(14));

        iniciarPartida();
    }

    private void iniciarPartida() {
        detenerTimer();

        int columnas = SIETE_LETRAS.equals(modoActual) ? 7 : 5;
        tablero = new TableroWordle(MAX_INTENTOS, columnas);
        tablero.setAlignmentX(Component.CENTER_ALIGNMENT);
        tablero.setMaximumSize(tablero.getPreferredSize());

        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setMaximumSize(titulo.getPreferredSize());
        info.setFont(Estilo.negrita(12));
        info.setForeground(Estilo.TINTA);
        info.setHorizontalAlignment(SwingConstants.CENTER);
        aviso.setFont(Estilo.negrita(12));
        aviso.setForeground(Estilo.TEXTO_SUAVE);
        aviso.setHorizontalAlignment(SwingConstants.CENTER);
        aviso.setAlignmentX(Component.CENTER_ALIGNMENT);
        aviso.setPreferredSize(new Dimension(520, 18));
        aviso.setMaximumSize(aviso.getPreferredSize());
        teclado.setAlignmentX(Component.CENTER_ALIGNMENT);
        teclado.setMaximumSize(teclado.getPreferredSize());
        teclado.setAccionTecla(this::pulsarTecla);

        nuevaPartida = new JButton("NUEVA PARTIDA");
        nuevaPartida.setFont(Estilo.negrita(12));
        nuevaPartida.setPreferredSize(new Dimension(160, 30));
        nuevaPartida.setFocusPainted(false);
        nuevaPartida.setFocusable(false);
        Estilo.primario(nuevaPartida);
        nuevaPartida.addActionListener(e -> iniciarPartida());

        JPanel barraInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        barraInfo.setOpaque(false);
        barraInfo.add(info);
        barraInfo.add(nuevaPartida);

        filaActual = 0;
        partidaTerminada = false;
        partidaGanada = false;
        intentoActual.setLength(0);
        resumenIntentos.clear();
        coloresIntentos.clear();
        compartir.setEnabled(false);
        aviso.setText(" ");
        aviso.setForeground(Estilo.TEXTO_SUAVE);

        if (CONTRARRELOJ.equals(modoActual)) {
            tiempoRestante = TIEMPO_INICIAL;
            palabraSecreta = ventana.getWordle().obtenerPalabra();
            if (palabraSecreta != null) {
                System.out.println("[DEBUG] Palabra secreta (CONTRARRELOJ): " + palabraSecreta);
            }
            if (palabraSecreta == null) {
                partidaTerminada = true;
                aviso.setForeground(Estilo.ROJO);
                aviso.setText("No se pudo cargar la palabra");
            } else {
                idPartida = ventana.getWordle().crearPartida(palabraSecreta, Sesion.getIdUsuario(), CONTRARRELOJ);
                actualizarInfo();
                iniciarTimer();
            }
        } else if (SIETE_LETRAS.equals(modoActual)) {
            palabraSecreta = ventana.getWordle().obtenerPalabra7letras();
            if (palabraSecreta != null) {
                System.out.println("[DEBUG] Palabra secreta (7 LETRAS): " + palabraSecreta);
            }
            if (palabraSecreta == null) {
                partidaTerminada = true;
                aviso.setForeground(Estilo.ROJO);
                aviso.setText("No se pudo cargar la palabra");
            } else {
                idPartida = ventana.getWordle().crearPartida(palabraSecreta, Sesion.getIdUsuario(), SIETE_LETRAS);
                actualizarInfo();
            }
        } else {
            racha = 0;
            palabraSecreta = ventana.getWordle().obtenerPalabra();
            if (palabraSecreta != null) {
                System.out.println("[DEBUG] Palabra secreta (INFINITO): " + palabraSecreta);
            }
            if (palabraSecreta == null) {
                partidaTerminada = true;
                aviso.setForeground(Estilo.ROJO);
                aviso.setText("No se pudo cargar la palabra");
            } else {
                idPartida = ventana.getWordle().crearPartida(palabraSecreta, Sesion.getIdUsuario(), INFINITO);
                actualizarInfo();
            }
        }

        JPanel juego = new JPanel();
        juego.setLayout(new BoxLayout(juego, BoxLayout.Y_AXIS));
        juego.setOpaque(false);
        juego.add(Box.createVerticalGlue());
        juego.add(titulo);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(barraInfo);
        juego.add(Box.createRigidArea(new Dimension(0, 6)));
        juego.add(tablero);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(aviso);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(compartir);
        juego.add(Box.createRigidArea(new Dimension(0, 8)));
        juego.add(teclado);
        juego.add(Box.createVerticalGlue());

        zona.removeAll();
        zona.add(juego, BorderLayout.CENTER);
        zona.revalidate();
        zona.repaint();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void iniciarTimer() {
        detenerTimer();
        temporizador = new Timer(1000, e -> {
            if (partidaTerminada || !isShowing()) {
                detenerTimer();
                return;
            }
            tiempoRestante--;
            if (tiempoRestante <= 0) {
                tiempoRestante = 0;
                actualizarInfo();
                terminarPartida(false, "TIEMPO AGOTADO · ERA \"" + palabraSecreta + "\"");
            } else {
                actualizarInfo();
            }
        });
        temporizador.start();
    }

    private void detenerTimer() {
        if (temporizador != null) {
            temporizador.stop();
        }
    }

    private void actualizarInfo() {
        if (CONTRARRELOJ.equals(modoActual)) {
            info.setText("CONTRARRELOJ  ·  TIEMPO " + formatearTiempo(tiempoRestante)
                    + "  ·  INTENTOS " + resumenIntentos.size() + "/" + MAX_INTENTOS);
        } else if (SIETE_LETRAS.equals(modoActual)) {
            info.setText("7 LETRAS  ·  INTENTOS " + resumenIntentos.size() + "/" + MAX_INTENTOS);
        } else if (INFINITO.equals(modoActual)) {
            info.setText("INFINITO  ·  RACHA " + racha
                    + "  ·  INTENTOS " + resumenIntentos.size());
        }
    }

    private String formatearTiempo(int segundos) {
        return String.format("%02d:%02d", segundos / 60, segundos % 60);
    }

    private void registrarTeclado() {
        InputMap entrada = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getActionMap();

        for (char letra = 'A'; letra <= 'Z'; letra++) {
            registrarLetra(entrada, acciones, letra);
        }
        registrarLetra(entrada, acciones, 'Ñ');

        String borrar = "borrar-extra";
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), borrar);
        acciones.put(borrar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                borrarLetra();
            }
        });

        String comprobar = "comprobar-extra";
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), comprobar);
        acciones.put(comprobar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                comprobarIntento();
            }
        });
    }

    private void registrarLetra(InputMap entrada, ActionMap acciones, char letra) {
        String nombre = "letra-extra-" + letra;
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
        if (partidaTerminada || palabraSecreta == null || tablero == null
                || filaActual >= tablero.getFilas()
                || intentoActual.length() >= tablero.getColumnas()) {
            return;
        }
        if (CONTRARRELOJ.equals(modoActual) && tiempoRestante <= 0) {
            return;
        }
        aviso.setText(" ");
        aviso.setForeground(Estilo.TEXTO_SUAVE);
        tablero.ponerLetra(filaActual, intentoActual.length(), String.valueOf(letra));
        intentoActual.append(letra);
    }

    private void borrarLetra() {
        if (partidaTerminada || palabraSecreta == null || tablero == null
                || intentoActual.length() == 0) {
            return;
        }
        aviso.setText(" ");
        aviso.setForeground(Estilo.TEXTO_SUAVE);
        intentoActual.deleteCharAt(intentoActual.length() - 1);
        if (filaActual < tablero.getFilas()) {
            tablero.ponerLetra(filaActual, intentoActual.length(), "");
        }
    }

    @SuppressWarnings("unchecked")
    private List<Integer> coloresDe(Object resultado) {
        if (resultado instanceof Map) {
            Object colores = ((Map<?, ?>) resultado).get("resumenIntentoColor");
            if (colores instanceof List) {
                List<?> lista = (List<?>) colores;
                List<Integer> salida = new ArrayList<>();
                for (Object valor : lista) {
                    salida.add(valor instanceof Number ? ((Number) valor).intValue() : 0);
                }
                return salida;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void comprobarIntento() {
        if (partidaTerminada || palabraSecreta == null || tablero == null) {
            return;
        }
        if (CONTRARRELOJ.equals(modoActual) && tiempoRestante <= 0) {
            terminarPartida(false, "TIEMPO AGOTADO · ERA \"" + palabraSecreta + "\"");
            return;
        }
        if (intentoActual.length() != tablero.getColumnas()) {
            if (SIETE_LETRAS.equals(modoActual)) {
                aviso.setForeground(Estilo.ROJO);
                aviso.setText("Completa las 7 letras");
            }
            return;
        }

        String intento = intentoActual.toString();
        Object resultado = ventana.getWordle().jugarPartida(palabraSecreta, intento);
        Map<String, Object> datos = resultado instanceof Map ? (Map<String, Object>) resultado : null;
        if (datos == null || !Boolean.TRUE.equals(datos.get("valida"))) {
            aviso.setForeground(Estilo.ROJO);
            aviso.setText("Palabra no válida");
            return;
        }

        List<Integer> colores = coloresDe(resultado);
        if (colores == null) {
            colores = new ArrayList<>();
        }
        coloresIntentos.add(colores);
        boolean ganado = Boolean.TRUE.equals(datos.get("ganado"));

        resumenIntentos.add(intento);
        tablero.pintarFila(filaActual, colores);
        teclado.pintarIntento(intento, colores);
        intentoActual.setLength(0);

        if (INFINITO.equals(modoActual) && ganado) {
            racha++;
            filaActual = 0;
            String nueva = ventana.getWordle().obtenerPalabra();
            if (nueva != null) {
                System.out.println("[DEBUG] Palabra secreta (INFINITO): " + nueva);
            }
            if (nueva == null) {
                partidaTerminada = true;
                aviso.setForeground(Estilo.ROJO);
                aviso.setText("No se pudo cargar una nueva palabra");
                guardarPartida(false);
                return;
            }
            palabraSecreta = nueva;
            tablero.vaciar();
            teclado.reiniciar();
            aviso.setForeground(Estilo.VERDE_OSCURO);
            aviso.setText("¡Correcto! Sigue la racha");
            actualizarInfo();
            SwingUtilities.invokeLater(this::requestFocusInWindow);
            return;
        }

        if (ganado) {
            aviso.setForeground(Estilo.VERDE_OSCURO);
            aviso.setText("¡BIEN HECHO! HAS GANADO");
            terminarPartida(true, aviso.getText());
            return;
        }

        filaActual++;
        if (filaActual >= MAX_INTENTOS) {
            if (INFINITO.equals(modoActual)) {
                terminarPartida(false, "RACHA FINALIZADA · RACHA " + racha
                        + " · MEDIA " + String.format("%.2f", promedioInfinito()));
            } else {
                terminarPartida(false, "PARTIDA PERDIDA · ERA \"" + palabraSecreta + "\"");
            }
        } else {
            actualizarInfo();
            aviso.setForeground(Estilo.TEXTO_SUAVE);
            aviso.setText("No coincide");
        }
    }

    private double promedioInfinito() {
        int palabrasJugadas = racha + 1;
        return palabrasJugadas > 0 ? (double) resumenIntentos.size() / palabrasJugadas : 0.0;
    }

    private void terminarPartida(boolean ganada, String mensaje) {
        partidaTerminada = true;
        partidaGanada = ganada;
        detenerTimer();
        aviso.setForeground(ganada ? Estilo.VERDE_OSCURO : Estilo.ROJO);
        aviso.setText(mensaje);
        actualizarInfo();
        guardarPartida(ganada);
        actualizarCompartir();
    }

    // F7-01/F7-02: solo se comparte una partida terminada y con sesión iniciada
    private void actualizarCompartir() {
        compartir.setEnabled(partidaTerminada && Sesion.estaIdentificado());
    }

    private void compartirResultado() {
        if (!partidaTerminada || !Sesion.estaIdentificado()) {
            return;
        }
        String resumen = CompartirResultado.generar(modoActual, partidaGanada,
                coloresIntentos, detalleCompartido());
        CompartirResultado.mostrar(this, resumen);
    }

    private String detalleCompartido() {
        if (CONTRARRELOJ.equals(modoActual)) {
            int transcurrido = TIEMPO_INICIAL - tiempoRestante;
            return "Tiempo: " + formatearTiempo(transcurrido);
        }
        if (INFINITO.equals(modoActual)) {
            int partidasJugadas = racha + 1;
            int ganadas = racha;
            return String.format("Partidas ganadas: %d/%d · Media de intentos: %.2f",
                    ganadas, partidasJugadas, promedioInfinito());
        }
        return null;
    }

    private void guardarPartida(boolean ganada) {
        try {
            Integer tiempo = CONTRARRELOJ.equals(modoActual)
                    ? Integer.valueOf(TIEMPO_INICIAL - tiempoRestante) : null;
            Integer rachaFinal = INFINITO.equals(modoActual) ? Integer.valueOf(racha) : null;
            Double promedio = INFINITO.equals(modoActual) ? Double.valueOf(promedioInfinito()) : null;
            ventana.getWordle().guardarPartidaExtra(
                    Sesion.getIdUsuario(),
                    idPartida,
                    palabraSecreta,
                    modoActual,
                    ganada,
                    String.join(",", resumenIntentos),
                    tiempo,
                    rachaFinal,
                    promedio);
        } catch (SQLException e) {
            aviso.setForeground(Estilo.ROJO);
            aviso.setText("Error al guardar la partida");
        }
    }
}
