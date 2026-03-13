package co.edu.arquitectura.reembolso.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ResultadoEvaluacion {
    private final DecisionEvaluacion decision;
    private final List<ResultadoRegla> resultadosReglas;

    public ResultadoEvaluacion(DecisionEvaluacion decision, List<ResultadoRegla> resultadosReglas) {
        this.decision = decision;
        this.resultadosReglas = new ArrayList<>(resultadosReglas);
    }

    public DecisionEvaluacion getDecision() {
        return decision;
    }

    public List<ResultadoRegla> getResultadosReglas() {
        return List.copyOf(resultadosReglas);
    }

    public boolean esAprobable() {
        return decision == DecisionEvaluacion.APROBABLE;
    }

    public List<String> causasRechazo() {
        return resultadosReglas.stream()
                .filter(r -> !r.cumple())
                .map(ResultadoRegla::justificacion)
                .collect(Collectors.toList());
    }

    public String resumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("Decision: ").append(decision.getValor()).append(System.lineSeparator());
        for (ResultadoRegla r : resultadosReglas) {
            String marca = r.cumple() ? "[OK]" : "[X]";
            sb.append("  ").append(marca)
                    .append(" ").append(r.nombreRegla())
                    .append(": ").append(r.justificacion())
                    .append(System.lineSeparator());
        }
        return sb.toString().trim();
    }
}
