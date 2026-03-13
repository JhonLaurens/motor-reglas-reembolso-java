package co.edu.arquitectura.reembolso.servicio;

public class AccionNoPermitidaError extends RuntimeException {
    public AccionNoPermitidaError(String message) {
        super(message);
    }
}
