package com.pietrosantino.inventario.exception;

public record FaltanteStock(String codigoVariacion, int disponible, int solicitado) {
    @Override
    public String toString() {
        return codigoVariacion + " (disponible: " + disponible + ", solicitado: " + solicitado + ")";
    }
}
