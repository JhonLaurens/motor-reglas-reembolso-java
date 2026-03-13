package co.edu.arquitectura.reembolso.reglas;

import co.edu.arquitectura.reembolso.modelo.InfoPrestador;
import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;

public class ReglaPrestadorHabilitado implements IRegla {
    private final ICatalogoPrestadores catalogo;

    public ReglaPrestadorHabilitado(ICatalogoPrestadores catalogo) {
        this.catalogo = catalogo;
    }

    @Override
    public ResultadoRegla evaluar(SolicitudReembolso solicitud) {
        InfoPrestador prestador = solicitud.getPrestador();

        if (prestador == null) {
            return new ResultadoRegla(
                    "R4 - Prestador habilitado",
                    false,
                    "No se proporciono informacion del prestador."
            );
        }

        if (!catalogo.estaHabilitado(prestador.identificacion())) {
            return new ResultadoRegla(
                    "R4 - Prestador habilitado",
                    false,
                    "El prestador '" + prestador.nombre() + "' (ID: " + prestador.identificacion() + ") no esta habilitado."
            );
        }

        return new ResultadoRegla(
                "R4 - Prestador habilitado",
                true,
                "Prestador '" + prestador.nombre() + "' habilitado."
        );
    }
}
