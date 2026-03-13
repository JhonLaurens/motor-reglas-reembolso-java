package co.edu.arquitectura.reembolso.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SolicitudReembolso {
    private final String identificador;
    private final TipoSolicitud tipo;
    private final double valorSolicitado;
    private final LocalDate fechaEvento;
    private final List<Documento> documentos;
    private final InfoPaciente paciente;
    private final InfoPrestador prestador;

    private EstadoSolicitud estado;
    private boolean evaluada;

    public SolicitudReembolso(String identificador,
                              TipoSolicitud tipo,
                              double valorSolicitado,
                              LocalDate fechaEvento,
                              List<Documento> documentos,
                              InfoPaciente paciente,
                              InfoPrestador prestador) {
        this.identificador = identificador;
        this.tipo = tipo;
        this.valorSolicitado = valorSolicitado;
        this.fechaEvento = fechaEvento;
        this.documentos = new ArrayList<>(documentos != null ? documentos : List.of());
        this.paciente = paciente;
        this.prestador = prestador;
        this.estado = EstadoSolicitud.DRAFT;
        this.evaluada = false;
    }

    public String getIdentificador() {
        return identificador;
    }

    public TipoSolicitud getTipo() {
        return tipo;
    }

    public double getValorSolicitado() {
        return valorSolicitado;
    }

    public LocalDate getFechaEvento() {
        return fechaEvento;
    }

    public List<Documento> getDocumentos() {
        return List.copyOf(documentos);
    }

    public InfoPaciente getPaciente() {
        return paciente;
    }

    public InfoPrestador getPrestador() {
        return prestador;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public boolean isEvaluada() {
        return evaluada;
    }

    public void setEvaluada(boolean evaluada) {
        this.evaluada = evaluada;
    }
}
