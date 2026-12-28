package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import eus.ehu.adsi.wordle.Sesion;

// Pantalla de inicio
public class PanelInicio extends PanelBase {

    private record Seccion(String nombre, String descripcion, boolean soloAdmin) {
    }

    private static final Seccion[] SECCIONES = {
            new Seccion(VentanaPrincipal.PERFIL, "Gestiona tu cuenta y sesión", false),
            new Seccion(VentanaPrincipal.CLASICO, "Adivina la palabra de 5 letras", false),
            new Seccion(VentanaPrincipal.DIARIA, "Un reto nuevo cada día", false),
            new Seccion(VentanaPrincipal.EXTRA, "Contrarreloj, 7 letras e Infinito", false),
            new Seccion(VentanaPrincipal.RETOS, "Compite con otros jugadores", false),
            new Seccion(VentanaPrincipal.RANKINGS, "Consulta la clasificación", false),
            new Seccion(VentanaPrincipal.LOGROS, "Revisa tus logros", false),
            new Seccion(VentanaPrincipal.GESTION_USUARIOS, "Administra las cuentas", true)
    };

    private final JPanel rejilla = new JPanel(new GridLayout(0, 2, 14, 14));

    public PanelInicio(VentanaPrincipal ventana) {
        super(ventana, "Wordle / Inicio");

        contenido.setLayout(new BorderLayout(0, 20));

        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        cabecera.setOpaque(false);
        cabecera.add(new TituloWordle(2, false));
        contenido.add(cabecera, BorderLayout.NORTH);

        rejilla.setOpaque(false);
        contenido.add(rejilla, BorderLayout.CENTER);
    }

    @Override
    public void alMostrar() {
        rejilla.removeAll();
        boolean administrador = Sesion.estaIdentificado() && Sesion.esAdmin();
        for (Seccion seccion : SECCIONES) {
            if (seccion.soloAdmin() && !administrador) {
                continue;
            }
            rejilla.add(crearBoton(seccion));
        }
        rejilla.revalidate();
        rejilla.repaint();
    }

    private JButton crearBoton(Seccion seccion) {
        String texto = "<html><div style='text-align:left;'>"
                + "<b style='font-size:14px;color:#272C2B;'>" + seccion.nombre() + "</b><br>"
                + "<span style='font-size:10px;color:#6F736F;'>" + seccion.descripcion() + "</span>"
                + "</div></html>";
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setVerticalAlignment(SwingConstants.CENTER);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setFocusPainted(false);
        Estilo.secundario(boton);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.TINTA, 2),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        boton.addActionListener(e -> ventana.mostrar(seccion.nombre()));
        return boton;
    }
}
