package co.edu.arquitectura.reembolso.modelo;

public enum Accion {
    SUBMIT("submit"),
    START_REVIEW("start_review"),
    EVALUATE("evaluate"),
    APPROVE("approve"),
    REJECT("reject");

    private final String valor;

    Accion(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
