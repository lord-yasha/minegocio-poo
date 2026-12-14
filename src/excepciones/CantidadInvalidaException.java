package excepciones;

//excepción propia que se lanza cuando se intenta restar una cantidad
//invalida o superior a la disponible en el Inventario Primo.
public class CantidadInvalidaException extends Exception {
    private static final long serialVersionUID = 1L;

    public CantidadInvalidaException(String mensaje) {
        super(mensaje);
    }
}