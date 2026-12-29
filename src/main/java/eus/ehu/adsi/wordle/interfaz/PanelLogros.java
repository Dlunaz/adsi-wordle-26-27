package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Cursor;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.Sesion;

// Funcionalidad 6
public class PanelLogros extends PanelBase {

    private static final DateTimeFormatter FORMATO_FECHA_LOGRO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public PanelLogros(VentanaPrincipal ventana) {
        super(ventana, "Logros");
    }

    @Override
    public void alMostrar() {
        contenido.removeAll();
        contenido.setLayout(new GridBagLayout());
        JPanel fila = new JPanel(new GridLayout(2, 2, 16, 16));
        GridBagConstraints restricciones = new GridBagConstraints();

        try {
            JsonArray logros = Sesion.estaIdentificado()
                    ? ventana.getWordle().mostrarLogrosPersonales(Sesion.getIdUsuario())
                    : ventana.getWordle().mostrarLogros();
            for (int i = 0; i < logros.size(); i++) {
                JsonObject logro = logros.get(i).getAsJsonObject();
                fila.add(crearTarjeta(logro));
            }
            if (logros.isEmpty()) {
                fila.add(new JLabel("No hay logros disponibles.", SwingConstants.CENTER));
            }
        } catch (SQLException e) {
            contenido.setLayout(new BorderLayout());
            contenido.add(new JLabel("No se pudieron cargar los logros: " + e.getMessage()),
                    BorderLayout.NORTH);
        }
        if (contenido.getLayout() instanceof GridBagLayout) {
            contenido.add(fila, restricciones);
        }

        contenido.revalidate();
        contenido.repaint();
    }

    private JLabel crearIcono(String nombreLogro) {
        String simbolo;
        int tamano;
        Color color;
        switch (nombreLogro) {
            case "Primera Victoria" -> {
                simbolo = "★";
                tamano = 42;
                color = new Color(0x26A269);
            }
            case "Racha de Fuego" -> {
                simbolo = "▲";
                tamano = 42;
                color = new Color(0xD4A017);
            }
            case "A la Primera" -> {
                simbolo = "◎";
                tamano = 42;
                color = new Color(0x2878C8);
            }
            default -> {
                simbolo = "100";
                tamano = 34;
                color = new Color(0x8E44AD);
            }
        }

        JLabel icono = new JLabel(simbolo, SwingConstants.CENTER);
        icono.setFont(Estilo.negrita(tamano));
        icono.setForeground(color);
        icono.setAlignmentX(CENTER_ALIGNMENT);
        return icono;
    }

    private JPanel crearTarjeta(JsonObject logro) {
        String nombreLogro = logro.get("nombre").getAsString();
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setPreferredSize(new Dimension(280, 230));
        tarjeta.setMinimumSize(new Dimension(280, 230));
        tarjeta.setMaximumSize(new Dimension(280, 230));
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tarjeta.setToolTipText("Pulsa para ver quiénes tienen este logro");
        tarjeta.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                mostrarUsuarios(logro);
            }
        });

        JLabel icono = crearIcono(nombreLogro);
        JLabel nombre = new JLabel(nombreLogro);
        nombre.setFont(Estilo.negrita(18));
        nombre.setForeground(Color.BLACK);
        nombre.setAlignmentX(CENTER_ALIGNMENT);
        JLabel descripcion = new JLabel("<html>" + logro.get("descripcion").getAsString() + "</html>");
        descripcion.setFont(Estilo.normal(14));
        descripcion.setHorizontalAlignment(SwingConstants.CENTER);
        descripcion.setAlignmentX(CENTER_ALIGNMENT);
        JLabel estado = new JLabel(logro.has("fechaObtencion")
                ? "Conseguido el: " + LocalDateTime.parse(logro.get("fechaObtencion").getAsString())
                        .format(FORMATO_FECHA_LOGRO)
                : "Aún no conseguido");
        estado.setFont(Estilo.normal(12));
        estado.setHorizontalAlignment(SwingConstants.CENTER);
        estado.setAlignmentX(CENTER_ALIGNMENT);

        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(icono);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(nombre);
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(descripcion);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(estado);
        tarjeta.add(Box.createVerticalGlue());
        return tarjeta;
    }

    private void mostrarUsuarios(JsonObject logro) {
        String nombreLogro = logro.get("nombre").getAsString();
        try {
            String[] usuarios = ventana.getWordle().mostrarUsuariosConLogro(nombreLogro);
            if (usuarios.length == 0) {
                Dialogos.mostrarMensaje(this, "Ningún usuario ha conseguido este logro todavía.",
                        nombreLogro, JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JList<String> lista = new JList<>(usuarios);
            JScrollPane desplazamiento = new JScrollPane(lista);
            desplazamiento.setPreferredSize(new Dimension(280, 220));
            Dialogos.mostrarMensaje(this, desplazamiento,
                    "Usuarios con " + nombreLogro, JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            Dialogos.mostrarMensaje(this, "No se pudieron cargar los usuarios: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
