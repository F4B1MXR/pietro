package com.pietrosantino.inventario.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/** Una línea del movimiento: código de variación + cantidad. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ItemMovimiento {

    @NotBlank(message = "El código de variación es obligatorio")
    private String codigoVariacion;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer cantidad;
}
