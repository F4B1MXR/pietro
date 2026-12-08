package com.pietrosantino.inventario.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class VariacionRequest {
    @NotBlank(message = "El código de variación es obligatorio")
    @Size(max = 40)
    private String codigoVariacion;

    @NotBlank(message = "La talla es obligatoria")
    @Size(max = 10)
    private String talla;

    @NotBlank(message = "El color es obligatorio")
    @Size(max = 40)
    private String color;

    @NotNull @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo = 0;
}
