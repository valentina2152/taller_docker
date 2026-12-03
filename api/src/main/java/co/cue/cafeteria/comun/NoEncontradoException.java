package co.cue.cafeteria.comun;

/** Se pidió algo que no existe. El manejador de errores la convierte en 404. */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
