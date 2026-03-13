package co.edu.arquitectura.reembolso.estados;

import java.util.List;
import java.util.Map;

import co.edu.arquitectura.reembolso.modelo.Accion;
import co.edu.arquitectura.reembolso.modelo.EstadoSolicitud;

public class MaquinaEstados {
    private final Map<EstadoSolicitud, Map<Accion, EstadoSolicitud>> transiciones;

    public MaquinaEstados() {
        transiciones = Map.of(
                EstadoSolicitud.DRAFT, Map.of(
                        Accion.SUBMIT, EstadoSolicitud.SUBMITTED
                ),
                EstadoSolicitud.SUBMITTED, Map.of(
                        Accion.START_REVIEW, EstadoSolicitud.UNDER_REVIEW
                ),
                EstadoSolicitud.UNDER_REVIEW, Map.of(
                        Accion.EVALUATE, EstadoSolicitud.UNDER_REVIEW,
                        Accion.APPROVE, EstadoSolicitud.APPROVED,
                        Accion.REJECT, EstadoSolicitud.REJECTED
                ),
                EstadoSolicitud.APPROVED, Map.of(),
                EstadoSolicitud.REJECTED, Map.of()
        );
    }

    public List<Accion> accionesPermitidas(EstadoSolicitud estado) {
        return List.copyOf(transiciones.getOrDefault(estado, Map.of()).keySet());
    }

    public boolean esAccionValida(EstadoSolicitud estado, Accion accion) {
        return transiciones.getOrDefault(estado, Map.of()).containsKey(accion);
    }

    public EstadoSolicitud obtenerEstadoDestino(EstadoSolicitud estado, Accion accion) {
        Map<Accion, EstadoSolicitud> transicionesEstado = transiciones.getOrDefault(estado, Map.of());
        if (!transicionesEstado.containsKey(accion)) {
            throw new TransicionInvalidaError(
                    "Accion '" + accion.getValor() + "' no permitida en estado '" + estado.getValor() + "'. " +
                            "Acciones validas: " + accionesPermitidas(estado)
            );
        }
        return transicionesEstado.get(accion);
    }

    public boolean esEstadoTerminal(EstadoSolicitud estado) {
        return transiciones.getOrDefault(estado, Map.of()).isEmpty();
    }
}
