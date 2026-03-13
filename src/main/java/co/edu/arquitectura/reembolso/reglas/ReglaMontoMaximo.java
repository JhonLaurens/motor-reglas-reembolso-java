package co.edu.arquitectura.reembolso.reglas;

import java.text.DecimalFormat;
import java.util.Map;

import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;
import co.edu.arquitectura.reembolso.modelo.TipoSolicitud;

public class ReglaMontoMaximo implements IRegla {
    private static final Map<TipoSolicitud, Double> MONTOS_MAXIMOS = Map.of(
            TipoSolicitud.MEDICAMENTO, 800_000d,
            TipoSolicitud.PROCEDIMIENTO_AMBULATORIO, 2_500_000d,
            TipoSolicitud.ATENCION_URGENCIAS, 3_500_000d,
            TipoSolicitud.EXAMENES_DIAGNOSTICOS, 1_200_000d
    );

    private static final DecimalFormat FORMATO = new DecimalFormat("#,##0");

    @Override
    public ResultadoRegla evaluar(SolicitudReembolso solicitud) {
        double maximo = MONTOS_MAXIMOS.getOrDefault(solicitud.getTipo(), 0d);

        if (solicitud.getValorSolicitado() > maximo) {
            return new ResultadoRegla(
                    "R3 - Monto maximo por tipo",
                    false,
                    "Valor solicitado $" + FORMATO.format(solicitud.getValorSolicitado()) +
                            " supera el maximo permitido $" + FORMATO.format(maximo) +
                            " para " + solicitud.getTipo().getValor() + "."
            );
        }

        return new ResultadoRegla(
                "R3 - Monto maximo por tipo",
                true,
                "Valor $" + FORMATO.format(solicitud.getValorSolicitado()) +
                        " dentro del limite $" + FORMATO.format(maximo) + "."
        );
    }
}
