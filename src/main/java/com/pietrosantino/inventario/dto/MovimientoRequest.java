package com.pietrosantino.inventario.dto;

import com.pietrosantino.inventario.model.enums.MotivoMovimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos de un movimiento. El tipo (ENTRADA/SALIDA) lo decide el método del servicio
 * invocado, no el cliente. Es una clase mutable para poder enlazarla a un formulario Thymeleaf.
 */
@Getter @Setter @NoArgsConstructor
public class MovimientoRequest {

    @NotNull(message = "El motivo es obligatorio")
    private MotivoMovimiento motivo;

    @Size(max = 255, message = "Las observaciones no pueden superar 255 caracteres")
    private String observaciones;

    /** Solo para TRASLADO_TIENDA. */
    private Integer idTienda;

    @NotEmpty(message = "Debe registrar al menos un ítem")
    @Valid
    private List<ItemMovimiento> items = new ArrayList<>();
}
