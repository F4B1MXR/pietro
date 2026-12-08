package com.pietrosantino.inventario.model;

import com.pietrosantino.inventario.model.enums.EstadoUsuario;
import com.pietrosantino.inventario.model.enums.Rol;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "usuario")
@Getter @Setter @NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String nombre;

    @Email @NotBlank
    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    /** Hash BCrypt, nunca texto plano. */
    @Column(nullable = false, length = 100)
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoUsuario estado = EstadoUsuario.ACTIVO;
}
