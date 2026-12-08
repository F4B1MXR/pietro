package com.pietrosantino.inventario.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class ProductoRequest {
    @NotBlank(message = "El código de producto es obligatorio")
    @Size(max = 30)
    private String codigoProducto;

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 100)
    private String modelo;

    @NotNull(message = "La categoría es obligatoria")
    private Integer idCategoria;
}
