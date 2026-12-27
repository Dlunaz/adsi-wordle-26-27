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
            JButton recordar = new JButton("He olvidado mi contraseña");
            JButton registrar = new JButton("Registrarse");

            JLabel mensaje = new JLabel(" ");
            mensaje.setForeground(Estilo.ROJO);

            formulario.add(titulo);
            formulario.add(new JLabel("Nombre de usuario"));
            formulario.add(usuario);
            formulario.add(new JLabel("Contraseña"));
            formulario.add(contrasena);
            formulario.add(entrar);
            formulario.add(recordar);
            formulario.add(registrar);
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

            recordar.addActionListener(e -> {

                JTextField correo = new JTextField(25);

                JPanel formularioRecuperacion =
                        new JPanel(new GridLayout(0, 1, 0, 10));

                formularioRecuperacion.add(new JLabel("Correo electrónico"));
                formularioRecuperacion.add(correo);

                String[] opciones = {"Enviar", "Volver al login"};

                while (true) {

                    int opcion = JOptionPane.showOptionDialog(
                            ventana,
                            formularioRecuperacion,
                            "Recordar contraseña",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            opciones,
                            opciones[0]
                    );

                    if (opcion != 0) {
                        return;
                    }

                    String mail = correo.getText().trim();

                    if (mail.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                ventana, "Introduce tu correo electrónico.");

                        continue;
                    }

                    int codigo = ventana.getWordle().recordarContrasena(mail);

                    String texto;

                    if (codigo == 1) {

                        texto = "Si el correo está registrado y activo, recibirás instrucciones.";

                    } else {

                        texto = "No se ha podido procesar la solicitud. Inténtalo más tarde.";
                    }

                    JOptionPane.showOptionDialog(
                            ventana,
                            texto,
                            "Recordar contraseña",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.INFORMATION_MESSAGE,
                            null,
                            new String[]{"Volver al login"},
                            "Volver al login"
                    );

                    return;
                }
            });

            registrar.addActionListener(e -> {

                JTextField nombreUsuario = new JTextField(22);
                JTextField correo = new JTextField(22);
                JTextField nombre = new JTextField(22);
                JTextField apellidos = new JTextField(22);
                JPasswordField pwd = new JPasswordField(22);
                JPasswordField confirmacion = new JPasswordField(22);

                JPanel formularioRegistro =
                        new JPanel(new GridLayout(0, 2, 10, 10));

                formularioRegistro.add(new JLabel("Nombre de usuario"));
                formularioRegistro.add(nombreUsuario);

                formularioRegistro.add(new JLabel("Correo electrónico"));
                formularioRegistro.add(correo);

                formularioRegistro.add(new JLabel("Nombre"));
                formularioRegistro.add(nombre);

                formularioRegistro.add(new JLabel("Apellidos"));
                formularioRegistro.add(apellidos);

                formularioRegistro.add(new JLabel("Contraseña"));
                formularioRegistro.add(pwd);

                formularioRegistro.add(new JLabel("Confirmar contraseña"));
                formularioRegistro.add(confirmacion);

                String[] opciones = {"Registrarse", "Volver al login"};

                while (true) {

                    int opcion = JOptionPane.showOptionDialog(
                            ventana,
                            formularioRegistro,
                            "Registrarse",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            opciones,
                            opciones[0]
                    );

                    if (opcion != 0) {
                        return;
                    }

                    String username = nombreUsuario.getText().trim();
                    String mail = correo.getText().trim();
                    String nombreRegistro = nombre.getText().trim();
                    String apellidosRegistro = apellidos.getText().trim();

                    String contrasenaRegistro = new String(pwd.getPassword());

                    String contrasenaConfirmada =
                            new String(confirmacion.getPassword());

                    // Comprobar que se han rellenado todos los campos

                    if (username.isEmpty() || mail.isEmpty()
                            || nombreRegistro.isEmpty() || apellidosRegistro.isEmpty()
                            || contrasenaRegistro.isBlank()
                            || contrasenaConfirmada.isBlank()) {

                        JOptionPane.showMessageDialog(
                                ventana, "Completa todos los campos.");

                        continue;
                    }

                    // Comprobar el formato del correo electrónico

                    if (!mail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

                        JOptionPane.showMessageDialog(
                                ventana, "Introduce un correo electrónico válido.");

                        continue;
                    }

                    // Comprobar que las contraseñas coinciden

                    if (!contrasenaRegistro.equals(contrasenaConfirmada)) {

                        JOptionPane.showMessageDialog(
                                ventana, "Las contraseñas no coinciden.");

                        continue;
                    }

                    int codigo = ventana.getWordle().registrarUsuario(
                            username,
                            mail,
                            nombreRegistro,
                            apellidosRegistro,
                            contrasenaRegistro
                    );

                    if (codigo == 1) {

                        JOptionPane.showMessageDialog(
                                ventana, "Registro realizado correctamente.");

                        ventana.mostrar(VentanaPrincipal.INICIO);

                        return;

                    } else if (codigo == 2) {

                        JOptionPane.showMessageDialog(
                                ventana, "El nombre de usuario ya está en uso.");

                    } else if (codigo == 3) {

                        JOptionPane.showMessageDialog(
                                ventana, "El correo electrónico ya está en uso.");

                    } else {

                        JOptionPane.showMessageDialog(
                                ventana, "No se ha podido realizar el registro.");
                    }
                }
            });

            contenido.add(formulario);
        }

        contenido.revalidate();
        contenido.repaint();
    }
}