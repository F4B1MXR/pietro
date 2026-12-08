package com.pietrosantino.inventario.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "producto_variacion",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_variacion_producto_talla_color",
           columnNames = {"id_producto", "talla", "color"}))
@Getter @Setter @NoArgsConstructor
public class ProductoVariacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_variacion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @NotBlank
    @Column(name = "codigo_variacion", nullable = false, unique = true, length = 40)
    private String codigoVariacion;

    @NotBlank
    @Column(nullable = false, length = 10)
    private String talla;

    @NotBlank
    @Column(nullable = false, length = 40)
    private String color;

    @Min(0)
    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual = 0;

    @Min(0)
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 0;

    // --- Reglas de dominio: el stock solo cambia por estos métodos ---

    public void incrementarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        this.stockActual += cantidad;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        if (this.stockActual < cantidad) {
            throw new IllegalStateException("Stock insuficiente para " + codigoVariacion
                    + " (disponible: " + stockActual + ", solicitado: " + cantidad + ")");
        }
        this.stockActual -= cantidad;
    }

    @Transient
    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }
}
