package com.pietrosantino.inventario.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FilaExistencia {
    String codigoVariacion;
    String codigoProducto;
    String modelo;
    String categoria;
    String talla;
    String color;
    int stockActual;
    int stockMinimo;
    boolean stockBajo;
}
