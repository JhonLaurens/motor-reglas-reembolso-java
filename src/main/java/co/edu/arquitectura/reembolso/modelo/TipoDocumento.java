package co.edu.arquitectura.reembolso.modelo;

public enum TipoDocumento {
    FORMULA_MEDICA("formula_medica"),
    FACTURA("factura"),
    ORDEN_MEDICA("orden_medica"),
    HISTORIA_CLINICA_URGENCIAS("historia_clinica_urgencias"),
    RESULTADO_EXAMEN("resultado_examen");

    private final String valor;

    TipoDocumento(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
