package co.cue.cafeteria.comun;

/** Una regla del negocio impide la operación. El manejador de errores la convierte en 409. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
