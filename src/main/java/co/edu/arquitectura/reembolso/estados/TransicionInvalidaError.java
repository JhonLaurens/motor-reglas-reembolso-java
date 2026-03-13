package co.edu.arquitectura.reembolso.estados;

public class TransicionInvalidaError extends RuntimeException {
    public TransicionInvalidaError(String message) {
        super(message);
    }
}
