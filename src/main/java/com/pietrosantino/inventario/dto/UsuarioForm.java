package com.pietrosantino.inventario.dto;

import com.pietrosantino.inventario.model.enums.Rol;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Alta y edición de usuarios. En la edición, contrasena vacía = no cambiarla.
 * (La obligatoriedad en el alta la valida UsuarioService.)
 */
@Getter @Setter @NoArgsConstructor
public class UsuarioForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres")
    private String correo;

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;

    @Pattern(regexp = "^$|^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
             message = "La contraseña debe tener entre 8 y 72 caracteres, con al menos una letra y un número")
    private String contrasena;

    private String confirmarContrasena;
}
