package com.pietrosantino.inventario.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class CambioContrasenaForm {

    @NotBlank(message = "Ingrese su contraseña actual")
    private String contrasenaActual;

    @NotBlank(message = "Ingrese la nueva contraseña")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
             message = "La nueva contraseña debe tener entre 8 y 72 caracteres, con al menos una letra y un número")
    private String nuevaContrasena;

    @NotBlank(message = "Confirme la nueva contraseña")
    private String confirmarContrasena;
}
