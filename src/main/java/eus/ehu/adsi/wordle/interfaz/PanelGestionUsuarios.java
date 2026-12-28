package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import eus.ehu.adsi.wordle.Sesion;

public class PanelGestionUsuarios extends PanelBase {

    public PanelGestionUsuarios(VentanaPrincipal ventana) {
        super(ventana, "Gestión de usuarios");
    }

    @Override
    public void alMostrar() {

        contenido.removeAll();
        contenido.setLayout(new BorderLayout(0, 15));

        JButton volver = new JButton("Volver");
        Estilo.secundario(volver);
        volver.addActionListener(e ->
                ventana.mostrar(VentanaPrincipal.INICIO));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(volver);

        contenido.add(acciones, BorderLayout.SOUTH);

        // Obtener la lista de usuarios

        JsonObject resultado = ventana.getWordle().obtenerUsuarios();

        if (resultado.get("codigo").getAsInt() == 0) {

            String texto;

            if (!Sesion.estaIdentificado() || !Sesion.esAdmin()) {
                texto = "No tienes permiso para gestionar usuarios.";
            } else {
                texto = "No se ha podido recuperar la lista de usuarios.";
            }

            JLabel mensaje = new JLabel(texto);
            mensaje.setForeground(Estilo.ROJO);

            contenido.add(mensaje, BorderLayout.CENTER);
            contenido.revalidate();
            contenido.repaint();
            return;
        }

        JsonArray usuarios = resultado.getAsJsonArray("usuarios");

        // Construir la tabla de usuarios

        String[] columnas = {
                "ID", "Nombre de usuario", "Correo electrónico", "Rol", "Estado"
        };

        Object[][] filas = new Object[usuarios.size()][columnas.length];

        for (int i = 0; i < usuarios.size(); i++) {

            JsonObject usuario = usuarios.get(i).getAsJsonObject();

            filas[i][0] = usuario.get("id").getAsInt();
            filas[i][1] = usuario.get("username").getAsString();
            filas[i][2] = usuario.get("mail").getAsString();

            filas[i][3] = usuario.get("admin").getAsBoolean()
                    ? "Administrador" : "Usuario";

            filas[i][4] = usuario.get("activo").getAsBoolean()
                    ? "Activo" : "Inactivo";
        }

        JTable tabla = new JTable(filas, columnas);
        tabla.setDefaultEditor(Object.class, null);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(30);
        tabla.setFont(Estilo.normal(14));
        tabla.getTableHeader().setFont(Estilo.negrita(14));

        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(240);

        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton desactivar = new JButton("Desactivar");
        acciones.add(desactivar);

        desactivar.addActionListener(e -> {

            // Comprobar que hay un usuario seleccionado

            int fila = tabla.getSelectedRow();

            if (fila == -1) {

                Dialogos.mostrarMensaje(
                        ventana, "Selecciona un usuario.", "Wordle", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JsonObject usuario = usuarios.get(
                    tabla.convertRowIndexToModel(fila)).getAsJsonObject();

            int idObjetivo = usuario.get("id").getAsInt();
            String username = usuario.get("username").getAsString();
            String mail = usuario.get("mail").getAsString();

            // Solicitar confirmación

            String[] opciones = {"Confirmar desactivación", "Cancelar"};

            int opcion = Dialogos.mostrarOpciones(
                    ventana,
                    "¿Deseas desactivar esta cuenta?\n\n"
                            + "Usuario: " + username + "\n"
                            + "Correo: " + mail,
                    "Confirmar desactivación",
                    JOptionPane.WARNING_MESSAGE,
                    1, opciones);

            if (opcion != 0) {
                return;
            }

            // Solicitar la desactivación

            int codigo = ventana.getWordle().desactivarUsuario(idObjetivo);

            if (codigo == 1) {

                Dialogos.mostrarMensaje(
                        ventana, "Usuario desactivado correctamente.", "Wordle", JOptionPane.INFORMATION_MESSAGE);

                alMostrar();
                return;
            }

            // Mostrar el error correspondiente

            String mensaje;

            if (codigo == 2) {
                mensaje = "El usuario no existe.";
            } else if (codigo == 3) {
                mensaje = "No se puede desactivar una cuenta administradora.";
            } else if (codigo == 4) {
                mensaje = "El usuario ya está desactivado.";
            } else {
                mensaje = "No se ha podido desactivar el usuario.";
            }

            Dialogos.mostrarMensaje(ventana, mensaje, "Wordle", JOptionPane.INFORMATION_MESSAGE);
        });

        contenido.revalidate();
        contenido.repaint();
    }
}