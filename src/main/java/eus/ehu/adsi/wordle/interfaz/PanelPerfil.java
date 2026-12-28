package eus.ehu.adsi.wordle.interfaz;

import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.*;

import eus.ehu.adsi.wordle.Sesion;

import java.awt.BorderLayout;
import com.google.gson.JsonObject;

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

            int idUsuario = Sesion.getIdUsuario();

            JsonObject datosPerfil = ventana.getWordle().obtenerPerfil(idUsuario);

            // Comprobar si la sesión sigue siendo válida

            if (datosPerfil.get("codigo").getAsInt() == 0) {

                JOptionPane.showMessageDialog(
                        ventana, "La sesión no es válida. Vuelve a identificarte.");

                Sesion.cerrar();
                ventana.mostrar(VentanaPrincipal.PERFIL);
                return;
            }

            JPanel perfil = new JPanel(new GridLayout(0, 2, 12, 8));
            perfil.setBackground(Estilo.TARJETA);
            perfil.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

            // Datos personales

            JLabel tituloDatos = new JLabel("Datos personales");
            tituloDatos.setFont(Estilo.negrita(18));

            JTextField username = new JTextField(
                    datosPerfil.get("username").getAsString(), 22);

            JTextField mail = new JTextField(
                    datosPerfil.get("mail").getAsString(), 22);

            JTextField nombre = new JTextField(
                    datosPerfil.get("nombre").getAsString(), 22);

            JTextField apellidos = new JTextField(
                    datosPerfil.get("apellidos").getAsString(), 22);

            // Los datos se pueden consultar, pero no modificar desde aquí

            username.setEditable(false);
            mail.setEditable(false);
            nombre.setEditable(false);
            apellidos.setEditable(false);

            perfil.add(tituloDatos);
            perfil.add(new JLabel());

            perfil.add(new JLabel("Nombre de usuario"));
            perfil.add(username);

            perfil.add(new JLabel("Correo electrónico"));
            perfil.add(mail);

            perfil.add(new JLabel("Nombre"));
            perfil.add(nombre);

            perfil.add(new JLabel("Apellidos"));
            perfil.add(apellidos);

            // Estadísticas personales

            JLabel tituloEstadisticas = new JLabel("Estadísticas personales");
            tituloEstadisticas.setFont(Estilo.negrita(18));

            perfil.add(tituloEstadisticas);
            perfil.add(new JLabel());

            perfil.add(new JLabel("Partidas jugadas"));
            perfil.add(new JLabel(
                    datosPerfil.get("partidasJugadas").getAsString()));

            perfil.add(new JLabel("Partidas ganadas"));
            perfil.add(new JLabel(
                    datosPerfil.get("partidasGanadas").getAsString()));

            perfil.add(new JLabel("Porcentaje de victorias"));
            perfil.add(new JLabel(String.format("%.2f %%",
                    datosPerfil.get("pctVictorias").getAsDouble())));

            perfil.add(new JLabel("Racha actual"));
            perfil.add(new JLabel(
                    datosPerfil.get("rachaActual").getAsString()));

            perfil.add(new JLabel("Racha máxima"));
            perfil.add(new JLabel(
                    datosPerfil.get("rachaMaxima").getAsString()));

            // Botones

            JButton modificar = new JButton("Modificar datos personales");

            modificar.addActionListener(e -> {

                // Reutilizar los datos del perfil que ya está abierto

                JTextField usuarioEdicion = new JTextField(username.getText(), 22);
                JTextField correoEdicion = new JTextField(mail.getText(), 22);
                JTextField nombreEdicion = new JTextField(nombre.getText(), 22);
                JTextField apellidosEdicion = new JTextField(apellidos.getText(), 22);

                JPanel formularioEdicion =
                        new JPanel(new GridLayout(0, 2, 10, 10));

                formularioEdicion.add(new JLabel("Nombre de usuario"));
                formularioEdicion.add(usuarioEdicion);

                formularioEdicion.add(new JLabel("Correo electrónico"));
                formularioEdicion.add(correoEdicion);

                formularioEdicion.add(new JLabel("Nombre"));
                formularioEdicion.add(nombreEdicion);

                formularioEdicion.add(new JLabel("Apellidos"));
                formularioEdicion.add(apellidosEdicion);

                String[] opcionesEdicion = {"Volver", "Guardar cambios", "Cambiar contraseña"};

                while (true) {

                    int opcionEdicion = JOptionPane.showOptionDialog(
                            ventana, formularioEdicion,
                            "Modificar datos personales",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null, opcionesEdicion, opcionesEdicion[0]);

                    if (opcionEdicion == 1) {

                        String usernameNuevo = usuarioEdicion.getText().trim();
                        String mailNuevo = correoEdicion.getText().trim();
                        String nombreNuevo = nombreEdicion.getText().trim();
                        String apellidosNuevos = apellidosEdicion.getText().trim();

                        // Comprobar que no hay campos vacíos

                        if (usernameNuevo.isBlank() || mailNuevo.isBlank()
                                || nombreNuevo.isBlank() || apellidosNuevos.isBlank()) {

                            JOptionPane.showMessageDialog(
                                    ventana, "Rellena todos los campos.");
                            continue;
                        }

                        // Comprobar el formato del correo electrónico

                        if (!mailNuevo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

                            JOptionPane.showMessageDialog(
                                    ventana, "Introduce un correo electrónico válido.");
                            continue;
                        }

                        int codigo = ventana.getWordle().modificarDatosPersonales(
                                idUsuario, usernameNuevo, mailNuevo,
                                nombreNuevo, apellidosNuevos);

                        if (codigo == 1) {

                            // Actualizar el perfil que ya está abierto

                            username.setText(usernameNuevo);
                            mail.setText(mailNuevo);
                            nombre.setText(nombreNuevo);
                            apellidos.setText(apellidosNuevos);

                            JOptionPane.showMessageDialog(
                                    ventana, "Datos personales modificados correctamente.");

                            return;
                        }

                        // Mostrar el error correspondiente

                        String texto;

                        if (codigo == 2) {
                            texto = "El nombre de usuario ya está ocupado.";
                        } else if (codigo == 3) {
                            texto = "El correo electrónico ya está registrado.";
                        } else {
                            texto = "No se han podido modificar los datos personales.";
                        }

                        JOptionPane.showMessageDialog(ventana, texto);

                        continue;
                    }

                    if (opcionEdicion != 2) {
                        return;
                    }
                    
                    // Formulario para cambiar la contraseña

                    JPasswordField actual = new JPasswordField(22);
                    JPasswordField nueva = new JPasswordField(22);
                    JPasswordField confirmacion = new JPasswordField(22);

                    JPanel formularioCambio =
                            new JPanel(new GridLayout(0, 1, 0, 10));

                    formularioCambio.add(new JLabel("Contraseña actual"));
                    formularioCambio.add(actual);

                    formularioCambio.add(new JLabel("Nueva contraseña"));
                    formularioCambio.add(nueva);

                    formularioCambio.add(new JLabel("Confirmar nueva contraseña"));
                    formularioCambio.add(confirmacion);

                    String[] opcionesCambio = {"Guardar", "Cancelar"};

                    while (true) {

                        int opcionCambio = JOptionPane.showOptionDialog(
                                ventana, formularioCambio,
                                "Cambiar contraseña",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.PLAIN_MESSAGE,
                                null, opcionesCambio, opcionesCambio[0]);

                        if (opcionCambio != 0) {
                            break;
                        }

                        String pwdActual = new String(actual.getPassword());
                        String pwdNueva = new String(nueva.getPassword());
                        String pwdConfirmada = new String(confirmacion.getPassword());

                        // Validar los campos antes de llamar a Wordle

                        if (pwdActual.isBlank() || pwdNueva.isBlank()
                                || pwdConfirmada.isBlank()) {

                            JOptionPane.showMessageDialog(
                                    ventana, "Rellena todos los campos.");
                            continue;
                        }

                        if (!pwdNueva.equals(pwdConfirmada)) {

                            JOptionPane.showMessageDialog(
                                    ventana, "Las contraseñas no coinciden.");
                            continue;
                        }

                        int codigo = ventana.getWordle()
                                .cambiarContrasena(idUsuario, pwdActual, pwdNueva);

                        if (codigo == 1) {

                            JOptionPane.showMessageDialog(
                                    ventana, "Contraseña modificada correctamente.");

                            return;
                        }

                        // Mostrar el error correspondiente

                        String texto;

                        if (codigo == 2) {
                            texto = "La contraseña actual es incorrecta.";
                        } else if (codigo == 3) {
                            texto = "La nueva contraseña es igual a la actual.";
                        } else if (codigo == 4) {
                            texto = "La contraseña ya ha sido utilizada anteriormente.";
                        } else {
                            texto = "No se ha podido cambiar la contraseña.";
                        }

                        JOptionPane.showMessageDialog(ventana, texto);
                    }
                }
            });

            JButton volver = new JButton("Volver");

            volver.addActionListener(e ->
                    ventana.mostrar(VentanaPrincipal.INICIO));

            JButton cerrarSesion = new JButton("Cerrar sesión");

            cerrarSesion.addActionListener(e -> {
                Sesion.cerrar();
                ventana.mostrar(VentanaPrincipal.PERFIL);
            });

            Estilo.secundario(volver);

            JPanel botonesPerfil = new JPanel(new GridLayout(1, 3, 12, 0));
            botonesPerfil.setOpaque(false);
            botonesPerfil.add(volver);
            botonesPerfil.add(modificar);
            botonesPerfil.add(cerrarSesion);

            perfil.setOpaque(false);
            perfil.setBorder(BorderFactory.createEmptyBorder());

            JPanel tarjetaPerfil = new JPanel(new BorderLayout(0, 18));
            tarjetaPerfil.setBackground(Estilo.TARJETA);
            tarjetaPerfil.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
            tarjetaPerfil.add(perfil, BorderLayout.CENTER);
            tarjetaPerfil.add(botonesPerfil, BorderLayout.SOUTH);

            // Permitir desplazarse si la ventana es pequeña

            JPanel centroPerfil = new JPanel(
                    new FlowLayout(FlowLayout.CENTER, 20, 20));

            centroPerfil.add(tarjetaPerfil);

            JScrollPane scroll = new JScrollPane(centroPerfil);
            scroll.setBorder(BorderFactory.createEmptyBorder());

            contenido.setLayout(new BorderLayout());
            contenido.add(scroll, BorderLayout.CENTER);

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

            JPanel botonesLogin = new JPanel(new GridLayout(1, 3, 10, 0));
            botonesLogin.setOpaque(false);
            botonesLogin.add(entrar);
            botonesLogin.add(recordar);
            botonesLogin.add(registrar);

            JLabel mensaje = new JLabel(" ");
            mensaje.setForeground(Estilo.ROJO);

            formulario.add(titulo);
            formulario.add(new JLabel("Nombre de usuario"));
            formulario.add(usuario);
            formulario.add(new JLabel("Contraseña"));
            formulario.add(contrasena);
            formulario.add(botonesLogin);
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

                String[] opciones = {"Volver al login", "Enviar"};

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

                    if (opcion != 1) {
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

                String[] opciones = {"Volver al login", "Registrarse"};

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

                    if (opcion != 1) {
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