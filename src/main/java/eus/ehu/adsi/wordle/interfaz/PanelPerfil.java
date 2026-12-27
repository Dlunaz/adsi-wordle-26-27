package eus.ehu.adsi.wordle.interfaz;

import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.*;

import eus.ehu.adsi.wordle.Sesion;

// Funcionalidad 1
public class PanelPerfil extends PanelBase {

    public PanelPerfil(VentanaPrincipal ventana) {
        super(ventana, "Perfil / Login");
    }


    @Override
    public void alMostrar() {

        contenido.removeAll();
        contenido.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        if (Sesion.estaIdentificado()) {

            JLabel mensaje = new JLabel(
                    "Sesión iniciada: " + Sesion.getNombreUsuario());

            mensaje.setFont(Estilo.negrita(18));
            contenido.add(mensaje);

        } else {

            JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 10));

            formulario.setBackground(Estilo.TARJETA);
            formulario.setBorder(
                    BorderFactory.createEmptyBorder(25, 30, 25, 30));

            JLabel titulo = new JLabel("Identificarse");
            titulo.setFont(Estilo.negrita(22));

            JTextField usuario = new JTextField(22);
            JPasswordField contrasena = new JPasswordField(22);

            JButton entrar = new JButton("Entrar");

            JLabel mensaje = new JLabel(" ");
            mensaje.setForeground(Estilo.ROJO);

            formulario.add(titulo);
            formulario.add(new JLabel("Nombre de usuario"));
            formulario.add(usuario);
            formulario.add(new JLabel("Contraseña"));
            formulario.add(contrasena);
            formulario.add(entrar);
            formulario.add(mensaje);

            entrar.addActionListener(e -> {

                String username = usuario.getText().trim();
                String pwd = new String(contrasena.getPassword());

                int codigo = ventana.getWordle().identificar(username, pwd);

                contrasena.setText("");

                if (codigo == 1 || codigo == 2) {

                    ventana.mostrar(VentanaPrincipal.INICIO);

                } else if (codigo == 3) {

                    // Cambio obligatorio de contraseña temporal

                    int idUsuario = Sesion.getIdCambioPendiente();

                    JPasswordField nueva = new JPasswordField(20);
                    JPasswordField confirmacion = new JPasswordField(20);

                    JPanel formularioCambio =
                            new JPanel(new GridLayout(0, 1, 0, 10));

                    formularioCambio.add(new JLabel("Nueva contraseña"));
                    formularioCambio.add(nueva);
                    formularioCambio.add(new JLabel("Confirma la contraseña"));
                    formularioCambio.add(confirmacion);

                    while (true) {

                        int opcion = JOptionPane.showConfirmDialog(
                                ventana,
                                formularioCambio,
                                "Cambio obligatorio de contraseña",
                                JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.PLAIN_MESSAGE
                        );

                        if (opcion != JOptionPane.OK_OPTION) {

                            Sesion.cerrar();
                            mensaje.setText("Cambio de contraseña cancelado.");
                            return;
                        }

                        String pwdNueva = new String(nueva.getPassword());

                        String pwdConfirmada =
                                new String(confirmacion.getPassword());

                        if (pwdNueva.isBlank()
                                || !pwdNueva.equals(pwdConfirmada)) {

                            JOptionPane.showMessageDialog(
                                    ventana,
                                    "Las contraseñas deben coincidir y no estar vacías."
                            );

                            continue;
                        }

                        int cambio = ventana.getWordle()
                                .cambiarContrasenaTemporal(idUsuario, pwdNueva);

                        if (cambio == 0) {

                            JOptionPane.showMessageDialog(
                                    ventana,
                                    "No se ha podido cambiar la contraseña. Prueba otra."
                            );

                            continue;
                        }

                        int codigoNuevo = ventana.getWordle()
                                .identificar(username, pwdNueva);

                        if (codigoNuevo == 1 || codigoNuevo == 2) {

                            ventana.mostrar(VentanaPrincipal.INICIO);

                        } else {

                            Sesion.cerrar();
                            mensaje.setText(
                                    "Contraseña cambiada. Vuelve a identificarte."
                            );
                        }

                        return;
                    }

                } else if (codigo == 4) {

                    mensaje.setText("Tu cuenta está desactivada.");

                } else {

                    mensaje.setText("Credenciales no válidas.");
                }
            });

            contenido.add(formulario);
        }

        contenido.revalidate();
        contenido.repaint();
    }
}