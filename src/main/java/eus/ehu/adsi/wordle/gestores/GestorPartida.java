package eus.ehu.adsi.wordle.gestores;

public class GestorPartida {

    public GestorPartida() {
    }

    // TODO: el diagrama declara crearPartida(...) con retorno void e int; se conserva la versión int.
    public int crearPartida(String palabra, int idUsuario, String modoDeJuego) {
        return 0;
    }

    public Object comprobarPalabra(String palabra, String intento) {
        return null;
    }

    public void iniciarTimer() {
    }

    public int[][] obtener(int idUsuario) {
        return null;
    }

    public void guardarPartidaDiaria(String palabra, String modoDeJuego, int idUsuario, boolean ganada,
            String resumenIntentos) {
    }

    public Object buscarPartidasUsuario() {
        return null;
    }

    public Object obtenerInfoPartida(int idUsuario, int idPartida) {
        return null;
    }

    public int obtenerInfoInfinito(int idUsuario, int idPartida) {
        return 0;
    }
}
