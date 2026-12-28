package eus.ehu.adsi.wordle.interfaz;

import java.awt.GridBagLayout;

// Pantalla de inicio
public class PanelInicio extends PanelBase {

    public PanelInicio(VentanaPrincipal ventana) {
        super(ventana, "Wordle / Inicio");
        contenido.setLayout(new GridBagLayout());
        contenido.add(new TituloWordle(2));
    }
}
