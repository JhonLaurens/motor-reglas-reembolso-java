package co.edu.arquitectura.reembolso.reglas;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import co.edu.arquitectura.reembolso.modelo.Documento;
import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;
import co.edu.arquitectura.reembolso.modelo.TipoDocumento;
import co.edu.arquitectura.reembolso.modelo.TipoSolicitud;

public class ReglaDocumentacionMinima implements IRegla {

    private static final Map<TipoSolicitud, Set<TipoDocumento>> DOCUMENTOS_REQUERIDOS = Map.of(
            TipoSolicitud.MEDICAMENTO, Set.of(TipoDocumento.FORMULA_MEDICA, TipoDocumento.FACTURA),
            TipoSolicitud.PROCEDIMIENTO_AMBULATORIO, Set.of(TipoDocumento.ORDEN_MEDICA, TipoDocumento.FACTURA),
            TipoSolicitud.ATENCION_URGENCIAS, Set.of(TipoDocumento.HISTORIA_CLINICA_URGENCIAS, TipoDocumento.FACTURA),
            TipoSolicitud.EXAMENES_DIAGNOSTICOS, Set.of(TipoDocumento.ORDEN_MEDICA, TipoDocumento.RESULTADO_EXAMEN, TipoDocumento.FACTURA)
    );

    @Override
    public ResultadoRegla evaluar(SolicitudReembolso solicitud) {
        Set<TipoDocumento> requeridos = DOCUMENTOS_REQUERIDOS.getOrDefault(solicitud.getTipo(), Set.of());
        Set<TipoDocumento> adjuntos = solicitud.getDocumentos().stream()
                .map(Documento::tipo)
                .collect(Collectors.toSet());

        Set<TipoDocumento> faltantes = requeridos.stream()
                .filter(req -> !adjuntos.contains(req))
                .collect(Collectors.toSet());

        if (!faltantes.isEmpty()) {
            String nombres = faltantes.stream()
                    .sorted(Comparator.comparing(TipoDocumento::getValor))
                    .map(TipoDocumento::getValor)
                    .collect(Collectors.joining(", "));

            return new ResultadoRegla(
                    "R1 - Documentacion minima",
                    false,
                    "Documentos faltantes: " + nombres
            );
        }

        return new ResultadoRegla(
                "R1 - Documentacion minima",
                true,
                "Todos los documentos requeridos estan presentes."
        );
    }
}
