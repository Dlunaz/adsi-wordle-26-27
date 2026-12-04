package eus.ehu.adsi.wordle.gestores;

public class GestorRetos {

    public GestorRetos() {
    }

    public void crearReto(int idCreador, String destinatario, String palabra, int nMaxIntentos,
            String fechaLimite) {
    }

    public boolean comprobarDatos(String destinatario, String palabra) {
        return false;
    }

    public void guardarReto(int idCreador, String destinatario, String palabraCifrada, int nMaxIntentos,
            String fechaLimite) {
    }

    public Object consultarRetosPendientes(int idUsuario, int pagina) {
        return null;
    }

    public Object construirJSON2() {
        return null;
    }

    public void responderReto(Object reto, boolean aceptar) {
    }

    public Object consultarResultados(Object reto, int idUsuario) {
        return null;
    }

    public Object calcularGanador(boolean ganada, int idCreador, int idDestinatario) {
        return null;
    }

    public Object consultarRetosFinalizados(int idUsuario) {
        return null;
    }
}
