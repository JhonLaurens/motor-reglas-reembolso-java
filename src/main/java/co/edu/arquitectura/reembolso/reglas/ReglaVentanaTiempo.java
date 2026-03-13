package co.edu.arquitectura.reembolso.reglas;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;

public class ReglaVentanaTiempo implements IRegla {
    private static final int DIAS_MAXIMO = 60;

    @Override
    public ResultadoRegla evaluar(SolicitudReembolso solicitud) {
        long dias = ChronoUnit.DAYS.between(solicitud.getFechaEvento(), LocalDate.now());

        if (dias > DIAS_MAXIMO) {
            return new ResultadoRegla(
                    "R2 - Ventana de tiempo",
                    false,
                    "Han transcurrido " + dias + " dias desde el evento. Maximo permitido: " + DIAS_MAXIMO + " dias."
            );
        }

        return new ResultadoRegla(
                "R2 - Ventana de tiempo",
                true,
                "Dentro de la ventana (" + dias + " dias)."
        );
    }
}
