package co.edu.arquitectura.reembolso.reglas;

import java.util.ArrayList;
import java.util.List;

import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;

public class ReglaCoherenciaDatos implements IRegla {

    @Override
    public ResultadoRegla evaluar(SolicitudReembolso solicitud) {
        List<String> errores = new ArrayList<>();

        if (solicitud.getValorSolicitado() <= 0) {
            errores.add("El valor solicitado debe ser mayor a 0");
        }
        if (solicitud.getPaciente() == null) {
            errores.add("No se proporciono informacion del paciente");
        }
        if (solicitud.getPrestador() == null) {
            errores.add("No se proporciono informacion del prestador");
        }
        if (solicitud.getTipo() == null) {
            errores.add("No se especifico el tipo de solicitud");
        }

        if (!errores.isEmpty()) {
            return new ResultadoRegla(
                    "R5 - Coherencia minima de datos",
                    false,
                    "Inconsistencias: " + String.join("; ", errores) + "."
            );
        }

        return new ResultadoRegla(
                "R5 - Coherencia minima de datos",
                true,
                "Datos coherentes y completos."
        );
    }
}
