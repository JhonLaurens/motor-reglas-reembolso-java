package co.edu.arquitectura.reembolso.modelo;

public enum EstadoSolicitud {
    DRAFT("draft"),
    SUBMITTED("submitted"),
    UNDER_REVIEW("under_review"),
    APPROVED("approved"),
    REJECTED("rejected");

    private final String valor;

    EstadoSolicitud(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
