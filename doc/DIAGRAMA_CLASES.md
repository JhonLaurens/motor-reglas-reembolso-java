# Motor de Reglas — Diagrama de Clases y Arquitectura

> **Componente reutilizable** para evaluar Solicitudes de Reembolso Médico.  
> Principios aplicados: **SOLID + GRASP**.

---

## 1. Diagrama de Clases (Mermaid)

```mermaid
%%{init: {'theme':'default','themeVariables':{'fontFamily':'Arial','fontSize':'13px'}}}%%
classDiagram
    direction TB

    %% ═══════════════════════════════════════════
    %% ENUMERACIONES
    %% ═══════════════════════════════════════════

    class TipoSolicitud {
        <<enumeration>>
        MEDICAMENTO
        PROCEDIMIENTO_AMBULATORIO
        ATENCION_URGENCIAS
        EXAMENES_DIAGNOSTICOS
    }

    class TipoDocumento {
        <<enumeration>>
        FORMULA_MEDICA
        FACTURA
        ORDEN_MEDICA
        HISTORIA_CLINICA_URGENCIAS
        RESULTADO_EXAMEN
    }

    class EstadoSolicitud {
        <<enumeration>>
        DRAFT
        SUBMITTED
        UNDER_REVIEW
        APPROVED
        REJECTED
    }

    class Accion {
        <<enumeration>>
        SUBMIT
        START_REVIEW
        EVALUATE
        APPROVE
        REJECT
    }

    class DecisionEvaluacion {
        <<enumeration>>
        APROBABLE
        RECHAZABLE
    }

    %% ═══════════════════════════════════════════
    %% VALUE OBJECTS DEL DOMINIO
    %% ═══════════════════════════════════════════

    class InfoPaciente {
        <<value object>>
        +String identificacion
        +int edad
    }

    class InfoPrestador {
        <<value object>>
        +String identificacion
        +String nombre
    }

    class Documento {
        <<value object>>
        +TipoDocumento tipo
        +String nombre_archivo
    }

    %% ═══════════════════════════════════════════
    %% ENTIDAD PRINCIPAL
    %% ═══════════════════════════════════════════

    class SolicitudReembolso {
        <<entity>>
        +String identificador
        +TipoSolicitud tipo
        +float valor_solicitado
        +Date fecha_evento
        +List~Documento~ documentos
        +InfoPaciente paciente
        +InfoPrestador prestador
        +EstadoSolicitud estado
        +bool evaluada
    }

    %% ═══════════════════════════════════════════
    %% RESULTADO DE EVALUACIÓN
    %% ═══════════════════════════════════════════

    class ResultadoRegla {
        <<value object>>
        +String nombre_regla
        +bool cumple
        +String justificacion
    }

    class ResultadoEvaluacion {
        +DecisionEvaluacion decision
        +List~ResultadoRegla~ resultados_reglas
        +es_aprobable() bool
        +causas_rechazo() List~String~
        +resumen() String
    }

    %% ═══════════════════════════════════════════
    %% INTERFAZ DE REGLA (OCP + POLIMORFISMO)
    %% ═══════════════════════════════════════════

    class IRegla {
        <<interface>>
        +evaluar(SolicitudReembolso) ResultadoRegla*
    }

    %% ═══════════════════════════════════════════
    %% REGLAS CONCRETAS (R1–R5)
    %% ═══════════════════════════════════════════

    class ReglaDocumentacionMinima {
        +DOCUMENTOS_REQUERIDOS : Map
        +evaluar(SolicitudReembolso) ResultadoRegla
    }

    class ReglaVentanaTiempo {
        +DIAS_MAXIMO : int = 60
        +evaluar(SolicitudReembolso) ResultadoRegla
    }

    class ReglaMontoMaximo {
        +MONTOS_MAXIMOS : Map
        +evaluar(SolicitudReembolso) ResultadoRegla
    }

    class ReglaPrestadorHabilitado {
        -ICatalogoPrestadores catalogo
        +evaluar(SolicitudReembolso) ResultadoRegla
    }

    class ReglaCoherenciaDatos {
        +evaluar(SolicitudReembolso) ResultadoRegla
    }

    %% ═══════════════════════════════════════════
    %% CATÁLOGO DE PRESTADORES (DIP)
    %% ═══════════════════════════════════════════

    class ICatalogoPrestadores {
        <<interface>>
        +esta_habilitado(String) bool*
    }

    class CatalogoPrestadoresEnMemoria {
        -Set~String~ habilitados
        +esta_habilitado(String) bool
    }

    %% ═══════════════════════════════════════════
    %% EVALUADOR DE REGLAS (ORQUESTADOR)
    %% ═══════════════════════════════════════════

    class EvaluadorReglas {
        <<service>>
        -List~IRegla~ reglas
        +evaluar(SolicitudReembolso) ResultadoEvaluacion
    }

    %% ═══════════════════════════════════════════
    %% MÁQUINA DE ESTADOS
    %% ═══════════════════════════════════════════

    class MaquinaEstados {
        <<service>>
        -Map transiciones
        +acciones_permitidas(EstadoSolicitud) List~Accion~
        +es_accion_valida(EstadoSolicitud, Accion) bool
        +obtener_estado_destino(EstadoSolicitud, Accion) EstadoSolicitud
        +es_estado_terminal(EstadoSolicitud) bool
    }

    class TransicionInvalidaError {
        <<exception>>
    }

    %% ═══════════════════════════════════════════
    %% FACHADA PÚBLICA (CONTROLLER / INDIRECTION)
    %% ═══════════════════════════════════════════

    class MotorReglas {
        <<facade>>
        -EvaluadorReglas evaluador
        -MaquinaEstados maquina_estados
        -ResultadoEvaluacion ultimo_resultado
        +evaluar(SolicitudReembolso) ResultadoEvaluacion
        +ejecutar_accion(SolicitudReembolso, Accion) SolicitudReembolso
        +acciones_permitidas(SolicitudReembolso) List~Accion~
        +es_accion_valida(SolicitudReembolso, Accion) bool
        +obtener_ultimo_resultado() ResultadoEvaluacion
    }

    class AccionNoPermitidaError {
        <<exception>>
    }

    class EvaluacionRequeridaError {
        <<exception>>
    }

    %% ═══════════════════════════════════════════
    %% RELACIONES
    %% ═══════════════════════════════════════════

    %% Composición: SolicitudReembolso POSEE sus value objects
    SolicitudReembolso *-- "0..*" Documento : contiene
    SolicitudReembolso *-- "0..1" InfoPaciente : tiene
    SolicitudReembolso *-- "0..1" InfoPrestador : tiene

    %% Dependencia de enums
    SolicitudReembolso --> TipoSolicitud : tipo
    SolicitudReembolso --> EstadoSolicitud : estado
    Documento --> TipoDocumento : tipo
    ResultadoEvaluacion --> DecisionEvaluacion : decision

    %% Agregación: ResultadoEvaluacion AGRUPA ResultadoRegla
    ResultadoEvaluacion o-- "0..*" ResultadoRegla : agrupa

    %% Herencia: Reglas concretas implementan IRegla
    IRegla <|.. ReglaDocumentacionMinima : implements
    IRegla <|.. ReglaVentanaTiempo : implements
    IRegla <|.. ReglaMontoMaximo : implements
    IRegla <|.. ReglaPrestadorHabilitado : implements
    IRegla <|.. ReglaCoherenciaDatos : implements

    %% Herencia: Catálogo concreto implementa interfaz
    ICatalogoPrestadores <|.. CatalogoPrestadoresEnMemoria : implements

    %% Dependencia: R4 usa catálogo (DIP)
    ReglaPrestadorHabilitado --> ICatalogoPrestadores : usa

    %% Dependencia: Reglas producen ResultadoRegla
    IRegla ..> SolicitudReembolso : evalúa
    IRegla ..> ResultadoRegla : produce

    %% EvaluadorReglas orquesta reglas
    EvaluadorReglas o-- "1..*" IRegla : ejecuta
    EvaluadorReglas ..> ResultadoEvaluacion : produce
    EvaluadorReglas ..> SolicitudReembolso : recibe

    %% MaquinaEstados conoce enums
    MaquinaEstados --> EstadoSolicitud : controla
    MaquinaEstados --> Accion : valida
    MaquinaEstados ..> TransicionInvalidaError : lanza

    %% MotorReglas (Facade) compone servicios internos
    MotorReglas *-- EvaluadorReglas : delega evaluación
    MotorReglas *-- MaquinaEstados : delega transiciones
    MotorReglas ..> SolicitudReembolso : opera sobre
    MotorReglas ..> ResultadoEvaluacion : retorna
    MotorReglas ..> Accion : recibe
    MotorReglas ..> AccionNoPermitidaError : lanza
    MotorReglas ..> EvaluacionRequeridaError : lanza
```

---

## 2. Diagrama de Estados (Máquina de Estados)

```mermaid
%%{init: {'theme':'default','themeVariables':{'fontFamily':'Arial','fontSize':'13px'}}}%%
stateDiagram-v2
    direction TB

    state "DRAFT" as DRAFT
    state "SUBMITTED" as SUBMITTED
    state "UNDER_REVIEW" as UNDER_REVIEW
    state "APPROVED" as APPROVED
    state "REJECTED" as REJECTED

    [*] --> DRAFT

    DRAFT --> SUBMITTED : Submit
    SUBMITTED --> UNDER_REVIEW : StartReview
    UNDER_REVIEW --> APPROVED : Approve
    UNDER_REVIEW --> REJECTED : Reject

    APPROVED --> [*]
    REJECTED --> [*]

    note right of DRAFT
        Solicitud en construcción.
        Solo permite: Submit
    end note

    note right of UNDER_REVIEW
        Evaluate mantiene el estado en UNDER_REVIEW.
        Se ejecutan reglas R1–R5.
        Solo tras Evaluate se puede
        Approve o Reject.
    end note

    note right of APPROVED
        Estado terminal.
        Sin transiciones salientes.
    end note
```

---

## 3. Diagrama de Secuencia — Flujo Base

```mermaid
%%{init: {'theme':'default','themeVariables':{'fontFamily':'Arial','fontSize':'13px'}}}%%
sequenceDiagram
    actor Consumidor as Consumidor Externo
    participant Motor as MotorReglas
    participant ME as MaquinaEstados
    participant Eval as EvaluadorReglas
    participant R as IRegla (R1..R5)
    participant Sol as SolicitudReembolso

    Note over Consumidor, Sol: La solicitud inicia en estado DRAFT

    Consumidor->>Motor: ejecutar_accion(solicitud, SUBMIT)
    Motor->>ME: es_accion_valida(DRAFT, SUBMIT)
    ME-->>Motor: true
    Motor->>ME: obtener_estado_destino(DRAFT, SUBMIT)
    ME-->>Motor: SUBMITTED
    Motor->>Sol: estado = SUBMITTED
    Motor-->>Consumidor: solicitud (SUBMITTED)

    Consumidor->>Motor: ejecutar_accion(solicitud, START_REVIEW)
    Motor->>ME: es_accion_valida(SUBMITTED, START_REVIEW)
    ME-->>Motor: true
    Motor->>ME: obtener_estado_destino(SUBMITTED, START_REVIEW)
    ME-->>Motor: UNDER_REVIEW
    Motor->>Sol: estado = UNDER_REVIEW
    Motor-->>Consumidor: solicitud (UNDER_REVIEW)

    Consumidor->>Motor: evaluar(solicitud)
    Motor->>Eval: evaluar(solicitud)
    loop Para cada regla R1..R5
        Eval->>R: evaluar(solicitud)
        R-->>Eval: ResultadoRegla
    end
    Eval-->>Motor: ResultadoEvaluacion
    Motor->>Sol: evaluada = true
    Motor-->>Consumidor: ResultadoEvaluacion

    alt Resultado APROBABLE
        Consumidor->>Motor: ejecutar_accion(solicitud, APPROVE)
        Motor->>ME: obtener_estado_destino(UNDER_REVIEW, APPROVE)
        ME-->>Motor: APPROVED
        Motor->>Sol: estado = APPROVED
        Motor-->>Consumidor: solicitud (APPROVED)
    else Resultado RECHAZABLE
        Consumidor->>Motor: ejecutar_accion(solicitud, REJECT)
        Motor->>ME: obtener_estado_destino(UNDER_REVIEW, REJECT)
        ME-->>Motor: REJECTED
        Motor->>Sol: estado = REJECTED
        Motor-->>Consumidor: solicitud (REJECTED)
    end
```

---

## 4. Tabla de Transiciones de Estado

| Estado Actual  | Acción        | Estado Destino | Precondiciones                    |
| -------------- | ------------- | -------------- | --------------------------------- |
| `DRAFT`        | `Submit`      | `SUBMITTED`    | Ninguna                           |
| `SUBMITTED`    | `StartReview` | `UNDER_REVIEW` | Ninguna                           |
| `UNDER_REVIEW` | `Evaluate`    | `UNDER_REVIEW` | Ninguna (ejecuta reglas)          |
| `UNDER_REVIEW` | `Approve`     | `APPROVED`     | Evaluado + resultado = APROBABLE  |
| `UNDER_REVIEW` | `Reject`      | `REJECTED`     | Evaluado + resultado = RECHAZABLE |
| `APPROVED`     | —             | —              | Estado terminal, sin acciones     |
| `REJECTED`     | —             | —              | Estado terminal, sin acciones     |

---

## 5. Reglas de Negocio (R1–R5)

| ID  | Regla                      | Clase                      | Criterio de Rechazo                                    |
| --- | -------------------------- | -------------------------- | ------------------------------------------------------ |
| R1  | Documentación mínima       | `ReglaDocumentacionMinima` | Faltan documentos obligatorios según tipo de solicitud |
| R2  | Ventana de tiempo          | `ReglaVentanaTiempo`       | Fecha del evento > 60 días desde hoy                   |
| R3  | Monto máximo por tipo      | `ReglaMontoMaximo`         | Valor supera el tope definido para el tipo             |
| R4  | Prestador habilitado       | `ReglaPrestadorHabilitado` | Prestador no está en el catálogo de habilitados        |
| R5  | Coherencia mínima de datos | `ReglaCoherenciaDatos`     | Valor ≤ 0, o faltan paciente/prestador/tipo            |

### Documentos requeridos por tipo (R1)

| Tipo de Solicitud         | Documentos Obligatorios                      |
| ------------------------- | -------------------------------------------- |
| Medicamento               | Fórmula médica + Factura                     |
| Procedimiento Ambulatorio | Orden médica + Factura                       |
| Atención de Urgencias     | Historia clínica de urgencias + Factura      |
| Exámenes Diagnósticos     | Orden médica + Resultado de examen + Factura |

### Montos máximos por tipo (R3)

| Tipo de Solicitud         | Monto Máximo |
| ------------------------- | ------------ |
| Medicamento               | $800.000     |
| Procedimiento Ambulatorio | $2.500.000   |
| Atención de Urgencias     | $3.500.000   |
| Exámenes Diagnósticos     | $1.200.000   |

---

## 6. Principios SOLID Aplicados

| Principio                       | Dónde se aplica                                              | Cómo                                                                                                                 |
| ------------------------------- | ------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------- |
| **SRP** — Single Responsibility | Cada clase tiene una sola razón de cambio                    | `MaquinaEstados` solo controla transiciones; `EvaluadorReglas` solo orquesta reglas; cada regla solo valida una cosa |
| **OCP** — Open/Closed           | `IRegla` + reglas concretas                                  | Agregar R6, R7… solo requiere crear una clase nueva que implemente `IRegla` y registrarla                            |
| **LSP** — Liskov Substitution   | Cualquier `IRegla` es intercambiable                         | `EvaluadorReglas` itera sobre `List[IRegla]` sin importar la implementación concreta                                 |
| **ISP** — Interface Segregation | `IRegla` tiene un solo método `evaluar()`                    | Los consumidores no dependen de métodos que no necesitan                                                             |
| **DIP** — Dependency Inversion  | `MotorReglas`, `EvaluadorReglas`, `ReglaPrestadorHabilitado` | Dependen de abstracciones (`IRegla`, `ICatalogoPrestadores`), no de implementaciones                                 |

---

## 7. Principios GRASP Aplicados

| Principio                | Clase(s)                            | Justificación                                                          |
| ------------------------ | ----------------------------------- | ---------------------------------------------------------------------- |
| **Information Expert**   | `SolicitudReembolso`, cada regla    | La solicitud conoce sus datos; cada regla sabe qué dato evaluar        |
| **Creator**              | `SolicitudReembolso`                | Crea sus propios `Documento`, `InfoPaciente`, `InfoPrestador`          |
| **Controller**           | `MotorReglas`                       | Punto de entrada del caso de uso; coordina sin implementar lógica      |
| **Low Coupling**         | `EvaluadorReglas` ↔ `IRegla`        | El evaluador no conoce reglas concretas, solo la interfaz              |
| **High Cohesion**        | Cada clase                          | `MaquinaEstados` solo hace transiciones; `EvaluadorReglas` solo evalúa |
| **Polymorphism**         | `IRegla` → R1..R5                   | Cada regla define su propia lógica de evaluación                       |
| **Indirection**          | `MotorReglas` (Facade)              | Desacopla al consumidor externo de los servicios internos              |
| **Pure Fabrication**     | `MaquinaEstados`, `EvaluadorReglas` | No son conceptos del dominio, son mecanismos de diseño                 |
| **Protected Variations** | `ICatalogoPrestadores`              | Protege la regla R4 de cambios en la fuente de datos de prestadores    |

---

## 8. Estructura del Proyecto (Implementación Java)

```
ENTREGA_2/
└── motor-reglas-reembolso-java/
    ├── pom.xml
    ├── README.md
    └── src/main/java/co/edu/arquitectura/reembolso/
        ├── Main.java
        ├── modelo/
        │   ├── Accion.java
        │   ├── DecisionEvaluacion.java
        │   ├── Documento.java
        │   ├── EstadoSolicitud.java
        │   ├── InfoPaciente.java
        │   ├── InfoPrestador.java
        │   ├── ResultadoEvaluacion.java
        │   ├── ResultadoRegla.java
        │   ├── SolicitudReembolso.java
        │   ├── TipoDocumento.java
        │   └── TipoSolicitud.java
        ├── estados/
        │   ├── MaquinaEstados.java
        │   └── TransicionInvalidaError.java
        ├── reglas/
        │   ├── CatalogoPrestadoresEnMemoria.java
        │   ├── EvaluadorReglas.java
        │   ├── ICatalogoPrestadores.java
        │   ├── IRegla.java
        │   ├── ReglaCoherenciaDatos.java
        │   ├── ReglaDocumentacionMinima.java
        │   ├── ReglaMontoMaximo.java
        │   ├── ReglaPrestadorHabilitado.java
        │   └── ReglaVentanaTiempo.java
        └── servicio/
            ├── AccionNoPermitidaError.java
            ├── EvaluacionRequeridaError.java
            └── MotorReglas.java
```

---

## 9. API Pública del Motor (Interfaz de uso en Java)

```java
public class MotorReglas {

    public ResultadoEvaluacion evaluar(SolicitudReembolso solicitud)
    // Ejecuta R1–R5 sobre la solicitud (requiere estado UNDER_REVIEW).

    public SolicitudReembolso ejecutarAccion(SolicitudReembolso solicitud, Accion accion)
    // Ejecuta una acción con control de estado y precondiciones.

    public List<Accion> accionesPermitidas(SolicitudReembolso solicitud)
    // Consulta qué acciones son válidas en el estado actual.

    public boolean esAccionValida(SolicitudReembolso solicitud, Accion accion)
    // Verifica si una acción específica es ejecutable.

    public Optional<ResultadoEvaluacion> obtenerUltimoResultado()
    // Consulta el resultado de la última evaluación.
}
```

---

## 10. Restricciones Garantizadas por Diseño

| Restricción                                 | Mecanismo                                                             |
| ------------------------------------------- | --------------------------------------------------------------------- |
| No evaluar si no está en `UNDER_REVIEW`     | `MotorReglas.evaluar()` valida estado                                 |
| No aprobar/rechazar sin evaluación previa   | `MotorReglas.ejecutar_accion()` verifica `evaluada`                   |
| No aprobar si resultado es RECHAZABLE       | Validación cruzada resultado ↔ acción                                 |
| No rechazar si resultado es APROBABLE       | Validación cruzada resultado ↔ acción                                 |
| No saltar de DRAFT a UNDER_REVIEW           | `MaquinaEstados` solo permite DRAFT→SUBMITTED                         |
| Estados terminales sin retorno              | `MaquinaEstados`: APPROVED y REJECTED sin salidas                     |
| Extensibilidad de reglas sin modificar core | OCP vía `IRegla` + inyección en `EvaluadorReglas`                     |
| Independencia de UI/DB/framework            | Motor es un componente Java puro, sin dependencias de UI/DB/framework |

---

## 11. Arquitectura En Capas (Quién Usa A Quién)

Capas definidas (sin islas):

1. Consumidor externo (API/UI/Batch)
2. Fachada de aplicación: `MotorReglas`
3. Servicios internos: `EvaluadorReglas` y `MaquinaEstados`
4. Reglas y contratos: `IRegla`, R1..R5, `ICatalogoPrestadores`
5. Dominio y resultados: `SolicitudReembolso`, value objects, `ResultadoEvaluacion`
6. Infraestructura simple: `CatalogoPrestadoresEnMemoria`

Regla de dependencia principal:

`Consumidor -> MotorReglas -> (EvaluadorReglas, MaquinaEstados) -> (IRegla, Dominio)`

Conexión total de capas:

- No hay componentes aislados.
- Cada capa recibe entradas de una capa anterior y entrega salida a otra capa.

---

## 12. Dependencias Y Responsabilidades

| Capa / Clase                   | Quién recibe                     | A quién llama                       | Cómo combina                                      | Consulta datos                                | Hace validaciones                                          |
| ------------------------------ | -------------------------------- | ----------------------------------- | ------------------------------------------------- | --------------------------------------------- | ---------------------------------------------------------- |
| Consumidor                     | Solicitud y acciones del usuario | `MotorReglas`                       | Orquesta casos de uso externos                    | No                                            | No                                                         |
| `MotorReglas`                  | `SolicitudReembolso`, `Accion`   | `EvaluadorReglas`, `MaquinaEstados` | Combina evaluación + transición + precondiciones  | Consulta último resultado (`ultimoResultado`) | Sí: estado, evaluación previa, coherencia acción/resultado |
| `EvaluadorReglas`              | `SolicitudReembolso`             | `IRegla` (R1..R5)                   | Agrega resultados en `ResultadoEvaluacion`        | No                                            | Sí: decisión global APROBABLE/RECHAZABLE                   |
| `MaquinaEstados`               | `EstadoSolicitud`, `Accion`      | Tabla de transiciones interna       | Resuelve estado destino                           | No                                            | Sí: acción válida y estado terminal                        |
| Reglas R1..R5                  | `SolicitudReembolso`             | (R4) `ICatalogoPrestadores`         | No combinan entre sí; cada una evalúa su criterio | Sí: datos de solicitud y catálogo             | Sí: validan regla puntual                                  |
| `CatalogoPrestadoresEnMemoria` | ID de prestador                  | Set interno                         | No                                                | Sí: habilitados                               | No                                                         |

---

## 13. State + Polimorfismo (Y Por Qué Aquí No)

State y polimorfismo:

- El patrón **State** usa polimorfismo cuando cada estado concreto (`DraftState`, `SubmittedState`, etc.) implementa una interfaz común (`IState`) y define su comportamiento.

Qué se planteó en este diseño:

- Se aplicó una variante simple: **máquina de estados con tabla de transiciones** (`MaquinaEstados`) en vez de clases por estado.

Por qué se usó esta variante:

1. Menor complejidad para el alcance del ejercicio.
2. Reglas de transición claras y centralizadas.
3. Menos clases para mantener.

Cuándo conviene pasar a State clásico (polimorfismo completo):

1. Cuando cada estado tenga lógica extensa y diferente por acción.
2. Cuando aumente el número de estados y variaciones por contexto.
3. Cuando se quiera extender comportamiento por estado sin tocar una clase central.

---

## 14. Paradigma Paso A Paso (Flujo Operativo)

1. El consumidor crea una `SolicitudReembolso` en `DRAFT`.
2. Llama a `MotorReglas.ejecutarAccion(..., SUBMIT)`.
3. `MotorReglas` consulta a `MaquinaEstados` si la acción es válida y cambia a `SUBMITTED`.
4. Llama a `START_REVIEW`; la solicitud pasa a `UNDER_REVIEW`.
5. Llama a `MotorReglas.evaluar(solicitud)`.
6. `MotorReglas` delega en `EvaluadorReglas`.
7. `EvaluadorReglas` ejecuta R1..R5 (polimorfismo sobre `IRegla`).
8. Se construye `ResultadoEvaluacion` (APROBABLE/RECHAZABLE).
9. `MotorReglas` registra `ultimoResultado` y marca `evaluada=true`.
10. Si APROBABLE: se permite `APPROVE`; si RECHAZABLE: se permite `REJECT`.
11. `MaquinaEstados` resuelve estado terminal (`APPROVED` o `REJECTED`).
