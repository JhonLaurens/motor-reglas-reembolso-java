package co.edu.arquitectura.reembolso;

import co.edu.arquitectura.reembolso.modelo.Accion;
import co.edu.arquitectura.reembolso.modelo.Documento;
import co.edu.arquitectura.reembolso.modelo.InfoPaciente;
import co.edu.arquitectura.reembolso.modelo.InfoPrestador;
import co.edu.arquitectura.reembolso.modelo.ResultadoEvaluacion;
import co.edu.arquitectura.reembolso.modelo.SolicitudReembolso;
import co.edu.arquitectura.reembolso.modelo.TipoDocumento;
import co.edu.arquitectura.reembolso.modelo.TipoSolicitud;
import co.edu.arquitectura.reembolso.servicio.AccionNoPermitidaError;
import co.edu.arquitectura.reembolso.servicio.EvaluacionRequeridaError;
import co.edu.arquitectura.reembolso.servicio.MotorReglas;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        ejemploAprobacion();
        ejemploRechazo();
        ejemploErrores();
    }

    private static void ejemploAprobacion() {
        System.out.println("============================================================");
        System.out.println("EJEMPLO 1: Solicitud de medicamento - APROBACION");
        System.out.println("============================================================");

        SolicitudReembolso solicitud = new SolicitudReembolso(
                "SOL-001",
                TipoSolicitud.MEDICAMENTO,
                250_000,
                LocalDate.now().minusDays(10),
                List.of(
                        new Documento(TipoDocumento.FORMULA_MEDICA, "formula.pdf"),
                        new Documento(TipoDocumento.FACTURA, "factura.pdf")
                ),
                new InfoPaciente("CC-123456", 35),
                new InfoPrestador("PREST-001", "Clinica ABC")
        );

        MotorReglas motor = new MotorReglas();

        System.out.println("\nEstado: " + solicitud.getEstado().getValor());
        System.out.println("Acciones permitidas: " + motor.accionesPermitidas(solicitud));

        motor.ejecutarAccion(solicitud, Accion.SUBMIT);
        System.out.println("\n-> Submit ejecutado. Estado: " + solicitud.getEstado().getValor());

        motor.ejecutarAccion(solicitud, Accion.START_REVIEW);
        System.out.println("-> StartReview ejecutado. Estado: " + solicitud.getEstado().getValor());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);
        System.out.println("\n-> Evaluacion completada:");
        System.out.println(resultado.resumen());

        motor.ejecutarAccion(solicitud, Accion.APPROVE);
        System.out.println("\n-> Approve ejecutado. Estado final: " + solicitud.getEstado().getValor());
    }

    private static void ejemploRechazo() {
        System.out.println("\n============================================================");
        System.out.println("EJEMPLO 2: Solicitud de urgencias - RECHAZO");
        System.out.println("============================================================");

        SolicitudReembolso solicitud = new SolicitudReembolso(
                "SOL-002",
                TipoSolicitud.ATENCION_URGENCIAS,
                5_000_000,
                LocalDate.now().minusDays(90),
                List.of(
                        new Documento(TipoDocumento.FACTURA, "factura.pdf")
                ),
                new InfoPaciente("CC-789012", 50),
                new InfoPrestador("PREST-999", "Clinica XYZ")
        );

        MotorReglas motor = new MotorReglas();

        motor.ejecutarAccion(solicitud, Accion.SUBMIT);
        motor.ejecutarAccion(solicitud, Accion.START_REVIEW);
        System.out.println("\nEstado: " + solicitud.getEstado().getValor());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);
        System.out.println("\n-> Evaluacion completada:");
        System.out.println(resultado.resumen());

        System.out.println("\n-> Causas de rechazo:");
        for (String causa : resultado.causasRechazo()) {
            System.out.println("   [X] " + causa);
        }

        motor.ejecutarAccion(solicitud, Accion.REJECT);
        System.out.println("\n-> Reject ejecutado. Estado final: " + solicitud.getEstado().getValor());
    }

    private static void ejemploErrores() {
        System.out.println("\n============================================================");
        System.out.println("EJEMPLO 3: Control de errores y restricciones");
        System.out.println("============================================================");

        SolicitudReembolso solicitud = new SolicitudReembolso(
                "SOL-003",
                TipoSolicitud.EXAMENES_DIAGNOSTICOS,
                100_000,
                LocalDate.now(),
                List.of(),
                new InfoPaciente("CC-111", 25),
                new InfoPrestador("PREST-002", "Lab Delta")
        );

        MotorReglas motor = new MotorReglas();

        try {
            motor.evaluar(solicitud);
        } catch (AccionNoPermitidaError e) {
            System.out.println("\n[X] Error esperado: " + e.getMessage());
        }

        try {
            motor.ejecutarAccion(solicitud, Accion.START_REVIEW);
        } catch (AccionNoPermitidaError e) {
            System.out.println("[X] Error esperado: " + e.getMessage());
        }

        motor.ejecutarAccion(solicitud, Accion.SUBMIT);
        motor.ejecutarAccion(solicitud, Accion.START_REVIEW);

        try {
            motor.ejecutarAccion(solicitud, Accion.APPROVE);
        } catch (EvaluacionRequeridaError e) {
            System.out.println("[X] Error esperado: " + e.getMessage());
        }

        System.out.println("\n[OK] Todas las restricciones funcionaron correctamente.");
    }
}
