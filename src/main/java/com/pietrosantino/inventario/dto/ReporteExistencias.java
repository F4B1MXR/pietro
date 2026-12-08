package com.pietrosantino.inventario.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class ReporteExistencias {
    String modelo;
    String talla;
    String color;
    boolean soloBajos;
    List<FilaExistencia> filas;
    int totalVariaciones;
    long totalUnidades;
    int variacionesEnAlerta;
}
