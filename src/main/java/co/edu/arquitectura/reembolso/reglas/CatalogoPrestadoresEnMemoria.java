package co.edu.arquitectura.reembolso.reglas;

import java.util.HashSet;
import java.util.Set;

public class CatalogoPrestadoresEnMemoria implements ICatalogoPrestadores {
    private final Set<String> habilitados;

    public CatalogoPrestadoresEnMemoria(Set<String> habilitados) {
        this.habilitados = new HashSet<>(habilitados != null ? habilitados : Set.of(
                "PREST-001", "PREST-002", "PREST-003", "PREST-004", "PREST-005", "PREST-010"
        ));
    }

    public CatalogoPrestadoresEnMemoria() {
        this(null);
    }

    @Override
    public boolean estaHabilitado(String identificacionPrestador) {
        return habilitados.contains(identificacionPrestador);
    }
}
