package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import eus.ehu.adsi.wordle.Sesion;
import eus.ehu.adsi.wordle.Wordle;

// Menú lateral a la izquierda y la pantalla elegida en el centro
public class VentanaPrincipal extends JFrame {

    public static final String INICIO = "Inicio";
    public static final String PERFIL = "Perfil / Login";
    public static final String CLASICO = "Modo clásico";
    public static final String DIARIA = "Palabra diaria";
    public static final String EXTRA = "Modos extra";
    public static final String RETOS = "Retos multijugador";
    public static final String RANKINGS = "Rankings";
    public static final String LOGROS = "Logros";
    public static final String GESTION_USUARIOS = "Gestión de usuarios";

    private final Wordle wordle;
    private final CardLayout cartas = new CardLayout();
    private final JPanel centro = new JPanel(cartas);
    private final JPanel botonera = new JPanel(new GridLayout(0, 1, 0, 8));
    private final JLabel sesion = new JLabel();
    private final Map<String, PanelBase> pantallas = new LinkedHashMap<>();
    private final Map<String, JButton> botones = new LinkedHashMap<>();

    public VentanaPrincipal(Wordle wordle) {
        super("Wordle");
        this.wordle = wordle;

        agregar(INICIO, new PanelInicio(this));
        agregar(PERFIL, new PanelPerfil(this));
        agregar(CLASICO, new PanelClasico(this));
        agregar(DIARIA, new PanelDiaria(this));
        agregar(EXTRA, new PanelExtra(this));
        agregar(RETOS, new PanelRetos(this));
        agregar(RANKINGS, new PanelRankings(this));
        agregar(LOGROS, new PanelLogros(this));
        agregar(GESTION_USUARIOS, new PanelGestionUsuarios(this));

        add(crearMenu(), BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        mostrar(INICIO);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle areaUtil = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1280, areaUtil.width), Math.min(800, areaUtil.height));
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    public Wordle getWordle() {
        return wordle;
    }

    // Cambia de pantalla. También actualiza el usuario que aparece en el menú
    public void mostrar(String nombre) {
        boolean administrador = Sesion.estaIdentificado() && Sesion.esAdmin();
        botones.get(GESTION_USUARIOS).setVisible(administrador);
        String destino = GESTION_USUARIOS.equals(nombre) && !administrador ? INICIO : nombre;
        botones.forEach((n, boton) -> marcar(boton, n.equals(destino)));
        sesion.setText("Sesión: " + (Sesion.estaIdentificado() ? Sesion.getNombreUsuario() : "invitado"));
        pantallas.get(destino).alMostrar();
        cartas.show(centro, destino);
    }

    private void agregar(String nombre, PanelBase pantalla) {
        pantallas.put(nombre, pantalla);
        centro.add(pantalla, nombre);

        JButton boton = new JButton(nombre);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(false);
        boton.addActionListener(e -> mostrar(nombre));
        botones.put(nombre, boton);
        botonera.add(boton);
    }

    private void marcar(JButton boton, boolean activo) {
        boton.setBackground(activo ? Estilo.VERDE : Estilo.TARJETA);
        boton.setFont(activo ? Estilo.negrita(14) : Estilo.normal(14));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(activo ? Estilo.TINTA : Estilo.TARJETA, 2),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    private JPanel crearMenu() {
        JLabel logo = new JLabel("WORDLE");
        logo.setFont(Estilo.negrita(26));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 12, 24, 0));

        sesion.setFont(Estilo.negrita(12));
        sesion.setForeground(Estilo.VERDE_OSCURO);

        botonera.setOpaque(false);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(logo, BorderLayout.NORTH);
        arriba.add(botonera, BorderLayout.CENTER);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Estilo.TARJETA);
        menu.setPreferredSize(new Dimension(240, 0));
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 3, Estilo.TINTA),
                BorderFactory.createEmptyBorder(24, 16, 24, 16)));
        menu.add(arriba, BorderLayout.NORTH);
        menu.add(sesion, BorderLayout.SOUTH);
        return menu;
    }
}
