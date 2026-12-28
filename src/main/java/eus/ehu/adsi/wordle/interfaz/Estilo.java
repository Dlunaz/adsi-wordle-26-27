package eus.ehu.adsi.wordle.interfaz;

import java.awt.Color;
import java.awt.Font;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

// Colores y fuentes comunes, sacados de las interfaces del documento
public class Estilo {

    public static final Color FONDO = new Color(0xF7F5ED);
    public static final Color TARJETA = new Color(0xFFFEF9);
    public static final Color CAMPO = new Color(0xF1F0E8);
    public static final Color TINTA = new Color(0x272C2B);
    public static final Color TEXTO_SUAVE = new Color(0x6F736F);
    public static final Color VERDE = new Color(0x26CF78);
    public static final Color VERDE_OSCURO = new Color(0x0B7A4B);
    public static final Color ROJO = new Color(0xE5484D);
    public static final Color AMARILLO = new Color(0xFFF7C9);

    private Estilo() {
    }

    // Se llama una vez, antes de crear la ventana
    public static void aplicar() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", normal(14));
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.foreground", TINTA);
        UIManager.put("Button.background", VERDE);
        UIManager.put("Button.focusedBackground", VERDE);
        UIManager.put("Button.hoverBackground", new Color(0x20BC6C));
        UIManager.put("Button.pressedBackground", VERDE_OSCURO);
        UIManager.put("Button.foreground", TINTA);
        UIManager.put("TextField.background", CAMPO);
        UIManager.put("PasswordField.background", CAMPO);
        UIManager.put("Component.borderColor", TINTA);
        UIManager.put("Button.borderColor", TINTA);
        UIManager.put("Component.focusColor", VERDE);
        UIManager.put("TabbedPane.background", TARJETA);
        UIManager.put("TabbedPane.selectedBackground", VERDE);
        UIManager.put("TabbedPane.hoverBackground", new Color(0x20BC6C));
        UIManager.put("TabbedPane.foreground", TINTA);
        UIManager.put("TabbedPane.tabAreaBackground", FONDO);
        UIManager.put("TabbedPane.contentAreaColor", FONDO);
        UIManager.put("TabbedPane.borderColor", TINTA);
        UIManager.put("TabbedPane.focusColor", VERDE);
        UIManager.put("TabbedPane.underlineColor", TINTA);
        // Esquinas rectas
        UIManager.put("Component.arc", 0);
        UIManager.put("Button.arc", 0);
        UIManager.put("TextComponent.arc", 0);
    }

    // Si Consolas no está instalada, Java usa otra fuente en su lugar
    public static Font normal(int tamano) {
        return new Font("Consolas", Font.PLAIN, tamano);
    }

    public static Font negrita(int tamano) {
        return new Font("Consolas", Font.BOLD, tamano);
    }
}
