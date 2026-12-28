package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.Wordle;

// Partida de un reto: un campo para escribir la palabra y, debajo, una fila de casillas por intento.
// Las reglas están en GestorRetos; aquí solo se pinta lo que devuelve, sin conocer la palabra secreta
class TableroReto extends JPanel {

    private static final Color LETRA_AMARILLA = new Color(0xFFD43B);
    private static final Color LETRA_GRIS = new Color(0x525958);

    private final Wordle wordle;
    private final JsonObject reto;
    private final JLabel[][] casillas; // [intento][letra]
    private final JTextField campo = new JTextField();
    private final JButton comprobar = new JButton("COMPROBAR");
    private final JLabel mensaje = new JLabel(" ");
    private final JButton verFinalizados = new JButton("VER RETOS FINALIZADOS");

    TableroReto(Wordle wordle, JsonObject reto, Runnable alVerFinalizados) throws SQLException {
        super(new BorderLayout(0, 12));
        this.wordle = wordle;
        this.reto = reto;
        int intentos = reto.get("numIntentosMax").getAsInt();
        int letras = reto.get("longitudPalabra").getAsInt();
        setOpaque(false);

        campo.setFont(Estilo.negrita(18));
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroLetras(letras));
        campo.addActionListener(e -> jugar()); // tecla Intro
        comprobar.addActionListener(e -> jugar());
        JPanel entrada = new JPanel(new BorderLayout(12, 0));
        entrada.setOpaque(false);
        entrada.add(campo, BorderLayout.CENTER);
        entrada.add(comprobar, BorderLayout.EAST);

        mensaje.setFont(Estilo.negrita(14));
        verFinalizados.setVisible(false);
        verFinalizados.addActionListener(e -> alVerFinalizados.run());
        JPanel aviso = new JPanel(new BorderLayout());
        aviso.setOpaque(false);
        aviso.setPreferredSize(new Dimension(0, 32));
        aviso.add(mensaje, BorderLayout.CENTER);
        aviso.add(verFinalizados, BorderLayout.EAST);

        JPanel arriba = new JPanel(new BorderLayout(0, 8));
        arriba.setOpaque(false);
        arriba.add(entrada, BorderLayout.NORTH);
        arriba.add(aviso, BorderLayout.SOUTH);

        JPanel cuadricula = new JPanel(new GridLayout(intentos, letras, 6, 6));
        cuadricula.setOpaque(false);
        casillas = new JLabel[intentos][letras];
        for (JLabel[] fila : casillas) {
            for (int i = 0; i < letras; i++) {
                fila[i] = new JLabel("", SwingConstants.CENTER);
                fila[i].setFont(Estilo.negrita(18));
                fila[i].setOpaque(true);
                fila[i].setBackground(Estilo.TARJETA);
                fila[i].setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
                fila[i].setPreferredSize(new Dimension(34, 34));
                cuadricula.add(fila[i]);
            }
        }
        JPanel centrada = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)); // para que no se estire
        centrada.setOpaque(false);
        centrada.add(cuadricula);

        add(arriba, BorderLayout.NORTH);
        add(centrada, BorderLayout.CENTER);

        pintar(wordle.consultarPartidaReto(reto));
    }

    // Deja el cursor listo para escribir
    void enfocar() {
        campo.requestFocusInWindow();
    }

    private void jugar() {
        try {
            JsonObject partida = wordle.jugarIntentoReto(reto, campo.getText());
            campo.setText("");
            mostrarMensaje(" ", Estilo.TINTA);
            pintar(partida);
        } catch (IllegalArgumentException | IllegalStateException e) { // no se gasta el intento
            mostrarMensaje(e.getMessage(), Estilo.ROJO);
        } catch (SQLException e) {
            mostrarMensaje("Error de la base de datos: " + e.getMessage(), Estilo.ROJO);
        }
        enfocar();
    }

    // Colorea los intentos hechos y, si la partida ha terminado, muestra el resultado
    private void pintar(JsonObject partida) {
        JsonArray intentos = partida.getAsJsonArray("intentos");
        for (int i = 0; i < intentos.size(); i++) {
            String palabra = intentos.get(i).getAsJsonObject().get("palabra").getAsString();
            String colores = intentos.get(i).getAsJsonObject().get("colores").getAsString();
            for (int j = 0; j < palabra.length(); j++) {
                JLabel casilla = casillas[i][j];
                casilla.setText(palabra.substring(j, j + 1));
                switch (colores.charAt(j)) {
                    case 'V' -> casilla.setBackground(Estilo.VERDE);
                    case 'A' -> casilla.setBackground(LETRA_AMARILLA);
                    default -> {
                        casilla.setBackground(LETRA_GRIS);
                        casilla.setForeground(Color.WHITE);
                    }
                }
            }
        }

        if (partida.get("terminada").getAsBoolean()) {
            campo.setEnabled(false);
            comprobar.setEnabled(false);
            verFinalizados.setVisible(true);
            if (partida.get("ganada").getAsBoolean()) {
                mostrarMensaje("¡Has ganado el reto!", Estilo.VERDE_OSCURO);
            } else {
                mostrarMensaje("Has perdido. La palabra era " + partida.get("palabraSecreta").getAsString(),
                        Estilo.ROJO);
            }
        }
    }

    private void mostrarMensaje(String texto, Color color) {
        mensaje.setForeground(color);
        mensaje.setText(texto);
    }

    // Solo deja escribir letras, las pasa a mayúsculas y no permite pasarse de la longitud
    private static class FiltroLetras extends DocumentFilter {

        private final int maximo;

        FiltroLetras(int maximo) {
            this.maximo = maximo;
        }

        @Override
        public void insertString(FilterBypass fb, int posicion, String texto, AttributeSet atributos)
                throws BadLocationException {
            replace(fb, posicion, 0, texto, atributos);
        }

        @Override
        public void replace(FilterBypass fb, int posicion, int borradas, String texto, AttributeSet atributos)
                throws BadLocationException {
            String letras = texto == null ? "" : texto.replaceAll("[^\\p{L}]", "").toUpperCase(Locale.ROOT);
            int hueco = maximo - (fb.getDocument().getLength() - borradas);
            fb.replace(posicion, borradas, letras.substring(0, Math.min(letras.length(), hueco)), atributos);
        }
    }
}
