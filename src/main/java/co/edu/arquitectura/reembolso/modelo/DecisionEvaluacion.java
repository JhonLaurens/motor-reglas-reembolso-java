package co.edu.arquitectura.reembolso.modelo;

public enum DecisionEvaluacion {
    APROBABLE("aprobable"),
    RECHAZABLE("rechazable");

    private final String valor;

    DecisionEvaluacion(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
