package com.pietrosantino.inventario.dto;

import com.pietrosantino.inventario.model.enums.MotivoMovimiento;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/** Una línea de movimiento ya "aplanada": la vista y el Excel no tocan entidades JPA. */
@Value
@Builder
public class FilaMovimiento {
    Integer idMovimiento;
    LocalDateTime fechaHora;
    TipoMovimiento tipo;
    MotivoMovimiento motivo;
    String usuario;
    String tienda;
    String observaciones;
    String codigoVariacion;
    String modelo;
    String talla;
    String color;
    int cantidad;
}
