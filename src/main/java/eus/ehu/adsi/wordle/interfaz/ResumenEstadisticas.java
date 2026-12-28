package eus.ehu.adsi.wordle.interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Rejilla de estadisticas compartida por Rankings y Perfil
public final class ResumenEstadisticas {

    public static final String GLOBAL = "Global";

    private ResumenEstadisticas() {
    }

    public static JPanel crear(Map<?, ?> datos, String ambito) {
        return crear(datos, ambito, true);
    }

    public static JPanel crear(Map<?, ?> datos, String ambito, boolean mostrarPie) {
        JPanel resumen = new JPanel(new BorderLayout());
        resumen.setBackground(Estilo.TARJETA);

        List<String[]> extras = new ArrayList<>();
        if (!GLOBAL.equals(ambito)) {
            String modo = tipoModoDe(ambito);
            if ("Contrarreloj".equals(modo)) {
                extras.add(new String[] { "TIEMPO MEDIO", formatearTiempo(datos.get("tiempoMedio")) });
                extras.add(new String[] { "MEJOR TIEMPO", formatearTiempo(datos.get("mejorTiempo")) });
            } else if ("Infinito".equals(modo)) {
                extras.add(new String[] { "MEJOR RACHA",
                        String.valueOf(datos.get("mejorRacha")) });
                extras.add(new String[] { "PALABRAS ACERTADAS",
                        String.valueOf(datos.get("palabrasAcertadas")) });
            } else {
                extras.add(new String[] { "ACIERTOS 1.º",
                        String.valueOf(datos.get("aciertosPrimera")) });
            }
        }

        int columnas = extras.isEmpty() ? 3 : 4;
        JPanel rejilla = new JPanel(new GridLayout(0, columnas, 1, 1));
        rejilla.setBackground(Estilo.CAMPO);

        double porcentaje = ((Number) datos.get("porcentajeVictorias")).doubleValue();
        Object media = datos.get("mediaIntentos");
        rejilla.add(crearCeldaEstadistica("PARTIDAS JUGADAS",
                String.valueOf(datos.get("partidasJugadas"))));
        rejilla.add(crearCeldaEstadistica("VICTORIAS",
                String.valueOf(datos.get("victorias"))));
        rejilla.add(crearCeldaEstadistica("% VICTORIAS",
                String.format(Locale.ROOT, "%.2f%%", porcentaje)));
        rejilla.add(crearCeldaEstadistica("RACHA ACTUAL",
                String.valueOf(datos.get("rachaActual"))));
        rejilla.add(crearCeldaEstadistica("RACHA MÁXIMA",
                String.valueOf(datos.get("rachaMaxima"))));
        rejilla.add(crearCeldaEstadistica("MEDIA INTENTOS", media == null ? "—"
                : String.format(Locale.ROOT, "%.2f", ((Number) media).doubleValue())));
        for (String[] extra : extras) {
            rejilla.add(crearCeldaEstadistica(extra[0], extra[1]));
        }
        resumen.add(rejilla, BorderLayout.NORTH);

        if (mostrarPie) {
            JLabel pie = new JLabel(String.valueOf(datos.get("nombreUsuario")) + " · ÁMBITO "
                    + ambito.toUpperCase(Locale.ROOT));
            pie.setFont(Estilo.negrita(10));
            pie.setForeground(Estilo.TEXTO_SUAVE);
            pie.setHorizontalAlignment(SwingConstants.CENTER);
            pie.setOpaque(true);
            pie.setBackground(Estilo.CAMPO);
            pie.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.TINTA),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            resumen.add(pie, BorderLayout.SOUTH);
        }

        return resumen;
    }

    private static String tipoModoDe(String clasificacion) {
        if (clasificacion == null || GLOBAL.equals(clasificacion)) {
            return null;
        }
        if ("Clásico".equals(clasificacion)) {
            return "Clasico";
        }
        return clasificacion;
    }

    private static String formatearTiempo(Object segundos) {
        if (segundos == null) {
            return "-";
        }
        long total = Math.round(((Number) segundos).doubleValue());
        return String.format(Locale.ROOT, "%02d:%02d", total / 60, total % 60);
    }

    private static JPanel crearCeldaEstadistica(String titulo, String valor) {
        JPanel celda = new JPanel(new BorderLayout(0, 4));
        celda.setBackground(Estilo.TARJETA);
        celda.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(Estilo.negrita(10));
        etiqueta.setForeground(Estilo.TEXTO_SUAVE);
        celda.add(etiqueta, BorderLayout.NORTH);

        JLabel numero = new JLabel(valor);
        numero.setFont(Estilo.negrita(20));
        numero.setForeground(Estilo.VERDE_OSCURO);
        celda.add(numero, BorderLayout.CENTER);
        return celda;
    }
}
