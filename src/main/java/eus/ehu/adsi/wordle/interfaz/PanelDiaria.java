package eus.ehu.adsi.wordle.interfaz;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JLabel;

import org.sqlite.SQLiteException;

import eus.ehu.adsi.wordle.Sesion;

// Funcionalidad 3
public class PanelDiaria extends PanelBase {

    public PanelDiaria(VentanaPrincipal ventana) {
    super(ventana, "Palabra diaria");
}

    @Override
    public void alMostrar() {
        contenido.removeAll(); // borra lo que hubiera antes

        if (!Sesion.estaIdentificado()) {
            contenido.add(new JLabel("Acceso denegado: inicia sesión"));
            JButton login = new JButton("Ir al login");
            login.addActionListener(e -> ventana.mostrar(VentanaPrincipal.PERFIL));
            contenido.add(login);
        } else {
            try {
                if (ventana.getWordle().comprobarDiaria(Sesion.getIdUsuario()) != null) {
                    contenido.add(new JLabel("Ya has jugado la palabra de hoy"));
                } else {
                    contenido.add(new JLabel("Aquí irá el juego"));
                }
            } catch (SQLException e) {
                contenido.add(new JLabel("Error al leer la base de datos"));
            }
        }

        contenido.revalidate(); // recoloca los componentes
        contenido.repaint();    // vuelve a dibujar
    }
}
