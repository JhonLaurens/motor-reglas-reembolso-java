package co.edu.arquitectura.reembolso.reglas;

import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;

public interface IRegla {
    ResultadoRegla evaluar(SolicitudReembolso solicitud);
}
