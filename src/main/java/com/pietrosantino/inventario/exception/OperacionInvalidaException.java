package com.pietrosantino.inventario.exception;

/** Violación de una regla de negocio (datos incoherentes, duplicados, estados no permitidos). */
public class OperacionInvalidaException extends InventarioException {
    public OperacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
