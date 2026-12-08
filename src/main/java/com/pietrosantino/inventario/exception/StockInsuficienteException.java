package com.pietrosantino.inventario.exception;

import java.util.List;
import java.util.stream.Collectors;

/** Informa TODAS las variantes sin stock suficiente, no solo la primera. */
public class StockInsuficienteException extends InventarioException {

    private final List<FaltanteStock> faltantes;

    public StockInsuficienteException(List<FaltanteStock> faltantes) {
        super("Stock insuficiente: " + faltantes.stream()
                .map(FaltanteStock::toString)
                .collect(Collectors.joining("; ")));
        this.faltantes = List.copyOf(faltantes);
    }

    public List<FaltanteStock> getFaltantes() {
        return faltantes;
    }
}
