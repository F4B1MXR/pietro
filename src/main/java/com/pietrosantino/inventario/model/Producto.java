package com.pietrosantino.inventario.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "producto")
@Getter @Setter @NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer id;

    /** Ej: CAM-OXF-01 */
    @NotBlank
    @Column(name = "codigo_producto", nullable = false, unique = true, length = 30)
    private String codigoProducto;

    /** Ej: Oxford Manga Larga */
    @NotBlank
    @Column(nullable = false, length = 100)
    private String modelo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("codigoVariacion ASC")
    private List<ProductoVariacion> variaciones = new ArrayList<>();

    public void addVariacion(ProductoVariacion v) {
        variaciones.add(v);
        v.setProducto(this);
    }
}
