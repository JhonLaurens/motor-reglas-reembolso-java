package co.edu.arquitectura.reembolso.modelo;

public enum TipoSolicitud {
    MEDICAMENTO("medicamento"),
    PROCEDIMIENTO_AMBULATORIO("procedimiento_ambulatorio"),
    ATENCION_URGENCIAS("atencion_urgencias"),
    EXAMENES_DIAGNOSTICOS("examenes_diagnosticos");

    private final String valor;

    TipoSolicitud(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
