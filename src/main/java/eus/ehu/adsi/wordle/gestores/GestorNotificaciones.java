package eus.ehu.adsi.wordle.gestores;

import com.google.gson.JsonObject;

public class GestorNotificaciones {

    public GestorNotificaciones() {
    }

    // TODO: decidir cómo se avisa al destinatario. De momento el reto le aparece en sus pendientes,
    // porque ya está guardado en la base de datos cuando se llama a este método.
    public void notificarDestinatario(String destinatario, JsonObject reto) {
    }
}
