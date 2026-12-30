package eus.ehu.adsi.wordle.interfaz;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import eus.ehu.adsi.wordle.Sesion;

// Funcionalidad 2
public class PanelClasico extends PanelBase {

    private final TituloWordle titulo = new TituloWordle();
    private final TableroWordle tablero = new TableroWordle(6, 5);
    private final TecladoWordle teclado = new TecladoWordle();
    private final JLabel aviso = new JLabel(" ");
    private final StringBuilder intentoActual = new StringBuilder();
    private String palabraSecreta;
    private int filaActual;
    private boolean partidaTerminada;
    private final List<List<Integer>> coloresIntentos = new ArrayList<>();
    private final List<String> resumenIntentos = new ArrayList<>();
    private final JButton compartir = new JButton("Compartir resultado");
    private boolean partidaGanada;
    private int idPartida;

    public PanelClasico(VentanaPrincipal ventana) {
        super(ventana, "Modo clásico");

        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        tablero.setAlignmentX(Component.CENTER_ALIGNMENT);
        aviso.setAlignmentX(Component.CENTER_ALIGNMENT);
        teclado.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setMaximumSize(titulo.getPreferredSize());
        tablero.setMaximumSize(tablero.getPreferredSize());
        aviso.setFont(Estilo.negrita(12));
        aviso.setForeground(Estilo.ROJO);
        aviso.setHorizontalAlignment(SwingConstants.CENTER);
        aviso.setPreferredSize(new Dimension(320, 18));
        aviso.setMaximumSize(aviso.getPreferredSize());
        teclado.setMaximumSize(teclado.getPreferredSize());
        compartir.setAlignmentX(Component.CENTER_ALIGNMENT);
        Estilo.primario(compartir);
        compartir.addActionListener(e -> compartirResultado());

        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        contenido.add(Box.createVerticalGlue());
        contenido.add(titulo);
        contenido.add(Box.createRigidArea(new Dimension(0, 12)));
        contenido.add(tablero);
        contenido.add(Box.createRigidArea(new Dimension(0, 8)));
        contenido.add(aviso);
        contenido.add(Box.createRigidArea(new Dimension(0, 8)));
        contenido.add(compartir);
        contenido.add(Box.createRigidArea(new Dimension(0, 8)));
        contenido.add(teclado);
        contenido.add(Box.createVerticalGlue());

        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
            }
        });
        registrarTeclado();
        teclado.setAccionTecla(this::pulsarTecla);
    }

    @Override
    public void alMostrar() {
        iniciarPartida();
        // Al pulsar el menú lateral, el foco se queda en ese botón y puede tragarse el Enter.
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void iniciarPartida() {
        palabraSecreta = ventana.getWordle().obtenerPalabra();
        filaActual = 0;
        partidaTerminada = false;
        coloresIntentos.clear();
        resumenIntentos.clear();
        partidaGanada = false;
        compartir.setEnabled(false);
        intentoActual.setLength(0);
        aviso.setText(" ");
        tablero.vaciar();
        teclado.reiniciar();
        if (palabraSecreta == null) {
            aviso.setText("No se pudo cargar la palabra");
            return;
        }
        if (Sesion.estaIdentificado()) {
            idPartida = ventana.getWordle().crearPartida(palabraSecreta, Sesion.getIdUsuario(), "Clasico");
        } else {
            idPartida = 0;
        }
        System.out.println("[DEBUG] Palabra secreta: " + palabraSecreta);
    }

    private void registrarTeclado() {
        InputMap entrada = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getActionMap();

        for (char letra = 'A'; letra <= 'Z'; letra++) {
            registrarLetra(entrada, acciones, letra);
        }
        registrarLetra(entrada, acciones, 'Ñ');

        String borrar = "borrar";
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), borrar);
        acciones.put(borrar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                borrarLetra();
            }
        });

        String comprobar = "comprobar";
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), comprobar);
        acciones.put(comprobar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                comprobarIntento();
            }
        });
    }

    private void registrarLetra(InputMap entrada, ActionMap acciones, char letra) {
        String nombre = "letra-" + letra;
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
        if (partidaTerminada || filaActual >= tablero.getFilas()
                || intentoActual.length() >= tablero.getColumnas()) {
            return;
        }
        aviso.setText(" ");
        tablero.ponerLetra(filaActual, intentoActual.length(), String.valueOf(letra));
        intentoActual.append(letra);
    }

    @SuppressWarnings("unchecked")
    private void comprobarIntento() {
        if (partidaTerminada) {
            return;
        }
        int longitud = intentoActual.length();
        if (longitud == tablero.getColumnas()) {
            System.out.println("[DEBUG] Intento 5/5: " + intentoActual);
            Map<String, Object> resultado = (Map<String, Object>) ventana.getWordle()
                    .jugarPartida(palabraSecreta, intentoActual.toString());
            if (resultado == null || !Boolean.TRUE.equals(resultado.get("valida"))) {
                System.out.println("[DEBUG] Palabra fuera de diccionario: " + intentoActual);
                aviso.setForeground(Estilo.ROJO);
                aviso.setText("Palabra no válida");
            } else {
                System.out.println("[DEBUG] Colores (0 gris, 1 amarillo, 2 verde): "
                        + resultado.get("resumenIntentoColor"));
                @SuppressWarnings("unchecked")
                List<Integer> colores = (List<Integer>) resultado.get("resumenIntentoColor");
                if (colores != null) {
                    coloresIntentos.add(colores);
                }
                tablero.pintarFila(filaActual, colores);
                // La fila queda fijada; el siguiente intento se escribe en la fila de abajo.
                String intento = intentoActual.toString();
                teclado.pintarIntento(intento, colores);
                intentoActual.setLength(0);
                resumenIntentos.add(intento);
                if (Boolean.TRUE.equals(resultado.get("ganado"))) {
                    System.out.println("[DEBUG] Palabra acertada: " + intento);
                    aviso.setForeground(Estilo.VERDE_OSCURO);
                    aviso.setText("¡Has ganado!");
                    partidaTerminada = true;
                    partidaGanada = true;
                    guardarPartida(true);
                } else {
                    System.out.println("[DEBUG] Palabra en diccionario: " + intento);
                    filaActual++;
                    if (filaActual >= tablero.getFilas()) {
                        partidaTerminada = true;
                        aviso.setForeground(Estilo.ROJO);
                        aviso.setText("¡Has perdido! La palabra era " + palabraSecreta);
                        guardarPartida(false);
                    } else {
                        guardarPartida(null);
                        aviso.setForeground(Estilo.TEXTO_SUAVE);
                        aviso.setText("No coincide");
                    }
                }
                actualizarCompartir();
            }
        } else {
            System.out.println("[DEBUG] Intento demasiado corto (" + longitud + "/5): " + intentoActual);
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
        String resumen = CompartirResultado.generar("Clásico", partidaGanada,
                coloresIntentos, null);
        CompartirResultado.mostrar(this, resumen);
    }

    private void guardarPartida(Boolean ganada) {
        if (!Sesion.estaIdentificado()) {
            return;
        }
        try {
            ventana.getWordle().guardarPartida(
                    idPartida,
                    palabraSecreta,
                    "Clasico",
                    Sesion.getIdUsuario(),
                    ganada,
                    String.join(",", resumenIntentos));
        } catch (java.sql.SQLException e) {
            aviso.setForeground(Estilo.ROJO);
            aviso.setText("Error al guardar la partida");
        }
    }

    private void borrarLetra() {
        if (partidaTerminada || intentoActual.length() == 0) {
            return;
        }
        aviso.setText(" ");
        intentoActual.deleteCharAt(intentoActual.length() - 1);
        if (filaActual < tablero.getFilas()) {
            tablero.ponerLetra(filaActual, intentoActual.length(), "");
        }
    }
}
