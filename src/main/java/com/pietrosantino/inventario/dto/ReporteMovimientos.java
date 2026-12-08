package com.pietrosantino.inventario.dto;

import com.pietrosantino.inventario.model.enums.MotivoMovimiento;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

@Value
@Builder
public class ReporteMovimientos {
    LocalDate desde;
    LocalDate hasta;
    TipoMovimiento tipo;        // null = todos
    MotivoMovimiento motivo;    // null = todos
    List<FilaMovimiento> filas;
    int totalMovimientos;       // movimientos distintos (una línea no es un movimiento)
    long unidadesEntrada;
    long unidadesSalida;
    long variacionNeta;         // entradas - salidas
}
