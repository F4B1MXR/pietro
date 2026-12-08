package com.pietrosantino.inventario.exception;

/**
 * Base de los errores de negocio. Extiende RuntimeException para que Spring
 * haga rollback automático de la transacción al lanzarse.
 */
public class InventarioException extends RuntimeException {
    public InventarioException(String mensaje) {
        super(mensaje);
    }
}
