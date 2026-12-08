package com.pietrosantino.inventario.dto;

import com.pietrosantino.inventario.model.enums.EstadoTienda;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class TiendaForm {
    @NotBlank(message = "El nombre de la tienda es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @Size(max = 200, message = "La ubicación no puede superar 200 caracteres")
    private String ubicacion;

    @NotNull(message = "El estado de la tienda es obligatorio")
    private EstadoTienda estado = EstadoTienda.OPERATIVA;
}
