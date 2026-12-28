package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.gestores.GestorRetos;

// Funcionalidad 4: pantalla de retos, con las pestañas Crear reto, Pendientes y Finalizados.
// Arriba están las pestañas y debajo una "tarjeta" que se sustituye al cambiar de vista.
public class PanelRetos extends PanelBase {

    // Fecha como la escribe el usuario. STRICT rechaza fechas que no existen, como 31/02/2027
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final int INTENTOS_INICIALES = 6;
    private static final int ANCHO_TARJETA = 720;
    private static final int REFRESCO_MS = 5000;

    private final JButton pestanaCrear = new JButton("Crear reto");
    private final JButton pestanaPendientes = new JButton("Pendientes");
    private final JButton pestanaFinalizados = new JButton("Finalizados");
    private final JLabel contador = new JLabel(); // número rojo de la pestaña Pendientes
    private final JPanel pestanas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel zona = new JPanel(new BorderLayout()); // donde se coloca la tarjeta

    // Lista de pendientes que se está viendo, o null si se está en otra vista
    private JsonObject pendientesVisibles;
    private int paginaVisible;

    public PanelRetos(VentanaPrincipal ventana) {
        super(ventana, "Retos multijugador");

        pestanaCrear.addActionListener(e -> mostrarCrear());
        pestanaPendientes.addActionListener(e -> mostrarPendientes(1));
        pestanaFinalizados.addActionListener(e -> mostrarFinalizados());

        contador.setOpaque(true);
        contador.setBackground(Estilo.ROJO);
        contador.setForeground(Color.WHITE);
        contador.setFont(Estilo.negrita(12));
        contador.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        pestanaPendientes.setHorizontalAlignment(SwingConstants.LEFT); // deja sitio al número
        pestanaPendientes.setLayout(new BorderLayout());
        pestanaPendientes.add(contador, BorderLayout.EAST);

        for (JButton pestana : new JButton[] {pestanaCrear, pestanaPendientes, pestanaFinalizados}) {
            pestana.setPreferredSize(new Dimension(150, 40));
            pestana.setFocusPainted(false);
            pestanas.add(pestana);
        }

        contenido.setLayout(new BorderLayout(0, 24));
        contenido.add(pestanas, BorderLayout.NORTH);
        contenido.add(zona, BorderLayout.CENTER);

        // Cada 5 segundos busca retos nuevos o caducados
        new Timer(REFRESCO_MS, e -> refrescar()).start();
    }

    // Los invitados no pueden usar los retos
    @Override
    public void alMostrar() {
        pestanas.setVisible(Sesion.estaIdentificado());
        if (Sesion.estaIdentificado()) {
            mostrarCrear();
            refrescar();
        } else {
            mostrarAccesoDenegado();
        }
    }

    private void mostrarAccesoDenegado() {
        JPanel tarjeta = crearTarjeta("Acceso denegado", "Debes iniciar sesión para acceder a los retos");
        JButton login = new JButton("IR A LOGIN");
        login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));
        agregar(tarjeta, login, 44);
        cambiarVista(tarjeta, null);
    }

    // ------------------------------- CREAR RETO -------------------------------

    private void mostrarCrear() {
        JTextField destinatario = new JTextField();
        destinatario.putClientProperty("JTextField.placeholderText", "@nombre_de_usuario");
        JPasswordField palabra = new JPasswordField(); // no se ve lo que se escribe
        JTextField fecha = new JTextField();
        fecha.putClientProperty("JTextField.placeholderText", "dd/mm/aaaa");

        // Los botones - y + no dejan salirse de los límites
        JLabel intentos = new JLabel(String.valueOf(INTENTOS_INICIALES), SwingConstants.CENTER);
        intentos.setFont(Estilo.negrita(18));
        JButton menos = new JButton("-");
        menos.addActionListener(e -> cambiarIntentos(intentos, -1));
        JButton mas = new JButton("+");
        mas.addActionListener(e -> cambiarIntentos(intentos, 1));
        JPanel selector = new JPanel(new BorderLayout());
        selector.setBackground(Estilo.CAMPO);
        selector.setBorder(BorderFactory.createLineBorder(Estilo.TINTA));
        selector.add(menos, BorderLayout.WEST);
        selector.add(intentos, BorderLayout.CENTER);
        selector.add(mas, BorderLayout.EAST);

        JPanel formulario = new JPanel(new GridLayout(2, 2, 24, 16));
        formulario.setOpaque(false);
        formulario.add(crearCampo("DESTINATARIO", destinatario));
        formulario.add(crearCampo("PALABRA SECRETA", palabra));
        formulario.add(crearCampo("INTENTOS MÁXIMOS", selector));
        formulario.add(crearCampo("FECHA LÍMITE", fecha));

        JLabel aviso = crearTexto("La palabra permanecerá oculta hasta que finalice el reto.",
                Estilo.normal(13), Estilo.TINTA);
        aviso.setOpaque(true);
        aviso.setBackground(Estilo.AMARILLO);
        aviso.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JLabel mensaje = crearTexto(" ", Estilo.negrita(13), Estilo.ROJO);

        JButton enviar = new JButton("ENVIAR RETO");
        enviar.setFont(Estilo.negrita(16));
        enviar.addActionListener(e -> {
            try {
                ventana.getWordle().crearReto(Sesion.getIdUsuario(), destinatario.getText(),
                        new String(palabra.getPassword()), Integer.parseInt(intentos.getText()),
                        convertirFecha(fecha.getText()));
                destinatario.setText("");
                palabra.setText("");
                fecha.setText("");
                intentos.setText(String.valueOf(INTENTOS_INICIALES));
                mensaje.setForeground(Estilo.VERDE_OSCURO);
                mensaje.setText("El reto se ha creado correctamente");
            } catch (IllegalArgumentException ex) { // algún dato está mal
                mensaje.setForeground(Estilo.ROJO);
                mensaje.setText(ex.getMessage());
            } catch (SQLException ex) {
                mostrarErrorBD(ex);
            }
        });

        JPanel tarjeta = crearTarjeta("Crear un nuevo reto", "Configura las reglas de la partida");
        agregar(tarjeta, formulario, 150);
        agregar(tarjeta, aviso, 40);
        agregar(tarjeta, enviar, 50);
        agregar(tarjeta, mensaje, 20);
        cambiarVista(tarjeta, pestanaCrear);
    }

    private void cambiarIntentos(JLabel intentos, int cambio) {
        int nuevo = Integer.parseInt(intentos.getText()) + cambio;
        if (nuevo >= GestorRetos.MIN_INTENTOS && nuevo <= GestorRetos.MAX_INTENTOS) {
            intentos.setText(String.valueOf(nuevo));
        }
    }

    // De dd/mm/aaaa (pantalla) a aaaa-mm-dd (base de datos)
    private String convertirFecha(String texto) {
        if (texto.isBlank()) {
            return ""; // el gestor avisa de que faltan campos
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_FECHA).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha es incorrecta: usa el formato dd/mm/aaaa");
        }
    }

    // ---------------------------- RETOS PENDIENTES ----------------------------

    private void mostrarPendientes(int pagina) {
        try {
            JsonObject datos = ventana.getWordle().consultarRetosPendientes(Sesion.getIdUsuario(), pagina);
            JsonArray retos = datos.getAsJsonArray("retosPendientes");
            int total = datos.get("total").getAsInt();
            int paginas = Math.max(1, (int) Math.ceil(total / (double) GestorRetos.RETOS_POR_PAGINA));
            if (pagina > paginas) { // la última página se ha quedado vacía
                mostrarPendientes(paginas);
                return;
            }
            actualizarContador(total);

            JPanel tarjeta = crearTarjeta("Retos pendientes", "Retos que esperan tu respuesta");
            for (JsonElement elemento : retos) {
                JsonObject reto = elemento.getAsJsonObject();
                agregar(tarjeta, crearFila(texto(reto, "nombreCreador") + " te reta",
                        tiempoDesde(texto(reto, "fechaHora")) + " · " + texto(reto, "longitudPalabra") + " letras"
                        + (estaEmpezado(reto) ? " · partida a medias" : ""),
                        () -> abrirReto(reto)), 56);
            }
            if (retos.isEmpty()) {
                agregar(tarjeta, crearTexto("No hay ningún reto pendiente", Estilo.normal(14),
                        Estilo.TEXTO_SUAVE), 40);
            }
            if (paginas > 1) {
                agregar(tarjeta, crearPaginacion(pagina, paginas), 36);
            }
            cambiarVista(tarjeta, pestanaPendientes);
            pendientesVisibles = datos;
            paginaVisible = pagina;
        } catch (SQLException e) {
            mostrarErrorBD(e);
        }
    }

    private JPanel crearPaginacion(int pagina, int paginas) {
        JButton anterior = new JButton("Anterior");
        anterior.setEnabled(pagina > 1);
        anterior.addActionListener(e -> mostrarPendientes(pagina - 1));
        JButton siguiente = new JButton("Siguiente");
        siguiente.setEnabled(pagina < paginas);
        siguiente.addActionListener(e -> mostrarPendientes(pagina + 1));

        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.add(anterior, BorderLayout.WEST);
        fila.add(new JLabel("Página " + pagina + " de " + paginas, SwingConstants.CENTER), BorderLayout.CENTER);
        fila.add(siguiente, BorderLayout.EAST);
        return fila;
    }

    private boolean estaEmpezado(JsonObject reto) {
        return texto(reto, "estado").equals(GestorRetos.ACEPTADO);
    }

    // Si ya se había aceptado, continúa la partida; si no, muestra los detalles
    private void abrirReto(JsonObject reto) {
        if (LocalDate.parse(texto(reto, "fechaLimite")).isBefore(LocalDate.now())) {
            avisarNoDisponible("El reto ya no está disponible"); // ha caducado con la lista abierta
        } else if (estaEmpezado(reto)) {
            mostrarTablero(reto);
        } else {
            mostrarDetalle(reto);
        }
    }

    // Detalles de un reto, con los botones para aceptarlo o rechazarlo
    private void mostrarDetalle(JsonObject reto) {
        LocalDate limite = LocalDate.parse(texto(reto, "fechaLimite"));
        int longitud = reto.get("longitudPalabra").getAsInt();

        // Una casilla con ? por cada letra
        JPanel casillas = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        casillas.setOpaque(false);
        for (int i = 0; i < longitud; i++) {
            JLabel casilla = new JLabel("?", SwingConstants.CENTER);
            casilla.setFont(Estilo.negrita(22));
            casilla.setOpaque(true);
            casilla.setBackground(Estilo.CAMPO);
            casilla.setBorder(BorderFactory.createLineBorder(Estilo.TINTA, 2));
            casilla.setPreferredSize(new Dimension(46, 46));
            casillas.add(casilla);
        }

        JPanel datos = new JPanel(new GridLayout(1, 3, 16, 0));
        datos.setOpaque(false);
        datos.add(crearDato("LONGITUD", longitud + " letras"));
        datos.add(crearDato("INTENTOS MÁX.", texto(reto, "numIntentosMax")));
        datos.add(crearDato("FECHA LÍMITE", limite.format(FORMATO_FECHA)));

        JButton aceptar = new JButton("ACEPTAR");
        aceptar.setFont(Estilo.negrita(16));
        aceptar.addActionListener(e -> aceptarReto(reto));
        JButton rechazar = new JButton("RECHAZAR");
        rechazar.setFont(Estilo.negrita(16));
        rechazar.putClientProperty("FlatLaf.style", "background: #E5484D; focusedBackground: #E5484D; "
                + "hoverBackground: #D13B40; pressedBackground: #B52F34; foreground: #FFFFFF");
        rechazar.addActionListener(e -> rechazarReto(reto));
        JPanel botones = new JPanel(new GridLayout(1, 2, 16, 0));
        botones.setOpaque(false);
        botones.add(aceptar);
        botones.add(rechazar);

        JPanel tarjeta = crearTarjeta(texto(reto, "nombreCreador") + " te reta",
                "Recibido " + tiempoDesde(texto(reto, "fechaHora")).toLowerCase());
        agregar(tarjeta, casillas, 50);
        agregar(tarjeta, datos, 64);
        agregar(tarjeta, crearTexto("Al aceptar empezarás la partida de inmediato. Si rechazas, el reto se "
                + "eliminará de tus pendientes.", Estilo.normal(12), Estilo.TEXTO_SUAVE), 20);
        agregar(tarjeta, botones, 50);
        agregar(tarjeta, crearVolver("Volver a pendientes", () -> mostrarPendientes(1)), 32);
        cambiarVista(tarjeta, pestanaPendientes);
    }

    private void aceptarReto(JsonObject reto) {
        try {
            ventana.getWordle().responderReto(reto, true);
            mostrarTablero(reto);
        } catch (IllegalStateException e) { // ha caducado mientras se veían los detalles
            avisarNoDisponible(e.getMessage());
        } catch (SQLException e) {
            mostrarErrorBD(e);
        }
    }

    // Abre la partida de un reto aceptado, con los intentos que ya se hubieran hecho
    private void mostrarTablero(JsonObject reto) {
        try {
            TableroReto tablero = new TableroReto(ventana.getWordle(), reto, this::mostrarFinalizados);
            JPanel tarjeta = crearTarjeta("Reto de " + texto(reto, "nombreCreador"), "Adivina la palabra en "
                    + texto(reto, "numIntentosMax") + " intentos. Puedes salir y continuar después.");
            agregar(tarjeta, tablero, tablero.getPreferredSize().height);
            cambiarVista(tarjeta, pestanaPendientes);
            tablero.enfocar();
        } catch (IllegalStateException e) {
            avisarNoDisponible(e.getMessage());
        } catch (SQLException e) {
            mostrarErrorBD(e);
        }
    }

    private void rechazarReto(JsonObject reto) {
        try {
            ventana.getWordle().responderReto(reto, false);
            mostrarPendientes(1);
        } catch (IllegalStateException e) { // ha caducado mientras se veían los detalles
            avisarNoDisponible(e.getMessage());
        } catch (SQLException e) {
            mostrarErrorBD(e);
        }
    }

    private void avisarNoDisponible(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Reto no disponible", JOptionPane.WARNING_MESSAGE);
        mostrarPendientes(1);
    }

    // Actualiza el número de pendientes y, si se está viendo la lista y ha cambiado, también la lista
    private void refrescar() {
        if (!Sesion.estaIdentificado() || !isShowing()) {
            return;
        }
        try {
            int pagina = pendientesVisibles == null ? 1 : paginaVisible;
            JsonObject datos = ventana.getWordle().consultarRetosPendientes(Sesion.getIdUsuario(), pagina);
            actualizarContador(datos.get("total").getAsInt());
            if (pendientesVisibles != null && !pendientesVisibles.equals(datos)) {
                mostrarPendientes(pagina);
            }
        } catch (SQLException e) {
            // Se repite cada 5 segundos: no se abre una ventana de error, se vuelve a intentar después
            System.err.println("No se han podido actualizar los retos: " + e.getMessage());
        }
    }

    private void actualizarContador(int total) {
        contador.setText(String.valueOf(total));
        contador.setVisible(total > 0);
    }

    // ---------------------------- RETOS FINALIZADOS ---------------------------

    private void mostrarFinalizados() {
        try {
            JsonArray retos = ventana.getWordle().consultarRetosFinalizados(Sesion.getIdUsuario())
                    .getAsJsonArray("retosFinalizados");

            JPanel tarjeta = crearTarjeta("Retos finalizados", "Historial de tus desafíos");
            for (JsonElement elemento : retos) {
                JsonObject reto = elemento.getAsJsonObject();
                agregar(tarjeta, crearFila(texto(reto, "nombreCreador") + " retó a "
                        + texto(reto, "nombreDestinatario"), tiempoDesde(texto(reto, "fechaHora")),
                        () -> mostrarResultado(reto)), 56);
            }
            if (retos.isEmpty()) {
                agregar(tarjeta, crearTexto("No hay ningún reto finalizado", Estilo.normal(14),
                        Estilo.TEXTO_SUAVE), 40);
            }
            cambiarVista(tarjeta, pestanaFinalizados);
        } catch (SQLException e) {
            mostrarErrorBD(e);
        }
    }

    private void mostrarResultado(JsonObject reto) {
        try {
            JsonObject resultado = ventana.getWordle().consultarResultados(reto, Sesion.getIdUsuario());
            LocalDate fecha = LocalDate.parse(texto(resultado, "Fecha_de_finalizacion"));

            JPanel datos = new JPanel(new GridLayout(2, 2, 16, 16));
            datos.setOpaque(false);
            datos.add(crearDato("GANADOR", texto(resultado, "Ganador")));
            datos.add(crearDato("PERDEDOR", texto(resultado, "Perdedor")));
            datos.add(crearDato("INTENTOS UTILIZADOS", texto(resultado, "Intentos_utilizados")));
            datos.add(crearDato("FECHA DE FINALIZACIÓN", fecha.format(FORMATO_FECHA)));

            JPanel tarjeta = crearTarjeta("Resultado del reto", texto(reto, "nombreCreador") + " retó a "
                    + texto(reto, "nombreDestinatario"));
            agregar(tarjeta, datos, 144);
            agregar(tarjeta, crearVolver("Volver a finalizados", this::mostrarFinalizados), 32);
            cambiarVista(tarjeta, pestanaFinalizados);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            mostrarErrorBD(e);
        }
    }

    // ---------------------------- PIEZAS DE LA PANTALLA -----------------------

    // Sustituye la tarjeta que se ve y marca en verde la pestaña a la que pertenece
    private void cambiarVista(JPanel tarjeta, JButton activa) {
        pendientesVisibles = null;
        for (JButton pestana : new JButton[] {pestanaCrear, pestanaPendientes, pestanaFinalizados}) {
            pestana.setBackground(pestana == activa ? Estilo.VERDE : Estilo.CAMPO);
            pestana.setFont(pestana == activa ? Estilo.negrita(14) : Estilo.normal(14));
        }

        // Este panel centra la tarjeta y evita que se estire a lo alto
        JPanel centrado = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centrado.add(tarjeta);
        JScrollPane desplazable = new JScrollPane(centrado);
        desplazable.setBorder(null);
        desplazable.getVerticalScrollBar().setUnitIncrement(16);

        zona.removeAll();
        zona.add(desplazable);
        zona.revalidate();
        zona.repaint();
    }

    private JPanel crearTarjeta(String titulo, String subtitulo) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Estilo.TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 3, 6, 6, Estilo.TINTA),
                BorderFactory.createEmptyBorder(24, 32, 12, 32)));
        agregar(tarjeta, crearTexto(titulo, Estilo.negrita(20), Estilo.TINTA), 24);
        agregar(tarjeta, crearTexto(subtitulo, Estilo.normal(13), Estilo.TEXTO_SUAVE), 18);
        return tarjeta;
    }

    // Añade una pieza a la tarjeta, ocupando todo el ancho y con la altura indicada
    private void agregar(JPanel tarjeta, JComponent pieza, int alto) {
        Dimension tamano = new Dimension(ANCHO_TARJETA, alto);
        pieza.setPreferredSize(tamano);
        pieza.setMaximumSize(tamano);
        pieza.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.add(pieza);
        tarjeta.add(Box.createVerticalStrut(12));
    }

    // Fila de una lista: título, detalle y un botón para abrirla
    private JPanel crearFila(String titulo, String detalle, Runnable alAbrir) {
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(crearTexto(titulo, Estilo.negrita(14), Estilo.TINTA));
        textos.add(crearTexto(detalle, Estilo.normal(12), Estilo.TEXTO_SUAVE));

        JButton abrir = new JButton(">");
        abrir.addActionListener(e -> alAbrir.run());

        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.CAMPO),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        fila.add(textos, BorderLayout.CENTER);
        fila.add(abrir, BorderLayout.EAST);
        return fila;
    }

    // Etiqueta con un campo del formulario debajo
    private JPanel crearCampo(String etiqueta, JComponent campo) {
        JLabel nombre = crearTexto(etiqueta, Estilo.negrita(12), Estilo.TINTA);
        nombre.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0)); // para que no se corten las tildes

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.add(nombre, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        return panel;
    }

    // Recuadro con una etiqueta pequeña y su valor
    private JPanel crearDato(String etiqueta, String valor) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 2),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        panel.add(crearTexto(etiqueta, Estilo.normal(11), Estilo.TEXTO_SUAVE));
        panel.add(crearTexto(valor, Estilo.negrita(16), Estilo.TINTA));
        return panel;
    }

    private JButton crearVolver(String texto, Runnable accion) {
        JButton volver = new JButton("< " + texto);
        volver.setHorizontalAlignment(SwingConstants.LEFT);
        volver.setBorderPainted(false);
        volver.setContentAreaFilled(false);
        volver.addActionListener(e -> accion.run());
        return volver;
    }

    private JLabel crearTexto(String texto, Font fuente, Color color) {
        JLabel label = new JLabel();
        // Swing interpreta los textos que empiezan por <html>: así un nombre de usuario no puede usarlo
        label.putClientProperty("html.disable", true);
        label.setText(texto);
        label.setFont(fuente);
        label.setForeground(color);
        return label;
    }

    private String texto(JsonObject json, String campo) {
        return json.get(campo).getAsString();
    }

    // "Hace 5 min", "Hace 3 h" o "Hace 2 días"
    private String tiempoDesde(String fechaHora) {
        Duration tiempo = Duration.between(LocalDateTime.parse(fechaHora), LocalDateTime.now());
        if (tiempo.toMinutes() < 60) {
            return "Hace " + tiempo.toMinutes() + " min";
        }
        if (tiempo.toHours() < 24) {
            return "Hace " + tiempo.toHours() + " h";
        }
        return "Hace " + tiempo.toDays() + (tiempo.toDays() == 1 ? " día" : " días");
    }

    private void mostrarErrorBD(SQLException e) {
        JOptionPane.showMessageDialog(this, "Error de la base de datos: " + e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
