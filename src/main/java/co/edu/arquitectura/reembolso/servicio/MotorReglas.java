package co.edu.arquitectura.reembolso.servicio;

import co.edu.arquitectura.reembolso.estados.MaquinaEstados;
import co.edu.arquitectura.reembolso.modelo.Accion;
import co.edu.arquitectura.reembolso.modelo.EstadoSolicitud;
import co.edu.arquitectura.reembolso.modelo.ResultadoEvaluacion;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;
import co.edu.arquitectura.reembolso.reglas.CatalogoPrestadoresEnMemoria;
import co.edu.arquitectura.reembolso.reglas.EvaluadorReglas;
import co.edu.arquitectura.reembolso.reglas.ICatalogoPrestadores;
import co.edu.arquitectura.reembolso.reglas.IRegla;
import co.edu.arquitectura.reembolso.reglas.ReglaCoherenciaDatos;
import co.edu.arquitectura.reembolso.reglas.ReglaDocumentacionMinima;
import co.edu.arquitectura.reembolso.reglas.ReglaMontoMaximo;
import co.edu.arquitectura.reembolso.reglas.ReglaPrestadorHabilitado;
import co.edu.arquitectura.reembolso.reglas.ReglaVentanaTiempo;

import java.util.List;
import java.util.Optional;

public class MotorReglas {
    private final EvaluadorReglas evaluador;
    private final MaquinaEstados maquinaEstados;
    private ResultadoEvaluacion ultimoResultado;

    public MotorReglas(List<IRegla> reglas, ICatalogoPrestadores catalogoPrestadores) {
        ICatalogoPrestadores catalogo = catalogoPrestadores != null ? catalogoPrestadores : new CatalogoPrestadoresEnMemoria();

        List<IRegla> reglasFinales = reglas != null ? reglas : List.of(
                new ReglaCoherenciaDatos(),
                new ReglaDocumentacionMinima(),
                new ReglaVentanaTiempo(),
                new ReglaMontoMaximo(),
                new ReglaPrestadorHabilitado(catalogo)
        );

        this.evaluador = new EvaluadorReglas(reglasFinales);
        this.maquinaEstados = new MaquinaEstados();
        this.ultimoResultado = null;
    }

    public MotorReglas() {
        this(null, null);
    }

    public ResultadoEvaluacion evaluar(SolicitudReembolso solicitud) {
        if (solicitud.getEstado() != EstadoSolicitud.UNDER_REVIEW) {
            throw new AccionNoPermitidaError(
                    "No se puede evaluar en estado '" + solicitud.getEstado().getValor() +
                            "'. La solicitud debe estar en '" + EstadoSolicitud.UNDER_REVIEW.getValor() + "'."
            );
        }

        ResultadoEvaluacion resultado = evaluador.evaluar(solicitud);
        solicitud.setEvaluada(true);
        this.ultimoResultado = resultado;
        return resultado;
    }

    public SolicitudReembolso ejecutarAccion(SolicitudReembolso solicitud, Accion accion) {
        if (!maquinaEstados.esAccionValida(solicitud.getEstado(), accion)) {
            throw new AccionNoPermitidaError(
                    "Accion '" + accion.getValor() + "' no permitida en estado '" + solicitud.getEstado().getValor() +
                            "'. Acciones validas: " + maquinaEstados.accionesPermitidas(solicitud.getEstado())
            );
        }

        if (accion == Accion.APPROVE || accion == Accion.REJECT) {
            if (!solicitud.isEvaluada() || ultimoResultado == null) {
                throw new EvaluacionRequeridaError("Debe ejecutar 'evaluate' antes de aprobar o rechazar.");
            }

            if (accion == Accion.APPROVE && !ultimoResultado.esAprobable()) {
                throw new AccionNoPermitidaError(
                        "No se puede aprobar: la evaluacion resulto RECHAZABLE. Causas: " + ultimoResultado.causasRechazo()
                );
            }

            if (accion == Accion.REJECT && ultimoResultado.esAprobable()) {
                throw new AccionNoPermitidaError("No se puede rechazar: la evaluacion resulto APROBABLE.");
            }
        }

        solicitud.setEstado(maquinaEstados.obtenerEstadoDestino(solicitud.getEstado(), accion));
        return solicitud;
    }

    public List<Accion> accionesPermitidas(SolicitudReembolso solicitud) {
        return maquinaEstados.accionesPermitidas(solicitud.getEstado());
    }

    public boolean esAccionValida(SolicitudReembolso solicitud, Accion accion) {
        return maquinaEstados.esAccionValida(solicitud.getEstado(), accion);
    }

    public Optional<ResultadoEvaluacion> obtenerUltimoResultado() {
        return Optional.ofNullable(ultimoResultado);
    }
}
