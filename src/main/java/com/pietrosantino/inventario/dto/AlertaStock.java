package com.pietrosantino.inventario.dto;

public record AlertaStock(String codigoVariacion, String modelo, String talla, String color,
                          int stockActual, int stockMinimo) {
}
