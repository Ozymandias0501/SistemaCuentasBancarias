package excepciones;

/** Se lanza cuando una operacion bancaria no puede realizarse (monto invalido o saldo insuficiente). */
public class DepositoInsuficienteException extends Exception {

    private static final long serialVersionUID = 1L;

    public DepositoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
