package com.petsalud.backendpetsalud.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "productos", itemRelation = "producto")
@Schema(description = "Producto disponible para la venta en la tienda")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador del producto", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre del producto", example = "Juguete")
    private String nombre;

    @Schema(description = "Descripción del producto", example = "Pelota de goma")
    private String descripcion;

    @Schema(description = "Precio unitario", example = "9990.00")
    private BigDecimal precio;

    @Schema(description = "Stock disponible", example = "10")
    private Integer stock;

    @Schema(description = "Categoría del producto", example = "Juguetes")
    private String categoria;
}
