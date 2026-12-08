package com.pietrosantino.inventario.dto;

import java.util.List;

/** Resultado de un movimiento confirmado, con las alertas de stock bajo que provocó. */
public record MovimientoResultado(Integer idMovimiento, int totalItems, int totalUnidades,
                                  List<AlertaStock> alertasStockBajo) {
}
