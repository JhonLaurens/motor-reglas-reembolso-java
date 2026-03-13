package co.edu.arquitectura.reembolso.reglas;

import java.util.ArrayList;
import java.util.List;

import co.edu.arquitectura.reembolso.modelo.DecisionEvaluacion;
import co.edu.arquitectura.reembolso.modelo.ResultadoEvaluacion;
import co.edu.arquitectura.reembolso.modelo.ResultadoRegla;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;

public class EvaluadorReglas {
    private final List<IRegla> reglas;

    public EvaluadorReglas(List<IRegla> reglas) {
        this.reglas = new ArrayList<>(reglas);
    }

    public ResultadoEvaluacion evaluar(SolicitudReembolso solicitud) {
        List<ResultadoRegla> resultados = new ArrayList<>();
        for (IRegla regla : reglas) {
            resultados.add(regla.evaluar(solicitud));
        }

        boolean todasCumplen = resultados.stream().allMatch(ResultadoRegla::cumple);
        DecisionEvaluacion decision = todasCumplen
                ? DecisionEvaluacion.APROBABLE
                : DecisionEvaluacion.RECHAZABLE;

        return new ResultadoEvaluacion(decision, resultados);
    }
}
