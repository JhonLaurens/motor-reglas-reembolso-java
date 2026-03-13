# Motor de Reglas de Reembolso - Java

Implementacion Java del ejercicio de motor de reglas de reembolso medico.

## Requisitos

- JDK 17+
- Maven 3.8+

## Ejecutar

```bash
mvn clean compile
mvn exec:java
```

## Estructura

- `modelo`: entidades, enums y resultados
- `reglas`: interfaz y reglas R1-R5
- `estados`: maquina de estados
- `servicio`: fachada `MotorReglas`
- `Main`: ejemplo de uso
