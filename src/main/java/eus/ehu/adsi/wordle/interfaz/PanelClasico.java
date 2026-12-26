package eus.ehu.adsi.wordle.interfaz;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

// Funcionalidad 2
public class PanelClasico extends PanelBase {

    private final TituloWordle titulo = new TituloWordle();
    private final TableroWordle tablero = new TableroWordle(6, 5);
    private final TecladoWordle teclado = new TecladoWordle();
    private final JLabel aviso = new JLabel(" ");
    private final StringBuilder intentoActual = new StringBuilder();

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

        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        contenido.add(Box.createVerticalGlue());
        contenido.add(titulo);
        contenido.add(Box.createRigidArea(new Dimension(0, 12)));
        contenido.add(tablero);
        contenido.add(Box.createRigidArea(new Dimension(0, 8)));
        contenido.add(aviso);
        contenido.add(Box.createRigidArea(new Dimension(0, 8)));
        contenido.add(teclado);
        contenido.add(Box.createVerticalGlue());

        registrarTeclado();
        teclado.setAccionTecla(this::pulsarTecla);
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
        if (intentoActual.length() >= tablero.getColumnas()) {
            return;
        }
        aviso.setText(" ");
        tablero.ponerLetra(0, intentoActual.length(), String.valueOf(letra));
        intentoActual.append(letra);
    }

    @SuppressWarnings("unchecked")
    private void comprobarIntento() {
        int longitud = intentoActual.length();
        if (longitud == tablero.getColumnas()) {
            System.out.println("[DEBUG] Intento 5/5: " + intentoActual);
            // La palabra secreta aún no se carga; el intento ya viaja hasta el gestor.
            Map<String, Object> resultado = (Map<String, Object>) ventana.getWordle()
                    .jugarPartida(null, intentoActual.toString());
            if (resultado == null || !Boolean.TRUE.equals(resultado.get("valida"))) {
                System.out.println("[DEBUG] Palabra fuera de diccionario: " + intentoActual);
                aviso.setText("Palabra no válida");
            } else {
                System.out.println("[DEBUG] Palabra en diccionario: " + intentoActual);
            }
        } else {
            System.out.println("[DEBUG] Intento demasiado corto (" + longitud + "/5): " + intentoActual);
        }
    }

    private void borrarLetra() {
        if (intentoActual.length() == 0) {
            return;
        }
        aviso.setText(" ");
        intentoActual.deleteCharAt(intentoActual.length() - 1);
        tablero.ponerLetra(0, intentoActual.length(), "");
    }
}
